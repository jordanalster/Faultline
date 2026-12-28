package com.example.domain

import com.example.audio.SfxEvent
import com.example.ui.components.StoryStillKey

internal object Act1Op1FScript {

    private const val COLOR_VOSS = 0xFFD69A3A
    private const val COLOR_HALE = 0xFF7DA36B
    private const val COLOR_VEX = 0xFFD69A3A
    private const val COLOR_PRIYA = 0xFF8C9BA5
    private const val COLOR_DOC = 0xFF8FB87B
    private const val COLOR_ENEMY = 0xFFB84537

    fun build(): AuthoredSortieScript = AuthoredSortieScript(
        contractId = "act1_f_rail",
        beats = listOf(
            // Beat 0 — PRE_SORTIE_BRIEFING — Bay 2 War Room
            AuthoredBeatTemplate(
                id = "op1f_b0_briefing",
                kind = StoryBeatKind.PRE_SORTIE_BRIEFING,
                title = "WAR ROOM // SIGNAL SWITCHYARD",
                locationBanner = "BAY 2 WAR ROOM · 05:15",
                stillKey = StoryStillKey.WAR_ROOM,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.VID_FEED,
                allowWingmanCallouts = false,
                narration = { _, _ ->
                    "Everyone is in the War Room this morning—Gunther, Rossi, Teague, Priya on the live speaker, and Doc leaning in the doorway with his cigarette unlit behind his ear. Nobody is making jokes. Outside, the pre-dawn sky over the Sinks is a flat, bruised iron color, and a low tremor vibrates once through the concrete floor—so faint you'd think it was a distant freight train if the coffee in Doc's tin mug didn't ripple in tight concentric rings."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "voss",
                            speakerName = "GUNTHER WEST",
                            roleLabel = "BROKER // BAY 2",
                            text = "Sector 04F—the Signal Switchyard. An entrenched lance seized the main relay mast last night, and Ironway's paying top rate to clear the depot. Here's the part Ironway didn't put on the cover sheet: there's a sealed seismic black box bolted to the base of that mast. Pull the telemetry drive intact and bring it straight back to Bay 2.",
                            accentHex = COLOR_VOSS
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "And I'm already catching a familiar thermal baffle sitting beside the relay mast. Ashhound's there—and this time he brought two escorts.",
                            accentHex = COLOR_PRIYA
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "No grazing shots today. Rourke isn't testing your nerves anymore—he's holding that box for whoever's paying him.",
                            accentHex = COLOR_HALE
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_doc",
                            speakerName = "DOC",
                            roleLabel = "BAY MEDIC",
                            text = "(quiet, dead serious) Bring everybody back through that door. I don't want to open the long drawers today.",
                            accentHex = COLOR_DOC
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1f_b0_rally",
                            label = "\"We clear the yard, pull the black box, and nobody stays behind. Let's move.\"",
                            subtext = "Rally the crew · Squad morale+, Rossi & Teague approve",
                            actionBadge = "RALLY",
                            sfx = SfxEvent.UI_CLICK,
                            pilotScoreDelta = 3,
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 3,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Look at that—the Burner's giving speeches now. Let's go see if Rourke still thinks he's untouchable.",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "Chairs scrape back across the concrete. Five tired people step out into the freezing mist to do the job nobody else wants."
                        ),
                        StoryChoice(
                            id = "op1f_b0_ewlock",
                            label = "\"Priya, the second we hit the depot, jam Rourke's uplink so nobody wipes that black box remotely.\"",
                            subtext = "Tactical EW priority · Priya +respect",
                            actionBadge = "EW LOCK",
                            sfx = SfxEvent.COMMS_CHIRP,
                            targetCompanionId = "cmp_priya",
                            companionRespectDelta = 4,
                            vossTrustDelta = 2,
                            replySpeakerId = "cmp_priya",
                            replySpeakerName = "STATIC-4",
                            replyRole = "EW // COMMS",
                            replyText = "Already cooking a tight-beam noise blanket for the mast. Nothing leaves that box without going through me.",
                            replyAccentHex = COLOR_PRIYA,
                            narrativeOutcome = "Gunther taps the map table once and gives you a quiet, steady look before turning back to his radio."
                        )
                    )
                }
            ),

