package com.example.domain

import com.example.audio.SfxEvent
import com.example.ui.components.StoryStillKey

internal object Act1Op1CScript {

    private const val COLOR_VOSS = 0xFFD69A3A
    private const val COLOR_HALE = 0xFF7DA36B
    private const val COLOR_VEX = 0xFFD69A3A
    private const val COLOR_PRIYA = 0xFF8C9BA5
    private const val COLOR_DOC = 0xFF8FB87B
    private const val COLOR_ENEMY = 0xFFB84537

    fun build(): AuthoredSortieScript = AuthoredSortieScript(
        contractId = "act1_c_ashpipe",
        beats = listOf(
            // Beat 0 — PRE_SORTIE_BRIEFING — Bay 2 War Room
            AuthoredBeatTemplate(
                id = "op1c_b0_briefing",
                kind = StoryBeatKind.PRE_SORTIE_BRIEFING,
                title = "WAR ROOM // SULFUR TRENCH BRIEFING",
                locationBanner = "BAY 2 WAR ROOM · 04:30",
                stillKey = StoryStillKey.WAR_ROOM,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.VID_FEED,
                allowWingmanCallouts = false,
                narration = { _, _ ->
                    "Four-thirty in the morning has no color—just damp gray concrete and the yellow glow of Gunther's desk lamp. Your flight suit still carries the faint, bitter tang of yesterday's cordite and Doc's cigarette smoke from the hallway. Outside, the wind through the Sink Rim sounds like air being sucked down a rusted drain.\n\nGunther taps a red pressure line snaking along the holographic trench map."
                },
                dialogueLines = { ledger, flags ->
                    val vexLine = when (ledger.origin) {
                        Origin.LEASE_BOUND -> "Helios pays in clean scrip, Leash. Maybe enough to shave one whole percent off your collar before winter."
                        Origin.RIM_SCAVENGER -> "Don't breathe through your mouth if a seal leaks, Salvor. That yellow steam tastes like rotten eggs and battery acid."
                        Origin.CASHIERED_REGULAR -> "Zero visibility, wet mud, corporate pipe overhead. Just like the brochure, right, Textbook?"
                    }
                    val priyaLine = if ("1b_siphoned_manifest" in flags) {
                        "One more thing. That K-Trust manifest we pulled yesterday? Helios shows up on three of the same fuel-lockout memos. Watch your backs out there—the corps aren't paying us to get comfortable."
                    } else {
                        "EM floor is already spiking near the conduit pumps. Stay on Channel 2 or I'm flying blind."
                    }
                    listOf(
                        StorySpeakerLine(
                            speakerId = "voss",
                            speakerName = "GUNTHER WEST",
                            roleLabel = "BROKER // BAY 2",
                            text = "Helios lost pressure on Coolant Conduit 4C two hours ago. A pair of raiders camped in the sulfur trench—and Priya's picking up a third signature idling on the upper lip that looks a lot like Rourke. Clear the pipe before dawn fog lifts, and don't rupture the main line or Helios docks half our payout.",
                            accentHex = COLOR_VOSS
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Sulfur fog eats thermal optics and rots rubber gaskets. Keep your spacing tight—if somebody steps into a sinkhole down there, nobody's seeing them until it's too late.",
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
                            id = "op1c_b0_focused",
                            label = "\"Got it. Keep the pipe intact, watch the trench lip for Rourke.\"",
                            subtext = "Focused & calm · Rossi approves",
                            actionBadge = "FOCUSED",
                            sfx = SfxEvent.UI_CLICK,
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 3,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Good. Check your cockpit gasket before we seal up.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "You zip your collar tight against the chill and walk out onto the wet gantry deck."
                        ),
                        StoryChoice(
                            id = "op1c_b0_alert",
                            label = "\"If Rourke's sitting on that ridge, he's not there for scrap pipe. Priya, stay glued to his band.\"",
                            subtext = "Tactical suspicion · Priya +respect",
                            actionBadge = "ALERT",
                            sfx = SfxEvent.COMMS_CHIRP,
                            targetCompanionId = "cmp_priya",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_priya",
                            replySpeakerName = "STATIC-4",
                            replyRole = "EW // COMMS",
                            replyText = "Already tuned to his harmonic bleed from the viaduct. If he breathes, I'll hear it.",
                            replyAccentHex = COLOR_PRIYA,
                            narrativeOutcome = "Gunther glances up from his ledger with tired, watchful eyes, then nods once toward the waiting frames."
                        )
                    )
                }
            ),

            // Beat 1 — INSERTION — Into the Yellow Dark
            AuthoredBeatTemplate(
                id = "op1c_b1_insertion",
                kind = StoryBeatKind.INSERTION,
                title = "SULFUR TRENCH // BLIND APPROACH",
                locationBanner = "SECTOR 04C — COOLANT CONDUIT · 05:18",
                stillKey = StoryStillKey.ENV_ACT1_FRONT,
                cameraAngle = CameraAngle.COCKPIT_POV,
                commsMode = CommsChannelMode.VOSS_PATCHED,
                narration = { _, _ ->
                    "Even with the cockpit scrubbers roaring at maximum, a faint metallic taste of sulfur slips through the vents and coats the back of your tongue. Ahead, the massive riveted coolant pipeline runs along the trench floor like the spine of a dead whale, hissing thin white plumes of steam from patched flange joints.\n\nYellow-gray fog presses right against your viewport glass. Visibility is maybe forty meters. Halfway down the trench wall, an old Helios maintenance ladder hangs twisted in midair, a faded orange hard hat still hooked over the bottom rung."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Thermal's soupy—steam vents are throwing ghosts everywhere. Two warm hulls squatting behind the pump manifold ahead. Wait... catching a third faint harmonic forty meters up on the west ridge. It's Ashhound. He's just watching.",
                            accentHex = COLOR_PRIYA
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = "Let me hop the pipe casing and flush the manifold from the right.",
                            accentHex = COLOR_VEX
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1c_b1_tightline",
                            label = "Keep Teague tight on your flank and advance slow down the pipe shadow.",
                            subtext = "Cautious formation · Rossi approves, slower push",
                            actionBadge = "TIGHT LINE",
                            sfx = SfxEvent.UI_CLICK,
                            enemyProgressDelta = 10,
                            methodTags = listOf("CLEAN", "PROTECTIVE"),
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 3,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Smart. Fog kills flankers first.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Your steel feet sink ankle-deep into wet sulfur silt. Every step pulls back with a dull, sucking groan."
                        ),
                        StoryChoice(
                            id = "op1c_b1_probe",
                            label = "Send Teague ahead along the high pipe casing to draw their barrels early.",
                            subtext = "Aggressive probe · Teague approves, higher risk in the fog",
                            actionBadge = "PROBE",
                            sfx = SfxEvent.COMMS_CHIRP,
                            enemyProgressDelta = 14,
                            methodTags = listOf("BOLD", "FAST"),
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = 3,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Copy. Watch my tail if the fog bites back.",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "Teague's lean Scout vaults onto the riveted steel casing and vanishes into the yellow steam in three silent strides."
                        )
                    )
                }
            ),

