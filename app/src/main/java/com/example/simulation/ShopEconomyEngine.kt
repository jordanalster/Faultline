package com.example.simulation

import com.example.domain.CampaignLedger
import com.example.domain.CatalogData
import com.example.domain.CompanionPersonality
import com.example.domain.MarketBulletin
import com.example.domain.MarketListing
import com.example.domain.PilotMarketAccount
import com.example.domain.ShopCatalog
import com.example.domain.ShopEconomyState
import com.example.domain.ShopPart
import com.example.domain.ShopPartCategory
import com.example.domain.TradeTapeEntry
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Real shared supply-and-demand mech parts economy used by Grim, squadmates, and named rivals.
 * - Finite stock per part; every BUY reduces stock and pushes price up; every SELL adds stock and drops price.
 * - Pilots buy & sell autonomously based on their funds, personality, and role preferences.
 * - Sensitive purchases or secretive pilots (Sato, rivals, optional player cipher) encrypt Trade Tape details.
 * - Upgraded HEAD optics (or Rim Scavenger origin) reveal partial hints inside masked records.
 */
object ShopEconomyEngine {

    const val PLAYER_ENCRYPT_FEE = 1_200

    private val BULLETINS = listOf(
        MarketBulletin(
            headline = "OPEN RIM EXCHANGE",
            summary = "Salvage caravans arrived on schedule. Stock prices reflect live pilot orders."
        ),
        MarketBulletin(
            headline = "IRONWAY DERAILMENT — LEGS & GEN SURGE",
            summary = "Two freight cars jumped track east of Sector 11. Heavy legs and generators spiked while handhelds linger.",
            boostedCategories = setOf(ShopPartCategory.LEGS, ShopPartCategory.GENERATOR),
            discountedCategories = setOf(ShopPartCategory.HANDHELD),
            priceShiftPct = 16
        ),
        MarketBulletin(
            headline = "K-TRUST SALVAGE AUCTION",
            summary = "A bankrupted broker dumped pallets of shoulder racks and handheld barrels into Bay 4.",
            discountedCategories = setOf(ShopPartCategory.SHOULDER, ShopPartCategory.HANDHELD),
            boostedCategories = setOf(ShopPartCategory.COCKPIT),
            priceShiftPct = 15
        ),
        MarketBulletin(
            headline = "HELIOS GRID BROWNOUT",
            summary = "Relay stations are buying up every cooling baffle and sensor array on the rim.",
            boostedCategories = setOf(ShopPartCategory.GENERATOR, ShopPartCategory.HEAD),
            discountedCategories = setOf(ShopPartCategory.ARMS),
            priceShiftPct = 18
        ),
        MarketBulletin(
            headline = "FRACTURE ARMOR SHORTAGE",
            summary = "Rumors of Core 00 activity sent rivals hoarding heavy cockpits, arms, and ordnance.",
            boostedCategories = setOf(ShopPartCategory.COCKPIT, ShopPartCategory.ORDNANCE, ShopPartCategory.ARMS),
            priceShiftPct = 17
        )
    )

