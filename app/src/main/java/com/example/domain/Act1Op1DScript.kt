package com.example.domain

import com.example.audio.SfxEvent
import com.example.ui.components.StoryStillKey

internal object Act1Op1DScript {

    private const val COLOR_VOSS = 0xFFD69A3A
    private const val COLOR_HALE = 0xFF7DA36B
    private const val COLOR_VEX = 0xFFD69A3A
    private const val COLOR_PRIYA = 0xFF8C9BA5
    private const val COLOR_DOC = 0xFF8FB87B
    private const val COLOR_ENEMY = 0xFFB84537

    fun build(): AuthoredSortieScript = AuthoredSortieScript(
        contractId = "act1_d_quarry",
        beats = listOf(
            // Beat 0 — PRE_SORTIE_BRIEFING — Bay 2 War Room
            AuthoredBeatTemplate(
                id = "op1d_b0_briefing",
                kind = StoryBeatKind.PRE_SORTIE_BRIEFING,
                title = "WAR ROOM // RIMLINE CLINIC DEFENSE",
                locationBanner = "BAY 2 WAR ROOM · 13:10",
                stillKey = StoryStillKey.WAR_ROOM,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.VID_FEED,
                allowWingmanCallouts = false,
                narration = { _, _ ->
                    "The Rimline Compact didn't send a corporate work order—they sent a handwritten radio slip transcribed onto scrap paper by Priya. The ink is faint. Gunther holds it between two fingers like something fragile he can't afford to drop.\n\nDoc is standing closer to the map table than usual. His tin mug is empty, and there's no joke in his face."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "voss",
                            speakerName = "GUNTHER WEST",
                            roleLabel = "BROKER // BAY 2",
                            text = "Rimline pooled municipal scrip for this one. Pay's thin, but they're neighbors. A rival mercenary pair under Silt-2 dug into the basalt quarry steps right above Oakhaven's outer clinic housing. They've got infantry spotters holed up in the brick sorting shed next to the clinic wall. Flush them off the terrace—and keep shells off the clinic roof.",
                            accentHex = COLOR_VOSS
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_doc",
                            speakerName = "DOC",
                            roleLabel = "BAY MEDIC",
                            text = "That clinic's running twelve respirator beds off one dying diesel generator behind the east wall. You drop heavy ordnance on that sorting shed, the shockwave blows their windows in and kills the generator. Don't get cute.",
                            accentHex = COLOR_DOC
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "We'll keep it as clean as the terrace allows, Doc. We're not getting my squad killed to save plate glass.",
                            accentHex = COLOR_HALE
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_doc",
                            speakerName = "DOC",
                            roleLabel = "BAY MEDIC",
                            text = "(voice flat, looking straight at Rossi) There are kids with slag-lung behind that plate glass, John. Remember what we used to wear the uniform for?",
                            accentHex = COLOR_DOC
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "(jaw clenched, quiet) I remember plenty, Doc. Mount up.",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1d_b0_promise",
                            label = "\"We'll keep fire off the clinic wall, Doc. Even if it means eating a rougher angle.\"",
                            subtext = "Promise to protect the clinic · Doc +respect, Rossi grunts",
                            actionBadge = "PROMISE",
                            sfx = SfxEvent.UI_CLICK,
                            targetCompanionId = "cmp_doc",
                            companionRespectDelta = 5,
                            replySpeakerId = "cmp_doc",
                            replySpeakerName = "DOC",
                            replyRole = "BAY MEDIC",
                            replyText = "Hold to that. And take one of my spare stabilizer crates strapped to your rear rack—their supply truck never made it past K-Trust's checkpoint.",
                            replyAccentHex = COLOR_DOC,
                            narrativeOutcome = "Doc's eyes linger on you for a quiet second—not the joking bay drunk, just an old medic sizing up whether you mean what you say."
                        ),
                        StoryChoice(
                            id = "op1d_b0_realist",
                            label = "\"I'll avoid the clinic if I can, Doc. My first job is bringing our own people back alive.\"",
                            subtext = "Honest soldier's math · Rossi +respect, Doc's face hardens",
                            actionBadge = "REALIST",
                            sfx = SfxEvent.UI_CLICK,
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Straight answer. That's all I ask.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Doc doesn't argue—just turns his back on the table and walks silently toward his med-bay."
                        )
                    )
                }
            ),

