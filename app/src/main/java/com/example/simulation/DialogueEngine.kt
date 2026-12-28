package com.example.simulation

import com.example.domain.ActiveCommsScene
import com.example.domain.CampaignLedger
import com.example.domain.CatalogData
import com.example.domain.CombatUnit
import com.example.domain.CommsLine
import com.example.domain.CommsReplyChoice
import com.example.domain.Companion
import com.example.domain.Contract
import com.example.domain.Origin
import com.example.domain.UnitTeam

data class PreSortieChannel(
    val id: String, // "voss" or companion.id
    val label: String,
    val role: String,
    val isVoss: Boolean,
    val accentHex: Long
)

/**
 * Generates grounded, organic pre-sortie and mid-sortie radio exchanges.
 * Relationship scores (trust, suspicion, respect) NEVER appear in the UI —
 * they quietly shape whether characters call the player "Tag" or "Pilot",
 * their warmth, and who stays defiant in Act 4.
 */
object DialogueEngine {

    fun buildPreSortieChannels(ledger: CampaignLedger): List<PreSortieChannel> = buildList {
        add(PreSortieChannel("voss", "GUNTHER VOSS", "BROKER", true, 0xFFD69A3A))
        val crew = ledger.roster.filter { it.alive && it.recruited && it.id in ledger.activeSquadIds }
            .ifEmpty { ledger.roster.filter { it.alive && it.recruited }.take(2) }
        crew.forEach { cmp ->
            add(
                PreSortieChannel(
                    id = cmp.id,
                    label = cmp.callsign,
                    role = cmp.mechClass.displayName.uppercase(),
                    isVoss = false,
                    accentHex = 0xFF7DA36B
                )
            )
        }
    }