    fun initializeEconomy(ledger: CampaignLedger): ShopEconomyState {
        val listings = ShopCatalog.PARTS.associate { p ->
            val startStock = (p.defaultMaxStock - if (p.isSensitive && p.defaultMaxStock > 1) 1 else 0).coerceAtLeast(1)
            p.id to MarketListing(
                partId = p.id,
                stockQty = startStock,
                maxStock = p.defaultMaxStock,
                currentPrice = p.basePrice,
                previousPrice = p.basePrice,
                demandIndex = 1.0f,
                supplyIndex = 1.0f,
                lastActivitySummary = "Shelf stocked"
            )
        }

        val accounts = mutableMapOf<String, PilotMarketAccount>()
        // Crew accounts (combat mech pilots only — non-combat support staff don't buy mech frames)
        ledger.roster.filter { !it.isNonCombat }.forEach { cmp ->
            val wallet = when (cmp.id) {
                "cmp_kestrel" -> 26_000
                "cmp_hale" -> 21_500
                "cmp_droz" -> 29_000
                "cmp_sato" -> 38_000
                else -> 24_000
            }
            val encrypt = when (cmp.personality) {
                CompanionPersonality.PRAGMATIC_SOLOIST -> 0.85f
                CompanionPersonality.BOLD_FLANKER -> 0.25f
                CompanionPersonality.STEADY_VETERAN -> 0.30f
                CompanionPersonality.TEAM_ANCHOR -> 0.15f
                CompanionPersonality.SHIELD_BEARER -> 0.20f
                CompanionPersonality.EW_SPECIALIST -> 0.90f
                CompanionPersonality.FIELD_MEDIC -> 0.10f
            }
            val starters = listOf(
                ShopCatalog.defaultPartFor(ShopPartCategory.HANDHELD, cmp.mechClass),
                ShopCatalog.defaultPartFor(ShopPartCategory.LEGS, cmp.mechClass),
                ShopCatalog.defaultPartFor(ShopPartCategory.SHOULDER, cmp.mechClass)
            )
            accounts[cmp.id] = PilotMarketAccount(
                pilotId = cmp.id,
                callsign = cmp.callsign,
                fullName = cmp.fullName,
                isRival = false,
                personalityLabel = cmp.personality.shortLabel,
                walletCredits = wallet,
                ownedPartIds = starters,
                encryptionTendency = encrypt,
                lastTradeNote = "Window shopping Bay 4"
            )
        }
        // Named rival accounts sharing the same market!
        accounts["rival_ashhound"] = PilotMarketAccount(
            pilotId = "ashhound", callsign = "ASHHOUND", fullName = "Kael Rourke",
            isRival = true, personalityLabel = "RIVAL ACE", walletCredits = 42_000,
            ownedPartIds = listOf("hw_slug_40", "ck_sloped_era", "sh_rkt_9"),
            encryptionTendency = 0.78f, lastTradeNote = "Masked broker relay active"
        )
        accounts["rival_crow"] = PilotMarketAccount(
            pilotId = "crow", callsign = "CROW-5", fullName = "Sera Vance",
            isRival = true, personalityLabel = "RIVAL RECON", walletCredits = 34_000,
            ownedPartIds = listOf("leg_rj_kestrel", "hw_sabot_25", "hd_wire_mast"),
            encryptionTendency = 0.72f, lastTradeNote = "Encrypted pings on wire"
        )
        accounts["rival_weld"] = PilotMarketAccount(
            pilotId = "weld", callsign = "WELD-0", fullName = "Niko Orlov",
            isRival = true, personalityLabel = "RIVAL SIEGE", walletCredits = 46_000,
            ownedPartIds = listOf("leg_quad_anvil", "ord_120mm", "gen_cryo_baffle"),
            encryptionTendency = 0.60f, lastTradeNote = "Watching ordnance prices"
        )

        val starterInv = mutableMapOf(
            "hd_hood_std" to 1,
            "ck_cage_std" to 1,
            "arm_util_std" to 1,
            "leg_bipe_std" to 1,
            "gen_diesel_3" to 1,
            "sh_rkt_9" to 1,
            "hw_ac35" to 1,
            "ord_spike_1" to 1
        )

        val initialState = ShopEconomyState(
            cycleNumber = 1,
            activeBulletin = BULLETINS.first(),
            listings = listings,
            pilotAccounts = accounts,
            tradeTape = emptyList(),
            playerInventory = starterInv,
            encryptPlayerTrades = false
        )
        // Run one light opening cycle so the Trade Tape feels alive right when the player first opens the Shop!
        return advanceMarketCycle(initialState, ledger, afterVictory = false, isOpeningSeed = true)
    }

    fun playerBuyQuote(state: ShopEconomyState, ledger: CampaignLedger, part: ShopPart): Int {
        val listing = state.listings[part.id] ?: return part.basePrice
        val tier = ledger.companyTier(part.sponsorCompany)
        val sponsorMult = when (tier.ordinal) {
            0 -> 1.12f // Hostile company makes sponsored parts pricier
            1 -> 1.05f
            3 -> 0.94f
            4 -> 0.88f
            else -> 1.0f
        }
        return (listing.currentPrice * sponsorMult).roundToInt().coerceAtLeast(1_500)
    }