            // Beat 1 — INSERTION — The Basalt Steps
            AuthoredBeatTemplate(
                id = "op1d_b1_insertion",
                kind = StoryBeatKind.INSERTION,
                title = "OPEN PIT STEP // CLINIC SHADOW",
                locationBanner = "SECTOR 04D — BASALT TERRACE · 14:05",
                stillKey = StoryStillKey.ENV_ACT1_FRONT,
                cameraAngle = CameraAngle.COCKPIT_POV,
                commsMode = CommsChannelMode.VOSS_PATCHED,
                narration = { _, _ ->
                    "The quarry terraces rise like broken gray teeth under a low, bruised sky. Below the third step, the Rimline clinic sits tucked against the windbreak—two long cinderblock barracks with faded red crosses painted over flaking whitewash. Plastic sheeting is taped over three already-cracked windows. Out back, a rusted diesel generator coughs thin blue smoke into the cold air.\n\nForty meters uphill sits the brick sorting shed—a low human-scale building with narrow steel casement windows. No mech could ever fit through its doors, and you don't need sensors to know there are riflemen and drone spools crouched behind that dark glass."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Two rival frames anchored on the upper basalt step—Silt-2 and a heavy escort. And yeah, three heat blooms inside the sorting shed windows. Remember: mechs can't enter that shed, and the clinic's east wall is thirty meters downwind.",
                            accentHex = COLOR_PRIYA
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_kestrel",
                            speakerName = "TIG-09",
                            roleLabel = "SCOUT // FLANKER",
                            text = "Ugly terrain. No cover on the climb unless we hug the quarry wall.",
                            accentHex = COLOR_VEX
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1d_b1_drawfire",
                            label = "Hug the sheer basalt wall to draw their sightlines away from the clinic entirely.",
                            subtext = "Pull the fight uphill · Takes more chip fire, protects the clinic",
                            actionBadge = "DRAW FIRE",
                            sfx = SfxEvent.UI_CLICK,
                            hullDelta = -6,
                            enemyProgressDelta = 12,
                            methodTags = listOf("PROTECTIVE", "CLEAN"),
                            targetCompanionId = "cmp_doc",
                            companionRespectDelta = 3,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Copy. Pulling the firing arc north—keep your shields high.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Your steel boots grind up the loose basalt scree, deliberately putting your own chassis between the upper terrace and the whitewashed roofs below."
                        ),
                        StoryChoice(
                            id = "op1d_b1_haulroad",
                            label = "Advance straight up the main haul road and force Silt-2 to trade shots immediately.",
                            subtext = "Fast direct push · Lower initial heat, closer to the buildings",
                            actionBadge = "HAUL ROAD",
                            sfx = SfxEvent.COMMS_CHIRP,
                            enemyProgressDelta = 14,
                            methodTags = listOf("FAST", "BOLD"),
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Moving fast—stay clear of those taped clinic windows!",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "Gravel sprays from your ankles as your lance pushes straight up the center grade."
                        )
                    )
                }
            ),

            // Beat 2 — CONTACT — The Sorting Shed Windows
            AuthoredBeatTemplate(
                id = "op1d_b2_sortingshed",
                kind = StoryBeatKind.CONTACT,
                title = "SORTING SHED // TETHER NEST",
                locationBanner = "BASALT TERRACE — STEP 2 · 14:09",
                stillKey = StoryStillKey.ACTION_ASSAULT,
                cameraAngle = CameraAngle.OVER_SHOULDER,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "Three fiber-optic drones dart out of the sorting shed's narrow windows simultaneously, skimming waist-high over the gravel like angry hornets while Silt-2's sniper-rigged frame opens up from the upper rock shelf. A high-velocity round screams off your left shoulder bevel, filling your helmet with a metallic ring that makes your teeth ache.\n\nDown below, you catch a glimpse of a nurse in a gray coat pulling a curtain shut across one of the clinic's taped windows."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Sorting shed's painting our ankles! Either we chew that roofline down right now or we eat drones all the way up the steps!",
                            accentHex = COLOR_HALE
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Careful—heavy high-explosive on that shed will blow the clinic's east windows and shake their generator right off its mounts!",
                            accentHex = COLOR_PRIYA
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1d_b2_surgical",
                            label = "Hold heavy ordnance—use surgical point-defense and smoke to blind the windows while eating their return fire.",
                            subtext = "Protect the clinic at personal cost · Heavy hull damage, sets 1d_protected_clinic",
                            actionBadge = "SURGICAL",
                            sfx = SfxEvent.PD_TRACER,
                            setsFlags = setOf("1d_protected_clinic"),
                            hullDelta = -14,
                            heatDelta = 12,
                            ammoDelta = -3,
                            enemyProgressDelta = 16,
                            methodTags = listOf("PROTECTIVE", "CLEAN"),
                            pilotScoreDelta = 4,
                            targetCompanionId = "cmp_doc",
                            companionRespectDelta = 8,
                            replySpeakerId = "cmp_priya",
                            replySpeakerName = "STATIC-4",
                            replyRole = "EW // COMMS",
                            replyText = "Clinic generator's still humming! You ate two hard hits for that—watch your left armor!",
                            replyAccentHex = COLOR_PRIYA,
                            narrativeOutcome = "You swallow the recoil as a drone clips your knee guard, flooding the brick sill with tight point-defense bursts and phosphor smoke until the infantrymen choke out the back door into the quarry ditch. The clinic's whitewashed wall stays untouched."
                        ),
                        StoryChoice(
                            id = "op1d_b2_shellshed",
                            label = "Drop a heavy autocannon salvo straight through the sorting shed roofline to end the nest now.",
                            subtext = "Fast & safe for your hull · Shockwave shatters clinic glass & kills their generator · Sets 1d_shelled_shed_hard",
                            actionBadge = "SHELL SHED",
                            sfx = SfxEvent.SIEGE_SHELL,
                            setsFlags = setOf("1d_shelled_shed_hard"),
                            hullDelta = -3,
                            heatDelta = 14,
                            ammoDelta = -3,
                            enemyProgressDelta = 22,
                            methodTags = listOf("RUTHLESS", "COLLATERAL", "FAST"),
                            targetCompanionId = "cmp_doc",
                            companionRespectDelta = -8,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "...Damn. The clinic's east windows just blew in. Generator smoke stopped.",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "The sorting shed's tin roof folds inward in a roar of red dust and brick. Thirty meters downhill, the thin blue puff from the clinic's diesel generator coughs once and dies into awful silence."
                        )
                    )
                }
            ),

            // Beat 3 — COMMS_EXCHANGE — Silt-2 on the Terrace
            AuthoredBeatTemplate(
                id = "op1d_b3_silt2",
                kind = StoryBeatKind.COMMS_EXCHANGE,
                title = "OPEN BAND // SILT-2",
                locationBanner = "BASALT TERRACE — STEP 3 · 14:13",
                stillKey = StoryStillKey.COCKPIT_RIMLINE,
                cameraAngle = CameraAngle.REVERSE_INTERCEPT,
                commsMode = CommsChannelMode.OPEN_PROXIMITY,
                narration = { _, _ ->
                    "Up on the third basalt step, Silt-2's narrow-shouldered sniper frame crouches behind a quarry crusher, barrel glowing dull orange from rapid fire. Her escort—a battered industrial loader fitted with twin rocket pods—steps out to screen her flank.\n\nYour open channel clicks alive. Silt-2 doesn't sound angry; she sounds flat, hollowed out, like someone reading off a grocery list."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "rival",
                            speakerName = "SILT-2",
                            roleLabel = "MERCENARY // HANA KESTREL",
                            text = "Bay 2? Didn't know Rimline still had enough scrip to hire West. Look, we don't care about the clinic. K-Trust paid us to hold this quarry step until their survey team locks the water table. Back down the hill and nobody dies for municipal coupons.",
                            accentHex = COLOR_ENEMY,
                            isEnemy = true
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "K-Trust again. They're trying to squeeze Oakhaven's water rights too.",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1d_b3_standfirm",
                            label = "\"Pack your rig and get off the terrace, Silt-2. We're not leaving Oakhaven dry.\"",
                            subtext = "Stand firm · Clean resolve",
                            actionBadge = "STAND FIRM",
                            sfx = SfxEvent.COMMS_CHIRP,
                            enemyProgressDelta = 14,
                            methodTags = listOf("PROTECTIVE", "BOLD"),
                            pilotScoreDelta = 3,
                            replySpeakerId = "rival",
                            replySpeakerName = "SILT-2",
                            replyRole = "MERCENARY // HANA KESTREL",
                            replyText = "Suit yourself. My broker doesn't pay for charity either.",
                            replyAccentHex = COLOR_ENEMY,
                            narrativeOutcome = "Her long-barreled rifle snaps up in a flash of amber muzzle light as you surge forward into the basalt cover."
                        ),
                        StoryChoice(
                            id = "op1d_b3_strike",
                            label = "Say nothing—let Teague flank the crusher while you hammer her escort's rocket pods.",
                            subtext = "Cold tactical execution · Fast pressure",
                            actionBadge = "STRIKE",
                            sfx = SfxEvent.ROCKET,
                            heatDelta = 12,
                            ammoDelta = -3,
                            enemyProgressDelta = 18,
                            methodTags = listOf("FAST", "BOLD"),
                            targetCompanionId = "cmp_kestrel",
                            companionRespectDelta = 3,
                            replySpeakerId = "cmp_kestrel",
                            replySpeakerName = "TIG-09",
                            replyRole = "SCOUT // FLANKER",
                            replyText = "Escort's pods are cooking off—he's dropping!",
                            replyAccentHex = COLOR_VEX,
                            narrativeOutcome = "A sharp burst detonates the loader's right rocket rack in a blinding orange blossom, forcing Silt-2 to scramble backward off her firing perch."
                        )
                    )
                }
            ),

            // Beat 4 — ESCALATION — High-Ground Duel
            AuthoredBeatTemplate(
                id = "op1d_b4_duel",
                kind = StoryBeatKind.ESCALATION,
                title = "CRUSHER RIDGE // SNIPER DUEL",
                locationBanner = "BASALT TERRACE — UPPER SHELF · 14:17",
                stillKey = StoryStillKey.ACTION_SCOUT,
                cameraAngle = CameraAngle.OVER_SHOULDER,
                commsMode = CommsChannelMode.VOSS_PATCHED,
                narration = { _, _ ->
                    "Without her escort, Silt-2 fights with cold, desperate precision—bounding backward across loose stone blocks, firing snapshots that chip fist-sized craters out of the rock right beside your visor. Sweat stings the corner of your eye. Your cockpit temperature gauge climbs into the yellow band, radiating dry oven heat against your shins."
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_priya",
                            speakerName = "STATIC-4",
                            roleLabel = "EW // COMMS",
                            text = "Her left leg actuator's running hot—she's pushing too hard on loose shale. Pin her against the quarry rim and she's got nowhere to jump.",
                            accentHex = COLOR_PRIYA
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1d_b4_crowd",
                            label = "Push through the heat warning and crowd her into the quarry lip.",
                            subtext = "Aggressive close-in · High heat, fast disable",
                            actionBadge = "CROWD",
                            sfx = SfxEvent.SIEGE_SHELL,
                            hullDelta = -7,
                            heatDelta = 16,
                            ammoDelta = -2,
                            enemyProgressDelta = 18,
                            methodTags = listOf("BOLD", "FAST"),
                            pilotScoreDelta = 3,
                            replySpeakerId = "rival",
                            replySpeakerName = "SILT-2",
                            replyRole = "MERCENARY // HANA KESTREL",
                            replyText = "Damn—traction's gone!",
                            replyAccentHex = COLOR_ENEMY,
                            narrativeOutcome = "Loose basalt slides under her heels; her rifle strikes the rock wall and snaps cleanly at the receiver."
                        ),
                        StoryChoice(
                            id = "op1d_b4_crossfire",
                            label = "Coordinate a crossfire with Rossi to shear her weapon mount cleanly.",
                            subtext = "Disciplined lance work · Lower heat, Rossi approves",
                            actionBadge = "CROSSFIRE",
                            sfx = SfxEvent.PD_TRACER,
                            hullDelta = -4,
                            heatDelta = 8,
                            ammoDelta = -2,
                            enemyProgressDelta = 16,
                            methodTags = listOf("CLEAN"),
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 4,
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Weapon's off her shoulder. She's done.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "Twin bursts walk across the crusher iron and rip her long barrel clean off its gimbal."
                        )
                    )
                }
            ),

            // Beat 5 — AFTERMATH — The Silent Terrace
            AuthoredBeatTemplate(
                id = "op1d_b5_aftermath",
                kind = StoryBeatKind.AFTERMATH,
                title = "TERRACE SECURED // CLINIC GATE",
                locationBanner = "OAKHAVEN OUTER CLINIC · 14:26",
                stillKey = StoryStillKey.ENV_ACT1_SQUAD,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.VOSS_PATCHED,
                narration = { _, flags ->
                    val base = "Silt-2 drops her empty arms, pops a white flare, and limps her smoking frame down the north service cut without looking back. Quiet settles over the quarry steps—broken only by the dry clatter of loose shale and the wind rattling plastic sheeting down at the clinic."
                    val clinicStatus = if ("1d_protected_clinic" in flags) {
                        "Below the steps, the clinic's old diesel generator still coughs its steady blue rhythm. Two orderlies step cautiously onto the concrete stoop, squinting up at your scorched steel frame through the gray drizzle."
                    } else {
                        "Below the steps, broken glass glitters in the mud outside the clinic's east wall. Two orderlies are already hauling hand-crank battery packs out of a rusted van, not even looking up at your lance."
                    }
                    "$base\n\n$clinicStatus"
                },
                dialogueLines = { _, _ ->
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "Terrace is clear. Rimline's scrip just hit Gunther's board.",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1d_b5_supplies",
                            label = "Drop Bay 2's spare medical stabilizer crate beside the clinic stoop before extracting.",
                            subtext = "Leave emergency supplies · Sets 1d_left_med_crates, Doc deeply notices (feeds Bad Math)",
                            actionBadge = "LEAVE SUPPLIES",
                            sfx = SfxEvent.UI_CLICK,
                            setsFlags = setOf("1d_left_med_crates"),
                            methodTags = listOf("PROTECTIVE"),
                            targetCompanionId = "cmp_doc",
                            companionRespectDelta = 5,
                            replySpeakerId = "cmp_doc",
                            replySpeakerName = "DOC",
                            replyRole = "BAY MEDIC",
                            replyText = "(over Bay 2 relay, quiet) Saw your rear rack release on the vid feed. ...Good on you, kid.",
                            replyAccentHex = COLOR_DOC,
                            narrativeOutcome = "You kneel your thirty-ton frame slowly in the mud so the shock doesn't rattle their walls, unclamp the olive-drab med crate beside the concrete steps, and rise back into the mist."
                        ),
                        StoryChoice(
                            id = "op1d_b5_depart",
                            label = "Signal the orderlies that the quarry is clear and march straight back to Bay 2.",
                            subtext = "Clean, professional departure",
                            actionBadge = "DEPART",
                            sfx = SfxEvent.UI_CLICK,
                            heatDelta = -12,
                            methodTags = listOf("CLEAN"),
                            replySpeakerId = "cmp_hale",
                            replySpeakerName = "ROSSI-02",
                            replyRole = "ASSAULT // NCO",
                            replyText = "Let's move. We've got repairs waiting.",
                            replyAccentHex = COLOR_HALE,
                            narrativeOutcome = "You flash your external work lamps twice and turn back toward the Sinks road."
                        )
                    )
                }
            ),

            // Beat 6 — POST_SORTIE_SCENE — Med-Bay & Mess Hall (Doc & Rossi)
            AuthoredBeatTemplate(
                id = "op1d_b6_medbay",
                kind = StoryBeatKind.POST_SORTIE_SCENE,
                title = "MED-BAY // SMOKE & ANTISEPTIC",
                locationBanner = "BAY 2 MED-BAY · 17:40",
                stillKey = StoryStillKey.HANGAR_BAY,
                cameraAngle = CameraAngle.WIDE_APPROACH,
                commsMode = CommsChannelMode.VID_FEED,
                allowWingmanCallouts = false,
                narration = { _, _ ->
                    "Bay 2's med-bay smells sharply of bleach, isopropyl alcohol, and the cold cigarette smoke permanently baked into Doc's wool coat. The faded F.A.M.E. lettering on the right side of his neck peeks out above his unbuttoned collar as he leans over a steel sink, scrubbing gray grease off his knuckles.\n\nRossi is leaning against the corridor doorframe just outside, arms folded, watching the concrete floor. Neither of them looks relaxed."
                },
                dialogueLines = { _, flags ->
                    val docOpening = if ("1d_protected_clinic" in flags) {
                        "Saw the vid feed from Oakhaven. You ate two nasty hits to keep your shells off that east wall. Most guys out here would've flattened the shed and gone home for dinner. Sit down—let me look at those bruised ribs before I start thinking you're actually decent."
                    } else {
                        "(voice dead quiet, zero humor) Saw the vid feed from Oakhaven. East windows blew in. Generator died. They had twelve slag-lung beds running off that box."
                    }
                    val haleReply = if ("1d_shelled_shed_hard" in flags) {
                        "Back off, Damien. There were three tethered spools in those windows. They made the call that brought the lance home intact."
                    } else {
                        "You did good work on the steps, kid. Just don't make a habit of catching drones with your own knee joints."
                    }
                    listOf(
                        StorySpeakerLine(
                            speakerId = "cmp_doc",
                            speakerName = "DOC",
                            roleLabel = "BAY MEDIC",
                            text = docOpening,
                            accentHex = COLOR_DOC
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = haleReply,
                            accentHex = COLOR_HALE
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_doc",
                            speakerName = "DOC",
                            roleLabel = "BAY MEDIC",
                            text = "(glancing at Rossi, half-bitter, half-tired) Always the same math with you, John. Keep the squad breathing, let the Rim rot. Funny how we both ended up in the same leaking hangar anyway.",
                            accentHex = COLOR_DOC
                        ),
                        StorySpeakerLine(
                            speakerId = "cmp_hale",
                            speakerName = "ROSSI-02",
                            roleLabel = "ASSAULT // NCO",
                            text = "(softly, no anger left) Because nobody else would take either of us, Doc.",
                            accentHex = COLOR_HALE
                        )
                    )
                },
                choices = { _, _ ->
                    listOf(
                        StoryChoice(
                            id = "op1d_b6_kestrelridge",
                            label = "\"What actually happened at Kestrel Ridge? You two talk like you're still fighting it.\"",
                            subtext = "Ask about their shared past · Doc & Rossi quiet mutual respect",
                            actionBadge = "ASK",
                            sfx = SfxEvent.UI_CLICK,
                            targetCompanionId = "cmp_doc",
                            companionRespectDelta = 4,
                            pilotScoreDelta = 2,
                            replySpeakerId = "cmp_doc",
                            replySpeakerName = "DOC",
                            replyRole = "BAY MEDIC",
                            replyText = "(tapping an unlit cigarette against his thumb) Command told us to hold a rail berm with no relief. John kept sixteen guys alive who should've died by midnight. I patched up the ones who made it—and buried the ones who didn't. We don't have to like each other to know who's still standing when the lights go out.",
                            replyAccentHex = COLOR_DOC,
                            narrativeOutcome = "Rossi doesn't add a word—just gives Doc one slow, tired nod from the doorway and heads back toward the armory."
                        ),
                        StoryChoice(
                            id = "op1d_b6_moveon",
                            label = "\"Patch me up, Doc. Tomorrow's another sortie.\"",
                            subtext = "Keep moving · Grounded, weary",
                            actionBadge = "MOVE ON",
                            sfx = SfxEvent.UI_CLICK,
                            targetCompanionId = "cmp_hale",
                            companionRespectDelta = 3,
                            replySpeakerId = "cmp_doc",
                            replySpeakerName = "DOC",
                            replyRole = "BAY MEDIC",
                            replyText = "(a dry, crooked smirk returning) Fair enough. Hold still—this tape pulls like hell on hair.",
                            replyAccentHex = COLOR_DOC,
                            narrativeOutcome = "He slaps a cold gauze pad across your shoulder, slides a battered pack of cigarettes into his breast pocket, and gestures toward the mess hall where someone's finally got the soup pot boiling."
                        )
                    )
                }
            )
        )
    )
}