    fun buildCompanionPreSortieScene(
        ledger: CampaignLedger,
        contract: Contract,
        companion: Companion
    ): ActiveCommsScene {
        val rank = if (companion.callsPlayerPilot) "Pilot" else "Tag"
        val addr = ledger.addressFor(companion)
        val lowTrust = companion.respectScore < 48
        val warm = companion.respectScore >= 65
        val trait = ledger.appearance.avatar.trait
        val appearanceNote = when {
            ledger.appearance.avatar.isMasked && companion.id == "cmp_kestrel" ->
                " Still keeping that face hidden? Makes it harder to tell when I'm making you nervous."
            ledger.appearance.avatar.isMasked && companion.id == "cmp_hale" ->
                " Keeps your face off bay cams—smart, if you've got history."
            ledger.appearance.avatar.isMasked && companion.id == "cmp_sato" ->
                " No portrait on file. Either cautious or wanted."
            trait == com.example.domain.AvatarTrait.SCARRED && companion.id == "cmp_hale" ->
                " Looks like that scar healed crooked—cockpit glass?"
            trait == com.example.domain.AvatarTrait.INKED && companion.id == "cmp_kestrel" ->
                " Nice ink, by the way. Gives you a pulse under all that steel."
            trait == com.example.domain.AvatarTrait.INKED && companion.id == "cmp_sato" ->
                " That tattoo tells me you didn't start on clean corporate pads."
            trait == com.example.domain.AvatarTrait.BEARDED && companion.id == "cmp_droz" ->
                " Solid beard. Keeps ash off the chin."
            trait == com.example.domain.AvatarTrait.REDHEAD && companion.id == "cmp_kestrel" ->
                " Copper hair stands out in this grey pit. I don't hate it."
            trait == com.example.domain.AvatarTrait.REDHEAD && companion.id == "cmp_droz" ->
                " Red hair, cold steel. Makes you easy to spot across the bay."
            trait == com.example.domain.AvatarTrait.SILVER_HAIR && companion.id == "cmp_hale" ->
                " Either you dyed that silver or you've survived worse than this rim."
            trait == com.example.domain.AvatarTrait.GLASSES && companion.id == "cmp_droz" ->
                " Specs under a canopy—must be handy reading fine print on telemetry."
            else -> ""
        }
        val line = when (companion.id) {
            "cmp_hale" -> when {
                contract.hasBoss -> "$addr... Core 00 doesn't have an exit ramp on the map. You want me on the left blast shield drawing tracers, or beside you when the seals drop?"
                contract.act >= 3 && warm -> "Been holding bridgeheads twelve years, $addr. Half those contracts were garbage. This squad? Not garbage. Say the word and I'll eat the front arc."
                contract.act >= 2 -> "Gunther pushed the patch schedule twice this week. Either he's cornered or he's hiding something ugly. Keep your armor angled right on ${contract.sector.take(10)}, $addr."
                lowTrust -> "Keep your spacing tight, $rank. I don't scrape green pilots off slag walls for eighteen percent.$appearanceNote"
                else -> "Breach lane looks dry on the plate, $addr. Watch your flank lines—Vex likes cutting corners before the smoke clears.$appearanceNote"
            }
            "cmp_kestrel" -> when {
                contract.hasBoss -> "Funny thing—my dash tape finally peeled off. Hey, $addr. Whatever Gunther is hiding on his desk, I'm not pulling out while your reactor's still hot. Not leaving you."
                warm -> "Told bay tech to sharpen the spike twice for ${contract.title}. Keep watching my back like that and I might actually let you buy me a real drink, $addr.$appearanceNote"
                lowTrust -> "Just stay out of my flank line, $rank. I run fast and I don't brake for rookies."
                else -> "Hey, $addr. Figured I'd slide onto your wing again before Hale claims all the good spots.$appearanceNote"
            }
            "cmp_droz" -> when {
                contract.hasBoss -> "Calculated the vault ceiling load three times, $addr. If that fortress dumps its cooling vents, I can drop 120mm right down its throat. You stay upright."
                warm -> "Brought good brewed mud-coffee for after the drop, $addr. Keep those flankers off my rear knees and I'll flatten every ruin on the map.$appearanceNote"
                else -> "Masonry looks brittle in ${contract.sector.take(10)}, $addr. Give me one clean sightline and I'll bury those drone nests under their own roofs.$appearanceNote"
            }
            "cmp_sato" -> when {
                warm -> "My last Broker vanished with half my pension. Good to fly with a $addr who actually reads the client fine print before dropping.$appearanceNote"
                else -> "Pay's straight and the wires are fresh, $addr. Point me at the softest rear plate and keep the client happy.$appearanceNote"
            }
            else -> when {
                warm -> "PD drums are topped off, $addr. Any drone tries to kiss your cockpit, it meets tungsten first."
                else -> "Keep your eyes on the concrete corners, $addr. Heavy steel doesn't forgive sloppy calls."
            }
        }
        val canRomance = companion.id in com.example.domain.ROMANCEABLE_COMPANION_IDS &&
            ledger.orientation.isAttractedTo(ledger.sex, companion.sex)
        val romScore = ledger.romanceScoreFor(companion.id)
        val alreadyUnlocked = ledger.hasRomanceStill(companion.id)

        val baseChoices = mutableListOf(
            CommsReplyChoice(
                id = "cs_steady_${companion.id}_${contract.id}",
                label = if (companion.id == "cmp_kestrel") {
                    "\"Save the bravado till we're back in Bay 2. I'll cover the first drink.\""
                } else {
                    "\"Watch your own hull first—I need you walking back to Bay 2.\""
                },
                replySpeaker = companion.callsign,
                replyText = when {
                    companion.id == "cmp_kestrel" -> "Deal, $addr. Try not to get scorched out there—I hate drinking alone."
                    warm -> "Heh. Look at us, talking like we'll get old. Copy that, $addr."
                    else -> "...Alright. Fair enough. Don't get yourself cooked either."
                },
                replyAccentHex = 0xFF7DA36B,
                companionId = companion.id,
                companionRespectDelta = if (companion.id == "cmp_kestrel") 6 else 5,
                pilotScoreDelta = 2,
                romanceDelta = if (canRomance) 3 else 0
            ),
            CommsReplyChoice(
                id = "cs_tactical_${companion.id}_${contract.id}",
                label = when (contract.act) {
                    4 -> "Stay inside cover arcs and call every kill-zone early."
                    else -> "Stick to the client brief—clean angles, minimal wasted steel."
                },
                replySpeaker = companion.callsign,
                replyText = "Solid plan. Marking arcs on my canopy glass now.",
                replyAccentHex = 0xFF7DA36B,
                companionId = companion.id,
                companionRespectDelta = 4,
                pilotScoreDelta = 2
            ),
            CommsReplyChoice(
                id = "cs_voss_${companion.id}_${contract.id}",
                label = "Keep your ears open on Gunther's channel. Something feels off lately.",
                replySpeaker = companion.callsign,
                replyText = "Glad I'm not the only one catching the static. I'll keep a second recorder running.",
                replyAccentHex = 0xFFD69A3A,
                companionId = companion.id,
                companionRespectDelta = 3,
                suspicionDelta = 5,
                trustDelta = -2
            )
        )
        if (canRomance && romScore >= 16 && !alreadyUnlocked) {
            baseChoices.add(
                CommsReplyChoice(
                    id = "cs_quarters_${companion.id}_${contract.id}",
                    label = "\"After shift—my bunk door's unlocked. Leave the comms off.\"",
                    replySpeaker = companion.callsign,
                    replyText = when (companion.id) {
                        "cmp_kestrel" -> "...About time you asked, $addr. Ten minutes after lights-out."
                        "cmp_hale" -> "Long as you're sure, $addr. I'll bring the good bottle."
                        "cmp_droz" -> "Thought you'd never ask. Knock twice when the corridor's clear."
                        else -> "Fair enough, $addr. Don't keep me waiting."
                    },
                    replyAccentHex = 0xFFD69A3A,
                    companionId = companion.id,
                    companionRespectDelta = 8,
                    romanceDelta = 6,
                    triggersRomanceScene = true
                )
            )
        } else if (canRomance && companion.respectScore >= 52 && !alreadyUnlocked) {
            baseChoices.add(
                CommsReplyChoice(
                    id = "cs_spark_${companion.id}_${contract.id}",
                    label = when (companion.id) {
                        "cmp_kestrel" -> "\"Forget the bay bar. Spend the off-shift with me instead.\""
                        "cmp_hale" -> "\"You never drop the armor, Hale. Let me see the version off duty.\""
                        "cmp_droz" -> "\"Pour two cups tonight—I'm staying past debrief.\""
                        else -> "\"You're quiet on the deck, Sato. Stay and talk after refuel.\""
                    },
                    replySpeaker = companion.callsign,
                    replyText = when (companion.id) {
                        "cmp_kestrel" -> "Careful talking like that on a hot mic, $addr. Might actually take you up on it."
                        "cmp_hale" -> "...Heh. Careful what you wish for, $addr. After the drop, maybe."
                        "cmp_droz" -> "Deal. I'll save the warm bench in the corner."
                        else -> "Didn't peg you as bold. We'll see how the drop goes, $addr."
                    },
                    replyAccentHex = 0xFFD69A3A,
                    companionId = companion.id,
                    companionRespectDelta = 6,
                    romanceDelta = 8
                )
            )
        }
        return ActiveCommsScene(
            id = "pre_${companion.id}_${contract.id}",
            title = "${companion.fullName.uppercase()} // ${companion.personality.shortLabel}",
            channelTag = "SQUAD INTERCOM",
            lines = listOf(CommsLine(companion.callsign, companion.personality.shortLabel, line, 0xFF7DA36B)),
            choices = baseChoices
        )
    }