            // Beat 1 — INSERTION — The Wet Concrete Depot
            AuthoredBeatTemplate(
                id = "op1f_b1_insertion",
                kind = StoryBeatKind.INSERTION,
                title = "SIGNAL SWITCHYARD // RAIN & STATIC",
                locationBanner = "SECTOR 04F — WET CONCRETE DEPOT · 06:05",
                stillKey = StoryStillKey.ENV_ACT1_FRONT,
                cameraAngle = CameraAngle.COCKPIT_POV,
                commsMode = CommsChannelMode.VOSS_PATCHED,
                narration = { _, _ ->
                    "Cold rain lashes sideways across the flooded rail switchyard. Overhead, the sixty-meter steel relay mast hums like a struck tuning fork, blue corona sparks snapping off its wet ceramic insulators. The cockpit smells sharply of ozone and hot rubber; your throttle hand is surprisingly steady today—not fearless, just cold and dialed in.\n\nTwo hundred meters ahead, rusted boxcars form a wet labyrinth around the mast's concrete plinth. Beside the yard gate sits a low brick signalman's hut—human-scale, dark glass shattered, two thin silver fiber-optic spools glinting from its window frame."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Jamming blanket is up—nobody's remote-wiping that black box. Two heavy escorts guarding the inner rail tracks, infantry drones in the signal hut window, and Ashhound's dark frame standing dead center under the mast.",
                            accentHex = COLOR_PRIYA
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Forty-meter spacing. Clear the outer tracks first or they'll pinch us between the boxcars.",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1f_b1_breachwest",
                            label = "Sweep the signal hut window with point-defense and push down the west freight track.",
                            subtext = "Methodical breach · Clean approach, clears drones early",
                            actionBadge = "BREACH WEST",
                            sfx = SfxEvent.PD_TRACER,
                            hullDelta = -5,
                            heatDelta = 8,
                            ammoDelta = -2,
                            enemyProgressDelta = 12,
                            methodTags = listOf("CLEAN"),
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 3,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Window's quiet. Advancing on your right.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Point-defense rounds chew the wet brick sill; two tethered drones tumble dead into a flooded rail trench."
                        ),
                        StoryChoice(
                            id = "op1f_b1_flankeast",
                            label = "Cut right through the flooded rail crossover with Teague to isolate the east escort first.",
                            subtext = "Fast flank · Teague approves, higher exposure",
                            actionBadge = "FLANK EAST",
                            sfx = SfxEvent.ROCKET,
                            hullDelta = -8,
                            heatDelta = 10,
                            ammoDelta = -2,
                            enemyProgressDelta = 15,
                            methodTags = listOf("BOLD", "FAST"),
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Right behind you—let's peel his guards off before he gets comfortable!",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "Rainwater explodes in gray sheets around your ankles as you lunge across the slick iron rails."
                        )
                    )
                }
            ),

            // Beat 2 — CONTACT — Crossfire in the Boxcar Maze
            AuthoredBeatTemplate(
                id = "op1f_b2_crossfire",
                kind = StoryBeatKind.CONTACT,
                title = "BOXCAR CROSSFIRE",
                locationBanner = "SIGNAL SWITCHYARD — TRACK 3 · 06:09",
                stillKey = StoryStillKey.ACTION_ASSAULT,
                cameraAngle = CameraAngle.OVER_SHOULDER,
                commsMode = CommsChannelMode.VOSS_PATCHED,
                narration = { _, _ ->
                    "Both of Rourke's escorts open up at once from between the rusted ore cars—a heavy autocannon hammering your front slope while a second rig lobs tight rocket bursts that turn the wet concrete into boiling steam. The inside of your helmet flashes white-amber with every impact. Your teeth rattle together hard enough to taste iron."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = "These guys aren't Burners—clean overlapping fire!",
                            accentHex = COLOR_VEX
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Focus the left escort's weapon arm first—break their overlap!",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1f_b2_anvil",
                            label = "Anchor your heels, absorb the burst on your front armor, and hammer the left escort into scrap.",
                            subtext = "Hold the anvil · Heavy hull impact, breaks their line fast",
                            actionBadge = "ANVIL",
                            sfx = SfxEvent.SIEGE_SHELL,
                            hullDelta = -12,
                            heatDelta = 14,
                            ammoDelta = -3,
                            enemyProgressDelta = 16,
                            methodTags = listOf("BOLD", "PROTECTIVE"),
                            pilotScoreDelta = 3,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Left escort's down! Good grit!",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Sparks cascade down your canopy glass as your sustained burst punches straight through the escort's shoulder mount and drops him sideways across Track 3."
                        ),
                        StoryChoice(
                            id = "op1f_b2_coverfire",
                            label = "Use the rusted ore car as a moving shield and trade surgical snapshots with Rossi.",
                            subtext = "Textbook cover fire · Lower hull loss, steady pressure",
                            actionBadge = "COVER FIRE",
                            sfx = SfxEvent.PD_TRACER,
                            hullDelta = -6,
                            heatDelta = 10,
                            ammoDelta = -2,
                            enemyProgressDelta = 14,
                            methodTags = listOf("CLEAN"),
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 3,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Clean angle—I've got the second one's back!",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "Steel splinters scream off the boxcar roof while you and Rossi systematically walk rounds through the escort's knee pistons."
                        )
                    )
                }
            ),

            // Beat 3 — ESCALATION — Clearing the Plinth
            AuthoredBeatTemplate(
                id = "op1f_b3_plinth",
                kind = StoryBeatKind.ESCALATION,
                title = "MAST PLINTH // SECOND ESCORT",
                locationBanner = "SIGNAL SWITCHYARD — RELAY PLINTH · 06:13",
                stillKey = StoryStillKey.ACTION_SCOUT,
                cameraAngle = CameraAngle.LOW_FLANK_SQUAD,
                commsMode = CommsChannelMode.VOSS_PATCHED,
                narration = { _, _ ->
                    "The second escort tries to fall back toward the relay mast plinth, firing desperate bursts over his shoulder while blue arcs snap down from the humming tower above. Then a sudden, deep sub-bass rumble rolls straight up through the concrete depot—the ground itself shifting half an inch beneath thirty tons of steel. Every loose bolt in your cockpit rattles in unison."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Did you feel that?! That wasn't an explosion—my seismograph just jumped off the paper! That's coming from under the Sinks!",
                            accentHex = COLOR_PRIYA
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = "Second escort stumbled in the tremor—take him now!",
                            accentHex = COLOR_VEX
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1f_b3_disable",
                            label = "Exploit the tremor and put a clean disabling burst through his hip servo.",
                            subtext = "Clinical takedown · Saves ammo, clears the path to Rourke",
                            actionBadge = "DISABLE",
                            sfx = SfxEvent.PD_TRACER,
                            heatDelta = 10,
                            ammoDelta = -2,
                            enemyProgressDelta = 16,
                            methodTags = listOf("CLEAN", "FAST"),
                            pilotScoreDelta = 3,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Down! Nothing left between us and Ashhound!",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "The escort's left leg buckles; his rig skids ten feet across wet concrete and stalls beneath the humming steel tower."
                        ),
                        StoryChoice(
                            id = "op1f_b3_ventheat",
                            label = "Vent your reactor while Rossi and Teague finish the staggered escort.",
                            subtext = "Cool down before facing Ashhound · Sheds heat",
                            actionBadge = "VENT HEAT",
                            sfx = SfxEvent.UI_CLICK,
                            heatDelta = -18,
                            enemyProgressDelta = 14,
                            methodTags = listOf("CLEAN"),
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Good thinking. You're going to need a cold core for Rourke.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "White steam hisses from your louvers into the rain as Rossi's autocannon forces the second escort to eject his weapon pod and power down."
                        )
                    )
                }
            ),

            // Beat 4 — COMMS_EXCHANGE — Ashhound's Reckoning (Act 1 Callbacks)
            AuthoredBeatTemplate(
                id = "op1f_b4_ashhound",
                kind = StoryBeatKind.COMMS_EXCHANGE,
                title = "OPEN BAND // KAEL ROURKE",
                locationBanner = "SIGNAL SWITCHYARD — UNDER THE MAST · 06:16",
                stillKey = StoryStillKey.COCKPIT_IRONWAY,
                cameraAngle = CameraAngle.REVERSE_INTERCEPT,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "Under the towering, sparking steel of the relay mast, Ashhound steps forward alone into the rain. His dark armor is slick and scarred; his rail barrel doesn't waver a millimeter. For the first time since the viaduct, his thermal baffle drops—he isn't hiding in the fog anymore.\n\nThe open channel clicks. His voice is calm, stripped of mockery."
                },
                dialogueLines = { _, flags ->
                    val act1Callback = when {
                        "1d_protected_clinic" in flags && "1a_shielded_kid" in flags ->
                            "Shielded a scrap kid on the viaduct, ate two hits to keep shells off Oakhaven's clinic... you're stubborn enough to get yourself buried out here. Respect it, though."
                        "1b_executed_rivet" in flags && "1d_shelled_shed_hard" in flags ->
                            "Left Rivet-8 cold in the sump, shelled the quarry shed flat... you learned the Sinks' math faster than most. Cold, ugly, effective."
                        "1b_executed_rivet" in flags ->
                            "Left Rivet-8 cold in the sump back in 04B... you learned the Sinks' math faster than most. Cold, ugly, effective."
                        "1d_shelled_shed_hard" in flags ->
                            "Shelled that quarry shed flat above the Oakhaven clinic... you learned the Sinks' math faster than most. Cold, ugly, effective."
                        "1a_turned_in_kid" in flags ->
                            "Handed a kid to Ironway on day one and still kept your lance breathing through five sorties. You've got iron in your stomach, I'll give you that."
                        else ->
                            "Five sorties in, and you're still standing straight in the rain. Most of West's hires are scrap by week two."
                    }
                    listOf(
                        StorySpeakerLine(
                            speakerId = "ashhound",
                            speakerName = "ASHHOUND",
                            roleLabel = "RIVAL PILOT // KAEL ROURKE",
                            text = "Both escorts down, and you didn't drag your left heel once on that wet crossover. Looks like you fixed that actuator after all.",
                            accentHex = COLOR_ENEMY,
                            isEnemy = true
                        ),
                        StorySpeakerLine(
                            speakerId = "ashhound",
                            speakerName = "ASHHOUND",
                            roleLabel = "RIVAL PILOT // KAEL ROURKE",
                            text = act1Callback,
                            accentHex = COLOR_ENEMY,
                            isEnemy = true
                        ),
                        StorySpeakerLine(
                            speakerId = "ashhound",
                            speakerName = "ASHHOUND",
                            roleLabel = "RIVAL PILOT // KAEL ROURKE",
                            text = "Helios paid me double to keep that black box off anyone's desk. Let's see if you've actually earned the title, Pilot.",
                            accentHex = COLOR_ENEMY,
                            isEnemy = true
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1f_b4_confront",
                            label = "\"Step away from the plinth, Rourke. Whatever's shaking the ground under us is bigger than Helios's paycheck.\"",
                            subtext = "Appeal to a veteran · Bold, high nerve",
                            actionBadge = "CONFRONT",
                            sfx = SfxEvent.COMMS_CHIRP,
                            enemyProgressDelta = 10,
                            methodTags = listOf("BOLD", "CLEAN"),
                            pilotScoreDelta = 4,
                            replySpeakerId = "ashhound",
                            replySpeakerName = "ASHHOUND",
                            replyRole = "RIVAL PILOT // KAEL ROURKE",
                            replyText = "Maybe. Still got a contract to honor. Show me your footing.",
                            replyAccentHex = COLOR_ENEMY,
                            narrativeOutcome = "Rourke drops into a low, balanced firing stance. Rain hisses off his rail capacitor as it whines to full charge."
                        ),
                        StoryChoice(
                            id = "op1f_b4_engage",
                            label = "Say nothing—lock your sights on his rail barrel and advance.",
                            subtext = "Cold focus · Rossi approves",
                            actionBadge = "ENGAGE",
                            sfx = SfxEvent.SIEGE_SHELL,
                            heatDelta = 6,
                            enemyProgressDelta = 12,
                            methodTags = listOf("BOLD", "FAST"),
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 4,
                            pilotScoreDelta = 4,
                            replySpeakerId = "ashhound",
                            replySpeakerName = "ASHHOUND",
                            replyRole = "RIVAL PILOT // KAEL ROURKE",
                            replyText = "Good. No speeches.",
                            replyAccentHex = COLOR_ENEMY,
                            narrativeOutcome = "Both frames surge forward across the flooded concrete simultaneously."
                        )
                    )
                }
            ),

            // Beat 5 — ESCALATION — Duel Under the Mast
            AuthoredBeatTemplate(
                id = "op1f_b5_duel",
                kind = StoryBeatKind.ESCALATION,
                title = "RAIL DUEL // ASHHOUND",
                locationBanner = "SIGNAL SWITCHYARD — RELAY PLINTH · 06:19",
                stillKey = StoryStillKey.COCKPIT_DAMAGED,
                cameraAngle = CameraAngle.COCKPIT_POV,
                commsMode = CommsChannelMode.VOSS_PATCHED,
                narration = { _, _ ->
                    "Rourke fights like a man who has survived ten winters in the Sinks—no wasted motion, sliding smoothly behind concrete stanchions to break your lock while his rail gun snaps blinding white needles through the rain. One round shears the antenna off your left shoulder; static screams in your ear before Priya's backup filter catches it.\n\nYour cockpit smells like scorched insulation and adrenaline. Every warning lamp on the right dash is blinking dull amber."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "His rail capacitor needs four seconds to cycle between shots! Count the whine—that's your window!",
                            accentHex = COLOR_PRIYA
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Me and Tig are pinning his left lane—push him right into the stanchion!",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1f_b5_countershot",
                            label = "Count the four-second whine, step out of cover on beat three, and put a full burst into his rail gimbal.",
                            subtext = "High-nerve duel · Heavy heat & risk, decisive strike",
                            actionBadge = "COUNTER-SHOT",
                            sfx = SfxEvent.SIEGE_SHELL,
                            hullDelta = -11,
                            heatDelta = 18,
                            ammoDelta = -3,
                            enemyProgressDelta = 18,
                            methodTags = listOf("BOLD"),
                            pilotScoreDelta = 6,
                            replySpeakerId = "ashhound",
                            replySpeakerName = "ASHHOUND",
                            replyRole = "RIVAL PILOT // KAEL ROURKE",
                            replyText = "...Damn! Clean timing!",
                            replyAccentHex = COLOR_ENEMY,
                            narrativeOutcome = "You step into the open rain on the third heartbeat. Your burst slams straight into his rail capacitor housing, blowing white sparks across the plinth and wrenching his barrel off-line."
                        ),
                        StoryChoice(
                            id = "op1f_b5_lancebox",
                            label = "Execute a tight three-frame crossfire with Rossi and Teague to box Rourke against the mast base.",
                            subtext = "Lance cohesion · Lower damage taken, squad +respect",
                            actionBadge = "LANCE BOX",
                            sfx = SfxEvent.PD_TRACER,
                            hullDelta = -6,
                            heatDelta = 12,
                            ammoDelta = -3,
                            enemyProgressDelta = 16,
                            methodTags = listOf("CLEAN", "PROTECTIVE"),
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = 4,
                            pilotScoreDelta = 5,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Boxed him in! Nowhere left to slide, Rourke!",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "Three barrels converge on the flooded plinth at once, forcing Rourke's dark frame back against the steel tower with his left leg actuator smoking."
                        )
                    )
                }
            ),

            // Beat 6 — AFTERMATH — No Longer a Burner
            AuthoredBeatTemplate(
                id = "op1f_b6_aftermath",
                kind = StoryBeatKind.AFTERMATH,
                title = "BLACK BOX SECURED // PILOT",
                locationBanner = "SIGNAL SWITCHYARD — RELAY PLINTH · 06:24",
                stillKey = StoryStillKey.ENV_ACT1_SQUAD,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "Rourke's rail housing spits one last blue arc and goes dark. He doesn't try a suicidal charge—he pops twin thermal smoke canisters, backing smoothly out through the east rail cut before your squad can close the ring.\n\nThrough the swirling gray haze, his open channel clicks one final time."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "ashhound",
                            speakerName = "ASHHOUND",
                            roleLabel = "RIVAL PILOT // KAEL ROURKE",
                            text = "Black box is yours. Tell West I'm done taking Helios's dirty cleanup work—whatever's in that drive, it's going to bury the whole basin. ...Good fight, Pilot.",
                            accentHex = COLOR_ENEMY,
                            isEnemy = true
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = "(quiet, half-smiling over comms) Did Kael Rourke just call you Pilot?",
                            accentHex = COLOR_VEX
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "You earned it. Pull the black box off the plinth and let's get out of this rain.",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1f_b6_pulldrive",
                            label = "Unclamp the sealed seismic black box from the mast base and extract to Bay 2.",
                            subtext = "Secure clue_telemetry and bring the lance home",
                            actionBadge = "PULL DRIVE",
                            sfx = SfxEvent.UI_CLICK,
                            heatDelta = -15,
                            methodTags = listOf("CLEAN"),
                            pilotScoreDelta = 5,
                            replySpeakerId = "cmp_priya",
                            replySpeakerName = "STATIC-4",
                            replyRole = "EW // COMMS",
                            replyText = "Drive's on your rack—I'm already prepping the decryption rig back at the bay. Bring it home.",
                            replyAccentHex = COLOR_PRIYA,
                            narrativeOutcome = "Your manipulator clamps lift the heavy, rain-slicked titanium cylinder off its concrete mount. Beneath your boots, the wet earth trembles once more—faint, deep, and terribly wrong."
                        )
                    )
                }
            ),

            // Beat 7 — POST_SORTIE_SCENE — Closing Act 1 War Room Reveal (The Unified Crisis)
            AuthoredBeatTemplate(
                id = "op1f_b7_warroom_reveal",
                kind = StoryBeatKind.POST_SORTIE_SCENE,
                title = "WAR ROOM // THE REAL LEDGER",
                locationBanner = "BAY 2 WAR ROOM · 09:40",
                stillKey = StoryStillKey.WAR_ROOM,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.VID_FEED,
                allowWingmanCallouts = false,
                narration = { _, _ ->
                    "Nobody went to bed after the switchyard. The War Room is cramped, smelling of wet flight suits, burnt coffee, and Doc's cigarette smoke drifting in from the hall. On the amber map table, Priya has projected the decrypted contents of the black box—jagged red seismic waveforms spiraling straight down into the deep core of the Fracture.\n\nGunther West stands at the head of the table with both hands planted flat on the glass. For the first time, he looks older than his years—and completely, brutally honest."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "It wasn't an Ironway rail log. It's a deep-core strain report stamped RESTRICTED by Helios four months ago. The Fracture wall is slipping. If the deep stabilizer vaults fail, half the Sinks drops into boiling slag—and every Rimline town goes with it.",
                            accentHex = COLOR_PRIYA
                        ),
                        StorySpeakerLine(
                            speakerId = "voss",
                            speakerName = "GUNTHER WEST",
                            roleLabel = "BROKER // BAY 2",
                            text = "And now you know why Helios and K-Trust have been buying up every fuel depot and parts broker on the Rim. They're not trying to save the Sinks—they're starving out independent stables so they can annex the whole basin before the panic hits.",
                            accentHex = COLOR_VOSS
                        ),
                        StorySpeakerLine(
                            speakerId = "voss",
                            speakerName = "GUNTHER WEST",
                            roleLabel = "BROKER // BAY 2",
                            text = "I'm putting the real numbers face-up on this table. No lies, no hidden ledgers. With our suppliers locked out, Bay 2 has maybe two weeks of fuel, seals, and runway left.",
                            accentHex = COLOR_VOSS
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = "So what—we fold into a corporate umbrella and put K-Trust's collar back on? Screw that. I came to the Sinks to stay free.",
                            accentHex = COLOR_VEX
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Freedom doesn't put rounds in our hoppers, Tig. We starve in two weeks if we don't make a move.",
                            accentHex = COLOR_HALE
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_doc",
                            speakerName = "DOC",
                            roleLabel = "BAY MEDIC",
                            text = "(quiet, looking at the red waveform over Oakhaven Rim) And if nobody warns the Rimline towns, thousands of people are going to sleep right through the collapse.",
                            accentHex = COLOR_DOC
                        ),
                        StorySpeakerLine(
                            speakerId = "voss",
                            speakerName = "GUNTHER WEST",
                            roleLabel = "BROKER // BAY 2",
                            text = "(looking straight at you) You walked into Bay 2 as a Burner. You're walking out of Act 1 as a Pilot. Tell me where your head is before we step into the Mid-Sink Corridor.",
                            accentHex = COLOR_VOSS
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1f_b7_buyout",
                            label = "\"Keep a back channel open with the corps, Gunther. If a corporate umbrella keeps this crew alive and funded to fix the Fracture, we don't throw that away out of pride.\"",
                            subtext = "Pragmatic survival · Sets 1f_lean_buyout (feeds Ending A: The Buyout — The Stable Splits)",
                            actionBadge = "SURVIVAL",
                            sfx = SfxEvent.UI_CLICK,
                            setsFlags = setOf("1f_lean_buyout"),
                            vossTrustDelta = 3,
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 3,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "...Just remember who walks out that door if you sign us over to K-Trust.",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "Gunther nods slowly, his face unreadable under the amber map glow. The red seismic line pulses steadily across the table."
                        ),
                        StoryChoice(
                            id = "op1f_b7_outlaw",
                            label = "\"We don't sell Bay 2 to anyone. Go quiet, build an off-grid reserve, and if the corps come swinging, we run this stable ourselves.\"",
                            subtext = "Outlaw independence · Sets 1f_lean_outlaw (feeds Ending B: Inherit the Chair — Outlaw Bay)",
                            actionBadge = "OUTLAW",
                            sfx = SfxEvent.UI_CLICK,
                            setsFlags = setOf("1f_lean_outlaw"),
                            vossTrustDelta = 4,
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = 5,
                            replySpeakerId = "voss",
                            replySpeakerName = "GUNTHER WEST",
                            replyRole = "BROKER // BAY 2",
                            replyText = "If we go off-grid, they'll come straight for my chair first. ...Still. Glad to hear somebody in this room still has teeth.",
                            replyAccentHex = COLOR_VOSS,
                            narrativeOutcome = "Teague lets out a quiet, sharp breath and leans forward over the map. Rossi shakes his head once, then reaches for his ammo checklist anyway."
                        ),
                        StoryChoice(
                            id = "op1f_b7_rimline",
                            label = "\"Forget corporate terms and forget our credit line. Leak those seismic charts to the Rimline clinics—we protect the settlements first and live with the math.\"",
                            subtext = "Defy the ledger for the Rim · Sets 1f_lean_rimline (feeds Ending C: Bad Math — Burn the Ledger)",
                            actionBadge = "BAD MATH",
                            sfx = SfxEvent.UI_CLICK,
                            setsFlags = setOf("1f_lean_rimline"),
                            targetCompanionId = "cmp_doc",
                            companionRespectDelta = 6,
                            replySpeakerId = "cmp_doc",
                            replySpeakerName = "DOC",
                            replyRole = "BAY MEDIC",
                            replyText = "(a quiet, steady nod) That's the hardest road on the board, kid. If you walk it, I'll keep the med-bay lights on as long as the generator turns.",
                            replyAccentHex = COLOR_DOC,
                            narrativeOutcome = "Priya's fingers hover over the transmit switch, waiting for your signal. Gunther looks down at his red-ink ledger for one long second, then lifts his eyes back to the crew—ready to march into Act 2 together."
                        )
                    )
                }
            )
        )
    )
}
