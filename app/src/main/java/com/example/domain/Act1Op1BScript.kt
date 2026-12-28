package com.example.domain

import com.example.audio.SfxEvent
import com.example.ui.components.StoryStillKey

internal object Act1Op1BScript {

    private const val COLOR_VOSS = 0xFFD69A3A
    private const val COLOR_HALE = 0xFF7DA36B
    private const val COLOR_VEX = 0xFFD69A3A
    private const val COLOR_PRIYA = 0xFF8C9BA5
    private const val COLOR_DOC = 0xFF8FB87B
    private const val COLOR_ENEMY = 0xFFB84537

    fun build(): AuthoredSortieScript = AuthoredSortieScript(
        contractId = "act1_b_scrapyard",
        beats = listOf(
            // Beat 0 — PRE_SORTIE_BRIEFING — Bay 2 War Room
            AuthoredBeatTemplate(
                id = "op1b_b0_briefing",
                kind = StoryBeatKind.PRE_SORTIE_BRIEFING,
                title = "WAR ROOM // SALVAGE BASIN CONTRACT",
                locationBanner = "BAY 2 WAR ROOM · 06:10",
                stillKey = StoryStillKey.WAR_ROOM,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.VID_FEED,
                allowWingmanCallouts = false,
                narration = { _, _ ->
                    "Zero-six-ten tastes like burnt chicory coffee and damp wool. Rain drums hard on the corrugated roof thirty feet overhead, leaking in one slow silver drip into a dented oil pan beside the map table.\n\nGunther slides a K-Trust work order across the amber glass. The corporate seal at the corner is stamped in fresh black ink—still smudging slightly under his thumb."
                },
                dialogueLines = { ledger, flags ->
                    val vexLine = when {
                        "1a_turned_in_kid" in flags ->
                            "K-Trust pays on time, right? Our new company man ought to love this one."
                        ledger.origin == Origin.RIM_SCAVENGER ->
                            "Home turf for you, Salvor. Try not to get sentimental over the rusted hulls."
                        ledger.origin == Origin.LEASE_BOUND ->
                            "Another corporate yard, another collar. Stay light on the slabs, Leash."
                        else ->
                            "Tight lanes, rusted freight cars, zero sightlines. Throw your army manual out the hatch, Textbook."
                    }
                    listOf(
                        StorySpeakerLine(
                            speakerId = "voss",
                            speakerName = "GUNTHER WEST",
                            roleLabel = "BROKER // BAY 2",
                            text = "K-Trust wants Sector 04B swept before their crane barges arrive. Two light frames squatting in the freight yard under a freelancer calling himself Rivet-8. Clear the basin, leave the salvage stacks intact, and don't let anyone touch their relay shack.",
                            accentHex = COLOR_VOSS
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Funny thing about that relay shack. K-Trust's running a locked burst frequency out of it that's way too heavy for a scrapyard inventory. Just saying.",
                            accentHex = COLOR_PRIYA
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = vexLine,
                            accentHex = COLOR_VEX
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Concrete slabs give cover, not safety. Watch the gantry cranes—infantry climbs the ladders with satchel charges when mechs get tunnel vision.",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1b_b0_intel",
                            label = "\"Priya, if that K-Trust relay is broadcasting something weird, keep a recorder open.\"",
                            subtext = "Curious about the corporate squeeze · Priya +respect",
                            actionBadge = "INTEL",
                            sfx = SfxEvent.COMMS_CHIRP,
                            targetCompanionId = "cmp_priya",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_priya",
                            replySpeakerName = "STATIC-4",
                            replyRole = "EW // COMMS",
                            replyText = "Already queued a passive tap. Gunther's pretending he didn't hear that.",
                            replyAccentHex = COLOR_PRIYA,
                            narrativeOutcome = "Gunther doesn't look up from his ledger, only rubs the bridge of his nose and mutters for everyone to check their seals."
                        ),
                        StoryChoice(
                            id = "op1b_b0_book",
                            label = "\"We're getting paid to clear a yard, not poke K-Trust's mail. Keep it clean.\"",
                            subtext = "Stick to the contract · Gunther +trust, Rossi nods",
                            actionBadge = "BY THE BOOK",
                            sfx = SfxEvent.UI_CLICK,
                            vossTrustDelta = 2,
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 2,
                            replySpeakerId = "voss",
                            replySpeakerName = "GUNTHER WEST",
                            replyRole = "BROKER // BAY 2",
                            replyText = "Smart. We need K-Trust's parts credit more than we need another argument.",
                            replyAccentHex = COLOR_VOSS,
                            narrativeOutcome = "Priya shrugs one shoulder and flips her switchboard live as the bay doors grind upward into the wet gray dawn."
                        )
                    )
                }
            ),

            // Beat 1 — INSERTION — The Rust Graveyard
            AuthoredBeatTemplate(
                id = "op1b_b1_insertion",
                kind = StoryBeatKind.INSERTION,
                title = "RUST GRAVEYARD // FREIGHT LANES",
                locationBanner = "SECTOR 04B — SALVAGE BASIN · 07:05",
                stillKey = StoryStillKey.ENV_ACT1_FRONT,
                cameraAngle = CameraAngle.COCKPIT_POV,
                commsMode = CommsChannelMode.VOSS_PATCHED,
                narration = { _, _ ->
                    "The Salvage Basin smells like wet iron even through your cockpit's carbon filters. Towering rows of stripped freight cars and stacked concrete blast slabs turn the yard into a flooded maze. Someone spray-painted white tally marks on the side of an overturned boxcar—forty-seven thin strokes, then a smear where the painter stopped.\n\nCondensation beads along the inside of your canopy glass. Cold water drips once from an overhead seal onto your left wrist. Ahead, a rusted gantry crane sways slowly in the wind with a sound like a dry hinge in an empty house."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Two light silhouettes moving behind the third slab row. Cheap thermal masks—I can practically hear their fuel pumps coughing from here. Also catching boot heat on the freight office roof. Human-scale building, don't try to bull through it—they're just spotting from the parapet.",
                            accentHex = COLOR_PRIYA
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = "I can slip the narrow rail alley on the left and herd them into your lane.",
                            accentHex = COLOR_VEX
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1b_b1_flank",
                            label = "Use the concrete slabs to creep forward while Teague runs the rail alley.",
                            subtext = "Coordinated flank · Teague +respect, clean angle",
                            actionBadge = "FLANK",
                            sfx = SfxEvent.COMMS_CHIRP,
                            enemyProgressDelta = 12,
                            methodTags = listOf("CLEAN", "FAST"),
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Copy. Moving quiet—keep your heavy feet off the loose gravel.",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "Your steel soles crunch softly over wet ballast as Teague's lean Scout vanishes between two gutted boxcars."
                        ),
                        StoryChoice(
                            id = "op1b_b1_clearroof",
                            label = "Have Rossi put a screening burst across the freight office roofline first.",
                            subtext = "Blind their spotters early · Loud, keeps drones off your back",
                            actionBadge = "CLEAR ROOF",
                            sfx = SfxEvent.AUTOCANNON,
                            heatDelta = 8,
                            ammoDelta = -2,
                            enemyProgressDelta = 14,
                            methodTags = listOf("PROTECTIVE"),
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 3,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Parapet's clear. Two spotters just hit the fire escape.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Concrete chips rain down from the office eaves into the puddles below as the enemy frames jerk awake behind the slabs."
                        )
                    )
                }
            ),