            // Beat 2 — CONTACT — Screaming Steam
            AuthoredBeatTemplate(
                id = "op1c_b2_contact",
                kind = StoryBeatKind.CONTACT,
                title = "MANIFOLD AMBUSH // STEAM WALL",
                locationBanner = "COOLANT CONDUIT — PUMP 4C · 05:22",
                stillKey = StoryStillKey.ACTION_ASSAULT,
                cameraAngle = CameraAngle.OVER_SHOULDER,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "Tracer rounds tear out of the yellow fog with no warning—green-white streaks burning through the mist two feet above your cockpit brow. The concussive crack rattles the loose warning placard beside your knee.\n\nTwo scarred raider frames step out from behind the pump manifold, firing heavy rotary slugs while a pair of infantrymen crouch on the brick pump-house roof above them, launching tethered drones straight down into the trench. One slug punches your chest plate hard enough to knock the breath out of your lungs; the harness locks tight against your ribs."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Pump-house roof—infantry spotters! Don't bunch up on the valve deck!",
                            accentHex = COLOR_HALE
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Warning—the flange valve right beside their left frame is already red-lining at ninety PSI! One stray shell pops that pipe!",
                            accentHex = COLOR_PRIYA
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1c_b2_precision",
                            label = "Hold fire on the pipe—thread disciplined bursts into the lead raider's legs and clear the roof.",
                            subtext = "Protect Helios's conduit · Harder fight, preserves full bonus",
                            actionBadge = "PRECISION",
                            sfx = SfxEvent.AUTOCANNON,
                            hullDelta = -9,
                            heatDelta = 12,
                            ammoDelta = -3,
                            enemyProgressDelta = 16,
                            methodTags = listOf("CLEAN"),
                            pilotScoreDelta = 3,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Good trigger control. Pipe's holding.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "You force your breathing slow, letting the reticle settle through the fog, and chew the raider's right hip joint to scrap without nicking the brass valve beside him."
                        ),
                        StoryChoice(
                            id = "op1c_b2_blowvalve",
                            label = "Deliberately rupture the pressurized flange valve to blind and scald their whole lane.",
                            subtext = "Brutal shortcut · Fast clear, Helios docks bonus · Sets 1c_vented_pipe",
                            actionBadge = "BLOW VALVE",
                            sfx = SfxEvent.EXPLOSION,
                            setsFlags = setOf("1c_vented_pipe"),
                            heatDelta = 10,
                            ammoDelta = -1,
                            enemyProgressDelta = 24,
                            methodTags = listOf("RUTHLESS", "COLLATERAL", "FAST"),
                            vossTrustDelta = -2,
                            replySpeakerId = "voss",
                            replySpeakerName = "GUNTHER WEST",
                            replyRole = "BROKER // BAY 2",
                            replyText = "Damn it—Helios is going to take that pipe right out of our hide!",
                            replyAccentHex = COLOR_VOSS,
                            narrativeOutcome = "Your round shears the rusted bolts off the flange. A roaring white geyser of superheated coolant blasts sideways across the trench, swallowing the lead raider's optics and cooking his external wiring in two terrible seconds."
                        )
                    )
                }
            ),

            // Beat 3 — ESCALATION — Teague in the Sump
            AuthoredBeatTemplate(
                id = "op1c_b3_sump",
                kind = StoryBeatKind.ESCALATION,
                title = "SINKHOLE TRAP // SPLIT LANCE",
                locationBanner = "SULFUR TRENCH — EAST DRAIN · 05:26",
                stillKey = StoryStillKey.COCKPIT_DAMAGED,
                cameraAngle = CameraAngle.LOW_FLANK_SQUAD,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "Before the steam even clears, the trench floor gives way under Teague's right foot—a rotted drainage grate collapsing into four feet of black sulfur mud. Her Scout pitches sideways against the concrete retaining wall, sparks spitting from her right ankle piston while the second raider pivots his heavy autocannon straight onto her pinned cockpit.\n\nAt the exact same second, Rossi's Assault catches two shaped-charge drones on his left flank, his point-defense barrel glowing cherry-red and jamming dry. You have three seconds and one firing lane."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = "Ankle's wedged in the grate! He's lining up on my glass—little help here!",
                            accentHex = COLOR_VEX
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Hold the center line! If you break spacing to pull her out, the ridge has a clean shot at both of you!",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1c_b3_savevex",
                            label = "Break formation, charge into the mud trench, and slam the raider off Teague's cockpit.",
                            subtext = "Bail out Teague · Heavy damage taken, Teague deeply loyal, Rossi angry · Sets 1c_bailed_vex",
                            actionBadge = "SAVE TIG",
                            sfx = SfxEvent.AUTOCANNON,
                            setsFlags = setOf("1c_bailed_vex"),
                            hullDelta = -14,
                            heatDelta = 16,
                            ammoDelta = -3,
                            enemyProgressDelta = 18,
                            methodTags = listOf("PROTECTIVE", "BOLD"),
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = 8,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "You crazy bastard—you walked right through his burst! Pulling my foot free now!",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "Autocannon rounds hammer your shoulder guard like a jackhammer as you step straight in front of Teague's cracked canopy and drive the raider backward into the concrete wall."
                        ),
                        StoryChoice(
                            id = "op1c_b3_holdline",
                            label = "Hold Rossi's center line and clear the drones off his flank while Teague fights her own way free.",
                            subtext = "Obey NCO spacing · Rossi +respect, Teague takes a brutal hit & goes cold · Sets 1c_held_hale_line",
                            actionBadge = "HOLD LINE",
                            sfx = SfxEvent.PD_TRACER,
                            setsFlags = setOf("1c_held_hale_line"),
                            hullDelta = -5,
                            heatDelta = 10,
                            ammoDelta = -2,
                            enemyProgressDelta = 18,
                            methodTags = listOf("CLEAN"),
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 6,
                            pilotScoreDelta = 2,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Good discipline. Tig, pop smoke and kick your actuator—you're clear on the left!",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Your burst shreds the remaining drones off Rossi's shoulder. Twenty meters down the trench, a heavy round glances across Teague's shoulder pod before she rips her leg free in a shower of sparks and goes dead silent on comms."
                        )
                    )
                }
            ),

            // Beat 4 — COMMS_EXCHANGE — Ashhound on the Trench Lip
            AuthoredBeatTemplate(
                id = "op1c_b4_rourke",
                kind = StoryBeatKind.COMMS_EXCHANGE,
                title = "RIDGE SILHOUETTE // ASHHOUND",
                locationBanner = "SULFUR TRENCH — WEST RIDGE · 05:30",
                stillKey = StoryStillKey.COCKPIT_HELIOS,
                cameraAngle = CameraAngle.REVERSE_INTERCEPT,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "With both raiders down in the smoking silt, the yellow fog along the upper trench lip parts just enough to show a dark, rain-slicked chassis standing forty meters above you. Kael Rourke never fired a single round during the whole ambush. He just watched.\n\nYour cockpit's threat receiver emits one slow, steady chime—not a lock, just an open radar sweep letting you know he could have ended this two minutes ago."
                },
                dialogueLines = { _, flags ->
                    val rourkeOpening = if ("1c_bailed_vex" in flags) {
                        "Broke spacing in a sulfur ditch to pull a Scout out of a grate. John must be chewing his own tongue off right now."
                    } else {
                        "Held the book spacing while your flanker ate a glancing shot. John finally trained one that listens."
                    }
                    listOf(
                        StorySpeakerLine(
                            speakerId = "ashhound",
                            speakerName = "ASHHOUND",
                            roleLabel = "RIVAL PILOT // KAEL ROURKE",
                            text = rourkeOpening,
                            accentHex = COLOR_ENEMY,
                            isEnemy = true
                        ),
                        StorySpeakerLine(
                            speakerId = "ashhound",
                            speakerName = "ASHHOUND",
                            roleLabel = "RIVAL PILOT // KAEL ROURKE",
                            text = "Helios isn't paying you to guard a coolant pipe, Burner. Ask West why that line's running forty degrees hotter than last winter.",
                            accentHex = COLOR_ENEMY,
                            isEnemy = true
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1c_b4_press",
                            label = "\"If you know something about Helios, Rourke, say it straight instead of hiding in the fog.\"",
                            subtext = "Press him for answers · Bold",
                            actionBadge = "PRESS",
                            sfx = SfxEvent.COMMS_CHIRP,
                            enemyProgressDelta = 12,
                            methodTags = listOf("BOLD"),
                            pilotScoreDelta = 3,
                            replySpeakerId = "ashhound",
                            replySpeakerName = "ASHHOUND",
                            replyRole = "RIVAL PILOT // KAEL ROURKE",
                            replyText = "Follow the pipe down to the rail relay when West sends you. You'll read it yourself.",
                            replyAccentHex = COLOR_ENEMY,
                            narrativeOutcome = "Rourke's dark frame steps back two paces and dissolves into the gray rim mist before your targeting computer can even paint a box around him."
                        ),
                        StoryChoice(
                            id = "op1c_b4_silence",
                            label = "Keep your sights on the ridge and vent your reactor in silence.",
                            subtext = "Cold nerve · Cools heat",
                            actionBadge = "SILENCE",
                            sfx = SfxEvent.UI_CLICK,
                            heatDelta = -14,
                            enemyProgressDelta = 12,
                            methodTags = listOf("CLEAN"),
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 3,
                            replySpeakerId = "ashhound",
                            replySpeakerName = "ASHHOUND",
                            replyRole = "RIVAL PILOT // KAEL ROURKE",
                            replyText = "...Smart. Save your breath for the climb out.",
                            replyAccentHex = COLOR_ENEMY,
                            narrativeOutcome = "The radar sweep clicks off. Only the wet hiss of the coolant pipe remains in the trench."
                        )
                    )
                }
            ),

            // Beat 5 — ESCALATION — Pump-House Sweep
            AuthoredBeatTemplate(
                id = "op1c_b5_pumphouse",
                kind = StoryBeatKind.ESCALATION,
                title = "PUMP-HOUSE ROOF // CLEANUP",
                locationBanner = "COOLANT CONDUIT — NORTH MANIFOLD · 05:35",
                stillKey = StoryStillKey.ENV_ACT1_SQUAD,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "One last fiber-optic spool glints briefly from the low brick parapet of the pump house—a lone survivor trying to arm a final satchel drone before retreating down the culvert. The building is too small and fragile for a mech to touch; one careless step would bring the whole concrete pump roof down onto the main valve."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Last heat signature on the east corner of the roof. Don't drop a shell on the pump block or we're swimming in boiling glycol.",
                            accentHex = COLOR_PRIYA
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1c_b5_flush",
                            label = "Fire a single high-angle warning burst into the concrete coping above his head.",
                            subtext = "Flush him off the roof without hitting the pump · Clean finish",
                            actionBadge = "FLUSH",
                            sfx = SfxEvent.AUTOCANNON,
                            heatDelta = 6,
                            ammoDelta = -1,
                            enemyProgressDelta = 16,
                            methodTags = listOf("CLEAN", "PROTECTIVE"),
                            pilotScoreDelta = 2,
                            replySpeakerId = "cmp_priya",
                            replySpeakerName = "STATIC-4",
                            replyRole = "EW // COMMS",
                            replyText = "He dropped the spool and jumped the drain wall. Roof's clear.",
                            replyAccentHex = COLOR_PRIYA,
                            narrativeOutcome = "Bricks shower into the mud. A single figure bolts down the rain-slicked embankment and disappears into the scrub."
                        ),
                        StoryChoice(
                            id = "op1c_b5_rakerof",
                            label = "Have Rossi rake the parapet with point-defense fire until nothing moves.",
                            subtext = "Fast & final · Ruthless",
                            actionBadge = "RAKE ROOF",
                            sfx = SfxEvent.PD_TRACER,
                            heatDelta = 8,
                            ammoDelta = -2,
                            enemyProgressDelta = 18,
                            methodTags = listOf("RUTHLESS", "FAST"),
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Parapet's quiet. Let's move before the fog thickens.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "A sharp rip of small-caliber point-defense fire chews the brick lip flat. Nothing else moves on the roofline."
                        )
                    )
                }
            ),

            // Beat 6 — AFTERMATH — The Hot Pipe
            AuthoredBeatTemplate(
                id = "op1c_b6_aftermath",
                kind = StoryBeatKind.AFTERMATH,
                title = "THERMAL ANOMALY",
                locationBanner = "COOLANT CONDUIT — EXIT RAMP · 05:44",
                stillKey = StoryStillKey.ENV_ACT1_FRONT,
                cameraAngle = CameraAngle.COCKPIT_POV,
                commsMode = CommsChannelMode.VOSS_PATCHED,
                narration = { _, _ ->
                    "As you climb the muddy ramp out of the sulfur trench, your external thermal gauge flickers amber for three seconds—not from your own reactor, and not from the fire behind you. The riveted Helios coolant pipe beneath your boots is radiating steady, deep-core heat straight up through the wet clay, melting the sleet before it even touches the iron."
                },
                dialogueLines = { _, flags ->
                    val haleLine = if ("1c_bailed_vex" in flags) {
                        "You broke spacing down there. Next time you pull a stunt like that with Rourke on a ridge, both of you stay in the mud. ...Still. Teague walked out on two legs. Let's go home."
                    } else {
                        "Good spacing today. Tig—get Doc to check your shoulder harness when we hit the bay."
                    }
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Wait—did your external thermistor just jump twelve degrees over that conduit? Hold on. I'm logging that reading.",
                            accentHex = COLOR_PRIYA
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = haleLine,
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1c_b6_extract",
                            label = "Log the thermal spike with Priya and head back to Bay 2.",
                            subtext = "Clean extraction",
                            actionBadge = "EXTRACT",
                            sfx = SfxEvent.COMMS_CHIRP,
                            heatDelta = -12,
                            methodTags = listOf("CLEAN"),
                            replySpeakerId = "cmp_priya",
                            replySpeakerName = "STATIC-4",
                            replyRole = "EW // COMMS",
                            replyText = "Logged. Come find me at my desk after you shower the sulfur off.",
                            replyAccentHex = COLOR_PRIYA,
                            narrativeOutcome = "Your frame crests the trench lip into a pale, hopeless gray dawn that looks no different from dusk."
                        )
                    )
                }
            ),

            // Beat 7 — POST_SORTIE_SCENE — Priya's EW Desk (Bay 2)
            AuthoredBeatTemplate(
                id = "op1c_b7_priya_desk",
                kind = StoryBeatKind.POST_SORTIE_SCENE,
                title = "BAY 2 COMMS ALCOVE // SIGNAL WATERFALL",
                locationBanner = "BAY 2 EW DESK · 08:15",
                stillKey = StoryStillKey.HANGAR_BAY,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.PRIVATE_ENCRYPTED,
                allowWingmanCallouts = false,
                narration = { _, _ ->
                    "Priya's alcove sits above the hangar floor behind a sheet of scratched plexiglass. It smells like warm dust, ozone, and cold tea in a chipped ceramic mug. Three green-amber CRT monitors cast faint gridlines across her cheekbones; she's got one headphone cup pushed back behind her ear and dark circles under her eyes from a twelve-hour shift.\n\nDown below on the concrete floor, you can see Teague silently welding a patch onto her Scout's shoulder while Rossi argues with Gunther over a fuel invoice."
                },
                dialogueLines = { _, flags ->
                    val priyaAnalysis = if ("1b_siphoned_manifest" in flags) {
                        "Remember that K-Trust manifest we pulled? Cross-referenced it with your thermistor jump from Conduit 4C. The deep-core return water isn't just running hot—the Fracture floor is shifting. And Helios and K-Trust are buying up Rimline fuel depots before the news breaks."
                    } else {
                        "Your thermistor jump over Conduit 4C wasn't a glitch. Return coolant from the deep Fracture is running forty degrees over spec. Whatever Helios is sitting on down there, they aren't telling the Rim towns."
                    }
                    val priyaVexNote = if ("1c_bailed_vex" in flags) {
                        "Also... (glancing down through the glass at Teague) Teague won't admit it out loud, by the way. She hates owing anybody anything. But she hasn't stopped staring at your bay stall since we got back."
                    } else {
                        "Also... (glancing down through the glass at Teague) Teague's shoulder is fine, just bruised pride. Rossi's already muttering that you're the first hire in two years who actually holds a line."
                    }
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Pull up the milk crate—the rolling chair's missing a caster. Look at this waterfall from the conduit.",
                            accentHex = COLOR_PRIYA
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = priyaAnalysis,
                            accentHex = COLOR_PRIYA
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = priyaVexNote,
                            accentHex = COLOR_PRIYA
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1c_b7_checkin",
                            label = "\"You look like you haven't slept since Tuesday, Priya. When's the last time you stepped away from these screens?\"",
                            subtext = "Genuine concern · Priya +respect, quiet warmth",
                            actionBadge = "CHECK IN",
                            sfx = SfxEvent.UI_CLICK,
                            targetCompanionId = "cmp_priya",
                            companionRespectDelta = 6,
                            replySpeakerId = "cmp_priya",
                            replySpeakerName = "STATIC-4",
                            replyRole = "EW // COMMS",
                            replyText = "(a tired, dry half-smile) Tuesday was last week, wasn't it? ...Thanks. Most people down there only remember I exist when their radar dies.",
                            replyAccentHex = COLOR_PRIYA,
                            narrativeOutcome = "She sets her pen down, rubs her eyes with the heels of her hands, and passes you the spare thermos of lukewarm tea. For a minute, the hum of the CRTs feels almost peaceful."
                        ),
                        StoryChoice(
                            id = "op1c_b7_digdeeper",
                            label = "\"Keep pulling everything you can on Helios and K-Trust. Gunther needs real numbers before they squeeze us dry.\"",
                            subtext = "Focus on the crisis · Practical, Priya +respect",
                            actionBadge = "DIG DEEPER",
                            sfx = SfxEvent.COMMS_CHIRP,
                            targetCompanionId = "cmp_priya",
                            companionRespectDelta = 4,
                            vossTrustDelta = 2,
                            replySpeakerId = "cmp_priya",
                            replySpeakerName = "STATIC-4",
                            replyRole = "EW // COMMS",
                            replyText = "Already running a passive scrape on the rail relay frequencies. Whatever's coming, we won't walk into it blind.",
                            replyAccentHex = COLOR_PRIYA,
                            narrativeOutcome = "Green lines scroll slowly down the glass as Priya taps two keys, locking the files into her local drive."
                        )
                    )
                }
            )
        )
    )
}
