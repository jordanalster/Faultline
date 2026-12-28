package com.example.domain

import com.example.audio.SfxEvent
import com.example.ui.components.StoryStillKey

internal object Act1Op1AScript {

    private const val COLOR_VOSS = 0xFFD69A3A
    private const val COLOR_HALE = 0xFF7DA36B
    private const val COLOR_VEX = 0xFFD69A3A
    private const val COLOR_PRIYA = 0xFF8C9BA5
    private const val COLOR_DOC = 0xFF8FB87B
    private const val COLOR_ENEMY = 0xFFB84537

    fun build(): AuthoredSortieScript = AuthoredSortieScript(
        contractId = "act1_a_viaduct",
        beats = listOf(
            // Beat 0 — PRE_SORTIE_BRIEFING — Bay 2 War Room
            AuthoredBeatTemplate(
                id = "op1a_b0_briefing",
                kind = StoryBeatKind.PRE_SORTIE_BRIEFING,
                title = "WAR ROOM // WEST VIADUCT BRIEFING",
                locationBanner = "BAY 2 WAR ROOM · 15:50",
                stillKey = StoryStillKey.WAR_ROOM,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.VID_FEED,
                allowWingmanCallouts = false,
                narration = { _, _ ->
                    "The War Room smells like wet concrete, cold axle grease, and the cheap tobacco Doc smokes out by the drainage grate. It clings to the wool of your flight jacket even after the bulkhead door seals shut. Above the amber map table, a fluorescent tube buzzes at a pitch that sits right behind your eyes.\n\nGunther West doesn't look like a warlord. He looks like a man who hasn't slept a full night since the Rim went dark—gray stubble, ink-stained cuffs, tapping the west viaduct span with a chewed plastic pen."
                },
                dialogueLines = { ledger, _ ->
                    val vexLine = when (ledger.origin) {
                        Origin.LEASE_BOUND -> "Try not to bleed on the upholstery, Leash. Ironway docks cleaning fees out of your next of kin."
                        Origin.RIM_SCAVENGER -> "And don't stop to pry copper off the crawler, yeah? Half the rigs out there are tombs. Leave 'em shut."
                        Origin.CASHIERED_REGULAR -> "Don't look so stiff, Textbook. Nobody's court-martialing you out here. The Sinks handle discipline themselves."
                    }
                    listOf(
                        StorySpeakerLine(
                            speakerId = "voss",
                            speakerName = "GUNTHER WEST",
                            roleLabel = "BROKER // BAY 2",
                            text = "Ironway's ore railers cross at eighteen hundred. There's a pair of Burners cutting plate off a stalled crawler on the west span. Clear them off, keep the piers standing, and leave the deck empty. Pay clears when the train passes the milepost.",
                            accentHex = COLOR_VOSS
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "You're on point. Forty-meter spacing. Watch the switchhouse windows—they run fiber-optic drones out of the brickwork because they can't afford real optics. You break spacing, you die, and I'm not dragging a chassis back out of the slag.",
                            accentHex = COLOR_HALE
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = vexLine,
                            accentHex = COLOR_VEX
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_doc",
                            speakerName = "DOC",
                            roleLabel = "BAY MEDIC",
                            text = "Putting the new kid on point to check spacing, John? Same sermon you gave at Kestrel Ridge. I spent six hours digging brass out of Mercer's hip while he cried for his mother.",
                            accentHex = COLOR_DOC
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Mercer froze on the ridge, Damien. Go back to your bay.",
                            accentHex = COLOR_HALE
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_doc",
                            speakerName = "DOC",
                            roleLabel = "BAY MEDIC",
                            text = "It's Doc. And I'll warm up the suture tray. Always do.",
                            accentHex = COLOR_DOC
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "If you're done comparing scars, Ironway's weather buoy just died. Low ceiling, wet slag. I'm on Channel 2—don't mute me like last Tuesday, Tig.",
                            accentHex = COLOR_PRIYA
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1a_b0_disciplined",
                            label = "\"I'll take point. Priya, flag the switchhouse blind spots before we step off.\"",
                            subtext = "Steady professionalism · Priya +respect, Rossi approves",
                            actionBadge = "DISCIPLINED",
                            sfx = SfxEvent.COMMS_CHIRP,
                            methodTags = listOf("CLEAN"),
                            targetCompanionId = "cmp_priya",
                            companionRespectDelta = 4,
                            pilotScoreDelta = 2,
                            replySpeakerId = "cmp_priya",
                            replySpeakerName = "STATIC-4",
                            replyRole = "EW // COMMS",
                            replyText = "Already marking the brick angles on your HUD. Finally, somebody who knows what a radio is for.",
                            replyAccentHex = COLOR_PRIYA,
                            narrativeOutcome = "Rossi gives a single, almost imperceptible nod and taps the steel lip of the table. You step out into the cold diesel draft of the hangar."
                        ),
                        StoryChoice(
                            id = "op1a_b0_challenge",
                            label = "\"Put Teague on point if you're that worried about my spacing.\"",
                            subtext = "Push back · Teague laughs, Rossi's jaw tightens",
                            actionBadge = "CHALLENGE",
                            sfx = SfxEvent.UI_CLICK,
                            methodTags = listOf("BOLD"),
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = 3,
                            vossTrustDelta = -1,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Careful, Burner. Keep talking like that and I might actually learn your name.",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "Rossi doesn't argue—just stares at you for two quiet seconds until the fluorescent buzz fills the room, then turns for his locker."
                        ),
                        StoryChoice(
                            id = "op1a_b0_observe",
                            label = "\"Kestrel Ridge? Didn't realize you and Doc went back that far.\"",
                            subtext = "Read the room · Doc smirks, Rossi cuts the briefing short",
                            actionBadge = "OBSERVE",
                            sfx = SfxEvent.UI_CLICK,
                            targetCompanionId = "cmp_doc",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_doc",
                            replySpeakerName = "DOC",
                            replyRole = "BAY MEDIC",
                            replyText = "Long enough to know he's always this cheerful. Try not to give him an excuse to prove me right.",
                            replyAccentHex = COLOR_DOC,
                            narrativeOutcome = "Rossi's hand tightens on his clipboard—the pale burn scar disappearing under his sleeve—and he waves the lance toward the gantries."
                        )
                    )
                }
            ),

            // Beat 1 — INSERTION — Sealing the Coffin
            AuthoredBeatTemplate(
                id = "op1a_b1_insertion",
                kind = StoryBeatKind.INSERTION,
                title = "SEALING THE COFFIN",
                locationBanner = "SECTOR 04A — BROKEN VIADUCT · 16:40",
                stillKey = StoryStillKey.ENV_ACT1_FRONT,
                cameraAngle = CameraAngle.COCKPIT_POV,
                commsMode = CommsChannelMode.VOSS_PATCHED,
                narration = { _, _ ->
                    "The canopy hydraulics groan and bite shut with a heavy, wet clunk. Inside, the cockpit smells like burnt copper, hot hydraulic fluid, and the stale sour sweat soaked into the harness foam by whoever sat in this seat before Gunther bought the frame at auction. You can still see three faint fingernail scratches gouged into the gray paint beside the emergency eject handle.\n\nYour thumb rests on the throttle detent. You tell yourself your hand isn't shaking, then watch the faint tremor rattle the rubber grip anyway. When the reactor cycles up behind your shoulder blades, the low sub-bass thrum climbs right up your spine and settles in your back teeth.\n\nOutside the armored glass, the Sink Rim stretches out like a flooded quarry under a dead gray sky. Sleet streaks sideways across the viewport. Along the viaduct's broken guardrail, someone years ago tied faded yellow plastic strips to mark the drop-off—they whip in the wind like torn hospital wristbands."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Channel 2 is up. Weather buoy's dead, EM floor's creeping. Two cold frames two hundred meters ahead behind a derailed ore car. Sloppy IFF, leaking coolant... Burners. Wait.",
                            accentHex = COLOR_PRIYA
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "North switchhouse, second window. Thin silver line catching the sleet. Fiber-optic spool. Somebody's sitting in the dark in there.",
                            accentHex = COLOR_PRIYA
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1a_b1_pd",
                            label = "Bring point-defense live and walk straight down the center seam.",
                            subtext = "Draw the drones onto your armor · Light chip damage, Rossi approves",
                            actionBadge = "POINT-DEFENSE",
                            sfx = SfxEvent.PD_TRACER,
                            hullDelta = -6,
                            heatDelta = 8,
                            enemyProgressDelta = 12,
                            methodTags = listOf("CLEAN", "PROTECTIVE"),
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Good. Keep your shoulders angled. Don't flinch when the turret barks.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Your frame's feet ring heavy on cracked rebar concrete. Ahead, the yellow plastic strips snap in the sleet as your point-defense radar sweeps the brick window."
                        ),
                        StoryChoice(
                            id = "op1a_b1_flank",
                            label = "Cut reactor output to a whisper and wave Teague down the low pier.",
                            subtext = "Cold flanking approach · Teague approves, slower opening",
                            actionBadge = "FLANK",
                            sfx = SfxEvent.COMMS_CHIRP,
                            heatDelta = -4,
                            enemyProgressDelta = 10,
                            methodTags = listOf("FAST"),
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Now we're talking. Keep their eyes on your chest plate—I'll take the rust stairs under the deck.",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "You bleed your reactor down until the cockpit fan slows to a rasp. Thirty tons of steel creeps through the gray mist like something half-drowned."
                        ),
                        StoryChoice(
                            id = "op1a_b1_suppress",
                            label = "Have Rossi put a three-round burst through the switchhouse brickwork first.",
                            subtext = "Loud preemptive strike · Clears the window fast, alerts the Burners early",
                            actionBadge = "SUPPRESS",
                            sfx = SfxEvent.AUTOCANNON,
                            heatDelta = 10,
                            ammoDelta = -2,
                            enemyProgressDelta = 15,
                            methodTags = listOf("RUTHLESS", "FAST"),
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Brickwork's coming down. No second chances on a tether nest.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Three heavy rounds chew the second-story sill into red dust. A ragged puff of gray smoke curls out of the dark window frame—and behind the ore car, two rusted heads snap toward you."
                        )
                    )
                }
            ),