    /**
     * Evaluates whether a significant battlefield moment just occurred and should
     * pause the sortie for a live multi-speaker radio exchange.
     */
    fun checkMidSortieBeat(
        state: MissionSimState,
        ledger: CampaignLedger,
        triggeredBeatIds: Set<String>
    ): ActiveCommsScene? {
        val player = state.units.firstOrNull { it.isPlayerControlled && it.isActive } ?: return null
        val activeAllies = state.units.filter { it.team == UnitTeam.PLAYER && it.companionId != null && it.isActive }
        val activeEnemies = state.units.filter { it.team == UnitTeam.ENEMY && it.isActive }
        val boss = state.units.firstOrNull { it.isBoss && it.isActive }

        // 1. ACT 4C CLIMAX: Voss cuts extraction window + organic Tag/Pilot companion payoff!
        if (state.contract.hasBoss && "act4_betrayal" !in triggeredBeatIds &&
            (state.turnNumber >= 3 || (boss != null && boss.hull <= boss.maxHull * 0.65f)) &&
            state.turnElapsedSec > 0.7f
        ) {
            val lines = mutableListOf(
                CommsLine(
                    "GUNTHER VOSS",
                    "PRIORITY // BROKER",
                    "${ledger.addressForVoss()}... listen carefully. The seal capacitor hit ninety percent. If the fortress shifts focus for six seconds it aborts. I killed your extraction beacon. Forty thousand people die if I don't.",
                    0xFFB84537
                )
            )
            activeAllies.forEach { ally ->
                val cmp = ledger.roster.firstOrNull { it.id == ally.companionId }
                val defiant = cmp != null && (cmp.respectScore >= 55 || ledger.pilotScore >= 65)
                if (defiant) {
                    lines.add(
                        CommsLine(
                            ally.callsign,
                            "DEFYING ABORT",
                            "Gunther can shove his beacon. I'm not leaving a Pilot in the dark. Moving up on your wing—we finish this together!",
                            0xFF7DA36B
                        )
                    )
                } else {
                    lines.add(
                        CommsLine(
                            ally.callsign,
                            "ABORTING",
                            "Sorry, Tag. My contract dies at the rim cordon. Turning back toward the lift shaft—good luck down there.",
                            0xFFA8A090
                        )
                    )
                }
            }
            return ActiveCommsScene(
                id = "act4_betrayal",
                title = "EXTRACTION WINDOW CUT",
                channelTag = "EMERGENCY // ALL HANDS",
                lines = lines,
                choices = listOf(
                    CommsReplyChoice(
                        id = "b_save_them",
                        label = "\"Do what you have to, Gunther. Just make sure the seal holds.\"",
                        replySpeaker = "GUNTHER VOSS",
                        replyText = "...Good. One sensible voice down there. Bring that fortress down!",
                        replyAccentHex = 0xFFB84537,
                        trustDelta = 6,
                        pilotScoreDelta = 6
                    ),
                    CommsReplyChoice(
                        id = "b_swear",
                        label = "\"Keep that bunker door bolted, Gunther. When I crawl out, I'm coming for you.\"",
                        replySpeaker = "GUNTHER VOSS",
                        replyText = "Then come try. Just don't die in Core 00!",
                        replyAccentHex = 0xFFB84537,
                        trustDelta = -8,
                        suspicionDelta = 10,
                        pilotScoreDelta = 5
                    ),
                    CommsReplyChoice(
                        id = "b_crew",
                        label = "\"To whoever's still listening: watch the vents and stay low. We're not done.\"",
                        replySpeaker = activeAllies.firstOrNull()?.callsign ?: "GUNTHER VOSS",
                        replyText = if (activeAllies.isNotEmpty()) "Loud and clear. On your mark!" else "Beacon's dark. You're on your own, Pilot.",
                        replyAccentHex = 0xFF7DA36B,
                        pilotScoreDelta = 8
                    )
                )
            )
        }

        // 2. Boss subsystem shattered banter
        if (boss != null && "boss_node_down" !in triggeredBeatIds && boss.subsystems.any { it.destroyed }) {
            val down = boss.subsystems.first { it.destroyed }
            val ally = activeAllies.firstOrNull()
            return ActiveCommsScene(
                id = "boss_node_down",
                title = "${down.name.uppercase()} CRIPPLED",
                channelTag = "SQUAD NET",
                lines = buildList {
                    add(CommsLine("GUNTHER VOSS", "OPS", "${down.name} just went black on telemetry! Keep hammering the exposed housings!", 0xFFD69A3A))
                    if (ally != null) {
                        val cmp = ledger.roster.firstOrNull { it.id == ally.companionId }
                        val word = if (cmp?.callsPlayerPilot == true) "Pilot" else "Tag"
                        add(CommsLine(ally.callsign, "WINGMAN", "Clean shot, $word! That bastard finally flinched!", 0xFF7DA36B))
                    }
                },
                choices = listOf(
                    CommsReplyChoice(
                        id = "bn_push",
                        label = "\"Push the gap—hit the next glowing node!\"",
                        replySpeaker = ally?.callsign ?: "GUNTHER VOSS",
                        replyText = "On it! Keeping pressure on the core!",
                        replyAccentHex = 0xFF7DA36B,
                        companionId = ally?.companionId,
                        companionRespectDelta = 4
                    ),
                    CommsReplyChoice(
                        id = "bn_brace",
                        label = "\"Stay smart. Watch the red barrage zones first.\"",
                        replySpeaker = ally?.callsign ?: "GUNTHER VOSS",
                        replyText = "Roger—hugging the pylons between salvos.",
                        replyAccentHex = 0xFF7DA36B,
                        companionId = ally?.companionId,
                        companionRespectDelta = 4,
                        trustDelta = 2
                    )
                )
            )
        }

        // 3. First ally drops below 55% hull — genuine human stake in the fight!
        val woundedAlly = activeAllies.firstOrNull { it.hull < it.maxHull * 0.55f }
        if (woundedAlly != null && "ally_hit_${woundedAlly.id}" !in triggeredBeatIds && state.turnElapsedSec > 0.6f) {
            val cmp = ledger.roster.firstOrNull { it.id == woundedAlly.companionId }
            val word = if (cmp?.callsPlayerPilot == true) "Pilot" else "Tag"
            return ActiveCommsScene(
                id = "ally_hit_${woundedAlly.id}",
                title = "${woundedAlly.callsign} TAKING HEAVY FIRE",
                channelTag = "SQUAD INTERCOM",
                lines = listOf(
                    CommsLine(
                        woundedAlly.callsign,
                        "CRITICAL HULL",
                        "Damn it—left knee hydraulic's leaking! Spalling in the cockpit! $word, I can't eat another salvo like that!",
                        0xFFB84537
                    )
                ),
                choices = listOf(
                    CommsReplyChoice(
                        id = "ah_cover",
                        label = "\"Drop behind cover and Brace! I'll pull their guns onto me.\"",
                        replySpeaker = woundedAlly.callsign,
                        replyText = if (cmp?.callsPlayerPilot == true) "I owe you a drink in Bay 2, Pilot. Digging in!" else "Didn't think a rookie would call that. Falling back behind concrete!",
                        replyAccentHex = 0xFF7DA36B,
                        companionId = woundedAlly.companionId,
                        companionRespectDelta = 7,
                        pilotScoreDelta = 3
                    ),
                    CommsReplyChoice(
                        id = "ah_hold",
                        label = "\"Steady your breathing—keep firing and we end this fast.\"",
                        replySpeaker = woundedAlly.callsign,
                        replyText = "Tch... alright, teeth clenched. Still on the net.",
                        replyAccentHex = 0xFFD69A3A,
                        companionId = woundedAlly.companionId,
                        companionRespectDelta = 3,
                        pilotScoreDelta = 2
                    ),
                    CommsReplyChoice(
                        id = "ah_eject",
                        label = "\"If the next hit cracks glass, punch out. No contract's worth a coffin.\"",
                        replySpeaker = woundedAlly.callsign,
                        replyText = "...Copy. Didn't expect to hear that over a Broker line. Staying up as long as I can.",
                        replyAccentHex = 0xFF7DA36B,
                        companionId = woundedAlly.companionId,
                        companionRespectDelta = 8,
                        trustDelta = 2
                    )
                )
            )
        }

        // 4. Enemy pilot open-band radio chatter when first enemy falls below 55% hull
        val hurtEnemy = activeEnemies.firstOrNull { it.hull < it.maxHull * 0.55f }
        if (hurtEnemy != null && "enemy_chatter" !in triggeredBeatIds && state.turnElapsedSec > 1.0f &&
            (state.contract.act >= 1)
        ) {
            val line = when (state.contract.act) {
                1 -> "Open band! Hey, Gunther's errand runner—you think he actually pays off leases? My broker fed me the same speech two winters ago!"
                2 -> "That wasn't a lucky hit... wait. You're the squad from Sector 04. Tell Gunther those relay drives aren't worth getting buried in ash!"
                3 -> "You're stepping into a vault twice as deep as your contract reads, merc. Ask your Broker who he's shielding in Oakhaven Rim!"
                else -> "Automated sentry grid active—UNAUTHORIZED BIO-SIGNATURE—Wait... is that a live channel? Turn around before the seal cooks your hull!"
            }
            return ActiveCommsScene(
                id = "enemy_chatter",
                title = "${hurtEnemy.callsign} // OPEN BAND",
                channelTag = "UNENCRYPTED RADIO",
                lines = listOf(
                    CommsLine(hurtEnemy.callsign, "HOSTILE", line, 0xFFB84537)
                ),
                choices = listOf(
                    CommsReplyChoice(
                        id = "ec_talk",
                        label = "\"Punch out and leave the frame. We don't need a funeral today.\"",
                        replySpeaker = hurtEnemy.callsign,
                        replyText = "...And go back to my Broker empty-handed? Not a chance. Come finish it!",
                        replyAccentHex = 0xFFB84537,
                        companionId = activeAllies.firstOrNull()?.companionId,
                        companionRespectDelta = 4,
                        pilotScoreDelta = 3
                    ),
                    CommsReplyChoice(
                        id = "ec_probe",
                        label = "\"What do you know about Oakhaven? Say it plain!\"",
                        replySpeaker = "GUNTHER VOSS",
                        replyText = "Cut the open band, ${ledger.callsign}. Static's softening your trigger—finish the target.",
                        replyAccentHex = 0xFFD69A3A,
                        suspicionDelta = 8,
                        trustDelta = -2
                    ),
                    CommsReplyChoice(
                        id = "ec_cut",
                        label = "(Kill the open channel and keep locking targets.)",
                        replySpeaker = activeAllies.firstOrNull()?.callsign ?: "GUNTHER VOSS",
                        replyText = "Clean discipline. Keep the net clear.",
                        replyAccentHex = 0xFF7DA36B,
                        trustDelta = 3,
                        pilotScoreDelta = 2
                    )
                )
            )
        }

        // 5. Foreshadowing encrypted bleedthrough on Clue sorties (1F / 2F / 3F)
        if (state.contract.clueId != null && "clue_bleed_${state.contract.id}" !in triggeredBeatIds && state.turnNumber >= 2 && state.turnElapsedSec > 0.6f) {
            val bleedText = when (state.contract.clueId) {
                "clue_telemetry" -> "[STATIC] ...confirming pilot reaction curve exceeds baseline... routing mirror stream to V-PRIVATE... [CUT]"
                "clue_sector" -> "[STATIC] ...Core 00 emergency bulkhead timer locked at ninety seconds... evacuate rim clinics before... [CUT]"
                else -> "[STATIC] ...Gunther, stop wiring money to Oakhaven's evacuation retainers—if the seismic alarm trips we're not leaving... [CUT]"
            }
            return ActiveCommsScene(
                id = "clue_bleed_${state.contract.id}",
                title = "SIGNAL BLEEDTHROUGH",
                channelTag = "ENCRYPTED LEAK",
                lines = listOf(
                    CommsLine("UNKNOWN", "INTERCEPT", bleedText, 0xFFD69A3A),
                    CommsLine("GUNTHER VOSS", "OPS", "Ignore that cross-talk. Solar flare's bouncing old rim relays off the pit walls.", 0xFFD69A3A)
                ),
                choices = listOf(
                    CommsReplyChoice(
                        id = "cl_log",
                        label = "(Silently record the packet to your cockpit drive.)",
                        replySpeaker = player.callsign,
                        replyText = "Logged quietly. Gunther didn't catch the mirror write.",
                        replyAccentHex = 0xFF7DA36B,
                        suspicionDelta = 10
                    ),
                    CommsReplyChoice(
                        id = "cl_press",
                        label = "\"That had your terminal code on it, Gunther.\"",
                        replySpeaker = "GUNTHER VOSS",
                        replyText = "...Not on an open sortie, ${ledger.callsign}. Keep your eyes on the guns. We talk in Bay 2.",
                        replyAccentHex = 0xFFB84537,
                        suspicionDelta = 8,
                        trustDelta = -4
                    ),
                    CommsReplyChoice(
                        id = "cl_drop",
                        label = "\"Copy. Ignoring static—staying on target.\"",
                        replySpeaker = "GUNTHER VOSS",
                        replyText = "...Sensible. Watch your west arc.",
                        replyAccentHex = 0xFFD69A3A,
                        trustDelta = 4
                    )
                )
            )
        }

        return null
    }
}