    fun playerSellQuote(state: ShopEconomyState, ledger: CampaignLedger, part: ShopPart): Int {
        val buyQuote = playerBuyQuote(state, ledger, part)
        return (buyQuote * 0.68f).roundToInt().coerceAtLeast(800)
    }

    fun playerSensorLevel(ledger: CampaignLedger): Int {
        val lo = ledger.loadoutsByClass[ledger.activeMechClass]
            ?: CatalogData.STARTER_LOADOUTS.getValue(ledger.activeMechClass)
        val stats = CatalogData.deriveStats(lo)
        val originBonus = if (ledger.origin.name == "RIM_SCAVENGER") 1 else 0
        return stats.sensorRating + originBonus
    }

    private fun recalculatePrice(base: Int, demand: Float, supply: Float, bulletin: MarketBulletin, category: ShopPartCategory): Int {
        val bulletinMult = when {
            category in bulletin.boostedCategories -> 1f + bulletin.priceShiftPct / 100f
            category in bulletin.discountedCategories -> 1f - bulletin.priceShiftPct / 100f
            else -> 1f
        }
        val raw = base * (demand / supply.coerceAtLeast(0.65f)) * bulletinMult
        return raw.roundToInt().coerceIn((base * 0.58f).roundToInt(), (base * 1.95f).roundToInt())
    }

    fun playerBuyPart(
        state: ShopEconomyState,
        ledger: CampaignLedger,
        partId: String
    ): Triple<ShopEconomyState, Int, Int>? { // (nextState, totalCreditCost, suspicionDelta)
        val part = ShopCatalog.BY_ID[partId] ?: return null
        val listing = state.listings[partId] ?: return null
        if (listing.stockQty <= 0) return null
        val partCost = playerBuyQuote(state, ledger, part)
        val cipherFee = if (state.encryptPlayerTrades) PLAYER_ENCRYPT_FEE else 0
        val totalCost = partCost + cipherFee
        if (ledger.credits < totalCost) return null

        val nextListings = state.listings.toMutableMap()
        // Buying pushes this part's demand up AND gently lifts category demand!
        ShopCatalog.PARTS.filter { it.category == part.category }.forEach { sibling ->
            val sl = nextListings[sibling.id] ?: return@forEach
            if (sibling.id == part.id) {
                val nd = (sl.demandIndex + 0.14f).coerceAtMost(1.85f)
                val ns = (sl.supplyIndex - 0.08f).coerceAtLeast(0.65f)
                val np = recalculatePrice(sibling.basePrice, nd, ns, state.activeBulletin, sibling.category)
                nextListings[sibling.id] = sl.copy(
                    stockQty = (sl.stockQty - 1).coerceAtLeast(0),
                    previousPrice = sl.currentPrice,
                    currentPrice = np,
                    demandIndex = nd,
                    supplyIndex = ns,
                    lastActivitySummary = if (state.encryptPlayerTrades) "Last unit bought [MASKED]" else "Bought by ${ledger.callsign}"
                )
            } else {
                val nd = (sl.demandIndex + 0.03f).coerceAtMost(1.75f)
                val np = recalculatePrice(sibling.basePrice, nd, sl.supplyIndex, state.activeBulletin, sibling.category)
                nextListings[sibling.id] = sl.copy(
                    previousPrice = sl.currentPrice,
                    currentPrice = np,
                    demandIndex = nd
                )
            }
        }

        val enc = state.encryptPlayerTrades
        val entry = TradeTapeEntry(
            id = "tr_p_${System.currentTimeMillis()}",
            cycleNumber = state.cycleNumber,
            timestampLabel = "C${state.cycleNumber.toString().padStart(2, '0')} · NOW",
            isBuy = true,
            actorId = "player",
            actorDisplay = if (enc) "ENCRYPTED BUYER" else ledger.callsign,
            isActorEncrypted = enc,
            partId = part.id,
            partDisplay = if (enc) "[CIPHER MASK // ${part.category.shortLabel}]" else part.name,
            category = part.category,
            isPartEncrypted = enc,
            price = partCost,
            isPriceEncrypted = enc,
            cipherCode = if (enc) "0x${(0x10..0xFE).random().toString(16).uppercase()}F" else "OPEN",
            decryptionHint = if (enc) "Your own masked trade (${part.name})" else null,
            accentHex = 0xFF7DA36B
        )
        val inv = state.playerInventory.toMutableMap()
        inv[part.id] = (inv[part.id] ?: 0) + 1
        val nextState = state.copy(
            listings = nextListings,
            playerInventory = inv,
            tradeTape = (listOf(entry) + state.tradeTape).take(36)
        )
        // Buying sensitive gear unencrypted can subtly raise Voss's attention
        val suspDelta = if (!enc && part.isSensitive) 2 else 0
        return Triple(nextState, totalCost, suspDelta)
    }

