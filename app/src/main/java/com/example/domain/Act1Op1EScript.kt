package com.example.domain

import com.example.audio.SfxEvent
import com.example.ui.components.StoryStillKey

internal object Act1Op1EScript {

    private const val COLOR_VOSS = 0xFFD69A3A
    private const val COLOR_HALE = 0xFF7DA36B
    private const val COLOR_VEX = 0xFFD69A3A
    private const val COLOR_PRIYA = 0xFF8C9BA5
    private const val COLOR_DOC = 0xFF8FB87B
    private const val COLOR_ENEMY = 0xFFB84537

    fun build(): AuthoredSortieScript = AuthoredSortieScript(
        contractId = "act1_e_convoy",
        beats = listOf(
            // Beat 0 — PRE_SORTIE_BRIEFING — Bay 2 War Room
            AuthoredBeatTemplate(
                id = "op1e_b0_briefing",
                kind = StoryBeatKind.PRE_SORTIE_BRIEFING,
                title = "WAR ROOM // THE FUEL LEDGER",
                locationBanner = "BAY 2 WAR ROOM · 20:15",
                stillKey = StoryStillKey.WAR_ROOM,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.VID_FEED,
                allowWingmanCallouts = false,
                narration = { _, _ ->
                    "The hangar feels colder tonight. Half the overhead sodium lamps are switched off to save diesel on the backup generator, leaving long wet shadows across the gantry floor. In the War Room, Gunther's open ledger shows three red ink lines in a row—hydraulic seals, coolant canisters, and bulk fuel, all marked DELAYED BY SUPPLIER.\n\nGunther doesn't hide the page when you walk in. He leaves it face-up under the amber light."
                },
                dialogueLines = { _, flags ->
                    val vexLine = when {
                        "1b_spared_rivet" in flags ->
                            "Word got around the scrap yards that you popped Rivet-8's hatch back in 04B. Maybe Crane-9 won't fight to the last round if he knows we aren't butchers."
                        "1b_executed_rivet" in flags ->
                            "Everybody on the Spur knows what happened to Rivet-8 in the mud pit. Don't expect Crane-9 to surrender—he'll fight like he's already dead."
                        else ->
                            "Ash flats after dark. Wind's gonna cake our optics in gray dust in ten minutes. Fun."
                    }
                    listOf(
                        StorySpeakerLine(
                            speakerId = "voss",
                            speakerName = "GUNTHER WEST",
                            roleLabel = "BROKER // BAY 2",
                            text = "Look at the red ink so nobody's surprised later. Our normal parts broker folded into a K-Trust subsidiary this morning. Until I find a new supplier, we're running on reserve seals.",
                            accentHex = COLOR_VOSS
                        ),
                        StorySpeakerLine(
                            speakerId = "voss",
                            speakerName = "GUNTHER WEST",
                            roleLabel = "BROKER // BAY 2",
                            text = "K-Trust wants us to intercept a rival heavy walker—Crane-9—guarding a downed crawler on the Gravel Spur. Their adjusters want the crawler untouched. Truth? Those hydraulic manifolds on that crawler would keep Bay 2 running for a month.",
                            accentHex = COLOR_VOSS
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Heavy walker on open ash flats means no cover once we step off the gravel berm. Watch his siege mortar—he likes to walk shells onto moving ankles.",
                            accentHex = COLOR_HALE
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = vexLine,
                            accentHex = COLOR_VEX
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1e_b0_cautious",
                            label = "\"We deliver K-Trust's crawler clean. We can't afford to burn our biggest parts source right now.\"",
                            subtext = "Practical corporate caution · Gunther nods slowly",
                            actionBadge = "CAUTIOUS",
                            sfx = SfxEvent.UI_CLICK,
                            vossTrustDelta = 2,
                            replySpeakerId = "voss",
                            replySpeakerName = "GUNTHER WEST",
                            replyRole = "BROKER // BAY 2",
                            replyText = "Smart head. Still hate owing them a favor.",
                            replyAccentHex = COLOR_VOSS,
                            narrativeOutcome = "Gunther closes the ledger with a tired sigh and nods toward the dark hangar bays."
                        ),
                        StoryChoice(
                            id = "op1e_b0_defy",
                            label = "\"If K-Trust is choking our supply lines, maybe we take what Bay 2 needs off that crawler first.\"",
                            subtext = "Independent defiance · Teague smirks, Gunther's brow furrows",
                            actionBadge = "DEFY",
                            sfx = SfxEvent.UI_CLICK,
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Now you're starting to sound like you actually belong in Bay 2.",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "Rossi mutters something about repair bills under his breath, but doesn't argue."
                        )
                    )
                }
            ),

            // Beat 1 — INSERTION — Ash Flats at Dusk
            AuthoredBeatTemplate(
                id = "op1e_b1_insertion",
                kind = StoryBeatKind.INSERTION,
                title = "GRAVEL SPUR // ASH WIND",
                locationBanner = "SECTOR 04E — GRAVEL SPUR · 21:20",
                stillKey = StoryStillKey.ENV_ACT1_FRONT,
                cameraAngle = CameraAngle.COCKPIT_POV,
                commsMode = CommsChannelMode.VOSS_PATCHED,
                narration = { _, _ ->
                    "Fine gray ash blows sideways across the gravel spur like dry snow, hissing against your armored glass and piling in pale drifts around your ankle joints. The cockpit smells like dry dust and warm iron. Even through the sealed bulkhead, you can feel the wind nudging thirty tons of steel.\n\nHalf a kilometer down the spur, the downed crane crawler lies tilted on one broken tread like a beached freighter, its yellow hazard strobes still blinking weakly into the dark. Beside it, three civilian salvage haulers—old diesel flatbed trucks—are frantically winching copper cable off the wreckage before the storm hits."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Heavy thermal signature anchored right behind the crawler's boom—that's Crane-9, fifty-ton quad-leg rig. Also picking up three unarmored civilian flatbed trucks stripping wire on the far side of the spur. They have no idea we're here.",
                            accentHex = COLOR_PRIYA
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "If we open fire blind, those flatbeds are right in the shrapnel cone.",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1e_b1_warntrucks",
                            label = "Pop a high white illumination flare over the gravel berm to give the civilian haulers three minutes to clear out.",
                            subtext = "Warn the scav trucks · Loses element of surprise, saves civilians · Sets 1e_warned_scav_column (feeds Bad Math)",
                            actionBadge = "WARN TRUCKS",
                            sfx = SfxEvent.COMMS_CHIRP,
                            setsFlags = setOf("1e_warned_scav_column"),
                            hullDelta = -5,
                            enemyProgressDelta = 10,
                            methodTags = listOf("PROTECTIVE", "CLEAN"),
                            targetCompanionId = "cmp_doc",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_priya",
                            replySpeakerName = "STATIC-4",
                            replyRole = "EW // COMMS",
                            replyText = "All three flatbeds just cut their winches and floored it down the service road. Heads up—Crane-9 saw the flare and is swinging his mortar!",
                            replyAccentHex = COLOR_PRIYA,
                            narrativeOutcome = "Pale white magnesium light washes the ash flats in ghostly stark shadows. Tail-lights scatter wildly into the dark just as a heavy silhouette pivots behind the crawler."
                        ),
                        StoryChoice(
                            id = "op1e_b1_ambush",
                            label = "Stay dark and open fire immediately before Crane-9 can anchor his quad stabilizers.",
                            subtext = "Ruthless tactical advantage · Fast opening, civilians scatter through crossfire",
                            actionBadge = "AMBUSH",
                            sfx = SfxEvent.SIEGE_SHELL,
                            heatDelta = 8,
                            ammoDelta = -2,
                            enemyProgressDelta = 16,
                            methodTags = listOf("FAST", "RUTHLESS"),
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "His stabilizers aren't set yet—hammer him before he digs in!",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Your opening burst lights up the ash cloud in jagged orange flashes. Behind the crawler, diesel engines scream in panic as the flatbeds fishtail blindly into the ditch."
                        )
                    )
                }
            ),

