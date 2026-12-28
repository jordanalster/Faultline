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
 * they quietly shape whether characters call the player "Burner" or "Pilot",
 * their warmth, and who stays defiant in Act 4.
 */
object DialogueEngine {

    fun buildPreSortieChannels(ledger: CampaignLedger): List<PreSortieChannel> = buildList {
        add(PreSortieChannel("voss", "GUNTHER WEST", "BROKER", true, 0xFFD69A3A))
        val activeCombat = ledger.roster.filter { it.alive && it.recruited && !it.isNonCombat && it.id in ledger.activeSquadIds }
            .ifEmpty { ledger.roster.filter { it.alive && it.recruited && !it.isNonCombat }.take(2) }
        val supportCrew = ledger.roster.filter { it.alive && it.recruited && it.isNonCombat }
        (activeCombat + supportCrew).forEach { cmp ->
            add(
                PreSortieChannel(
                    id = cmp.id,
                    label = cmp.callsign,
                    role = if (cmp.isNonCombat) cmp.stationRole else cmp.mechClass.displayName.uppercase(),
                    isVoss = false,
                    accentHex = if (cmp.isNonCombat) 0xFF8C9BA5 else 0xFF7DA36B
                )
            )
        }
    }

    fun buildCompanionPreSortieScene(
        ledger: CampaignLedger,
        contract: Contract,
        companion: Companion
    ): ActiveCommsScene {
        val rank = if (companion.callsPlayerPilot) "Pilot" else "Burner"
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
            ledger.appearance.avatar.isMasked && companion.id == "cmp_priya" ->
                " Helmet stays on even inside Bay 2? Fine—I read vocal stress better than faces anyway."
            ledger.appearance.avatar.isMasked && companion.id == "cmp_doc" ->
                " Keeps dust out of your lungs, I suppose. Hard to check your pupils through tinted glass, though."
            trait == com.example.domain.AvatarTrait.SCARRED && companion.id == "cmp_hale" ->
                " Looks like that scar healed crooked—cockpit glass?"
            trait == com.example.domain.AvatarTrait.SCARRED && companion.id == "cmp_doc" ->
                " Whoever stitched that scar used wire too thick. Come see me next time something bites you."
            trait == com.example.domain.AvatarTrait.INKED && companion.id == "cmp_kestrel" ->
                " Nice ink, by the way. Gives you a pulse under all that steel."
            trait == com.example.domain.AvatarTrait.INKED && companion.id == "cmp_sato" ->
                " That tattoo tells me you didn't start on clean corporate pads."
            trait == com.example.domain.AvatarTrait.INKED && companion.id == "cmp_doc" ->
                " Not the only one down here carrying faded ink from an old hitch."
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
            trait == com.example.domain.AvatarTrait.GLASSES && companion.id == "cmp_priya" ->
                " Amber lenses help with CRT glare. Smart call in this light."
            else -> ""
        }
        val line = when (companion.id) {
            "cmp_hale" -> when {
                contract.hasBoss -> "$addr... Core 00 doesn't have a clean exit ramp on the map, and corporate jammers are already chewing our relay. You want me on the left blast shield drawing tracers, or beside you when the seals drop?"
                contract.act >= 3 && warm -> "Been holding bridgeheads twelve years, $addr. Half those contracts were garbage. This squad? Not garbage. Say the word and I'll eat the front arc."
                contract.act >= 2 -> "Fuel invoices jumped twice this week and spare actuators are back-ordered across the rim. Helios and K-Trust are squeezing every independent bay dry. Keep your armor angled right on ${contract.sector.take(10)}, $addr."
                lowTrust -> "Keep your spacing tight, $rank. I don't scrape green drivers off slag walls for eighteen percent.$appearanceNote"
                else -> "Breach lane looks dry on the plate, $addr. Watch your flank lines—Tig likes cutting corners before the smoke clears.$appearanceNote"
            }
            "cmp_kestrel" -> when {
                contract.hasBoss -> "Funny thing—my dash tape finally peeled off. Hey, $addr. Whatever the corps throw at the relay down there, I'm not pulling out while your reactor's still hot. Not leaving you."
                warm -> "Told bay tech to sharpen the spike twice for ${contract.title}. Keep watching my back like that and I might actually let you buy me a real drink, $addr.$appearanceNote"
                lowTrust -> "Just stay out of my flank line, $rank. I run fast and I don't brake for rookies."
                else -> "Hey, $addr. Figured I'd slide onto your wing again before Rossi claims all the good spots.$appearanceNote"
            }
            "cmp_droz" -> when {
                contract.hasBoss -> "Calculated the vault ceiling load three times, $addr. If that fortress dumps its cooling vents, I can drop 120mm right down its throat. You stay upright."
                warm -> "Brought good brewed mud-coffee for after the sortie, $addr. Keep those flankers off my rear knees and I'll flatten every ruin on the map.$appearanceNote"
                else -> "Masonry looks brittle in ${contract.sector.take(10)}, $addr. Give me one clean sightline and I'll bury those drone nests under their own roofs.$appearanceNote"
            }
            "cmp_sato" -> when {
                warm -> "My last Broker vanished with half my pension. Good to roll with a $addr who actually reads the client fine print before moving out.$appearanceNote"
                else -> "Pay's straight and the wires are fresh, $addr. Point me at the softest rear plate and keep the client happy.$appearanceNote"
            }
            "cmp_priya" -> when {
                contract.hasBoss -> "Channel 2 is holding by a thread, $addr. Corporate jammer bursts are bouncing off the fault wall, and Gunther's burning his last clean transponder to keep your lift frequency alive. Listen for my tone."
                warm -> "Twelve hours watching the EM waterfall and you're still the only one in Bay 2 who checks Channel 2 before stepping past cover, $addr. Stay sharp on ${contract.sector.take(10)}—I saved the clean tea for after.$appearanceNote"
                contract.act >= 2 -> "Quiet band on ${contract.sector.take(10)}, $addr—too quiet. K-Trust and Helios both shifted relay frequencies this morning. Keep your ears on Channel 2 if the floor spikes.$appearanceNote"
                else -> "Waterfall shows heavy ground static along ${contract.sector.take(10)}, $rank. Don't tune out Channel 2 once tracers start flying—I can't save you from a fiber spool you mute.$appearanceNote"
            }
            "cmp_doc" -> when {
                contract.hasBoss -> "Put the cigarette out, $addr—med-bay lights are already warm. Rossi gave me the same stubborn jaw at Kestrel Ridge before he ate shrapnel. Bring him back upright, and keep your own canopy shut."
                warm -> "Hands look steadier than they did a week ago, $addr. Good. Means I can keep drinking the cheap stuff instead of scrubbing soot out of your collarbone after ${contract.title}.$appearanceNote"
                contract.act >= 2 -> "Rossi just chewed me out for smoking near the coolant rack—same lecture he gave me outside Kestrel Ridge ten years ago. Watch his left flank for me, $addr; his knee still stiffens up in damp air.$appearanceNote"
                else -> "Fresh $rank, fresh knuckles. Do me a favor out on ${contract.sector.take(10)}—try not to come back in pieces. I'm down to two good sutures and half a pack of smokes.$appearanceNote"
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
                label = when (companion.id) {
                    "cmp_kestrel" -> "\"Save the bravado till we're back in Bay 2. I'll cover the first drink.\""
                    "cmp_priya" -> "\"You keep Channel 2 clear, Priya—I'll actually listen this sortie.\""
                    "cmp_doc" -> "\"Keep the sutures in the drawer, Doc. I plan on walking off the lift.\""
                    else -> "\"Watch your own hull first—I need you walking back to Bay 2.\""
                },
                replySpeaker = companion.callsign,
                replyText = when {
                    companion.id == "cmp_kestrel" -> "Deal, $addr. Try not to get scorched out there—I hate drinking alone."
                    companion.id == "cmp_priya" -> "I'll believe it when you don't step through a jammer lobe, $addr. Channel 2 stays open."
                    companion.id == "cmp_doc" -> "Every pilot says that before the gate opens. Still—I'd rather drink with you than stitch you, $addr."
                    warm -> "Heh. Look at us, talking like we'll get old. Copy that, $addr."
                    else -> "...Alright. Fair enough. Don't get yourself cooked either."
                },
                replyAccentHex = 0xFF7DA36B,
                companionId = companion.id,
                companionRespectDelta = if (companion.id in setOf("cmp_kestrel", "cmp_priya", "cmp_doc")) 6 else 5,
                pilotScoreDelta = 2,
                romanceDelta = if (canRomance) 3 else 0
            ),
            CommsReplyChoice(
                id = "cs_tactical_${companion.id}_${contract.id}",
                label = when {
                    companion.id == "cmp_priya" -> "\"Flag any corporate carrier spikes early—I don't want blind corners.\""
                    companion.id == "cmp_doc" -> "\"You and Rossi still fighting over Kestrel Ridge, or are you two just old married vets?\""
                    contract.act == 4 -> "Stay inside cover arcs and call every kill-zone early."
                    else -> "Stick to the client brief—clean angles, minimal wasted steel."
                },
                replySpeaker = companion.callsign,
                replyText = when (companion.id) {
                    "cmp_priya" -> "Already filtering the harmonic drift. If a spotter keys a mic, you'll know before the drone leaves the roof."
                    "cmp_doc" -> "Hah. Don't let John hear you say that—he'll add another lap to your pre-flight. Stubborn bastard saved my neck on that ridge, though."
                    else -> "Solid plan. Marking arcs on my canopy glass now."
                },
                replyAccentHex = 0xFF7DA36B,
                companionId = companion.id,
                companionRespectDelta = 4,
                pilotScoreDelta = 2
            ),
            CommsReplyChoice(
                id = "cs_voss_${companion.id}_${contract.id}",
                label = when (companion.id) {
                    "cmp_priya" -> "\"How tight are Bay 2's margins really? Gunther's looking wrung out.\""
                    "cmp_doc" -> "\"How's Gunther holding up? He looks like he hasn't slept since Tuesday.\""
                    else -> "\"The corps are squeezing our fuel and parts lines. Keep your eyes open out there.\""
                },
                replySpeaker = companion.callsign,
                replyText = when (companion.id) {
                    "cmp_priya" -> "Tighter than he admits at the table. Helios and K-Trust have been squeezing every independent broker on the rim."
                    "cmp_doc" -> "Running on black coffee and spite. Man's trying to keep twenty mouths fed while the corps lock the fuel gates."
                    else -> "Everyone in the bay feels the squeeze. Bring back clean steel and we buy another week."
                },
                replyAccentHex = 0xFFD69A3A,
                companionId = companion.id,
                companionRespectDelta = 3,
                trustDelta = 2
            )
        )
        if (canRomance && romScore >= 16 && !alreadyUnlocked) {
            baseChoices.add(
                CommsReplyChoice(
                    id = "cs_quarters_${companion.id}_${contract.id}",
                    label = when (companion.id) {
                        "cmp_priya" -> "\"Step away from the console after shift. My bunk door's unlocked—no headsets.\""
                        else -> "\"After shift—my bunk door's unlocked. Leave the comms off.\""
                    },
                    replySpeaker = companion.callsign,
                    replyText = when (companion.id) {
                        "cmp_kestrel" -> "...About time you asked, $addr. Ten minutes after lights-out."
                        "cmp_priya" -> "Shutting down the waterfall early for once. Give me five minutes to lock the deck, $addr."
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
        } else if (canRomance && companion.respectScore >= 50 && !alreadyUnlocked) {
            baseChoices.add(
                CommsReplyChoice(
                    id = "cs_spark_${companion.id}_${contract.id}",
                    label = when (companion.id) {
                        "cmp_kestrel" -> "\"Forget the bay bar. Spend the off-shift with me instead.\""
                        "cmp_priya" -> "\"You spend twelve hours listening to everyone else's voice. Come talk to me off the clock.\""
                        "cmp_hale" -> "\"You never drop the armor, Rossi. Let me see the version off duty.\""
                        "cmp_droz" -> "\"Pour two cups tonight—I'm staying past debrief.\""
                        else -> "\"You're quiet on the deck, Sato. Stay and talk after refuel.\""
                    },
                    replySpeaker = companion.callsign,
                    replyText = when (companion.id) {
                        "cmp_kestrel" -> "Careful talking like that on a hot mic, $addr. Might actually take you up on it."
                        "cmp_priya" -> "...Dry line, $addr. Works better than it should. Bring back intact hardware and I'll pour the tea."
                        "cmp_hale" -> "...Heh. Careful what you wish for, $addr. After the sortie, maybe."
                        "cmp_droz" -> "Deal. I'll save the warm bench in the corner."
                        else -> "Didn't peg you as bold. We'll see how the sortie goes, $addr."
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
            title = "${companion.fullName.uppercase()} // ${if (companion.isNonCombat) companion.stationRole else companion.personality.shortLabel}",
            channelTag = if (companion.isNonCombat) "BAY 02 // ${companion.stationRole}" else "SQUAD INTERCOM",
            lines = listOf(CommsLine(companion.callsign, if (companion.isNonCombat) companion.stationRole else companion.personality.shortLabel, line, if (companion.isNonCombat) 0xFF8C9BA5 else 0xFF7DA36B)),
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

        // 1. ACT 4 CLIMAX: Corporate jamming cuts the lift relay while Gunther burns his reserve transponder!
        if (state.contract.hasBoss && "act4_crisis" !in triggeredBeatIds &&
            (state.turnNumber >= 3 || (boss != null && boss.hull <= boss.maxHull * 0.65f)) &&
            state.turnElapsedSec > 0.7f
        ) {
            val lines = mutableListOf(
                CommsLine(
                    "GUNTHER WEST",
                    "PRIORITY // RESERVE RELAY",
                    "${ledger.addressForVoss()}—Helios and K-Trust just dumped full-spectrum jamming down the shaft to lock us out before the Fracture slips! I'm burning Bay 2's last reserve transponder to hold your extraction lane open. Lock that stabilizer now!",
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
                            "HOLDING THE LINE",
                            "Let the corps jam all they want. I'm not leaving a Pilot in the dark. Moving up on your wing—we finish this together!",
                            0xFF7DA36B
                        )
                    )
                } else {
                    lines.add(
                        CommsLine(
                            ally.callsign,
                            "BREAKING OFF",
                            "Sorry, Burner. If that lift cage locks under corporate jamming we're buried alive. Heading for the shaft—good luck down there.",
                            0xFFA8A090
                        )
                    )
                }
            }
            return ActiveCommsScene(
                id = "act4_crisis",
                title = "CORPORATE JAMMING // FRACTURE SURGE",
                channelTag = "EMERGENCY // ALL HANDS",
                lines = lines,
                choices = listOf(
                    CommsReplyChoice(
                        id = "b_save_them",
                        label = "\"Hold that transponder steady, Gunther! We're locking the seal!\"",
                        replySpeaker = "GUNTHER WEST",
                        replyText = "Not letting go until your lift clears the rim. Bring that fortress down!",
                        replyAccentHex = 0xFFD69A3A,
                        trustDelta = 6,
                        pilotScoreDelta = 6
                    ),
                    CommsReplyChoice(
                        id = "b_swear",
                        label = "\"Tell Helios and K-Trust they picked the wrong bay to starve out.\"",
                        replySpeaker = "GUNTHER WEST",
                        replyText = "Save the speech for the War Room. Crack AEGIS-00 first!",
                        replyAccentHex = 0xFFB84537,
                        trustDelta = 4,
                        pilotScoreDelta = 6
                    ),
                    CommsReplyChoice(
                        id = "b_crew",
                        label = "\"To whoever's still on my wing: watch the vents and stay low. We're not done.\"",
                        replySpeaker = activeAllies.firstOrNull()?.callsign ?: "STATIC-4",
                        replyText = if (activeAllies.isNotEmpty()) "Loud and clear. On your mark!" else "Channel 2 is holding by a hair—finish the vents!",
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
                    add(CommsLine("GUNTHER WEST", "OPS", "${down.name} just went black on telemetry! Keep hammering the exposed housings!", 0xFFD69A3A))
                    if (ally != null) {
                        val cmp = ledger.roster.firstOrNull { it.id == ally.companionId }
                        val word = if (cmp?.callsPlayerPilot == true) "Pilot" else "Burner"
                        add(CommsLine(ally.callsign, "WINGMAN", "Clean shot, $word! That bastard finally flinched!", 0xFF7DA36B))
                    }
                },
                choices = listOf(
                    CommsReplyChoice(
                        id = "bn_push",
                        label = "\"Push the gap—hit the next glowing node!\"",
                        replySpeaker = ally?.callsign ?: "GUNTHER WEST",
                        replyText = "On it! Keeping pressure on the core!",
                        replyAccentHex = 0xFF7DA36B,
                        companionId = ally?.companionId,
                        companionRespectDelta = 4
                    ),
                    CommsReplyChoice(
                        id = "bn_brace",
                        label = "\"Stay smart. Watch the red barrage zones first.\"",
                        replySpeaker = ally?.callsign ?: "GUNTHER WEST",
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
            val word = if (cmp?.callsPlayerPilot == true) "Pilot" else "Burner"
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
                        replySpeaker = "GUNTHER WEST",
                        replyText = "Cut the open band, ${ledger.callsign}. Static's softening your trigger—finish the target.",
                        replyAccentHex = 0xFFD69A3A,
                        suspicionDelta = 8,
                        trustDelta = -2
                    ),
                    CommsReplyChoice(
                        id = "ec_cut",
                        label = "(Kill the open channel and keep locking targets.)",
                        replySpeaker = activeAllies.firstOrNull()?.callsign ?: "GUNTHER WEST",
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
                "clue_telemetry" -> "[STATIC] ...Helios deep-core strain index breaching redline... stamp file RESTRICTED before Rimline sees... [CUT]"
                "clue_sector" -> "[STATIC] ...K-Trust depot buyout complete... independent bay fuel allocations frozen effective Monday... [CUT]"
                else -> "[STATIC] ...Oakhaven clinic bus retainer cleared—sender: Bay 02 margin account... keep Gunther's name off the receipt... [CUT]"
            }
            return ActiveCommsScene(
                id = "clue_bleed_${state.contract.id}",
                title = "SIGNAL BLEEDTHROUGH",
                channelTag = "ENCRYPTED LEAK",
                lines = listOf(
                    CommsLine("STATIC-4", "EW INTERCEPT", bleedText, 0xFFD69A3A),
                    CommsLine("GUNTHER WEST", "OPS", "Pull that packet into the local buffer and finish the fight. We read it in the War Room.", 0xFFD69A3A)
                ),
                choices = listOf(
                    CommsReplyChoice(
                        id = "cl_log",
                        label = "(Mirror the packet straight to Priya's Bay 2 console.)",
                        replySpeaker = "STATIC-4",
                        replyText = "Got it clean. I'll have it unpacked before your lift clears the shaft.",
                        replyAccentHex = 0xFF7DA36B,
                        companionId = "cmp_priya",
                        companionRespectDelta = 5
                    ),
                    CommsReplyChoice(
                        id = "cl_press",
                        label = "\"Did Helios really bury a Fracture warning on us?\"",
                        replySpeaker = "GUNTHER WEST",
                        replyText = "Save the swearing for the table, ${ledger.callsign}. Keep your eyes on the guns first.",
                        replyAccentHex = 0xFFB84537,
                        trustDelta = 3
                    ),
                    CommsReplyChoice(
                        id = "cl_drop",
                        label = "\"Copy. Logging it and staying on target.\"",
                        replySpeaker = "GUNTHER WEST",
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