    fun playerSellPart(
        state: ShopEconomyState,
        ledger: CampaignLedger,
        partId: String
    ): Pair<ShopEconomyState, Int>? {
        val part = ShopCatalog.BY_ID[partId] ?: return null
        val owned = state.playerInventory[partId] ?: 0
        if (owned <= 0) return null
        val listing = state.listings[partId] ?: return null
        val payout = playerSellQuote(state, ledger, part)
        val cipherFee = if (state.encryptPlayerTrades) (PLAYER_ENCRYPT_FEE / 2) else 0
        val netPayout = (payout - cipherFee).coerceAtLeast(250)

        val nextListings = state.listings.toMutableMap()
        val nd = (listing.demandIndex - 0.06f).coerceAtLeast(0.72f)
        val ns = (listing.supplyIndex + 0.14f).coerceAtMost(1.8f)
        val np = recalculatePrice(part.basePrice, nd, ns, state.activeBulletin, part.category)
        nextListings[partId] = listing.copy(
            stockQty = (listing.stockQty + 1).coerceAtMost(listing.maxStock + 2),
            previousPrice = listing.currentPrice,
            currentPrice = np,
            demandIndex = nd,
            supplyIndex = ns,
            lastActivitySummary = if (state.encryptPlayerTrades) "Unit consigned [MASKED]" else "Sold by ${ledger.callsign}"
        )

        val enc = state.encryptPlayerTrades
        val entry = TradeTapeEntry(
            id = "tr_ps_${System.currentTimeMillis()}",
            cycleNumber = state.cycleNumber,
            timestampLabel = "C${state.cycleNumber.toString().padStart(2, '0')} · NOW",
            isBuy = false,
            actorId = "player",
            actorDisplay = if (enc) "ENCRYPTED SELLER" else ledger.callsign,
            isActorEncrypted = enc,
            partId = part.id,
            partDisplay = if (enc) "[CIPHER MASK // ${part.category.shortLabel}]" else part.name,
            category = part.category,
            isPartEncrypted = enc,
            price = payout,
            isPriceEncrypted = enc,
            cipherCode = if (enc) "0x${(0x10..0xFE).random().toString(16).uppercase()}C" else "OPEN",
            decryptionHint = if (enc) "Your own masked sale (${part.name})" else null,
            accentHex = 0xFFD69A3A
        )

        val inv = state.playerInventory.toMutableMap()
        val nextCount = owned - 1
        if (nextCount <= 0) inv.remove(partId) else inv[partId] = nextCount

        return state.copy(
            listings = nextListings,
            playerInventory = inv,
            tradeTape = (listOf(entry) + state.tradeTape).take(36)
        ) to netPayout
    }