            // Beat 2 — CONTACT — Walking Shells on the Flats
            AuthoredBeatTemplate(
                id = "op1e_b2_mortar",
                kind = StoryBeatKind.CONTACT,
                title = "SIEGE MORTAR // OPEN ASH",
                locationBanner = "GRAVEL SPUR — SOUTH BERM · 21:24",
                stillKey = StoryStillKey.ACTION_ARTILLERY,
                cameraAngle = CameraAngle.LOW_FLANK_SQUAD,
                commsMode = CommsChannelMode.VOSS_PATCHED,
                narration = { _, _ ->
                    "Crane-9's quad legs bite deep into the gravel with four heavy pneumatic thuds you can feel straight through your boot soles. Then his shoulder mortar barks—a deep, hollow thump that drops the pit of your stomach.\n\nTwo seconds later, the ash thirty feet to your left erupts in a black fountain of slag and gravel. The shockwave slaps your frame sideways; your harness cuts into your shoulders, and fine dust filters out of the ceiling vents onto your visor."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = "He's walking shells onto our stride rhythm! Don't run in a straight line!",
                            accentHex = COLOR_VEX
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Catching two infantry spotter teams crouched in the concrete culvert under the spur—human-scale drainage pipe, they're lasing your knees for his mortar!",
                            accentHex = COLOR_PRIYA
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1e_b2_closein",
                            label = "Zigzag hard through the ash cloud to close inside his mortar's minimum range.",
                            subtext = "Aggressive rush · High heat, breaks his artillery lock",
                            actionBadge = "CLOSE IN",
                            sfx = SfxEvent.ROCKET,
                            hullDelta = -8,
                            heatDelta = 16,
                            enemyProgressDelta = 18,
                            methodTags = listOf("BOLD", "FAST"),
                            pilotScoreDelta = 3,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Inside his arc! His mortar's useless at sixty meters!",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Your reactor howls as you sprint straight through the falling gravel, closing so fast his next shell lands harmlessly in the empty ash behind your heels."
                        ),
                        StoryChoice(
                            id = "op1e_b2_blindculvert",
                            label = "Drop a smoke curtain across the culvert mouth to blind his infantry spotters first.",
                            subtext = "Smart counter-battery · Low damage taken, Priya +respect",
                            actionBadge = "BLIND CULVERT",
                            sfx = SfxEvent.PD_TRACER,
                            hullDelta = -3,
                            heatDelta = 8,
                            ammoDelta = -1,
                            enemyProgressDelta = 14,
                            methodTags = listOf("CLEAN", "PROTECTIVE"),
                            targetCompanionId = "cmp_priya",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_priya",
                            replySpeakerName = "STATIC-4",
                            replyRole = "EW // COMMS",
                            replyText = "Laser designator just dropped off my board! His next salvo's going blind into the dunes.",
                            replyAccentHex = COLOR_PRIYA,
                            narrativeOutcome = "Thick gray smoke rolls straight across the drainage pipe mouth. Overhead, Crane-9's shells whistle wide into the empty ash flats."
                        )
                    )
                }
            ),

            // Beat 3 — COMMS_EXCHANGE — Crane-9 on the Spur
            AuthoredBeatTemplate(
                id = "op1e_b3_crane9",
                kind = StoryBeatKind.COMMS_EXCHANGE,
                title = "OPEN BAND // CRANE-9",
                locationBanner = "GRAVEL SPUR — CRAWLER BOOM · 21:28",
                stillKey = StoryStillKey.COCKPIT_KTRUST,
                cameraAngle = CameraAngle.OVER_SHOULDER,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "Up close, Crane-9's quad walker looks less like a weapon and more like a rusted mining barge bolted onto four hydraulic legs. Weld scars crisscross his frontal plate. Inside, Tomas Varga's voice comes across thick and gravelly, like a man who's been breathing quarry dust for thirty years."
                },
                dialogueLines = { _, flags ->
                    val craneLine = if ("1b_spared_rivet" in flags) {
                        "You're the Bay 2 crew that popped Jules Mercer's hatch in 04B, yeah? Look, my broker already skipped town with our fuel advance. I'm only standing here because I can't pay to move forty tons of iron twice."
                    } else {
                        "You're Bay 2. Heard how you left Rivet-8 in the sump. Come on then—let's see if your armor holds up to a fifty-ton rig!"
                    }
                    listOf(
                        StorySpeakerLine(
                            speakerId = "rival",
                            speakerName = "CRANE-9",
                            roleLabel = "HEAVY PILOT // TOMAS VARGA",
                            text = craneLine,
                            accentHex = COLOR_ENEMY,
                            isEnemy = true
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "His rear cooling radiator's glowing bright orange through the ash. One clean shot there shuts his whole quad down.",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1e_b3_offerterms",
                            label = "\"Shut your reactor down, Varga. Walk away on foot and we don't punch your hull.\"",
                            subtext = "Offer clean surrender (strongest if 1b_spared_rivet) · Clean, honorable",
                            actionBadge = "OFFER TERMS",
                            sfx = SfxEvent.COMMS_CHIRP,
                            enemyProgressDelta = 16,
                            methodTags = listOf("CLEAN", "PROTECTIVE"),
                            pilotScoreDelta = 4,
                            replySpeakerId = "rival",
                            replySpeakerName = "CRANE-9",
                            replyRole = "HEAVY PILOT // TOMAS VARGA",
                            replyText = "...Damn it. My left knee seal's already weeping oil anyway. Powering down. Don't shoot the hatch.",
                            replyAccentHex = COLOR_ENEMY,
                            narrativeOutcome = "One by one, the quad walker's amber optics dim. Steam sighs out of its rear louvers into the cold ash wind."
                        ),
                        StoryChoice(
                            id = "op1e_b3_disable",
                            label = "Put a precision burst straight into his glowing rear radiator before he can reload.",
                            subtext = "Decisive disable · High combat pressure, zero gamble",
                            actionBadge = "DISABLE",
                            sfx = SfxEvent.SIEGE_SHELL,
                            hullDelta = -6,
                            heatDelta = 12,
                            ammoDelta = -3,
                            enemyProgressDelta = 22,
                            methodTags = listOf("FAST", "BOLD"),
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 3,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Radiator's cooked. Quad's dead in the gravel.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Bright blue coolant flashes to steam across the crawler boom. The massive walker sags onto its belly plates with a groan of dead hydraulics."
                        )
                    )
                }
            ),

            // Beat 4 — ESCALATION — The Parts on the Crawler
            AuthoredBeatTemplate(
                id = "op1e_b4_manifold",
                kind = StoryBeatKind.ESCALATION,
                title = "THE HYDRAULIC MANIFOLD",
                locationBanner = "GRAVEL SPUR — DOWNED CRAWLER · 21:36",
                stillKey = StoryStillKey.ENV_ACT1_SQUAD,
                cameraAngle = CameraAngle.LOW_FLANK_SQUAD,
                commsMode = CommsChannelMode.PRIVATE_ENCRYPTED,
                narration = { _, _ ->
                    "Silence returns to the ash flats—only the faint clicking of cooling metal and the lonely blink of the crawler's yellow hazard strobe.\n\nRight beside the crawler's cracked engine cowling sits an intact crate of heavy hydraulic manifolds and spare actuator seals—sealed in wax paper, stamped with K-Trust's inventory barcode. Exact parts Bay 2's supplier just cut off this morning. K-Trust's recovery tug is fifteen minutes out."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = "(private band) Look at that crate. That's six weeks of seals for Bay 2 sitting right there in the mud. K-Trust's trying to starve us out anyway—say we claim the scavs took it before we arrived.",
                            accentHex = COLOR_VEX
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "K-Trust adjusters count every bolt. If we skim their manifest, they'll freeze our credit line faster. Your call.",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1e_b4_takeparts",
                            label = "Clamp the hydraulic manifold crate onto your rear rack for Bay 2 and log it as scavenged before arrival.",
                            subtext = "Take parts for Bay 2's survival · K-Trust suspicious, Gunther quietly relieved · Sets 1e_seized_crane_parts (feeds Inherit the Chair)",
                            actionBadge = "TAKE PARTS",
                            sfx = SfxEvent.UI_CLICK,
                            setsFlags = setOf("1e_seized_crane_parts"),
                            methodTags = listOf("BOLD", "RUTHLESS"),
                            vossTrustDelta = 3,
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Clamping it now. Let the corporate adjusters cry over their spreadsheet.",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "Your manipulator arm hoists the heavy waxed crate onto your rear hardpoint. Ash quickly blows over the empty mud square where it sat."
                        ),
                        StoryChoice(
                            id = "op1e_b4_leaveintact",
                            label = "Leave the crawler and every single crate untouched for K-Trust's recovery tug.",
                            subtext = "Clean corporate delivery · K-Trust standing+, Bay 2 stays short on parts · Sets 1e_delivered_clean_ktrust (feeds The Buyout)",
                            actionBadge = "LEAVE INTACT",
                            sfx = SfxEvent.UI_CLICK,
                            setsFlags = setOf("1e_delivered_clean_ktrust"),
                            methodTags = listOf("CLEAN"),
                            vossTrustDelta = 1,
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 3,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Clean handoff. Keeps our name off K-Trust's blacklist for another week.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "You step back from the blinking yellow strobe and form a quiet perimeter until the black recovery tug's headlamps crest the gravel rise."
                        )
                    )
                }
            ),

            // Beat 5 — AFTERMATH — The Long Walk Home
            AuthoredBeatTemplate(
                id = "op1e_b5_aftermath",
                kind = StoryBeatKind.AFTERMATH,
                title = "ASH WIND // EXTRACTION",
                locationBanner = "GRAVEL SPUR — RIM ROAD · 21:55",
                stillKey = StoryStillKey.ENV_ACT1_FRONT,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.VOSS_PATCHED,
                narration = { _, _ ->
                    "The wind picks up on the march back, scouring the paint off your shins. Along the edge of the gravel road, an abandoned Rimline bus sits half-buried in ash, its shattered windows staring empty toward the upland hills where nobody from the Sinks is allowed to move."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Gunther's waiting in the bay. Just got an urgent Ironway priority ping for tomorrow—Sector 04F, the Signal Switchyard. And heads up... that locked burst frequency I flagged off the K-Trust relay shack in 04B is bouncing off that relay mast right now.",
                            accentHex = COLOR_PRIYA
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1e_b5_return",
                            label = "Acknowledge and bring the lance into Bay 2.",
                            subtext = "Return to hangar",
                            actionBadge = "RETURN",
                            sfx = SfxEvent.UI_CLICK,
                            heatDelta = -15,
                            methodTags = listOf("CLEAN"),
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Everybody get four hours of rack time. Tomorrow's going to be ugly.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Bay 2's rusted hangar door yawns open like a cold mouth, swallowing your ash-coated frames back into the dim sodium glow."
                        )
                    )
                }
            ),

            // Beat 6 — POST_SORTIE_SCENE — Bay 2 Night Shift (Gunther & Rossi)
            AuthoredBeatTemplate(
                id = "op1e_b6_nightshift",
                kind = StoryBeatKind.POST_SORTIE_SCENE,
                title = "NIGHT SHIFT // SHORT RUNWAY",
                locationBanner = "BAY 2 HANGAR FLOOR · 23:10",
                stillKey = StoryStillKey.HANGAR_BAY,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.VID_FEED,
                allowWingmanCallouts = false,
                narration = { _, _ ->
                    "The bay is almost silent at twenty-three hundred—just the rhythmic hiss of a leaky air hose and the faint smell of burnt coffee from the office. Gunther is standing alone under your frame's ankle gantry, flashlight tucked under his chin, checking the hairline stress cracks in your hydraulic lines himself because Bay 2 can't afford a night mechanic."
                },
                dialogueLines = { _, flags ->
                    val vossOpening = if ("1e_seized_crane_parts" in flags) {
                        "Saw the waxed crate you dropped by Stall 2. I'm not going to ask where it came from—and it just bought us three more weeks of seals. Thank you."
                    } else {
                        "K-Trust cleared our invoice in ten minutes flat. First time they paid that fast all year—means they're sizing us up for a buyout offer."
                    }
                    listOf(
                        StorySpeakerLine(
                            speakerId = "voss",
                            speakerName = "GUNTHER WEST",
                            roleLabel = "BROKER // BAY 2",
                            text = vossOpening,
                            accentHex = COLOR_VOSS
                        ),
                        StorySpeakerLine(
                            speakerId = "voss",
                            speakerName = "GUNTHER WEST",
                            roleLabel = "BROKER // BAY 2",
                            text = "Tomorrow's Ironway job at the Signal Switchyard pays enough to clear a chunk of our fuel tab. Pull that black-box telemetry intact. Whatever's shaking the deep core down there, I want to see it with my own eyes before the corps lock the doors on us.",
                            accentHex = COLOR_VOSS
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1e_b6_loyal",
                            label = "\"You're carrying the whole bay on your back, Gunther. We'll bring that black box home.\"",
                            subtext = "Stand by the Broker · Gunther +trust",
                            actionBadge = "LOYAL",
                            sfx = SfxEvent.UI_CLICK,
                            vossTrustDelta = 5,
                            replySpeakerId = "voss",
                            replySpeakerName = "GUNTHER WEST",
                            replyRole = "BROKER // BAY 2",
                            replyText = "(a rare, tired half-smile) Don't make promises you haven't priced yet, kid. Go get some sleep.",
                            replyAccentHex = COLOR_VOSS,
                            narrativeOutcome = "He clicks his flashlight off and walks slowly back toward the amber glow of the War Room, shoulders slightly stooped under his worn wool coat."
                        ),
                        StoryChoice(
                            id = "op1e_b6_professional",
                            label = "\"Just make sure the ammo hoppers are full by zero-five. I'll handle the rest.\"",
                            subtext = "Cold professional · Steady",
                            actionBadge = "PROFESSIONAL",
                            sfx = SfxEvent.UI_CLICK,
                            pilotScoreDelta = 2,
                            vossTrustDelta = 2,
                            replySpeakerId = "voss",
                            replySpeakerName = "GUNTHER WEST",
                            replyRole = "BROKER // BAY 2",
                            replyText = "Already loaded. See you at dawn.",
                            replyAccentHex = COLOR_VOSS,
                            narrativeOutcome = "You drop your flight gloves onto the workbench and head for your cot while the rain starts ticking again against the iron roof."
                        )
                    )
                }
            )
        )
    )
}