            // Beat 2 — CONTACT — Ambush Between the Slabs
            AuthoredBeatTemplate(
                id = "op1b_b2_contact",
                kind = StoryBeatKind.CONTACT,
                title = "SCRAP AMBUSH // SHOTGUN RANGE",
                locationBanner = "SALVAGE BASIN — ROW 3 · 07:09",
                stillKey = StoryStillKey.ACTION_SCOUT,
                cameraAngle = CameraAngle.LOW_FLANK_SQUAD,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "A stripped-down Scout frame lunges out from behind a concrete slab twenty meters ahead, its paint flaked down to orange primer. Half its cockpit glass is patched with riveted sheet metal and a single narrow slit. Whoever's inside is driving like a cornered animal—firing a rattling flak cannon while two fiber-optic drones drop off the gantry catwalk straight toward your cooling vents.\n\nYour point-defense auto-turret screams to life right above your head, shaking dust out of the overhead wiring loom. The smell of cordite and hot copper fills your throat."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Drones overhead! Keep moving or they'll drop right into your louvers!",
                            accentHex = COLOR_HALE
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = "I've got the second one pinned behind the crane base—finish yours fast!",
                            accentHex = COLOR_VEX
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1b_b2_slam",
                            label = "Drive straight into his firing lane and slam him into the concrete slab.",
                            subtext = "Close-quarters crush · High heat, heavy stagger",
                            actionBadge = "SLAM",
                            sfx = SfxEvent.PILE_SPIKE,
                            hullDelta = -10,
                            heatDelta = 16,
                            ammoDelta = -2,
                            enemyProgressDelta = 18,
                            methodTags = listOf("BOLD", "RUTHLESS"),
                            pilotScoreDelta = 2,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Jesus—you just folded his whole chassis into the wall!",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "Thirty tons of momentum pins the rusted Scout against the slab with a sickening shriek of tearing aluminum. Its engine dies in a wet cough of black oil."
                        ),
                        StoryChoice(
                            id = "op1b_b2_screened",
                            label = "Backpedal under Rossi's auto-turret umbrella and pick his legs apart.",
                            subtext = "Measured fire · Lower damage taken, Rossi approves",
                            actionBadge = "SCREENED",
                            sfx = SfxEvent.PD_TRACER,
                            hullDelta = -4,
                            heatDelta = 10,
                            ammoDelta = -3,
                            enemyProgressDelta = 15,
                            methodTags = listOf("CLEAN", "PROTECTIVE"),
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 3,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Both drones chewed up. Clean work.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Rossi's point-defense shreds the falling drones in midair while your bursts shear the Scout's right shin clean off at the piston."
                        )
                    )
                }
            ),

            // Beat 3 — COMMS_EXCHANGE — Rivet-8 on the Open Band
            AuthoredBeatTemplate(
                id = "op1b_b3_rivet",
                kind = StoryBeatKind.COMMS_EXCHANGE,
                title = "OPEN BAND // RIVET-8",
                locationBanner = "SALVAGE BASIN — CRANE PIT · 07:13",
                stillKey = StoryStillKey.COCKPIT_KTRUST,
                cameraAngle = CameraAngle.OVER_SHOULDER,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "Past the smoking wreck, the second frame—a patched-together medium rig with a yellow crane hook welded to its left shoulder—backs into the flooded drainage pit beneath the main gantry. Rainwater churns gray around its knees.\n\nAn open frequency crackles in your ear. Behind the pilot's voice, you can hear a failing cabin fan wheezing like a lung full of fluid."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "rival",
                            speakerName = "RIVET-8",
                            roleLabel = "FREELANCER // JULES MERCER",
                            text = "K-Trust sent Bay 2? Figures. West always takes the dirty sweep jobs. You know what's sitting inside that relay shack they told you not to touch?",
                            accentHex = COLOR_ENEMY,
                            isEnemy = true
                        ),
                        StorySpeakerLine(
                            speakerId = "rival",
                            speakerName = "RIVET-8",
                            roleLabel = "FREELANCER // JULES MERCER",
                            text = "Buyout lists. Fuel lockouts. They're starving every independent stable from here to the Rim, and you're clearing their yard for pennies.",
                            accentHex = COLOR_ENEMY,
                            isEnemy = true
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "(private whisper) He's not lying. The burst packet coming out of that shack has K-Trust logistics headers all over it. Get your antenna up against that wall for ten seconds and I can pull a mirror copy.",
                            accentHex = COLOR_PRIYA
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1b_b3_siphon",
                            label = "Keep Rivet-8 talking while you edge close enough for Priya to siphon the relay.",
                            subtext = "Copy K-Trust's hidden manifest · Sets 1b_siphoned_manifest, Priya +respect",
                            actionBadge = "SIPHON",
                            sfx = SfxEvent.COMMS_CHIRP,
                            setsFlags = setOf("1b_siphoned_manifest"),
                            hullDelta = -5,
                            enemyProgressDelta = 12,
                            methodTags = listOf("BOLD"),
                            targetCompanionId = "cmp_priya",
                            companionRespectDelta = 5,
                            vossSuspicionDelta = 2,
                            replySpeakerId = "cmp_priya",
                            replySpeakerName = "STATIC-4",
                            replyRole = "EW // COMMS",
                            replyText = "Got it—encrypted manifest cached to local drive. Move before he realizes you're stalling!",
                            replyAccentHex = COLOR_PRIYA,
                            narrativeOutcome = "Your antenna brushes the rain-slicked concrete beside the human-sized relay shack. A faint green bar fills on your dash just as Rivet-8 snaps his barrel up."
                        ),
                        StoryChoice(
                            id = "op1b_b3_silence",
                            label = "Cut his mic and hammer his left leg before he uses the crane counterweight for cover.",
                            subtext = "No hesitation · Fast takedown, keeps K-Trust happy",
                            actionBadge = "SILENCE",
                            sfx = SfxEvent.AUTOCANNON,
                            heatDelta = 12,
                            ammoDelta = -3,
                            enemyProgressDelta = 18,
                            methodTags = listOf("FAST", "RUTHLESS"),
                            vossTrustDelta = 2,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Good. Don't let a cornered man talk you into standing still.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Your rounds tear through his rusted knee guard, throwing up a curtain of oily brown water across the drainage pit."
                        )
                    )
                }
            ),

            // Beat 4 — ESCALATION — The Falling Counterweight
            AuthoredBeatTemplate(
                id = "op1b_b4_counterweight",
                kind = StoryBeatKind.ESCALATION,
                title = "FALLING IRON // GANTRY COLLAPSE",
                locationBanner = "SALVAGE BASIN — MAIN GANTRY · 07:16",
                stillKey = StoryStillKey.ACTION_ASSAULT,
                cameraAngle = CameraAngle.REVERSE_INTERCEPT,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "Rivet-8 doesn't fight clean—he fires a desperate rocket salvo straight into the rusted cable drum above the pit. With a groan that vibrates through the soles of your boots, a twenty-ton concrete counterweight shears loose and crashes into the flooded basin, throwing up a blinding wall of black mud and iron splinters.\n\nYour forward sensors flicker orange and go snow-blind for two agonizing seconds. In the dark behind your eyes, you hear Teague swearing as her Scout skids sideways on slick steel rails."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = "Mud on my optics—I'm sliding toward the sump trench!",
                            accentHex = COLOR_VEX
                        ),
                        StorySpeakerLine(
                            speakerId = "rival",
                            speakerName = "RIVET-8",
                            roleLabel = "FREELANCER // JULES MERCER",
                            text = "Come on, Bay 2! Let's see how much that K-Trust paycheck is worth!",
                            accentHex = COLOR_ENEMY,
                            isEnemy = true
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1b_b4_covervex",
                            label = "Step into the mud wall and catch Teague's blind side with covering fire.",
                            subtext = "Protect Teague · Eats flak damage, Teague +respect",
                            actionBadge = "COVER TIG",
                            sfx = SfxEvent.AUTOCANNON,
                            hullDelta = -10,
                            heatDelta = 12,
                            ammoDelta = -3,
                            enemyProgressDelta = 15,
                            methodTags = listOf("PROTECTIVE"),
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = 5,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Optics back! Okay—okay, I owe you one for that.",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "Shrapnel rattles across your viewport like hailstones while your tracer line forces Rivet-8's barrel down long enough for Teague to plant her claws on solid concrete."
                        ),
                        StoryChoice(
                            id = "op1b_b4_counterfire",
                            label = "Read Rivet-8's muzzle flash through the sleet and put a clean burst into his weapon arm.",
                            subtext = "Precision counter-fire · High pilot score, minimal wasted ammo",
                            actionBadge = "COUNTER-FIRE",
                            sfx = SfxEvent.AUTOCANNON,
                            hullDelta = -5,
                            heatDelta = 10,
                            ammoDelta = -2,
                            enemyProgressDelta = 18,
                            methodTags = listOf("CLEAN", "BOLD"),
                            pilotScoreDelta = 4,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Clean shot. His right arm's dead weight.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Two yellow flashes in the gray gloom give him away. Your return burst shears his autocannon feed box clean off, showering the muddy water with unspent brass."
                        )
                    )
                }
            ),

            // Beat 5 — ESCALATION — Pinned Under the Crane
            AuthoredBeatTemplate(
                id = "op1b_b5_pinned",
                kind = StoryBeatKind.ESCALATION,
                title = "PINNED IN THE SUMP",
                locationBanner = "SALVAGE BASIN — FLOODED PIT · 07:19",
                stillKey = StoryStillKey.ENV_ACT1_SQUAD,
                cameraAngle = CameraAngle.LOW_FLANK_SQUAD,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "Rivet-8's frame staggers backward, catches its ruined heel on a submerged rail tie, and goes down hard against the fallen crane boom. Dirty water laps halfway up his cracked chest plate. His remaining arm twitches once, sparks blue, and hangs dead.\n\nThrough the cracked glass of his canopy, you can't see his face—only a faint amber dash light flickering erratically against wet soot. His breathing over the open channel is ragged, wet, and small."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "rival",
                            speakerName = "RIVET-8",
                            roleLabel = "FREELANCER // JULES MERCER",
                            text = "Hydraulic lock... hatch is jammed. Just... don't cook me in here. I'm out. Yard's yours.",
                            accentHex = COLOR_ENEMY,
                            isEnemy = true
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "K-Trust's barge is twenty minutes out. He's done fighting.",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1b_b5_pophatch",
                            label = "Use your frame's pry-claw to pop his jammed hatch and tell him to clear the basin on foot.",
                            subtext = "Spare Rivet-8 · Sets 1b_spared_rivet, feeds Rimline/independent reputation",
                            actionBadge = "POP HATCH",
                            sfx = SfxEvent.EQUIP_CLUNK,
                            setsFlags = setOf("1b_spared_rivet"),
                            enemyProgressDelta = 15,
                            methodTags = listOf("CLEAN", "PROTECTIVE"),
                            pilotScoreDelta = 3,
                            targetCompanionId = "cmp_doc",
                            companionRespectDelta = 3,
                            replySpeakerId = "rival",
                            replySpeakerName = "RIVET-8",
                            replyRole = "FREELANCER // JULES MERCER",
                            replyText = "...Didn't figure West's people still had a conscience. Keep your head down when the corps close the roads.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "The rusted hatch groans and pops free. A gaunt man in a soaked gray flight suit scrambles out onto the concrete boom, clutching a bruised rib, and vanishes into the rain-streaked scrap rows."
                        ),
                        StoryChoice(
                            id = "op1b_b5_finishhim",
                            label = "Put one cold finishing burst into his center core to close K-Trust's bounty.",
                            subtext = "Brutal contract finish · Full K-Trust bonus, dark crew reaction · Sets 1b_executed_rivet",
                            actionBadge = "FINISH HIM",
                            sfx = SfxEvent.EXPLOSION,
                            setsFlags = setOf("1b_executed_rivet"),
                            heatDelta = 8,
                            ammoDelta = -2,
                            enemyProgressDelta = 20,
                            methodTags = listOf("RUTHLESS"),
                            vossTrustDelta = 2,
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = -4,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "...Done. Switch off the open band.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "You don't wait for another word. Your trigger finger squeezes once; the flash paints the wet crane yellow for a fraction of a second, and the wheezing cabin fan on the open channel cuts off into flat, empty static."
                        )
                    )
                }
            ),

            // Beat 6 — AFTERMATH — The Barge Horn
            AuthoredBeatTemplate(
                id = "op1b_b6_aftermath",
                kind = StoryBeatKind.AFTERMATH,
                title = "CORPORATE ARRIVAL",
                locationBanner = "SALVAGE BASIN — NORTH GATE · 07:28",
                stillKey = StoryStillKey.ENV_ACT1_FRONT,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.VOSS_PATCHED,
                narration = { _, _ ->
                    "A low, mournful foghorn rolls across the slag flats as K-Trust's black salvage barge noses into the canal lock. Men in crisp orange slickers are already unhooking chains before the smoke has even cleared from the basin. Nobody waves at your lance. They don't even look up at the scorched steel standing guard over their yard.\n\nIn the corner of your HUD, a single line blinks: CONTRACT COMPLETE — CLEAR SECTOR IMMEDIATELY."
                },
                dialogueLines = { _, flags ->
                    val priyaLine = if ("1b_siphoned_manifest" in flags) {
                        "I'm skimming that K-Trust manifest right now... yeah, you're gonna want to see this back at the bay. Bring the rigs home."
                    } else {
                        "Barge transponder just pinged Gunther's ledger. Pay's in. Let's get out of this rain before your seals freeze."
                    }
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = priyaLine,
                            accentHex = COLOR_PRIYA
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1b_b6_extract",
                            label = "Form up on Rossi and march back up the rim ramp.",
                            subtext = "Clean extraction",
                            actionBadge = "EXTRACT",
                            sfx = SfxEvent.UI_CLICK,
                            heatDelta = -15,
                            methodTags = listOf("CLEAN"),
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Good work today. Keep forty meters on the climb out.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Thirty tons of wet steel turns its back on the black barge. In your rear camera, the cranes are already swinging hooks over the dead Scout frame like crows over roadkill."
                        )
                    )
                }
            ),

            // Beat 7 — POST_SORTIE_SCENE — Quarters After Midnight (Teague)
            AuthoredBeatTemplate(
                id = "op1b_b7_quarters_vex",
                kind = StoryBeatKind.POST_SORTIE_SCENE,
                title = "CREW QUARTERS // CHEAP GIN & COLD RAIN",
                locationBanner = "BAY 2 CREW QUARTERS · 23:40",
                stillKey = StoryStillKey.HANGAR_BAY,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.PRIVATE_ENCRYPTED,
                allowWingmanCallouts = false,
                narration = { _, _ ->
                    "Your quarters are six feet by nine of painted cinderblock, a bolted cot, and a radiator that ticks like a slow clock. The hallway smells faintly of Doc's cigarette smoke and boiled soup from the mess. You're sitting on the edge of the mattress with a rag and a bottle of solvent, trying to scrub black hydraulic grease out of your knuckles, when two sharp knocks tap the steel door.\n\nTeague is standing in the doorway in a faded off-white cropped tank with one strap slipped loose, holding two tin cups and a dented flask. Her eyes are shadowed, coiled even off-duty, like someone who still sleeps with her boots by the door."
                },
                dialogueLines = { _, flags ->
                    val vexFollowUp = when {
                        "1b_executed_rivet" in flags ->
                            "Saw what you did in the pit today. Didn't even blink when his hatch jammed. Look, I'm not preaching—this place turns everyone mean sooner or later. Just... don't start liking it, okay?"
                        "1b_spared_rivet" in flags ->
                            "You actually popped his hatch in that mud pit. Most fresh Burners would've taken K-Trust's extra two thousand and called it a day. Starting to think you're either stubborn or stupid."
                        else ->
                            "Two sorties in and you haven't puked in your helmet or gotten me killed. That puts you ahead of the last three guys Gunther hired."
                    }
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = "Radiator's rattling down the whole corridor. Figured you were still awake.",
                            accentHex = COLOR_VEX
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = vexFollowUp,
                            accentHex = COLOR_VEX
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1b_b7_invite",
                            label = "\"Come in. Pour whatever's in that flask—my hands still smell like burnt copper.\"",
                            subtext = "Let your guard down · Teague +respect, builds quiet chemistry",
                            actionBadge = "INVITE IN",
                            sfx = SfxEvent.BEER_OPEN,
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = 5,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Tastes like turpentine, fair warning. Doc says it kills the reactor dust in your throat.",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "She drops onto the bolted footlocker, leans her shoulders against the cold cinderblock, and hands you a tin cup. For twenty quiet minutes, neither of you talks about contracts, debt, or who might not make it back on the next sortie."
                        ),
                        StoryChoice(
                            id = "op1b_b7_pragmatic",
                            label = "\"I did what kept us breathing out there, Tig. Nothing more.\"",
                            subtext = "Hard-edged pragmatism · Grounded, steady",
                            actionBadge = "PRAGMATIC",
                            sfx = SfxEvent.UI_CLICK,
                            pilotScoreDelta = 2,
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = 2,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Fair enough. Drink it anyway—you look like hell.",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "She sets the tin cup on the edge of your locker, taps the doorframe twice with her knuckles, and disappears back down the dim amber corridor."
                        )
                    )
                }
            )
        )
    )
}