    /**
     * Advances the living market by one cycle:
     * - Rotates scarcity bulletin
     * - Restocks a few depleted items via salvage deliveries
     * - Funds crewmates & rivals and lets them autonomously BUY and SELL parts matching personality
     * - Masks sensitive/rival transactions realistically with encryption!
     */
    fun advanceMarketCycle(
        state: ShopEconomyState,
        ledger: CampaignLedger,
        afterVictory: Boolean,
        isOpeningSeed: Boolean = false
    ): ShopEconomyState {
        val nextCycle = if (isOpeningSeed) 1 else state.cycleNumber + 1
        val nextBulletin = if (isOpeningSeed || nextCycle % 2 == 0) {
            BULLETINS[Random.nextInt(BULLETINS.size)]
        } else state.activeBulletin

        val nextListings = state.listings.toMutableMap()
        val nextAccounts = state.pilotAccounts.toMutableMap()
        val newTape = mutableListOf<TradeTapeEntry>()

        // Soft mean reversion + salvage restocks
        nextListings.keys.toList().forEach { partId ->
            val part = ShopCatalog.BY_ID[partId] ?: return@forEach
            val l = nextListings[partId] ?: return@forEach
            val restock = if (l.stockQty < l.maxStock && Random.nextFloat() < 0.36f) 1 else 0
            val nd = (l.demandIndex * 0.94f + 1.0f * 0.06f).coerceIn(0.75f, 1.85f)
            val ns = (l.supplyIndex * 0.93f + 1.0f * 0.07f).coerceIn(0.68f, 1.75f)
            val np = recalculatePrice(part.basePrice, nd, ns, nextBulletin, part.category)
            nextListings[partId] = l.copy(
                stockQty = (l.stockQty + restock).coerceAtMost(l.maxStock),
                previousPrice = l.currentPrice,
                currentPrice = np,
                demandIndex = nd,
                supplyIndex = ns
            )
        }

        // Let each NPC pilot earn stipend, buy favored hardware, or sell spare gear!
        val actors = nextAccounts.values.shuffled()
        var tradesExecuted = 0
        val maxTrades = if (isOpeningSeed) 4 else 5

        actors.forEach { acc ->
            val income = when {
                isOpeningSeed -> 0
                acc.isRival -> Random.nextInt(7_000, 14_500)
                acc.pilotId in ledger.activeSquadIds -> if (afterVictory) Random.nextInt(6_000, 11_500) else 2_500
                else -> Random.nextInt(2_000, 5_500)
            }
            var wallet = acc.walletCredits + income
            val owned = acc.ownedPartIds.toMutableList()
            var note = acc.lastTradeNote

            if (tradesExecuted < maxTrades) {
                val rosterMatch = ledger.roster.firstOrNull { it.id == acc.pilotId }
                val wantsSell = owned.size > 3 && Random.nextFloat() < 0.34f

                if (wantsSell) {
                    val sellId = owned.firstOrNull { id -> ShopCatalog.BY_ID[id] != null }
                    val part = sellId?.let { ShopCatalog.BY_ID[it] }
                    val listing = sellId?.let { nextListings[it] }
                    if (part != null && listing != null) {
                        val payout = (listing.currentPrice * 0.70f).roundToInt()
                        wallet += payout
                        owned.remove(sellId)
                        val nd = (listing.demandIndex - 0.05f).coerceAtLeast(0.74f)
                        val ns = (listing.supplyIndex + 0.12f).coerceAtMost(1.8f)
                        val np = recalculatePrice(part.basePrice, nd, ns, nextBulletin, part.category)
                        val maskActor = Random.nextFloat() < acc.encryptionTendency
                        val maskPart = maskActor && (part.isSensitive || Random.nextFloat() < 0.55f)
                        nextListings[part.id] = listing.copy(
                            stockQty = (listing.stockQty + 1).coerceAtMost(listing.maxStock + 2),
                            previousPrice = listing.currentPrice,
                            currentPrice = np,
                            demandIndex = nd,
                            supplyIndex = ns,
                            lastActivitySummary = if (maskActor) "Liquidated by [ENCRYPTED]" else "Sold by ${acc.callsign}"
                        )
                        newTape.add(
                            buildNpcTapeEntry(nextCycle, false, acc, part, payout, maskActor, maskPart)
                        )
                        note = if (maskActor) "Encrypted liquidation" else "Sold ${part.name}"
                        tradesExecuted++
                    }
                } else {
                    // Pick an affordable in-stock part matching personality/role
                    val candidates = ShopCatalog.PARTS.filter { p ->
                        val l = nextListings[p.id] ?: return@filter false
                        l.stockQty > 0 && l.currentPrice <= wallet && p.id !in owned
                    }
                    val preferred = candidates.filter { p ->
                        (rosterMatch != null && rosterMatch.personality in p.preferredPersonalities) ||
                            (acc.isRival && p.isSensitive)
                    }
                    val target = (preferred.ifEmpty { candidates }).randomOrNull()
                    val listing = target?.let { nextListings[it.id] }
                    if (target != null && listing != null) {
                        wallet -= listing.currentPrice
                        owned.add(target.id)
                        val nd = (listing.demandIndex + 0.15f).coerceAtMost(1.85f)
                        val ns = (listing.supplyIndex - 0.09f).coerceAtLeast(0.65f)
                        val np = recalculatePrice(target.basePrice, nd, ns, nextBulletin, target.category)
                        val shouldMask = Random.nextFloat() < (acc.encryptionTendency + if (target.isSensitive) 0.18f else 0f)
                        val maskPart = shouldMask && (target.isSensitive || acc.isRival || Random.nextFloat() < 0.65f)
                        nextListings[target.id] = listing.copy(
                            stockQty = (listing.stockQty - 1).coerceAtLeast(0),
                            previousPrice = listing.currentPrice,
                            currentPrice = np,
                            demandIndex = nd,
                            supplyIndex = ns,
                            lastActivitySummary = if (shouldMask) "Claimed by [ENCRYPTED]" else "Bought by ${acc.callsign}"
                        )
                        newTape.add(
                            buildNpcTapeEntry(nextCycle, true, acc, target, listing.currentPrice, shouldMask, maskPart)
                        )
                        note = if (shouldMask) "Masked exchange order" else "Bought ${target.name}"
                        tradesExecuted++
                    }
                }
            }

            nextAccounts[acc.pilotId] = acc.copy(
                walletCredits = wallet.coerceAtLeast(1_500),
                ownedPartIds = owned,
                lastTradeNote = note
            )
        }

        return state.copy(
            cycleNumber = nextCycle,
            activeBulletin = nextBulletin,
            listings = nextListings,
            pilotAccounts = nextAccounts,
            tradeTape = (newTape + state.tradeTape).take(36)
        )
    }