            // Beat 2 — CONTACT — The Sound of Failing Metal
            AuthoredBeatTemplate(
                id = "op1a_b2_contact",
                kind = StoryBeatKind.CONTACT,
                title = "FIRST CONTACT // FIBER SWARM",
                locationBanner = "WEST VIADUCT SPAN · 16:43",
                stillKey = StoryStillKey.ACTION_ASSAULT,
                cameraAngle = CameraAngle.OVER_SHOULDER,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "When the shooting starts, it doesn't sound heroic. It sounds like a sledgehammer hitting an oil drum ten inches from your eardrums.\n\nTwo tethered drones whip out of the switchhouse window at waist height—cheap plastic hulls taped to shaped charges, trailing hair-thin glass filaments back into the dark. One glances off your left shoulder guard; the flash turns the inside of your cockpit blinding white, and the smell of scorched paint and ozone floods the vents instantly. The harness straps bite hard into your collarbones as your frame staggers half a step sideways on wet rebar.\n\nAhead, the first Burner doesn't maneuver like a soldier. He jerks his torso too fast, over-torquing a worn hip servo—you can actually hear his machine screaming metal-on-metal through your external audio pickups. He's terrified."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = "Hey—new kid's still standing. Look at that.",
                            accentHex = COLOR_VEX
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Cut it. Left Burner's stepping into your lane. Put him down before he anchors behind the pillar.",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1a_b2_breach",
                            label = "Close the gap through the smoke and hammer him at point-blank.",
                            subtext = "Aggressive stagger · High heat, heavy pressure",
                            actionBadge = "BREACH",
                            sfx = SfxEvent.AUTOCANNON,
                            hullDelta = -8,
                            heatDelta = 18,
                            ammoDelta = -3,
                            enemyProgressDelta = 18,
                            methodTags = listOf("BOLD", "FAST"),
                            pilotScoreDelta = 2,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Damn. Didn't think you had the nerve to walk into his barrel.",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "Your cannon kicks through the floorboards into your boots; spent brass rattles down the chute behind your ear. The Burner's chest plate caves inward in a shower of sparks."
                        ),
                        StoryChoice(
                            id = "op1a_b2_discipline",
                            label = "Hold your lane, vent heat, and trade disciplined bursts on Rossi's cadence.",
                            subtext = "Textbook fire discipline · Low damage taken, Rossi +respect",
                            actionBadge = "DISCIPLINE",
                            sfx = SfxEvent.AUTOCANNON,
                            hullDelta = -4,
                            heatDelta = 8,
                            ammoDelta = -2,
                            enemyProgressDelta = 15,
                            methodTags = listOf("CLEAN"),
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Clean cadence. Keep your feet planted.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "You breathe through the ozone stink, squeeze on the beat, and walk three rounds straight through his left knee actuator."
                        ),
                        StoryChoice(
                            id = "op1a_b2_sever",
                            label = "Snap-fire the window frame first to sever the remaining drone tether.",
                            subtext = "Protect Teague's flank · Saves squad armor",
                            actionBadge = "SEVER",
                            sfx = SfxEvent.PD_TRACER,
                            heatDelta = 12,
                            ammoDelta = -2,
                            enemyProgressDelta = 14,
                            methodTags = listOf("PROTECTIVE", "CLEAN"),
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = 3,
                            replySpeakerId = "cmp_priya",
                            replySpeakerName = "STATIC-4",
                            replyRole = "EW // COMMS",
                            replyText = "Tether's dead. Second spool just dropped into the slag.",
                            replyAccentHex = COLOR_PRIYA,
                            narrativeOutcome = "A half-second burst shreds the brick lintel. The stray drone spins blind into a concrete pier and pops in a dull orange smear."
                        )
                    )
                }
            ),

            // Beat 3 — ESCALATION — Downed Rig in the Sleet
            AuthoredBeatTemplate(
                id = "op1a_b3_escalation",
                kind = StoryBeatKind.ESCALATION,
                title = "DOWNED RIG // DEAD STATIC",
                locationBanner = "WEST VIADUCT CENTER PIER · 16:46",
                stillKey = StoryStillKey.ENV_ACT1_SQUAD,
                cameraAngle = CameraAngle.LOW_FLANK_SQUAD,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "When your burst punches through the first Burner's left knee, his frame doesn't explode—it just collapses sideways into the wet slag like a horse with a broken leg, hissing white coolant vapor into the sleet. The second Burner panics, grinding his gears as he tries to back down the rusted service ramp.\n\nThen Priya's voice drops half an octave. All the dry fatigue is gone."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Stop moving. West embankment. Clean gait, masked thermal, military baffle. That's not a Burner.",
                            accentHex = COLOR_PRIYA
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Damn it. Stay on my wing. Nobody moves until we see his barrel.",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1a_b3_intercept",
                            label = "Pin the fleeing second Burner before the new contact closes.",
                            subtext = "Keep Ironway's contract clean · Risky exposure to the embankment",
                            actionBadge = "INTERCEPT",
                            sfx = SfxEvent.AUTOCANNON,
                            hullDelta = -7,
                            heatDelta = 12,
                            ammoDelta = -2,
                            enemyProgressDelta = 15,
                            methodTags = listOf("FAST"),
                            replySpeakerId = "cmp_priya",
                            replySpeakerName = "STATIC-4",
                            replyRole = "EW // COMMS",
                            replyText = "You're giving the embankment a clean side profile—watch your left!",
                            replyAccentHex = COLOR_PRIYA,
                            narrativeOutcome = "Your warning burst shears the fleeing Burner's shoulder pod off; he stalls out behind a rusted hopper just as the fog on the west ramp parts."
                        ),
                        StoryChoice(
                            id = "op1a_b3_holdline",
                            label = "Let the second Burner run and square your front armor to the west embankment.",
                            subtext = "Disciplined threat priority · Rossi approves, protects your hull",
                            actionBadge = "HOLD LINE",
                            sfx = SfxEvent.UI_CLICK,
                            heatDelta = 4,
                            enemyProgressDelta = 10,
                            methodTags = listOf("CLEAN", "PROTECTIVE"),
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 3,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Right call. A scared kid in a scrap frame isn't what kills you out here.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "You pivot smoothly on wet concrete, bringing your thickest chest plate around toward the gray mist just in time to meet a pair of cold amber optics."
                        )
                    )
                }
            ),

            // Beat 4 — COMMS_EXCHANGE — Kael Rourke in the Fog
            AuthoredBeatTemplate(
                id = "op1a_b4_rourke",
                kind = StoryBeatKind.COMMS_EXCHANGE,
                title = "OPEN BAND // ASHHOUND",
                locationBanner = "WEST VIADUCT EMBANKMENT · 16:48",
                stillKey = StoryStillKey.COCKPIT_IRONWAY,
                cameraAngle = CameraAngle.REVERSE_INTERCEPT,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "You see the silhouette before your sensors lock it—a dark, rain-slicked frame standing motionless in the gray mist fifty meters down the span, barrel already leveled at the space between your cockpit and Rossi's.\n\nFor three seconds, nobody breathes. The only sound in your helmet is the frantic ticking of your own cooling fan and a dead Rimline evacuation beacon looping softly on an open band three channels down: shelter in place until rail service resumes. Then an open channel clicks."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "ashhound",
                            speakerName = "ASHHOUND",
                            roleLabel = "RIVAL PILOT // KAEL ROURKE",
                            text = "Still running babysitting duty for Ironway, John? Your new Burner's dragging his left heel. Left actuator's gonna shear the first time he pivots in mud.",
                            accentHex = COLOR_ENEMY,
                            isEnemy = true
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Hold your feet. Do not twitch.",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1a_b4_steady",
                            label = "Hold formation on Rossi and keep your reticle dead-steady on Rourke's center mass.",
                            subtext = "Cold nerve · Rossi notices, zero wasted heat",
                            actionBadge = "STEADY",
                            sfx = SfxEvent.COMMS_CHIRP,
                            enemyProgressDelta = 10,
                            methodTags = listOf("CLEAN"),
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 4,
                            pilotScoreDelta = 3,
                            replySpeakerId = "ashhound",
                            replySpeakerName = "ASHHOUND",
                            replyRole = "RIVAL PILOT // KAEL ROURKE",
                            replyText = "Quiet one, huh. Better than your last hire, John.",
                            replyAccentHex = COLOR_ENEMY,
                            narrativeOutcome = "Your fingers stay still on the trigger guard even as sweat trickles cold behind your ear. Neither machine blinks."
                        ),
                        StoryChoice(
                            id = "op1a_b4_pushback",
                            label = "\"My actuator's fine, Rourke. Yours sounds like it's starving for grease.\"",
                            subtext = "Talk back while Teague creeps for an angle · Bold, sets 1a_challenged_rourke",
                            actionBadge = "PUSH BACK",
                            sfx = SfxEvent.COMMS_CHIRP,
                            setsFlags = setOf("1a_challenged_rourke"),
                            enemyProgressDelta = 12,
                            methodTags = listOf("BOLD"),
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = 4,
                            pilotScoreDelta = 3,
                            replySpeakerId = "ashhound",
                            replySpeakerName = "ASHHOUND",
                            replyRole = "RIVAL PILOT // KAEL ROURKE",
                            replyText = "Ha. Look at that—West bought one with a pulse this time.",
                            replyAccentHex = COLOR_ENEMY,
                            narrativeOutcome = "Over the private channel, you hear Teague let out a sharp, quiet breath as she slides two meters closer to the rusted ore car."
                        )
                    )
                }
            ),

            // Beat 5 — ESCALATION — The Pressure Test
            AuthoredBeatTemplate(
                id = "op1a_b5_pressure",
                kind = StoryBeatKind.ESCALATION,
                title = "THE PRESSURE TEST",
                locationBanner = "WEST VIADUCT SPAN · 16:50",
                stillKey = StoryStillKey.COCKPIT_DAMAGED,
                cameraAngle = CameraAngle.COCKPIT_POV,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "Rourke fires once. Not at your chest—just low enough to vaporize the concrete bollard two feet from your left shin. The shockwave slaps your canopy so hard your vision blurs; gray powder coats the glass, the wipers smear it into wet mud, and your ears ring in one long high thread of static.\n\nYou realize your jaw is clenched so tight your molars ache. Behind the dust, the downed Burner's hatch blows open with a weak pop, and a kid in a soaked, oversized parka crawls out onto the wet concrete on his hands and knees, vomiting gray bile from reactor fumes."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = "I've got a two-second window on his right flank—say the word!",
                            accentHex = COLOR_VEX
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Don't take his bait! He's waiting for you to step out!",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1a_b5_returnfire",
                            label = "Don't flinch—return fire blind through the concrete dust.",
                            subtext = "Show Rourke you won't fold · Heavy recoil & heat, sets 1a_challenged_rourke",
                            actionBadge = "RETURN FIRE",
                            sfx = SfxEvent.AUTOCANNON,
                            setsFlags = setOf("1a_challenged_rourke"),
                            hullDelta = -6,
                            heatDelta = 16,
                            ammoDelta = -3,
                            enemyProgressDelta = 15,
                            methodTags = listOf("BOLD"),
                            pilotScoreDelta = 4,
                            replySpeakerId = "ashhound",
                            replySpeakerName = "ASHHOUND",
                            replyRole = "RIVAL PILOT // KAEL ROURKE",
                            replyText = "...Alright. You didn't jerk the stick.",
                            replyAccentHex = COLOR_ENEMY,
                            narrativeOutcome = "Your round punches clean through the dust cloud and sparks off Rourke's shoulder bevel. For half a heartbeat, the dark frame actually shifts back half a step."
                        ),
                        StoryChoice(
                            id = "op1a_b5_smoke",
                            label = "Call Teague off and pop smoke to reset the deck.",
                            subtext = "Keep the lance alive · Protects Teague, Rossi approves",
                            actionBadge = "POP SMOKE",
                            sfx = SfxEvent.HIT_CLANG,
                            heatDelta = 6,
                            enemyProgressDelta = 12,
                            methodTags = listOf("CLEAN", "PROTECTIVE"),
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = 3,
                            pilotScoreDelta = 2,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Pulling back—damn it, he had his barrel already pre-aimed on the car. Good eye.",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "Twin canisters cough thick gray phosphor across the wet deck, swallowing Teague's silhouette a split second before Rourke's second shot chips the rail car roof."
                        ),
                        StoryChoice(
                            id = "op1a_b5_shield",
                            label = "Pivot your steel torso between Rourke's barrel and the downed Burner kid.",
                            subtext = "Shield the kid from crossfire · Takes glancing armor hit, sets 1a_shielded_kid",
                            actionBadge = "SHIELD",
                            sfx = SfxEvent.HIT_CLANG,
                            setsFlags = setOf("1a_shielded_kid"),
                            hullDelta = -12,
                            heatDelta = 6,
                            enemyProgressDelta = 10,
                            methodTags = listOf("PROTECTIVE"),
                            pilotScoreDelta = 3,
                            targetCompanionId = "cmp_doc",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Your armor, your call. Just don't expect Ironway to pay for the paint.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "A stray rail splinter gouges a bright silver furrow across your right forearm plate. Behind your shin, the kid presses his face into the wet concrete, shaking violently."
                        )
                    )
                }
            ),

            // Beat 6 — COMMS_EXCHANGE — Disengagement in the Mist
            AuthoredBeatTemplate(
                id = "op1a_b6_disengage",
                kind = StoryBeatKind.COMMS_EXCHANGE,
                title = "STATIC WALL // DISENGAGEMENT",
                locationBanner = "WEST VIADUCT SPAN · 16:53",
                stillKey = StoryStillKey.ENV_ACT1_FRONT,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "Before Rourke can cycle another rail slug, Priya floods his lock-on band with a brutal wall of white-noise static. Through the parting smoke, your frame and Rossi's hold a clean firing triangle with Teague perched high on the rusted rail car behind you.\n\nRourke stands there for two long seconds, doing the repair-bill math in his head. Then his dark frame eases backward into the wet slag mist without ever turning its back."
                },
                dialogueLines = { _, flags ->
                    val rourkeLine = when {
                        "1a_shielded_kid" in flags ->
                            "Putting thirty tons of leased steel in front of a scrap thief? You won't last a month out here, Burner. Tell West he owes me a drink anyway."
                        "1a_challenged_rourke" in flags ->
                            "Not bad. Didn't fold when the glass went gray. Tell West he owes me a drink—and tighten that left ankle before I see you again."
                        else ->
                            "Alright. Better than your last hire, John. Tell West he owes me a drink."
                    }
                    listOf(
                        StorySpeakerLine(
                            speakerId = "ashhound",
                            speakerName = "ASHHOUND",
                            roleLabel = "RIVAL PILOT // KAEL ROURKE",
                            text = rourkeLine,
                            accentHex = COLOR_ENEMY,
                            isEnemy = true
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Thermal signature's fading past the quarry cut. He's gone. You can unclench your ass now.",
                            accentHex = COLOR_PRIYA
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1a_b6_sweep",
                            label = "Vent heat and sweep the span for any remaining drone operators.",
                            subtext = "Methodical clear · Cools reactor",
                            actionBadge = "SWEEP",
                            sfx = SfxEvent.UI_CLICK,
                            heatDelta = -15,
                            enemyProgressDelta = 10,
                            methodTags = listOf("CLEAN"),
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Switchhouse is quiet. Whoever was inside bolted down the drainage ditch.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Steam hisses off your vents into the sleet. The viaduct goes terribly quiet except for rain ticking on hot steel."
                        ),
                        StoryChoice(
                            id = "op1a_b6_logintel",
                            label = "\"Priya, pull his sensor profile before he drops off the ridge.\"",
                            subtext = "Log Rourke's baffle signature · Priya +respect",
                            actionBadge = "LOG INTEL",
                            sfx = SfxEvent.COMMS_CHIRP,
                            heatDelta = -8,
                            enemyProgressDelta = 10,
                            targetCompanionId = "cmp_priya",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_priya",
                            replySpeakerName = "STATIC-4",
                            replyRole = "EW // COMMS",
                            replyText = "Already grabbed three seconds of his harmonic bleed. Next time he steps out of the fog, I'll smell him two hundred meters early.",
                            replyAccentHex = COLOR_PRIYA,
                            narrativeOutcome = "Your console chirps once as the data packet uploads to Bay 2."
                        )
                    )
                }
            ),

            // Beat 7 — AFTERMATH — Empty the Deck
            AuthoredBeatTemplate(
                id = "op1a_b7_aftermath",
                kind = StoryBeatKind.AFTERMATH,
                title = "EMPTY THE DECK",
                locationBanner = "WEST VIADUCT SERVICE STAIRS · 16:58",
                stillKey = StoryStillKey.ENV_ACT1_SQUAD,
                cameraAngle = CameraAngle.LOW_FLANK_SQUAD,
                commsMode = CommsChannelMode.PRIVATE_ENCRYPTED,
                narration = { _, _ ->
                    "The silence that settles over the viaduct is worse than the gunfire.\n\nThe kid from the Burner rig is pressed flat against a Jersey barrier, shaking so hard his teeth click. One of his boots is missing. He's holding an old revolver with a rusted cylinder pointed up at thirty tons of scorched armor, eyes wide and glassy, waiting for you to decide whether Ironway's bonus is worth his life. Through your external mics, you can hear him crying—not loud, just short, ragged inhales between the sleet.\n\nIronway's contract has one quiet line at the bottom: leave the deck empty. Down the valley, a faint yellow headlamp rounds the distant rail curve."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Six minutes till the train. Your point. Your call.",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1a_b7_spare",
                            label = "Point your barrel toward the service stairs and tell him to start walking.",
                            subtext = "Let him go · Drops Ironway's clean-sweep bonus, keeps your hands clean · Sets 1a_spared_kid",
                            actionBadge = "SPARE",
                            sfx = SfxEvent.COMMS_CHIRP,
                            setsFlags = setOf("1a_spared_kid"),
                            methodTags = listOf("PROTECTIVE", "CLEAN"),
                            vossTrustDelta = -1,
                            pilotScoreDelta = 2,
                            targetCompanionId = "cmp_doc",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Good. Ironway's work camps are slower than a bullet anyway.",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "The kid stares up at your blackened visor for one frozen second, drops the rusted revolver into a puddle, and limps down the wet iron stairs into the freezing dark without looking back."
                        ),
                        StoryChoice(
                            id = "op1a_b7_handover",
                            label = "Hold him at gunpoint for Ironway's security railer.",
                            subtext = "Full corporate compliance · Ironway standing+, Teague disapproves · Sets 1a_turned_in_kid",
                            actionBadge = "HAND OVER",
                            sfx = SfxEvent.UI_CLICK,
                            setsFlags = setOf("1a_turned_in_kid"),
                            methodTags = listOf("RUTHLESS"),
                            vossTrustDelta = 2,
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = -5,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Company man already. Great.",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "Teague cuts her mic with a sharp click. Four minutes later, Ironway's armored caboose hisses to a halt and two men in yellow rain slickers drag the boy aboard by his collar without speaking a word."
                        ),
                        StoryChoice(
                            id = "op1a_b7_salvage",
                            label = "Pull his frame's intact gyro cell first, then tell him to run before the train hits the curve.",
                            subtext = "Cold survival math · Extra salvage margin, Gunther approves · Sets 1a_stripped_gyro",
                            actionBadge = "SALVAGE",
                            sfx = SfxEvent.EQUIP_CLUNK,
                            setsFlags = setOf("1a_stripped_gyro"),
                            methodTags = listOf("RUTHLESS", "FAST"),
                            vossTrustDelta = 3,
                            pilotScoreDelta = 2,
                            replySpeakerId = "voss",
                            replySpeakerName = "GUNTHER WEST",
                            replyRole = "BROKER // BAY 2",
                            replyText = "Clean gyro cell pays for half our hydraulic seals this week. Good head on your shoulders.",
                            replyAccentHex = COLOR_VOSS,
                            narrativeOutcome = "Your manipulator clamps rip the warm brass cylinder out of the dead rig's chest with a wet shriek of sheared bolts. You drop the throttle; the kid scrambles down the stairs into the fog with nothing left to his name."
                        )
                    )
                }
            ),

            // Beat 8 — POST_SORTIE_SCENE — Bay 2 After Dark
            AuthoredBeatTemplate(
                id = "op1a_b8_postsortie",
                kind = StoryBeatKind.POST_SORTIE_SCENE,
                title = "BAY 2 GANTRY // SHAKY HANDS",
                locationBanner = "BAY 2 HANGAR DECK · 19:15",
                stillKey = StoryStillKey.HANGAR_BAY,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.VID_FEED,
                allowWingmanCallouts = false,
                narration = { _, _ ->
                    "When the canopy finally unseals back in Bay 2, the cold air hits the sweat on your neck like ice water. Your knees feel hollow climbing down the maintenance ladder. Your fingers still smell like hot grease and rubber even after you pull your gloves off.\n\nDoc is waiting at the bottom of the gantry with an unlit cigarette tucked behind his ear and a roll of gauze. All the dry bar-stool humor from the War Room is gone—his eyes drop straight to your hands before he even looks at your face."
                },
                dialogueLines = { _, flags ->
                    val docFollowUp = when {
                        "1a_turned_in_kid" in flags ->
                            "Heard you held the kid for Ironway's rail guards. Not judging—bay needs fuel. Just don't lie to yourself about where those railers go."
                        "1a_spared_kid" in flags ->
                            "Heard you let the kid limp off the span. Gunther's gonna grumble about the bonus, and you're gonna sleep better than the rest of us tonight."
                        else ->
                            "Heard you stripped his gyro and told him to run. Practical. Ugly, but practical. You might actually survive this place."
                    }
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_doc",
                            speakerName = "DOC",
                            roleLabel = "BAY MEDIC",
                            text = "Hold 'em out. Yeah—still vibrating. Normal for the first sortie. Sit on the crate before you pass out and crack your skull on my clean floor.",
                            accentHex = COLOR_DOC
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_doc",
                            speakerName = "DOC",
                            roleLabel = "BAY MEDIC",
                            text = docFollowUp,
                            accentHex = COLOR_DOC
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "(walking past without breaking stride, tossing a clean rag onto your knee) Check your left actuator.",
                            accentHex = COLOR_HALE
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "(over the bay intercom) Telemetry's logged. Oh, and new guy? You actually listened on Channel 2. Keep doing that and I might bother learning your name.",
                            accentHex = COLOR_PRIYA
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1a_b8_honest",
                            label = "\"Thanks, Doc. How long before the hands stop shaking?\"",
                            subtext = "Honest admission · Doc +respect",
                            actionBadge = "HONEST",
                            sfx = SfxEvent.UI_CLICK,
                            targetCompanionId = "cmp_doc",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_doc",
                            replySpeakerName = "DOC",
                            replyRole = "BAY MEDIC",
                            replyText = "Couple years. Or never, if you're lucky—means you still remember what's on the other side of the glass.",
                            replyAccentHex = COLOR_DOC,
                            narrativeOutcome = "He tapes the bruised skin over your collarbone with steady, practiced fingers. His jacket smells like cold smoke and antiseptic. Somewhere down the bay, a welder arcs blue light across the wet concrete floor."
                        ),
                        StoryChoice(
                            id = "op1a_b8_guarded",
                            label = "\"I'm fine. Just point me to the rack.\"",
                            subtext = "Keep it bottled · Steady, quiet exit",
                            actionBadge = "GUARDED",
                            sfx = SfxEvent.UI_CLICK,
                            pilotScoreDelta = 1,
                            replySpeakerId = "cmp_doc",
                            replySpeakerName = "DOC",
                            replyRole = "BAY MEDIC",
                            replyText = "Suit yourself. Just drink water before you hit the bunk—reactor dry-mouth gives you a migraine by zero-four.",
                            replyAccentHex = COLOR_DOC,
                            narrativeOutcome = "You stand up, tuck Rossi's rag into your belt, and walk back toward the crew quarters with the phantom hum of the reactor still vibrating in your heels."
                        )
                    )
                }
            )
        )
    )
}