    private fun buildNpcTapeEntry(
        cycle: Int,
        isBuy: Boolean,
        acc: PilotMarketAccount,
        part: ShopPart,
        price: Int,
        maskActor: Boolean,
        maskPart: Boolean
    ): TradeTapeEntry {
        val code = "0x${Random.nextInt(0x10, 0xFE).toString(16).uppercase()}${if (acc.isRival) "R" else "B"}"
        val hint = when {
            acc.isRival && maskPart -> "Relay signature matches ${part.category.shortLabel} cargo (${part.sponsorCompany.shortCode} crate)"
            maskPart -> "Heavy ${part.category.displayLabel} mass · ~${part.weightTons}T shipment"
            maskActor -> "Source ping originated near ${if (acc.isRival) "Outer Ridge" else "Bay 02 Annex"}"
            else -> null
        }
        return TradeTapeEntry(
            id = "tr_${acc.pilotId}_${cycle}_${Random.nextInt(9999)}",
            cycleNumber = cycle,
            timestampLabel = "C${cycle.toString().padStart(2, '0')} · ${Random.nextInt(10, 23)}:${Random.nextInt(10, 59)}",
            isBuy = isBuy,
            actorId = acc.pilotId,
            actorDisplay = if (maskActor) "MASKED PILOT [$code]" else acc.callsign,
            isActorEncrypted = maskActor,
            partId = part.id,
            partDisplay = if (maskPart) "[ENCRYPTED // ${part.category.shortLabel}]" else part.name,
            category = part.category,
            isPartEncrypted = maskPart,
            price = price,
            isPriceEncrypted = maskActor && maskPart,
            cipherCode = if (maskActor || maskPart) code else "OPEN",
            decryptionHint = hint,
            accentHex = when {
                acc.isRival -> 0xFFB84537
                maskActor || maskPart -> 0xFFD69A3A
                else -> 0xFF7DA36B
            }
        )
    }
}
