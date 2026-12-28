package com.example.simulation

import com.example.audio.SfxEvent
import com.example.domain.Act1StoryScripts
import com.example.domain.BossSubsystemState
import com.example.domain.CampaignLedger
import com.example.domain.CatalogData
import com.example.domain.ClueRecord
import com.example.domain.CommsChannelMode
import com.example.domain.Companion
import com.example.domain.CompanionPersonality
import com.example.domain.CompanyClient
import com.example.domain.CompanyStandingTier
import com.example.domain.AvatarTrait
import com.example.domain.Contract
import com.example.domain.DerivedMechStats
import com.example.domain.DifficultyLevel
import com.example.domain.InvoiceLine
import com.example.domain.MechClass
import com.example.domain.Origin
import com.example.domain.PilotAppearance
import com.example.domain.SortieStoryState
import com.example.domain.StakesMode
import com.example.domain.StoryBeat
import com.example.domain.StoryBeatKind
import com.example.domain.StoryChoice
import com.example.domain.StorySpeakerLine
import com.example.domain.AutonomousWingmanCallout
import com.example.domain.CameraAngle
import com.example.domain.WarRoomDebriefState
import com.example.ui.components.StoryStillKey
import com.example.ui.components.actEnvStillKey
import com.example.ui.components.cockpitBrandStillKey
import kotlin.math.roundToInt

/**
 * Core engine for the illustrated choice-driven tactical fiction loop.
 * - Matches stills to player chassis & action choices while Custom Build Telemetry Plate renders exact loadout.
 * - Wingmen act autonomously each beat based on CompanionPersonality + hidden bond with the player.
 * - Named rival comms draw from a deep non-repeating script bank keyed by Act & usedDialogueBeatIds.
 * - Every decision tags sortie methods (CLEAN, RUTHLESS, PROTECTIVE, COLLATERAL, BOLD, FAST, LOYAL)
 *   which shape commissioning company standing and War Room debriefs.
 */
object SortieStoryEngine {

    private data class RivalExchangeTemplate(
        val id: String,
        val act: Int,
        val rivalKey: String, // "ASHHOUND", "CROW-5", "WELD-0", "ANY"
        val title: String,
        val narration: String,
        val lines: (callsign: String, rankWord: String, contract: Contract) -> List<StorySpeakerLine>,
        val choices: (callsign: String, rankWord: String, rivalCallsign: String) -> List<StoryChoice>
    )

    private val rivalExchangeBank: List<RivalExchangeTemplate> = listOf(
        RivalExchangeTemplate(
            id = "rv_ash_1a", act = 1, rivalKey = "ASHHOUND",
            title = "OPEN BAND // ASHHOUND",
            narration = "Your comm panel crackles with an unencrypted bleed. Across the rain-slicked viaduct piers, a soot-black Assault walker pauses behind broken rebar, radiator vents hissing white steam.",
            lines = { cs, rank, _ ->
                listOf(
                    StorySpeakerLine("ashhound", "ASHHOUND", "RIVAL // KAEL ROURKE", "You're flying Gunther's olive-drab tin, aren't you, $rank? I know the weld pattern on that chest plate. His last driver left half a boot under Sector 04.", 0xFFB84537, true),
                    StorySpeakerLine("voss", "GUNTHER WEST", "BROKER // OPS", "$cs, mute that band. Rourke talks because he's out of good rifles.", 0xFFD69A3A),
                    StorySpeakerLine("ashhound", "ASHHOUND", "RIVAL // KAEL ROURKE", "Rifles? Fine. You angle your knees too sharp for a fresh lease. Ask your Broker why he keeps feeding new drivers into the same viaduct every autumn.", 0xFFB84537, true)
                )
            },
            choices = { cs, _, rc ->
                listOf(
                    StoryChoice(
                        id = "rv_1a_push", label = "\"Keep talking, $rc. Makes your heat vents easier to read.\"",
                        subtext = "Aggressive burst down the viaduct lane · Faster kill, +Heat",
                        actionBadge = "PRESSURE", sfx = SfxEvent.AUTOCANNON,
                        heatDelta = 16, ammoDelta = -3, enemyProgressDelta = 28,
                        methodTags = listOf("BOLD", "FAST"),
                        replySpeakerId = "ashhound", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "Hah! Bite on the line, then. Let's see what your Broker paid for that barrel.",
                        replyAccentHex = 0xFFB84537,
                        narrativeOutcome = "Your tracers spark off concrete and catch $rc's left shoulder housing before he slips sideways into cordite fog.",
                        pilotScoreDelta = 3
                    ),
                    StoryChoice(
                        id = "rv_1a_probe", label = "\"What happened to his last driver? Speak plain.\"",
                        subtext = "Hold fire for two seconds to listen · Risk glancing hit",
                        actionBadge = "INTERROGATE", sfx = SfxEvent.COMMS_CHIRP,
                        hullDelta = -10, enemyProgressDelta = 14,
                        methodTags = listOf("HESITANT"),
                        replySpeakerId = "ashhound", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "Same thing that happens to everyone who drops past Sector 11 without checking the exit math! Catch!",
                        replyAccentHex = 0xFFB84537,
                        narrativeOutcome = "His warning cuts short behind a three-round AP burst that scars your side skirt. Gunther goes dead quiet on ops.",
                        vossSuspicionDelta = 8, vossTrustDelta = -3
                    ),
                    StoryChoice(
                        id = "rv_1a_mercy", label = "\"Punch out and walk. My invoice doesn't require a body.\"",
                        subtext = "Disciplined warning shot · Saves hull & ammo",
                        actionBadge = "PARLEY", sfx = SfxEvent.HIT_CLANG,
                        ammoDelta = -1, enemyProgressDelta = 22,
                        methodTags = listOf("CLEAN", "PROTECTIVE"),
                        replySpeakerId = "ashhound", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "...Huh. Not many Brokers raise polite killers. Remember my voice, $cs. We'll meet again when the sky turns red.",
                        replyAccentHex = 0xFFD69A3A,
                        narrativeOutcome = "$rc fires a smoke canister across the wet asphalt and backs away into the fog—leaving his damaged spotter mast for your claim.",
                        pilotScoreDelta = 4, vossTrustDelta = 2
                    )
                )
            }
        ),
        RivalExchangeTemplate(
            id = "rv_rivet_1b", act = 1, rivalKey = "ANY",
            title = "STATIC BLEED // YARD STANDOFF",
            narration = "Rusted freight containers groan in the wind as enemy rotary rounds chew sparks across your kneecaps. A strained, young voice pops onto the local distress band.",
            lines = { cs, _, c ->
                listOf(
                    StorySpeakerLine("rival", c.rivalCallsign, "HOSTILE // ${c.rivalName.uppercase()}", "My knee pin just sheared! Wait—wait, stop bracketing! I'm not even holding the damn salvage claim, I just owe K-Trust two months' diesel!", 0xFFB84537, true),
                    StorySpeakerLine("voss", "GUNTHER WEST", "BROKER // OPS", "Don't get soft, $cs. Desperate rigs still pack live rockets.", 0xFFD69A3A)
                )
            },
            choices = { _, _, rc ->
                listOf(
                    StoryChoice(
                        id = "rv_1b_disable", label = "Shoot the weapon mount, leave the cockpit intact.",
                        subtext = "Precision shot · Clean method, modest ammo",
                        actionBadge = "SURGICAL", sfx = SfxEvent.AUTOCANNON,
                        ammoDelta = -2, heatDelta = 10, enemyProgressDelta = 26,
                        methodTags = listOf("CLEAN", "PROTECTIVE"),
                        replySpeakerId = "rival", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "Oh—Christ. Dropping weapons. Chute safety's armed. Thank you... seriously.",
                        replyAccentHex = 0xFF7DA36B,
                        narrativeOutcome = "Your round shears the rival's feed chute cleanly. Sparks shower mud, then the canopy latches pop with a hiss of white air.",
                        pilotScoreDelta = 4, vossTrustDelta = 3
                    ),
                    StoryChoice(
                        id = "rv_1b_finish", label = "Finish the center torso before he finds a trigger.",
                        subtext = "Fast decisive kill · Brutal method",
                        actionBadge = "EXECUTE", sfx = SfxEvent.EXPLOSION,
                        ammoDelta = -3, heatDelta = 14, enemyProgressDelta = 34,
                        methodTags = listOf("RUTHLESS", "FAST"),
                        replySpeakerId = "voss", replySpeakerName = "GUNTHER WEST", replyRole = "BROKER // OPS",
                        replyText = "...Clean telemetry. Not romantic, just how you live to spend the check.",
                        replyAccentHex = 0xFFD69A3A,
                        narrativeOutcome = "The diesel pack catches and splits the hull open against a boxcar. The yard goes dead silent except for falling soot.",
                        pilotScoreDelta = 2
                    ),
                    StoryChoice(
                        id = "rv_1b_extort", label = "Demand his client's drop codes before you let him bail.",
                        subtext = "Bold squeeze · Gains intel, risks counter-fire",
                        actionBadge = "SQUEEZE", sfx = SfxEvent.COMMS_CHIRP,
                        hullDelta = -6, enemyProgressDelta = 24,
                        methodTags = listOf("BOLD"),
                        replySpeakerId = "rival", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "Fine—take the damn relay key! Tell your Broker K-Trust is moving extra crates south of Sector 11!",
                        replyAccentHex = 0xFFD69A3A,
                        narrativeOutcome = "A wild rocket skims your shoulder plate before his transmitter dumps an encrypted burst straight into your drive.",
                        vossSuspicionDelta = 6, pilotScoreDelta = 3
                    )
                )
            }
        ),
        RivalExchangeTemplate(
            id = "rv_ash_1f", act = 1, rivalKey = "ASHHOUND",
            title = "SWITCHYARD FREQUENCY // ROUND TWO",
            narration = "Lightning cracks across the steel signal gantries. The same burn-scarred voice cuts through rain hiss—closer now, dead ahead behind the switchbox mast.",
            lines = { cs, _, _ ->
                listOf(
                    StorySpeakerLine("ashhound", "ASHHOUND", "RIVAL // KAEL ROURKE", "Good, you survived the scrap basins. Now look at the mast behind me, $cs. Notice whose telemetry dish is bolted halfway up that steel?", 0xFFB84537, true),
                    StorySpeakerLine("ashhound", "ASHHOUND", "RIVAL // KAEL ROURKE", "It isn't Ironway's. Helios and K-Trust have been scraping YOUR reactor curves straight off the relay for six months.", 0xFFB84537, true),
                    StorySpeakerLine("voss", "GUNTHER WEST", "BROKER // OPS", "Priya's been trying to prove that wiretap for weeks. Take the mast intact, $cs—don't hand them an excuse to wipe the buffer.", 0xFFD69A3A)
                )
            },
            choices = { _, _, rc ->
                listOf(
                    StoryChoice(
                        id = "rv_1f_copy", label = "Sweep the dish feed before firing.",
                        subtext = "Capture encrypted leak · Take glancing fire",
                        actionBadge = "SIPHON", sfx = SfxEvent.COMMS_CHIRP,
                        hullDelta = -12, enemyProgressDelta = 22,
                        methodTags = listOf("BOLD", "CLEAN"),
                        replySpeakerId = "ashhound", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "Smart. Read it in the hangar with the door locked.",
                        replyAccentHex = 0xFFD69A3A,
                        narrativeOutcome = "Your receiver drinks half a gigabyte of raw handshake packets before Rourke pops flares and falls back past the concrete wall.",
                        vossSuspicionDelta = 12, vossTrustDelta = -3, pilotScoreDelta = 4
                    ),
                    StoryChoice(
                        id = "rv_1f_storm", label = "Break the switchhouse wall and bury his sightline.",
                        subtext = "Heavy demolition push · Collateral damage",
                        actionBadge = "DEMOLISH", sfx = SfxEvent.SIEGE_SHELL,
                        heatDelta = 18, ammoDelta = -3, enemyProgressDelta = 34,
                        methodTags = listOf("COLLATERAL", "RUTHLESS"),
                        replySpeakerId = "ashhound", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "Ha! Brutal answer. Fits Gunther's leash better than I thought!",
                        replyAccentHex = 0xFFB84537,
                        narrativeOutcome = "Rebar and wet brick avalanche across the rail bed. The dish survives crooked, smoking, but $rc breaks off into the ash.",
                        pilotScoreDelta = 2
                    )
                )
            }
        ),
        RivalExchangeTemplate(
            id = "rv_crow_2a", act = 2, rivalKey = "CROW-5",
            title = "TENEMENT CHANNEL // CROW-5",
            narration = "Laundry lines flap beside shattered balcony concrete. A slender black-painted Scout perches on a parking garage lip, fiber cables glinting like wet spider silk down into the basement below.",
            lines = { cs, _, _ ->
                listOf(
                    StorySpeakerLine("crow", "CROW-5", "RIVAL // SERA VANCE", "Don't swing that cannon into Block 4, $cs. Three families from the east sink are sleeping under the boiler slab.", 0xFFB84537, true),
                    StorySpeakerLine("crow", "CROW-5", "RIVAL // SERA VANCE", "I'm only here because your Broker bought the water rights off the landlord. Still think you're the good guy?", 0xFFB84537, true)
                )
            },
            choices = { _, _, rc ->
                listOf(
                    StoryChoice(
                        id = "rv_2a_flush", label = "Cut the fiber lines with precision—spare the slab.",
                        subtext = "Low damage to civilians · Harder fight, +Hull risk",
                        actionBadge = "PROTECT", sfx = SfxEvent.PD_TRACER,
                        hullDelta = -11, heatDelta = 12, enemyProgressDelta = 24,
                        methodTags = listOf("PROTECTIVE", "CLEAN"),
                        replySpeakerId = "crow", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "...Damn. Maybe you actually check your backstop. Pulling drones back—round's yours.",
                        replyAccentHex = 0xFF7DA36B,
                        narrativeOutcome = "Point-defense tracers slice three spool cables mid-air. The concrete basement stays whole as $rc backs off the roof lip.",
                        pilotScoreDelta = 5, vossTrustDelta = 4
                    ),
                    StoryChoice(
                        id = "rv_2a_level", label = "Put a shell straight through the drone nest wall.",
                        subtext = "Instant clear · Heavy civilian collateral",
                        actionBadge = "BREACH", sfx = SfxEvent.SIEGE_SHELL,
                        ammoDelta = -3, heatDelta = 14, enemyProgressDelta = 38,
                        methodTags = listOf("COLLATERAL", "RUTHLESS", "FAST"),
                        replySpeakerId = "crow", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "You bastard—! I'm putting your callsign on every Rimline board tonight!",
                        replyAccentHex = 0xFFB84537,
                        narrativeOutcome = "The corner facade peels away in blinding dust. Screams echo faintly beneath the roaring autocannon smoke.",
                        vossTrustDelta = -6, vossSuspicionDelta = 4
                    ),
                    StoryChoice(
                        id = "rv_2a_flank", label = "Ignore the blocks and duel $rc on the open asphalt.",
                        subtext = "High-risk duel · Bold reputation gain",
                        actionBadge = "DUEL", sfx = SfxEvent.PILE_SPIKE,
                        hullDelta = -8, heatDelta = 18, enemyProgressDelta = 30,
                        methodTags = listOf("BOLD", "PROTECTIVE"),
                        replySpeakerId = "crow", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "Finally, someone with spine! Try catching my legs before my drones peel your rear plate!",
                        replyAccentHex = 0xFFD69A3A,
                        narrativeOutcome = "Steel screeches against steel across wet puddles until $rc's ankle actuator sparks and she breaks east.",
                        pilotScoreDelta = 6
                    )
                )
            }
        ),
        RivalExchangeTemplate(
            id = "rv_weld_2e", act = 2, rivalKey = "WELD-0",
            title = "CRANE NET // WELD-0",
            narration = "A hulking quad-walker squats beneath rusted yellow hoist beams, its gun shields welded over with freight-car steel. The pilot's voice sounds tired enough to chew gravel.",
            lines = { cs, _, _ ->
                listOf(
                    StorySpeakerLine("weld", "WELD-0", "RIVAL // NIKO ORLOV", "Afternoon, $cs. Tell Ironway their freight spikes cracked half our ribs last winter. No hard feelings if I drop a mortar on your forehead, yeah?", 0xFFB84537, true),
                    StorySpeakerLine("voss", "GUNTHER WEST", "BROKER // OPS", "Orlov ran quarry artillery before the Sinks opened. Keep moving or stop wasting my steel.", 0xFFD69A3A)
                )
            },
            choices = { _, _, rc ->
                listOf(
                    StoryChoice(
                        id = "rv_2e_rush", label = "Sprint between gantry legs and close under his minimum arc.",
                        subtext = "High heat rush · Breaks his mortar advantage",
                        actionBadge = "RUSH", sfx = SfxEvent.ROCKET,
                        heatDelta = 22, hullDelta = -6, enemyProgressDelta = 34,
                        methodTags = listOf("BOLD", "FAST"),
                        replySpeakerId = "weld", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "Agh—inside my elevation limit! Clever dog. Okay, okay, tipping hats before I blow my smoke!",
                        replyAccentHex = 0xFFD69A3A,
                        narrativeOutcome = "Your salvo blows his mortar drum flat before he can depress the barrel. Thick orange smoke swallows the crane rails.",
                        pilotScoreDelta = 5
                    ),
                    StoryChoice(
                        id = "rv_2e_counter", label = "Trade disciplined cover-to-cover shots until his armor gives.",
                        subtext = "Steady attrition · Zero collateral",
                        actionBadge = "ATTRITION", sfx = SfxEvent.AUTOCANNON,
                        ammoDelta = -4, hullDelta = -9, enemyProgressDelta = 28,
                        methodTags = listOf("CLEAN", "DISCIPLINED"),
                        replySpeakerId = "weld", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "Textbook spacing. Your squad sergeant teach you that, or did you earn it the hard way?",
                        replyAccentHex = 0xFFD69A3A,
                        narrativeOutcome = "Concrete chips sting your ballistic glass while your AP bursts punch clean dents into Orlov's welded freight plates.",
                        pilotScoreDelta = 4, vossTrustDelta = 2
                    )
                )
            }
        ),
        RivalExchangeTemplate(
            id = "rv_ash_3f", act = 3, rivalKey = "ASHHOUND",
            title = "TURBINE VAULT // THE CORPORATE WRITE-OFF",
            narration = "Steam rolls off massive copper turbine rings twice the height of your walker. Ashhound stands framed against a cold spotlight beam, rifle lowered by half a degree—enough to make your hair stand up.",
            lines = { cs, _, _ ->
                listOf(
                    StorySpeakerLine("ashhound", "ASHHOUND", "RIVAL // KAEL ROURKE", "You made it into Vault 07. Impressive, $cs. Here's your bonus prize: Helios and K-Trust signed the containment write-off last Tuesday. They're locking private bays out of parts and letting Oakhaven eat the tremor.", 0xFFB84537, true),
                    StorySpeakerLine("voss", "GUNTHER WEST", "BROKER // OPS", "Rourke. If you're holding their dispatch cipher, drop it and walk. Otherwise shut up.", 0xFFD69A3A),
                    StorySpeakerLine("ashhound", "ASHHOUND", "RIVAL // KAEL ROURKE", "Your Broker's already burning his own reserve cash paying Oakhaven evacuation retainers, kid—and he's running out of steel. When Core 00 cycles, the syndicates won't leave an open shaft for freelancers.", 0xFFB84537, true)
                )
            },
            choices = { cs, _, rc ->
                listOf(
                    StoryChoice(
                        id = "rv_3f_confront", label = "\"Gunther. Tell me straight how thin Bay 2's reserves are.\"",
                        subtext = "Force the truth open mid-fight",
                        actionBadge = "CONFRONT", sfx = SfxEvent.COMMS_CHIRP,
                        hullDelta = -10, enemyProgressDelta = 26,
                        methodTags = listOf("BOLD"),
                        replySpeakerId = "voss", replySpeakerName = "GUNTHER WEST", replyRole = "BROKER // ENCRYPTED",
                        replyText = "...Thin enough that we don't have spare bolts to waste on speeches, $cs. Finish the hall. War Room. Later.",
                        replyAccentHex = 0xFFD69A3A,
                        narrativeOutcome = "His clipped silence confirms every number Rourke just named. Ashhound drops two thermal grenades and breaks through the east blast shutter.",
                        vossSuspicionDelta = 8, vossTrustDelta = 2, pilotScoreDelta = 5
                    ),
                    StoryChoice(
                        id = "rv_3f_shut", label = "\"Everyone bleeds for somebody, $rc. Raise your gun.\"",
                        subtext = "Cold professional push · Massive pressure",
                        actionBadge = "PRESS", sfx = SfxEvent.AUTOCANNON,
                        heatDelta = 18, ammoDelta = -3, enemyProgressDelta = 34,
                        methodTags = listOf("CLEAN", "RUTHLESS"),
                        replySpeakerId = "ashhound", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "Cold to the marrow. Good luck down in Core 00, $cs. You'll need it.",
                        replyAccentHex = 0xFFD69A3A,
                        narrativeOutcome = "Your volley blasts brass casings across the grated catwalk. Rourke eats two plates of damage and slides backward into the steam veil.",
                        vossTrustDelta = 5, pilotScoreDelta = 6
                    ),
                    StoryChoice(
                        id = "rv_3f_protect", label = "\"If Oakhaven's in danger, stop stalling and hand over the cipher.\"",
                        subtext = "Protect the rim · High risk gamble",
                        actionBadge = "NEGOTIATE", sfx = SfxEvent.COMMS_CHIRP,
                        hullDelta = -8, enemyProgressDelta = 28,
                        methodTags = listOf("PROTECTIVE", "LOYAL"),
                        replySpeakerId = "ashhound", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "...Fine. Take the key. I'm done dying for K-Trust while the crust opens under my boots.",
                        replyAccentHex = 0xFF7DA36B,
                        narrativeOutcome = "A canister skitters across steel toward your left toe. Rourke backs into the lift shadow and kills his transponder.",
                        vossTrustDelta = 4, vossSuspicionDelta = 8, pilotScoreDelta = 6
                    )
                )
            }
        ),
        RivalExchangeTemplate(
            id = "rv_generic_a", act = 2, rivalKey = "ANY",
            title = "BROKEN INTERCOM // MERC TRUCE?",
            narration = "An amber warning beacon strobes across wet steel ribs. Static clears into a clipped mercenary voice carrying a heavy border accent.",
            lines = { cs, _, c ->
                listOf(
                    StorySpeakerLine("rival", c.rivalCallsign, "HOSTILE // ${c.rivalName.uppercase()}", "Hold fire half a beat, $cs. Your company paid double to bury us here—mine paid half to stall you. We both know neither boardroom cares who climbs out.", 0xFFB84537, true),
                    StorySpeakerLine("voss", "GUNTHER WEST", "BROKER // OPS", "Don't bite on stall talk. Their flankers are moving while you stare at the console.", 0xFFD69A3A)
                )
            },
            choices = { cs, _, rc ->
                listOf(
                    StoryChoice(
                        id = "rv_ga_call", label = "Call their bluff and hammer the flanking lane.",
                        subtext = "Fast ambush break · +Heat",
                        actionBadge = "COUNTER", sfx = SfxEvent.AUTOCANNON,
                        heatDelta = 15, ammoDelta = -3, enemyProgressDelta = 32,
                        methodTags = listOf("BOLD", "FAST"),
                        replySpeakerId = "rival", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "Worth a shot! Damn eyes on that radar!",
                        replyAccentHex = 0xFFB84537,
                        narrativeOutcome = "Your blind burst clips a flanking Scout right as it rounds the concrete corner, spilling yellow coolant into the rain.",
                        pilotScoreDelta = 4
                    ),
                    StoryChoice(
                        id = "rv_ga_honor", label = "Offer clean withdrawal in exchange for the sector cache.",
                        subtext = "Low damage · Clean professional finish",
                        actionBadge = "OFFER", sfx = SfxEvent.COMMS_CHIRP,
                        enemyProgressDelta = 26,
                        methodTags = listOf("CLEAN", "PROTECTIVE"),
                        replySpeakerId = "rival", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "...Smart business. Dropping the lockbox now. Tell Bay 2 we never met.",
                        replyAccentHex = 0xFF7DA36B,
                        narrativeOutcome = "Heavy footsteps retreat beyond the ruined overpass. An intact supply crate blinks amber under the arc lamp.",
                        pilotScoreDelta = 4, vossTrustDelta = 2
                    )
                )
            }
        ),
        RivalExchangeTemplate(
            id = "rv_act4_echo", act = 4, rivalKey = "ANY",
            title = "FRACTURE STATIC // GHOST CHANNEL",
            narration = "Sulfur wind screams past the cracked visor glass. Automated sentry pings collide with an older voice—weary, almost human—bleeding out of the basalt fault line.",
            lines = { cs, _, c ->
                listOf(
                    StorySpeakerLine("rival", c.rivalCallsign, "HOSTILE // ${c.rivalName.uppercase()}", "Turn back, $cs. Every bolt below this shelf is shaking itself loose. K-Trust and Helios are jamming every private lift transponder on this ridge once Core 00 cycles.", 0xFFB84537, true),
                    StorySpeakerLine("voss", "GUNTHER WEST", "BROKER // OPS", "Priya's burning our reserve dish to hold the shaft open. Keep pushing, $cs—do the job we signed for.", 0xFFD69A3A)
                )
            },
            choices = { cs, _, rc ->
                listOf(
                    StoryChoice(
                        id = "rv_4e_steel", label = "\"We know the odds. Move or get dropped.\"",
                        subtext = "Unflinching push through heavy heat",
                        actionBadge = "BREACH", sfx = SfxEvent.ROCKET,
                        heatDelta = 20, ammoDelta = -3, enemyProgressDelta = 34,
                        methodTags = listOf("BOLD", "FAST"),
                        replySpeakerId = "rival", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "Crazy bastards... Alright. Seal's yours if you can survive it.",
                        replyAccentHex = 0xFFD69A3A,
                        narrativeOutcome = "Rockets tear open the ash veil as the enemy lance breaks sideways away from the blast doors.",
                        pilotScoreDelta = 5, vossTrustDelta = 2
                    ),
                    StoryChoice(
                        id = "rv_4e_care", label = "\"Take the ridge road out before the vault blows. I won't shoot your back.\"",
                        subtext = "Merciful pass · Protects crew morale",
                        actionBadge = "SPARE", sfx = SfxEvent.COMMS_CHIRP,
                        hullDelta = -6, enemyProgressDelta = 28,
                        methodTags = listOf("PROTECTIVE", "CLEAN"),
                        replySpeakerId = "rival", replySpeakerName = rc, replyRole = "HOSTILE",
                        replyText = "...May the ground hold under you, $cs. Leaving the north lane open.",
                        replyAccentHex = 0xFF7DA36B,
                        narrativeOutcome = "Silence descends along the canyon ridge as enemy beacons blink off one by one toward the surface.",
                        pilotScoreDelta = 6, vossTrustDelta = 3
                    )
                )
            }
        )
    )

    private val WEAPON_SFX: Set<SfxEvent> = setOf(
        SfxEvent.AUTOCANNON,
        SfxEvent.SIEGE_SHELL,
        SfxEvent.ROCKET,
        SfxEvent.PILE_SPIKE,
        SfxEvent.EXPLOSION,
        SfxEvent.PD_TRACER
    )

    fun startSortie(ledger: CampaignLedger, contract: Contract): SortieStoryState {
        val lo = ledger.loadoutsByClass[ledger.activeMechClass]
            ?: CatalogData.STARTER_LOADOUTS.getValue(ledger.activeMechClass)
        val stats: DerivedMechStats = CatalogData.deriveStats(lo)
        val maxAmmo = (stats.primary.ammoMax / 2).coerceAtLeast(10) + (stats.secondary.ammoMax / 2).coerceAtLeast(4)
        val authored = Act1StoryScripts.scriptFor(contract.id)
        val totalBeats = authored?.beats?.size ?: if (contract.hasBoss) 5 else 4
        val bossSubs = if (contract.hasBoss) {
            listOf(
                BossSubsystemState("RDR", "Radar Array", true, "Blinds artillery salvo lock-on"),
                BossSubsystemState("PDT", "Point-Defense", true, "Opens safe rocket & spike lane"),
                BossSubsystemState("CLG", "Cooling Vents", true, "Overheats Core for finishing blow")
            )
        } else emptyList()

        val initialFlags = ledger.storyFlags
        val built = buildBeat(
            contract = contract,
            ledger = ledger,
            stats = stats,
            beatIndex = 0,
            totalBeats = totalBeats,
            usedIds = ledger.usedDialogueBeatIds,
            bossSubs = bossSubs,
            hull = stats.maxHull,
            heat = 0,
            ammo = maxAmmo,
            maxAmmo = maxAmmo,
            enemyProgress = 0,
            enemiesDown = 0,
            crisisTriggered = false,
            activeFlags = initialFlags,
            recentActionKeys = emptyMap()
        )

        return SortieStoryState(
            contract = contract,
            beatIndex = 0,
            totalBeats = totalBeats,
            currentBeat = built.beat,
            hull = stats.maxHull,
            maxHull = stats.maxHull,
            heat = 0,
            heatCap = stats.heatCap,
            ammo = maxAmmo,
            maxAmmo = maxAmmo,
            enemyProgress = 0,
            enemiesDown = 0,
            dronesIntercepted = 0,
            isAuthoredScript = authored != null,
            bossSubsystems = bossSubs,
            defiantCallsigns = built.defiant,
            retreatedCallsigns = built.retreated,
            recentSquadActionKeys = built.recentActionKeys
        )
    }

    fun applyChoice(
        state: SortieStoryState,
        ledger: CampaignLedger,
        choice: StoryChoice,
        difficulty: DifficultyLevel = DifficultyLevel.STANDARD
    ): SortieStoryState {
        val lo = ledger.loadoutsByClass[ledger.activeMechClass]
            ?: CatalogData.STARTER_LOADOUTS.getValue(ledger.activeMechClass)
        val stats = CatalogData.deriveStats(lo)
        val isNonCombatBeat = state.currentBeat.kind.isNonCombatScene

        val wingmanHullDelta = if (isNonCombatBeat) 0 else state.currentBeat.wingmanActions.sumOf { it.hullDelta }
        val wingmanProgress = if (isNonCombatBeat) 0 else state.currentBeat.wingmanActions.sumOf { it.enemyPressureDelta }
        val wingmanMethods = if (isNonCombatBeat) emptyList() else state.currentBeat.wingmanActions.mapNotNull { it.bonusMethodTag }

        val rawHullDelta = choice.hullDelta + wingmanHullDelta
        val scaledHullDelta = if (!isNonCombatBeat && rawHullDelta < 0) {
            (rawHullDelta * difficulty.incomingDmgMult).roundToInt()
        } else rawHullDelta

        val nextHull = (state.hull + scaledHullDelta).coerceIn(0, state.maxHull)
        val nextHeat = (state.heat + choice.heatDelta).coerceIn(0, state.heatCap)
        val nextAmmo = (state.ammo + choice.ammoDelta).coerceIn(0, state.maxAmmo)
        val nextProgress = (state.enemyProgress + choice.enemyProgressDelta + wingmanProgress).coerceIn(0, 100)
        val nextMethods = (state.methodTags + choice.methodTags + wingmanMethods).distinct()
        val nextUsed = state.usedBeatIdsThisDrop + state.currentBeat.id
        val nextPendingFlags = state.pendingStoryFlags + choice.setsFlags
        val activeFlags = ledger.storyFlags + nextPendingFlags
        val nextFlash = if (!isNonCombatBeat || choice.sfx in WEAPON_SFX) state.actionFlash + 1 else state.actionFlash

        val attitudeEval = CrewAttitudeEngine.evaluateSortieChoice(
            ledger = ledger,
            company = state.contract.company,
            beatCommsMode = state.currentBeat.commsMode,
            patchedInIds = state.currentBeat.patchedInIds,
            beatPrivateWithIds = state.currentBeat.privateWithIds,
            choice = choice,
            beatKind = state.currentBeat.kind,
            beatSpeakerIds = state.currentBeat.dialogueLines.map { it.speakerId }.toSet()
        )
        val nextCompDeltas = state.pendingCompanionDeltas.toMutableMap()
        attitudeEval.companionDeltas.forEach { (cid, delta) ->
            nextCompDeltas[cid] = (nextCompDeltas[cid] ?: 0) + delta
        }
        val prevWingmanId = ledger.wingman?.id
        val projectedRoster = ledger.roster.map { cmp ->
            val d = nextCompDeltas[cmp.id] ?: 0
            if (d != 0) cmp.copy(respectScore = (cmp.respectScore + d).coerceIn(0, 100)) else cmp
        }
        val newWingman = projectedRoster
            .filter { it.alive && it.recruited && it.respectScore >= 48 }
            .maxByOrNull { it.respectScore }
        val wingmanNotice = if (newWingman != null && newWingman.id != prevWingmanId) {
            "NEW WINGMAN: ${newWingman.callsign}"
        } else null

        val nextBossSubs = if (choice.bossNodeToCrack != null) {
            state.bossSubsystems.map { sub ->
                if (sub.code == choice.bossNodeToCrack) sub.copy(intact = false) else sub
            }
        } else state.bossSubsystems

        val nextKills = state.enemiesDown + when {
            !isNonCombatBeat && choice.enemyProgressDelta >= 28 -> 1
            else -> 0
        }
        val nextDrones = state.dronesIntercepted + if (!isNonCombatBeat && ("CLEAN" in choice.methodTags || choice.actionBadge in listOf("COVER", "PROTECT", "PD SCREEN"))) 1 else 0

        val resolutionSpeaker = if (choice.replyText.isNotBlank() && choice.replySpeakerName != null) {
            StorySpeakerLine(
                speakerId = choice.replySpeakerId ?: "voss",
                speakerName = choice.replySpeakerName,
                roleLabel = choice.replyRole ?: "COMMS",
                text = choice.replyText,
                accentHex = choice.replyAccentHex,
                isEnemy = choice.replySpeakerId in listOf("ashhound", "crow", "weld", "rival", "aegis")
            )
        } else null

        // Check immediate eject / KIA
        if (choice.triggersEject || nextHull <= 0) {
            val isKia = !choice.triggersEject && ledger.mode != StakesMode.CONTRACTOR
            val autoEject = !choice.triggersEject && ledger.mode == StakesMode.CONTRACTOR
            return state.copy(
                hull = nextHull,
                heat = nextHeat,
                ammo = nextAmmo,
                enemyProgress = nextProgress,
                enemiesDown = nextKills,
                dronesIntercepted = nextDrones,
                methodTags = nextMethods + if (choice.triggersEject) listOf("ABORT") else emptyList(),
                usedBeatIdsThisDrop = nextUsed,
                pendingStoryFlags = nextPendingFlags,
                bossSubsystems = nextBossSubs,
                pendingCompanionDeltas = nextCompDeltas,
                trustDeltaAcc = state.trustDeltaAcc + choice.vossTrustDelta,
                suspicionDeltaAcc = state.suspicionDeltaAcc + choice.vossSuspicionDelta + attitudeEval.suspicionDelta,
                pilotScoreDeltaAcc = state.pilotScoreDeltaAcc + choice.pilotScoreDelta,
                lastResolutionLine = choice.narrativeOutcome,
                lastResolutionSpeaker = resolutionSpeaker,
                finished = true,
                victory = false,
                playerEjected = choice.triggersEject || autoEject,
                playerKia = isKia,
                actionFlash = nextFlash,
                recentReactions = attitudeEval.reactions,
                hackAlertLine = attitudeEval.hackAlertLine,
                wingmanChangedNotice = wingmanNotice
            )
        }

        val nextIdx = state.beatIndex + 1
        val reachedEnd = nextIdx >= state.totalBeats

        if (reachedEnd) {
            val clue = state.contract.clueId?.let { id ->
                if (ledger.cluesFound.none { it.id == id }) CatalogData.CLUES[id] else null
            }
            return state.copy(
                hull = nextHull,
                heat = nextHeat,
                ammo = nextAmmo,
                enemyProgress = nextProgress.coerceAtLeast(100),
                enemiesDown = (nextKills + 1).coerceAtLeast(2),
                dronesIntercepted = nextDrones + if (stats.pdRating >= 70) 2 else 1,
                methodTags = nextMethods.ifEmpty { listOf("CLEAN") },
                usedBeatIdsThisDrop = nextUsed,
                pendingStoryFlags = nextPendingFlags,
                bossSubsystems = nextBossSubs,
                pendingCompanionDeltas = nextCompDeltas,
                trustDeltaAcc = state.trustDeltaAcc + choice.vossTrustDelta,
                suspicionDeltaAcc = state.suspicionDeltaAcc + choice.vossSuspicionDelta + attitudeEval.suspicionDelta,
                pilotScoreDeltaAcc = state.pilotScoreDeltaAcc + choice.pilotScoreDelta,
                lastResolutionLine = choice.narrativeOutcome,
                lastResolutionSpeaker = resolutionSpeaker,
                finished = true,
                victory = true,
                clueDiscovered = clue,
                actionFlash = nextFlash,
                recentReactions = attitudeEval.reactions,
                hackAlertLine = attitudeEval.hackAlertLine,
                wingmanChangedNotice = wingmanNotice
            )
        }

        val built = buildBeat(
            contract = state.contract,
            ledger = ledger,
            stats = stats,
            beatIndex = nextIdx,
            totalBeats = state.totalBeats,
            usedIds = nextUsed,
            bossSubs = nextBossSubs,
            hull = nextHull,
            heat = nextHeat,
            ammo = nextAmmo,
            maxAmmo = state.maxAmmo,
            enemyProgress = nextProgress,
            enemiesDown = nextKills,
            crisisTriggered = state.crisisEscalationTriggered,
            activeFlags = activeFlags,
            recentActionKeys = state.recentSquadActionKeys,
            lastChoiceId = choice.id,
            lastChoiceBadge = choice.actionBadge,
            lastChoiceMethods = choice.methodTags,
            lastChoiceHeatDelta = choice.heatDelta
        )

        return state.copy(
            beatIndex = nextIdx,
            currentBeat = built.beat,
            hull = nextHull,
            heat = nextHeat,
            ammo = nextAmmo,
            enemyProgress = nextProgress,
            enemiesDown = nextKills,
            dronesIntercepted = nextDrones,
            methodTags = nextMethods,
            usedBeatIdsThisDrop = nextUsed + built.beat.id,
            pendingStoryFlags = nextPendingFlags,
            bossSubsystems = nextBossSubs,
            pendingCompanionDeltas = nextCompDeltas,
            trustDeltaAcc = state.trustDeltaAcc + choice.vossTrustDelta,
            suspicionDeltaAcc = state.suspicionDeltaAcc + choice.vossSuspicionDelta + attitudeEval.suspicionDelta,
            pilotScoreDeltaAcc = state.pilotScoreDeltaAcc + choice.pilotScoreDelta,
            defiantCallsigns = (state.defiantCallsigns + built.defiant).distinct(),
            retreatedCallsigns = (state.retreatedCallsigns + built.retreated).distinct(),
            crisisEscalationTriggered = state.crisisEscalationTriggered || (state.contract.hasBoss && nextIdx == 3),
            lastResolutionLine = choice.narrativeOutcome,
            lastResolutionSpeaker = resolutionSpeaker,
            actionFlash = nextFlash,
            recentReactions = attitudeEval.reactions,
            hackAlertLine = attitudeEval.hackAlertLine,
            wingmanChangedNotice = wingmanNotice,
            recentSquadActionKeys = built.recentActionKeys,
            lastChoiceId = choice.id,
            lastChoiceBadge = choice.actionBadge,
            lastChoiceMethods = choice.methodTags,
            lastChoiceHeatDelta = choice.heatDelta
        )
    }

    private fun actionStillForClass(mechClass: MechClass): StoryStillKey = when (mechClass) {
        MechClass.SCOUT -> StoryStillKey.ACTION_SCOUT
        MechClass.ASSAULT -> StoryStillKey.ACTION_ASSAULT
        MechClass.ARTILLERY -> StoryStillKey.ACTION_ARTILLERY
    }

    private fun activeSquad(ledger: CampaignLedger): List<Companion> {
        val assigned = ledger.roster.filter { !it.isNonCombat && it.alive && it.recruited && it.id in ledger.activeSquadIds }
        return assigned.ifEmpty { ledger.roster.filter { !it.isNonCombat && it.alive && it.recruited }.take(1) }
    }

    private data class BuiltBeatResult(
        val beat: StoryBeat,
        val defiant: List<String>,
        val retreated: List<String>,
        val recentActionKeys: Map<String, List<String>>
    )

    private fun appearanceBrokerQuip(appearance: PilotAppearance): String = when (appearance.avatar.trait) {
        AvatarTrait.MASKED ->
            "Keep the mask sealed if it helps you focus. Just make sure the trigger finger works."
        AvatarTrait.SCARRED ->
            "Those scars tell me you've eaten shrapnel before. Good. Means I don't need to hold your hand."
        AvatarTrait.INKED ->
            "Nice ink. Try not to bleed over it on my chassis."
        AvatarTrait.REDHEAD ->
            "Bold hair for a bunker rat. Try not to make yourself an easy target."
        AvatarTrait.BEARDED ->
            "Looks like you crawled off a long haul. Wake up before the mortars land."
        AvatarTrait.SILVER_HAIR ->
            "Silver hair says you've outlived a few Brokers. Don't try outsmarting this one."
        AvatarTrait.GLASSES ->
            "Lose the tint if it slows your sightlines. I bill for missed shots."
        AvatarTrait.CLEAN -> "You're already in the seat—prove you earned the upholstery."
    }

    private fun appearanceRivalRemark(appearance: PilotAppearance, rivalCallsign: String): String = when (appearance.avatar.trait) {
        AvatarTrait.MASKED ->
            " Even through static, $rivalCallsign notes your sealed visor on the optical feed—nothing behind the glass to read."
        AvatarTrait.SCARRED ->
            " Your cockpit cam catches the light across your old scars—$rivalCallsign hesitates half a beat."
        AvatarTrait.INKED ->
            " On open cockpit vid, your ink flashes briefly as the warning lamp strobes."
        AvatarTrait.REDHEAD ->
            " Your bright copper hair stands out sharply against the amber glare inside your cab."
        AvatarTrait.GLASSES ->
            " Static reflects faintly off your amber optics on the vid feed."
        else -> ""
    }

    private fun buildBeat(
        contract: Contract,
        ledger: CampaignLedger,
        stats: DerivedMechStats,
        beatIndex: Int,
        totalBeats: Int,
        usedIds: Set<String>,
        bossSubs: List<BossSubsystemState>,
        hull: Int,
        heat: Int,
        ammo: Int,
        maxAmmo: Int,
        enemyProgress: Int,
        enemiesDown: Int,
        crisisTriggered: Boolean,
        activeFlags: Set<String> = ledger.storyFlags,
        recentActionKeys: Map<String, List<String>> = emptyMap(),
        lastChoiceId: String? = null,
        lastChoiceBadge: String? = null,
        lastChoiceMethods: List<String> = emptyList(),
        lastChoiceHeatDelta: Int = 0
    ): BuiltBeatResult {
        val crewNow = activeSquad(ledger)
        val authoredScript = Act1StoryScripts.scriptFor(contract.id)
        if (authoredScript != null && beatIndex in authoredScript.beats.indices) {
            val tmpl = authoredScript.beats[beatIndex]
            val isCombatBeat = !tmpl.kind.isNonCombatScene
            val beatNarration = tmpl.narration(ledger, activeFlags)
            val beatDialogue = tmpl.dialogueLines(ledger, activeFlags)
            val squadResult = if (tmpl.allowWingmanCallouts && isCombatBeat) {
                SquadActionGenerator.generate(
                    SquadActionGenerator.SquadSituationContext(
                        ledger = ledger,
                        contract = contract,
                        beatId = tmpl.id,
                        beatIndex = beatIndex,
                        beatKind = tmpl.kind,
                        beatTitle = tmpl.title,
                        locationBanner = tmpl.locationBanner,
                        narration = beatNarration,
                        dialogueLines = beatDialogue,
                        hull = hull,
                        maxHull = stats.maxHull,
                        heat = heat,
                        heatCap = stats.heatCap,
                        ammo = ammo,
                        maxAmmo = maxAmmo,
                        enemyProgress = enemyProgress,
                        enemiesDown = enemiesDown,
                        bossSubsystems = bossSubs,
                        activeFlags = activeFlags,
                        recentActionKeys = recentActionKeys,
                        lastChoiceId = lastChoiceId,
                        lastChoiceBadge = lastChoiceBadge,
                        lastChoiceMethods = lastChoiceMethods,
                        lastChoiceHeatDelta = lastChoiceHeatDelta,
                        isBossCrisis = false
                    )
                )
            } else {
                SquadActionGenerator.GenerationResult(emptyList(), emptyList(), emptyList(), recentActionKeys)
            }
            val filteredChoices = tmpl.choices(ledger, activeFlags).filter { ch ->
                activeFlags.containsAll(ch.requiresFlags) && ch.forbiddenFlags.none { it in activeFlags }
            }
            val beat = StoryBeat(
                id = tmpl.id,
                beatIndex = beatIndex,
                totalBeats = authoredScript.beats.size,
                kind = tmpl.kind,
                title = tmpl.title,
                locationBanner = tmpl.locationBanner,
                stillKey = tmpl.stillKey,
                narration = beatNarration,
                dialogueLines = beatDialogue,
                wingmanActions = squadResult.callouts,
                choices = filteredChoices,
                sourceBadge = tmpl.sourceBadge,
                cameraAngle = tmpl.cameraAngle,
                withWingmanCallsign = tmpl.withWingmanCallsign?.invoke(ledger)
                    ?: if (isCombatBeat && tmpl.allowWingmanCallouts) crewNow.firstOrNull()?.callsign else null,
                commsMode = tmpl.commsMode,
                patchedInIds = tmpl.patchedInIds?.invoke(ledger) ?: crewNow.map { it.id }.toSet(),
                privateWithIds = tmpl.privateWithIds?.invoke(ledger) ?: emptySet()
            )
            return BuiltBeatResult(beat, squadResult.defiantCallsigns, squadResult.retreatedCallsigns, squadResult.updatedRecentKeys)
        }

        val rankWord = if (ledger.reputationTitle.name == "PILOT") "Pilot" else "Burner"
        val lo = ledger.loadoutsByClass[ledger.activeMechClass]
            ?: CatalogData.STARTER_LOADOUTS.getValue(ledger.activeMechClass)
        val cockpitBrand = lo.cockpitBrand
        val hullPct = hull.toFloat() / stats.maxHull.coerceAtLeast(1)
        val heavilyDamaged = hullPct < 0.45f
        val withWingman = crewNow.isNotEmpty()
        val wingmanLeadCallsign = crewNow.firstOrNull()?.callsign
        val envSoloStill = actEnvStillKey(contract.act, withWingman = false)
        val envSquadStill = actEnvStillKey(contract.act, withWingman = withWingman)
        val cockpitStill = cockpitBrandStillKey(cockpitBrand, heavilyDamaged = heavilyDamaged)
        val primaryName = stats.primary.name
        val secondaryName = stats.secondary.name
        val company = contract.company

        // BOSS CLIMAX (Act 4F — Fracture Destabilization & Corporate Jamming)
        if (contract.hasBoss && beatIndex == 3) {
            val bossNarration = "AEGIS-00's amber vents howl open as subterranean spotlights pierce falling dust. Across the ridge, Helios and K-Trust flood the band with broadband jamming to seal the vault—then Bay 2's reserve carrier cuts through the static."
            val bossDialogue = listOf(
                StorySpeakerLine("voss", "GUNTHER WEST", "PRIORITY // BROKER", "${ledger.addressForVoss()}. Helios and K-Trust just killed the grid lift relays to bury the Fracture data with us. Priya's burning our backup transponder to hold your shaft open ninety seconds. Break AEGIS-00 before the crust shifts—I'm not leaving my crew down there.", 0xFFD69A3A),
                StorySpeakerLine("aegis", "AEGIS-00 CORE", "AUTOMATED SENTRY", "[ALERT] Thermal containment breach imminent. Priority target locked on central bay floor.", 0xFFD69A3A, true)
            )
            val squadResult = SquadActionGenerator.generate(
                SquadActionGenerator.SquadSituationContext(
                    ledger = ledger,
                    contract = contract,
                    beatId = "boss_crisis_${contract.id}",
                    beatIndex = beatIndex,
                    beatKind = StoryBeatKind.BOSS_CLIMAX,
                    beatTitle = "CORPORATE JAMMING // CORE 00 LOCK",
                    locationBanner = contract.sector,
                    narration = bossNarration,
                    dialogueLines = bossDialogue,
                    hull = hull,
                    maxHull = stats.maxHull,
                    heat = heat,
                    heatCap = stats.heatCap,
                    ammo = ammo,
                    maxAmmo = maxAmmo,
                    enemyProgress = enemyProgress,
                    enemiesDown = enemiesDown,
                    bossSubsystems = bossSubs,
                    activeFlags = activeFlags,
                    recentActionKeys = recentActionKeys,
                    lastChoiceId = lastChoiceId,
                    lastChoiceBadge = lastChoiceBadge,
                    lastChoiceMethods = lastChoiceMethods,
                    lastChoiceHeatDelta = lastChoiceHeatDelta,
                    isBossCrisis = true
                )
            )
            val def = squadResult.defiantCallsigns
            val intactSub = bossSubs.firstOrNull { it.intact }
            val beat = StoryBeat(
                id = "boss_crisis_${contract.id}",
                beatIndex = beatIndex,
                totalBeats = totalBeats,
                kind = StoryBeatKind.BOSS_CLIMAX,
                title = "CORPORATE JAMMING // CORE 00 LOCK",
                locationBanner = contract.sector,
                stillKey = if (def.isNotEmpty()) envSquadStill else StoryStillKey.BOSS_VAULT,
                cameraAngle = if (def.isNotEmpty()) CameraAngle.LOW_FLANK_SQUAD else CameraAngle.BOSS_CLIMAX_LOW,
                withWingmanCallsign = def.firstOrNull(),
                commsMode = CommsChannelMode.PRIVATE_ENCRYPTED,
                privateWithIds = def.mapNotNull { cs -> ledger.roster.firstOrNull { it.callsign == cs }?.id }.toSet(),
                narration = bossNarration,
                dialogueLines = bossDialogue,
                wingmanActions = squadResult.callouts,
                choices = listOf(
                    StoryChoice(
                        id = "boss_crack_rdr", label = "Punch straight at AEGIS-00's Radar / Cooling Vents.",
                        subtext = "Fire $primaryName at ${intactSub?.name ?: "Core"} · High heat",
                        actionBadge = intactSub?.code ?: "CORE", sfx = SfxEvent.SIEGE_SHELL,
                        bossNodeToCrack = intactSub?.code,
                        heatDelta = 22, hullDelta = -12, ammoDelta = -3, enemyProgressDelta = 34,
                        methodTags = listOf("BOLD", "LOYAL"),
                        replySpeakerId = "voss", replySpeakerName = "GUNTHER WEST", replyRole = "BROKER // ENCRYPTED",
                        replyText = "Seal's stabilizing. Good shooting, ${ledger.callsign}—keep the lift lane clear and bring my iron home.",
                        replyAccentHex = 0xFFD69A3A,
                        narrativeOutcome = "Molten sparks roar out of AEGIS-00's vent baffles as the fortress staggers half a step back across shattered rails.",
                        vossTrustDelta = 6, pilotScoreDelta = 8
                    ),
                    StoryChoice(
                        id = "boss_swear", label = "\"Tell Helios and K-Trust to keep their buyout. We're cracking this vault wide open.\"",
                        subtext = "Vicious $secondaryName volley into lower armor",
                        actionBadge = "DEFIANT", sfx = SfxEvent.ROCKET,
                        bossNodeToCrack = bossSubs.lastOrNull { it.intact }?.code,
                        heatDelta = 18, hullDelta = -10, ammoDelta = -4, enemyProgressDelta = 32,
                        methodTags = listOf("RUTHLESS", "BOLD"),
                        replySpeakerId = "voss", replySpeakerName = "GUNTHER WEST", replyRole = "BROKER // ENCRYPTED",
                        replyText = "That's the sound I wanted to hear, ${ledger.callsign}. Hold that floor sixty more seconds and Priya pulls you up.",
                        replyAccentHex = 0xFFD69A3A,
                        narrativeOutcome = "Every barrel screams white smoke across the vault floor. AEGIS-00 drops onto three hydraulic knees, vents choking with steam.",
                        vossTrustDelta = 4, pilotScoreDelta = 7
                    ),
                    StoryChoice(
                        id = "boss_shield", label = "Anchor behind concrete pylon and vent heat before the final push.",
                        subtext = "Protect hull & crew · Steady lock progression",
                        actionBadge = "BRACE", sfx = SfxEvent.HIT_CLANG,
                        heatDelta = -22, hullDelta = -4, enemyProgressDelta = 24,
                        methodTags = listOf("CLEAN", "PROTECTIVE"),
                        replySpeakerId = activeSquad(ledger).firstOrNull()?.id ?: "voss",
                        replySpeakerName = activeSquad(ledger).firstOrNull()?.callsign ?: "GUNTHER WEST",
                        replyRole = "SQUAD NET",
                        replyText = "Pylon holds! Barrage missed us by five meters—now go!",
                        replyAccentHex = 0xFF7DA36B,
                        narrativeOutcome = "Concrete shrapnel hammers your armored shoulder while your radiators dump red steam back into safe margins.",
                        pilotScoreDelta = 5
                    )
                )
            )
            return BuiltBeatResult(beat, squadResult.defiantCallsigns, squadResult.retreatedCallsigns, squadResult.updatedRecentKeys)
        }

        // BEAT 0: INSERTION & APPROACH
        if (beatIndex == 0) {
            val originLine = when (ledger.origin) {
                Origin.LEASE_BOUND -> "You check the worn brass lease plate bolted beside your throttle—every clean shot trims a notch off Gunther's ledger."
                Origin.RIM_SCAVENGER -> "Your fingers trace old patch welds along the canopy strut. Rain runs off concrete the exact shade of home."
                Origin.CASHIERED_REGULAR -> "Muscle memory checks ammo feeds twice before your brain wakes up. Old regular habits never really rust."
            }
            val crewLead = activeSquad(ledger).firstOrNull()
            val brokerNote = if (contract.act == 1 && ledger.dropsCompleted == 0) {
                " ${appearanceBrokerQuip(ledger.appearance)}"
            } else ""
            val dialogue = buildList {
                add(StorySpeakerLine("voss", "GUNTHER WEST", "BROKER // ${company.shortCode}", "${ledger.addressForVoss()}, ${company.displayName} is watching telemetry live. ${contract.briefingSummary}$brokerNote", 0xFFD69A3A))
                if (crewLead != null) {
                    val addr = ledger.addressFor(crewLead)
                    val text = when (crewLead.id) {
                        "cmp_kestrel" -> "Nice paint coat on the frame today, $addr. Try not to steal all the wreckage before I get a spike into something."
                        "cmp_hale" -> "EM haze is chewing optics at fifty meters. Stick to cover plates, $addr—keep your shoulders square."
                        "cmp_droz" -> "Ground's soft under our knees, $addr. I'll watch the back wall for drone doors."
                        else -> "Link's hot. Ready when you drop the clutch, $addr."
                    }
                    add(StorySpeakerLine(crewLead.id, crewLead.callsign, crewLead.personality.shortLabel, text, 0xFF7DA36B))
                }
            }
            val insTitle = "${contract.title.uppercase()} // INSERTION"
            val insLoc = "${contract.sector} · ${company.shortCode}"
            val insNarration = "Overcast ash-gray air hits the radiator intakes as your ${stats.totalWeight.roundToInt()}T ${ledger.activeMechClass.chassisCode} moves onto ${contract.biome.lowercase()}. $originLine"
            val squadResult = SquadActionGenerator.generate(
                SquadActionGenerator.SquadSituationContext(
                    ledger = ledger,
                    contract = contract,
                    beatId = "ins_${contract.id}",
                    beatIndex = 0,
                    beatKind = StoryBeatKind.INSERTION,
                    beatTitle = insTitle,
                    locationBanner = insLoc,
                    narration = insNarration,
                    dialogueLines = dialogue,
                    hull = hull,
                    maxHull = stats.maxHull,
                    heat = heat,
                    heatCap = stats.heatCap,
                    ammo = ammo,
                    maxAmmo = maxAmmo,
                    enemyProgress = enemyProgress,
                    enemiesDown = enemiesDown,
                    bossSubsystems = bossSubs,
                    activeFlags = activeFlags,
                    recentActionKeys = recentActionKeys,
                    lastChoiceId = lastChoiceId,
                    lastChoiceBadge = lastChoiceBadge,
                    lastChoiceMethods = lastChoiceMethods,
                    lastChoiceHeatDelta = lastChoiceHeatDelta,
                    isBossCrisis = false
                )
            )
            val beat = StoryBeat(
                id = "ins_${contract.id}",
                beatIndex = 0,
                totalBeats = totalBeats,
                kind = StoryBeatKind.INSERTION,
                title = insTitle,
                locationBanner = insLoc,
                stillKey = if (contract.hasBoss && !withWingman) StoryStillKey.BOSS_VAULT else envSquadStill,
                cameraAngle = if (withWingman) CameraAngle.LOW_FLANK_SQUAD else CameraAngle.WIDE_APPROACH,
                withWingmanCallsign = wingmanLeadCallsign,
                commsMode = CommsChannelMode.VOSS_PATCHED,
                patchedInIds = crewNow.map { it.id }.toSet(),
                narration = insNarration,
                dialogueLines = dialogue,
                wingmanActions = squadResult.callouts,
                choices = listOf(
                    StoryChoice(
                        id = "ins_push", label = "Push hard through the main lane with $primaryName ready.",
                        subtext = "Fast aggressive tempo · +Heat, earns BOLD/FAST tag",
                        actionBadge = "ADVANCE", sfx = SfxEvent.AUTOCANNON,
                        stillOverride = envSoloStill,
                        heatDelta = 12, ammoDelta = -2, enemyProgressDelta = 24,
                        methodTags = listOf("FAST", "BOLD"),
                        narrativeOutcome = "Hydraulic feet hammer puddles aside. Your opening burst pins down enemy scouts before their spotters fully unmask.",
                        replySpeakerId = crewLead?.id ?: "voss",
                        replySpeakerName = crewLead?.callsign ?: "GUNTHER WEST",
                        replyRole = "NET CHECK",
                        replyText = "Loud entry—they didn't expect us pushing this fast!",
                        replyAccentHex = 0xFFD69A3A,
                        pilotScoreDelta = 2
                    ),
                    StoryChoice(
                        id = "ins_cover", label = "Advance slab-to-slab, scanning windows for tethered drones.",
                        subtext = "Disciplined tactical approach · Low hull risk, CLEAN tag",
                        actionBadge = "CAUTIOUS", sfx = SfxEvent.PD_TRACER,
                        stillOverride = cockpitStill,
                        heatDelta = 4, enemyProgressDelta = 18,
                        methodTags = listOf("CLEAN", "DISCIPLINED"),
                        narrativeOutcome = "Your ballistic glass sweeps dark ledges calmly. A warning chirp catches two fiber-optic drones mid-launch and shreds both in smoke.",
                        replySpeakerId = "voss",
                        replySpeakerName = "GUNTHER WEST",
                        replyRole = "BROKER // OPS",
                        replyText = "Acceptable discipline. ${company.shortCode} prefers clean barrels over heroics.",
                        replyAccentHex = 0xFF7DA36B,
                        vossTrustDelta = 2
                    ),
                    StoryChoice(
                        id = "ins_heavy", label = "Open with $secondaryName to crack the forward wall.",
                        subtext = "Devastating opener · High ammo/heat, COLLATERAL tag",
                        actionBadge = "BREACH", sfx = if (ledger.activeMechClass == MechClass.SCOUT) SfxEvent.PILE_SPIKE else SfxEvent.SIEGE_SHELL,
                        stillOverride = envSoloStill,
                        heatDelta = 18, ammoDelta = -3, enemyProgressDelta = 28,
                        methodTags = listOf("COLLATERAL", "RUTHLESS"),
                        narrativeOutcome = "Rebar explodes outward in orange flash and gray ash, collapsing the forward sentry blind before the enemy even finishes radioing.",
                        replySpeakerId = crewLead?.id ?: "voss",
                        replySpeakerName = crewLead?.callsign ?: "GUNTHER WEST",
                        replyRole = "OPS",
                        replyText = "Well—nobody's hiding behind that wall anymore.",
                        replyAccentHex = 0xFFB85B37
                    )
                )
            )
            return BuiltBeatResult(beat, squadResult.defiantCallsigns, squadResult.retreatedCallsigns, squadResult.updatedRecentKeys)
        }

        // BEAT 1: MID-FIGHT COMMS & RIVAL EXCHANGE (NON-REPEATING!)
        if (beatIndex == 1) {
            val eligible = rivalExchangeBank.filter { it.id !in usedIds }
            val chosen = eligible.firstOrNull { it.act == contract.act && it.rivalKey == contract.rivalCallsign }
                ?: eligible.firstOrNull { it.act == contract.act }
                ?: eligible.firstOrNull { it.rivalKey == contract.rivalCallsign }
                ?: eligible.firstOrNull()
                ?: rivalExchangeBank.random()

            val isPrivateReveal = chosen.id == "rv_ash_3f" || chosen.id == "rv_ash_1f"
            val beatNarration = chosen.narration + appearanceRivalRemark(ledger.appearance, contract.rivalCallsign)
            val beatDialogue = chosen.lines(ledger.callsign, rankWord, contract)
            val beatLoc = "${contract.sector} // ${cockpitBrand.shortCode} COCKPIT"
            val squadResult = SquadActionGenerator.generate(
                SquadActionGenerator.SquadSituationContext(
                    ledger = ledger,
                    contract = contract,
                    beatId = chosen.id,
                    beatIndex = 1,
                    beatKind = StoryBeatKind.COMMS_EXCHANGE,
                    beatTitle = chosen.title,
                    locationBanner = beatLoc,
                    narration = beatNarration,
                    dialogueLines = beatDialogue,
                    hull = hull,
                    maxHull = stats.maxHull,
                    heat = heat,
                    heatCap = stats.heatCap,
                    ammo = ammo,
                    maxAmmo = maxAmmo,
                    enemyProgress = enemyProgress,
                    enemiesDown = enemiesDown,
                    bossSubsystems = bossSubs,
                    activeFlags = activeFlags,
                    recentActionKeys = recentActionKeys,
                    lastChoiceId = lastChoiceId,
                    lastChoiceBadge = lastChoiceBadge,
                    lastChoiceMethods = lastChoiceMethods,
                    lastChoiceHeatDelta = lastChoiceHeatDelta,
                    isBossCrisis = false
                )
            )
            val beat = StoryBeat(
                id = chosen.id,
                beatIndex = 1,
                totalBeats = totalBeats,
                kind = StoryBeatKind.COMMS_EXCHANGE,
                title = chosen.title,
                locationBanner = beatLoc,
                stillKey = cockpitStill,
                cameraAngle = CameraAngle.COCKPIT_POV,
                withWingmanCallsign = null,
                commsMode = if (isPrivateReveal) CommsChannelMode.PRIVATE_ENCRYPTED else CommsChannelMode.OPEN_PROXIMITY,
                privateWithIds = if (isPrivateReveal) emptySet() else crewNow.map { it.id }.toSet(),
                narration = beatNarration,
                dialogueLines = beatDialogue,
                wingmanActions = squadResult.callouts,
                choices = chosen.choices(ledger.callsign, rankWord, contract.rivalCallsign)
            )
            return BuiltBeatResult(beat, squadResult.defiantCallsigns, squadResult.retreatedCallsigns, squadResult.updatedRecentKeys)
        }

        // BEAT 2: ESCALATION / FINAL PUSH (OR PRE-CLIMAX FOR BOSS)
        val finalPush = !contract.hasBoss || beatIndex >= totalBeats - 1
        val beatKind = if (finalPush) StoryBeatKind.AFTERMATH else StoryBeatKind.ESCALATION
        val beatTitle = if (finalPush) "KILL-BOX RESOLUTION" else "CONTACT ESCALATION"
        val beatLoc = "${contract.sector} · HEAT $heat/${stats.heatCap}"
        val beatNarration = when {
            contract.hasBoss && finalPush -> "AEGIS-00's main cooling shroud cracks wide with a shrieking hiss of white steam. One clean strike ends this vault—and decides whether you walk out whole."
            finalPush -> "Smoke hangs thick across shattered concrete. ${contract.rivalCallsign}'s remaining frame staggers into the open with its left shoulder smoking amber. Your crew holds their breath on the net."
            else -> "Return fire hammers your glacis plate, rattling loose rivets inside the cab. Enemy reinforcements peel out behind the gantry pillars."
        }
        val beatDialogue = listOf(
            StorySpeakerLine(
                speakerId = if (contract.hasBoss) "aegis" else "rival",
                speakerName = contract.rivalCallsign,
                roleLabel = if (contract.hasBoss) "CORE // CRITICAL" else "HOSTILE // DAMAGED",
                text = if (contract.hasBoss) {
                    "[CRITICAL] Primary containment dropping. Seal capacitor: 96%."
                } else {
                    "Hydraulic pressure dropping—! Finish it if you've got the iron, ${ledger.callsign}!"
                },
                accentHex = 0xFFB84537,
                isEnemy = true
            )
        )
        val squadResult = SquadActionGenerator.generate(
            SquadActionGenerator.SquadSituationContext(
                ledger = ledger,
                contract = contract,
                beatId = "esc_${contract.id}_$beatIndex",
                beatIndex = beatIndex,
                beatKind = beatKind,
                beatTitle = beatTitle,
                locationBanner = beatLoc,
                narration = beatNarration,
                dialogueLines = beatDialogue,
                hull = hull,
                maxHull = stats.maxHull,
                heat = heat,
                heatCap = stats.heatCap,
                ammo = ammo,
                maxAmmo = maxAmmo,
                enemyProgress = enemyProgress,
                enemiesDown = enemiesDown,
                bossSubsystems = bossSubs,
                activeFlags = activeFlags,
                recentActionKeys = recentActionKeys,
                lastChoiceId = lastChoiceId,
                lastChoiceBadge = lastChoiceBadge,
                lastChoiceMethods = lastChoiceMethods,
                lastChoiceHeatDelta = lastChoiceHeatDelta,
                isBossCrisis = false
            )
        )
        val beatStill = when {
            contract.hasBoss && finalPush -> StoryStillKey.BOSS_VAULT
            heavilyDamaged && !finalPush -> cockpitStill
            withWingman -> envSquadStill
            else -> envSoloStill
        }
        val beatAngle = when {
            contract.hasBoss && finalPush -> CameraAngle.BOSS_CLIMAX_LOW
            heavilyDamaged && !finalPush -> CameraAngle.COCKPIT_POV
            finalPush -> CameraAngle.REVERSE_INTERCEPT
            else -> CameraAngle.OVER_SHOULDER
        }
        val beat = StoryBeat(
            id = "esc_${contract.id}_$beatIndex",
            beatIndex = beatIndex,
            totalBeats = totalBeats,
            kind = beatKind,
            title = beatTitle,
            locationBanner = beatLoc,
            stillKey = beatStill,
            cameraAngle = beatAngle,
            withWingmanCallsign = if (beatStill == envSquadStill) wingmanLeadCallsign else null,
            commsMode = CommsChannelMode.OPEN_PROXIMITY,
            patchedInIds = crewNow.map { it.id }.toSet(),
            narration = beatNarration,
            dialogueLines = beatDialogue,
            wingmanActions = squadResult.callouts,
            choices = buildList {
                add(
                    StoryChoice(
                        id = "fin_primary", label = "Finish cleanly with a disciplined $primaryName burst.",
                        subtext = "Balanced hull/ammo cost · CLEAN finish",
                        actionBadge = "FINISH", sfx = SfxEvent.AUTOCANNON,
                        heatDelta = 10, ammoDelta = -2, hullDelta = -4, enemyProgressDelta = 38,
                        methodTags = listOf("CLEAN", "DISCIPLINED"),
                        replySpeakerId = "voss", replySpeakerName = "GUNTHER WEST", replyRole = "BROKER // OPS",
                        replyText = "Target flatlined. Recovery rig moving onto the perimeter.",
                        replyAccentHex = 0xFF7DA36B,
                        narrativeOutcome = "Three measured rounds punch through the cockpit strut, dropping the enemy frame cold into mud.",
                        pilotScoreDelta = 4
                    )
                )
                add(
                    StoryChoice(
                        id = "fin_secondary", label = "Overload $secondaryName and smash straight through!",
                        subtext = "Maximum punch · Heavy heat, RUTHLESS/COLLATERAL",
                        actionBadge = "OVERKILL", sfx = if (ledger.activeMechClass == MechClass.SCOUT) SfxEvent.PILE_SPIKE else SfxEvent.EXPLOSION,
                        heatDelta = 24, ammoDelta = -3, hullDelta = -2, enemyProgressDelta = 46,
                        methodTags = listOf("RUTHLESS", "COLLATERAL"),
                        replySpeakerId = "voss", replySpeakerName = "GUNTHER WEST", replyRole = "BROKER // OPS",
                        replyText = "Sloppy blast radius—but effective. Remind me not to park downwind.",
                        replyAccentHex = 0xFFD69A3A,
                        narrativeOutcome = "Shockwave rips rain sideways across twenty meters of concrete. Nothing left standing moves.",
                        pilotScoreDelta = 3
                    )
                )
                if (hull < stats.maxHull * 0.45f) {
                    add(
                        StoryChoice(
                            id = "fin_eject", label = "Pull the yellow EJECT handle — live to fight another sortie.",
                            subtext = "Abandon frame · Survives sortie, heavy tow fee",
                            actionBadge = "EJECT", sfx = SfxEvent.EXPLOSION,
                            triggersEject = true,
                            methodTags = listOf("ABORT"),
                            narrativeOutcome = "Explosive canopy bolts punch you skyward into ash clouds as your wreck folds beneath enemy fire."
                        )
                    )
                }
            }
        )
        return BuiltBeatResult(beat, squadResult.defiantCallsigns, squadResult.retreatedCallsigns, squadResult.updatedRecentKeys)
    }

    /**
     * Generates the interactive War Room post-sortie debrief where the crew argues over
     * how the contract went, how the commissioning company reacted, and what doors just
     * opened or closed for Gunther Voss's stable.
     */
    fun buildWarRoomDebrief(
        ledger: CampaignLedger,
        story: SortieStoryState,
        difficulty: DifficultyLevel = DifficultyLevel.STANDARD
    ): WarRoomDebriefState {
        val contract = story.contract
        val company = contract.company
        val currentScore = ledger.companyScore(company)
        val tierBefore = CompanyStandingTier.fromScore(currentScore)

        // Compute silent company standing delta from outcome + sortie method tags!
        val favoredHits = story.methodTags.count { it in company.favoredMethods }
        val hatedHits = story.methodTags.count { it in company.hatedMethods }
        val baseCompanyDelta = when {
            story.playerKia -> -18
            story.playerEjected -> -14
            story.victory -> 6 + favoredHits * 5 - hatedHits * 6
            else -> -8
        }
        val nextScore = (currentScore + baseCompanyDelta).coerceIn(0, 100)
        val tierAfter = CompanyStandingTier.fromScore(nextScore)

        val basePayout = (contract.payoutCredits * difficulty.payoutMult).roundToInt()
        val grossPay = if (story.victory) (basePayout * tierAfter.payoutMult).roundToInt() else 0
        val favorAdj = grossPay - (if (story.victory) basePayout else 0)
        val damageTakenPct = (1f - story.hull.toFloat() / story.maxHull.coerceAtLeast(1)).coerceIn(0f, 1f)
        val repairBase = ((damageTakenPct * 9_500f) + if (story.playerEjected) 12_000f else 0f).roundToInt()
        val repairCost = (repairBase * tierAfter.repairMult).roundToInt()
        val squad = activeSquad(ledger)
        val squadCut = if (story.victory) squad.sumOf { (basePayout * (it.payoutCutPct / 100f)).roundToInt() } else 0
        val net = grossPay - squadCut - repairCost

        val invoiceLines = buildList {
            if (story.victory) add(InvoiceLine("${company.shortCode} Base Contract Pay (${difficulty.shortCode})", basePayout, isAccent = true))
            if (favorAdj > 0) add(InvoiceLine("${company.shortCode} Favored-Method Bonus", favorAdj, isAccent = true))
            if (favorAdj < 0) add(InvoiceLine("${company.shortCode} Penalty Withholding", favorAdj))
            if (squadCut > 0) add(InvoiceLine("Wingman Cuts (${squad.joinToString { it.callsign }})", -squadCut))
            if (repairCost > 0) add(InvoiceLine(if (story.playerEjected) "Emergency Tow & Hull Rebuild" else "Bay 2 Armor & Ammo Patch", -repairCost))
        }

        val outcomeLabel = when {
            story.playerKia -> "KIA"
            story.playerEjected -> "EJECTED"
            story.victory -> "VICTORY"
            else -> "RETREAT"
        }

        val companyHeadline = when {
            story.playerKia -> "${company.displayName.uppercase()} CLOSED THE FILE"
            story.playerEjected -> "${company.displayName.uppercase()} FROZE OUR ESCROW"
            baseCompanyDelta >= 10 -> "${company.displayName.uppercase()} LOVED HOW THAT WENT"
            baseCompanyDelta >= 3 -> "${company.displayName.uppercase()} SIGNED OFF CLEAN"
            baseCompanyDelta <= -4 -> "${company.displayName.uppercase()} IS FURIOUS"
            else -> "${company.displayName.uppercase()} SENT A COLD RECEIPT"
        }

        val companyBody = when {
            tierAfter.ordinal > tierBefore.ordinal ->
                "Word moves fast down the wire: ${company.displayName} bumped our bay onto tighter priority. Lower repair markups and better contract margins quietly opened up."
            tierAfter.ordinal < tierBefore.ordinal ->
                "That sortie shut a door. ${company.displayName} moved us down their call sheet—higher salvage surcharges and colder pay terms until we clean up our act."
            "COLLATERAL" in story.methodTags && company == CompanyClient.RIMLINE ->
                "Rimline's town council saw the masonry collapse from the ridge. Expect fewer clinic retainers and colder faces in the relay towns."
            "CLEAN" in story.methodTags && company == CompanyClient.HELIOS ->
                "Helios engineers walked every steam flange—zero unscheduled leaks. They wired the check early and hinted at Priority Vault runs."
            "RUTHLESS" in story.methodTags && company == CompanyClient.IRONWAY ->
                "Ironway doesn't weep over dented freight rails. They just asked if your crew wants another rush clear next week."
            else ->
                "${company.displayName} logged the sortie under standard terms. How we handle the next few jobs decides whether they stay warm or turn cold."
        }

        // Multi-speaker War Room table debate reacting to the crew & method!
        val tableLines = mutableListOf<StorySpeakerLine>()
        tableLines.add(
            StorySpeakerLine(
                speakerId = "voss",
                speakerName = "GUNTHER WEST",
                roleLabel = "BROKER // WAR ROOM",
                text = when {
                    story.crisisEscalationTriggered -> "Seal light is solid green above Oakhaven, ${ledger.addressForVoss()}. Helios just slid a buyout offer under our door and the ledger's still bleeding. Sit down—Bay 2's future gets decided at this table."
                    story.playerEjected -> "You're alive on a steel chair instead of welded into slag. Ugly invoice. Fix your discipline and we go again."
                    baseCompanyDelta >= 6 -> "Sit down. ${company.shortCode} cleared the wire before the coffee cooled. That's what clean execution buys."
                    else -> "Grab a chair before the rust dries. We cleared ${contract.title}, though ${company.shortCode}'s clerk wasn't impressed."
                },
                accentHex = 0xFFD69A3A
            )
        )
        squad.forEach { cmp ->
            val addr = ledger.addressFor(cmp)
            val comment = when (cmp.id) {
                "cmp_kestrel" -> when {
                    "BOLD" in story.methodTags || "FAST" in story.methodTags ->
                        "God, that was fun to watch, $addr. Next time don't hog the flank line—I owe you a beer at the bar end of Bay 2."
                    "COLLATERAL" in story.methodTags ->
                        "A little messy for the clerks, sure, but we walked off breathing. Still buying you a drink later, $addr."
                    else ->
                        "Clean run, $addr. You're getting harder to take my eyes off when the tracers start flying."
                }
                "cmp_hale" -> when {
                    "COLLATERAL" in story.methodTags ->
                        "Dropping walls buys fast clears, $addr—and long memories with the locals. Watch who starts shooting at us next Act."
                    else ->
                        "Good discipline on the angles. Crew came back with bolts tight. That matters more than any boardroom pat on the back."
                }
                "cmp_droz" -> when {
                    "CLEAN" in story.methodTags ->
                        "Left the masonry standing for once! Makes my job quieter, $addr. Good coffee tonight."
                    else ->
                        "Rubble's rubble once the drones stop singing. Patch the knees and check the coolant hoses."
                }
                "cmp_sato" -> "Numbers check out. Better to keep ${company.shortCode} paying on time—cheaper than hauling wrecks on credit."
                else -> "PD drum's dry and my shoulder plates took a bite, $addr. Still glad I stood beside you out there."
            }
            tableLines.add(
                StorySpeakerLine(
                    speakerId = cmp.id,
                    speakerName = cmp.callsign,
                    roleLabel = cmp.personality.shortLabel,
                    text = comment,
                    accentHex = 0xFF7DA36B
                )
            )
        }
        val baySupport = ledger.roster.filter { it.isNonCombat && it.alive && it.recruited }
        val supportSpeaker = if (damageTakenPct >= 0.45f || story.playerEjected) {
            baySupport.firstOrNull { it.id == "cmp_doc" } ?: baySupport.firstOrNull()
        } else {
            baySupport.firstOrNull { it.id == "cmp_priya" } ?: baySupport.firstOrNull()
        }
        if (supportSpeaker != null) {
            val addr = ledger.addressFor(supportSpeaker)
            val supportText = when (supportSpeaker.id) {
                "cmp_doc" -> if (story.playerEjected || damageTakenPct >= 0.45f) {
                    "Sit still after the table breaks, $addr. Your neck harness took a real jolt out there—I'm checking your pupils before you touch another coffee."
                } else {
                    "Clean pulse strips coming off the lift. Keep bringing the bay back in one piece, $addr."
                }
                "cmp_priya" -> if (story.crisisEscalationTriggered) {
                    "Our backup dish is slag, $addr, but I pulled every jammed Helios burst off the buffer before the ridge went dark. It's all on Gunther's slate."
                } else {
                    "Band traffic around ${contract.sector} went quiet three minutes after extraction, $addr. ${company.shortCode}'s clerks are already spinning the invoice."
                }
                else -> "Bay telemetry is logged and archived, $addr."
            }
            tableLines.add(
                StorySpeakerLine(
                    speakerId = supportSpeaker.id,
                    speakerName = supportSpeaker.callsign,
                    roleLabel = supportSpeaker.stationRole,
                    text = supportText,
                    accentHex = 0xFF8C9BA5
                )
            )
        }

        val closingChoices = buildList {
            add(
                StoryChoice(
                    id = "wr_back_crew",
                    label = "\"My crew came back breathing. That's the only scorecard I care about.\"",
                    subtext = "Crew loyalty & warmth",
                    actionBadge = "CREW FIRST",
                    sfx = SfxEvent.BEER_OPEN,
                    targetCompanionId = squad.firstOrNull()?.id,
                    companionRespectDelta = 7,
                    pilotScoreDelta = 4,
                    vossTrustDelta = 2,
                    replySpeakerId = squad.firstOrNull()?.id ?: "voss",
                    replySpeakerName = squad.firstOrNull()?.callsign ?: "GUNTHER WEST",
                    replyRole = "WAR ROOM",
                    replyText = if (squad.firstOrNull()?.id == "cmp_kestrel") {
                        "Careful saying things like that, ${ledger.addressFor(squad.firstOrNull())}—you'll make me stay off solo runs for good."
                    } else {
                        "Hear that? Drinks are on the bay tab tonight. Solid call."
                    },
                    replyAccentHex = 0xFF7DA36B
                )
            )
            add(
                StoryChoice(
                    id = "wr_client_focus",
                    label = "\"Keep ${company.shortCode} happy. Opens better hardware doors for us.\"",
                    subtext = "Corporate business focus",
                    actionBadge = "PRAGMATIC",
                    sfx = SfxEvent.UI_CLICK,
                    companionRespectDelta = 3,
                    targetCompanionId = "cmp_sato",
                    vossTrustDelta = 5,
                    pilotScoreDelta = 2,
                    replySpeakerId = "voss",
                    replySpeakerName = "GUNTHER WEST",
                    replyRole = "BROKER",
                    replyText = "Good. Finally someone at this table understands how invoices keep the lights on.",
                    replyAccentHex = 0xFFD69A3A
                )
            )
            add(
                StoryChoice(
                    id = "wr_press_voss",
                    label = if (story.clueDiscovered != null) {
                        "\"Slide the encrypted pull onto the table, Gunther. What aren't you telling us?\""
                    } else {
                        "\"Don't sell us blind next sortie, Gunther. I want full client intel.\""
                    },
                    subtext = "Challenge Gunther in front of the squad",
                    actionBadge = "CHALLENGE",
                    sfx = SfxEvent.COMMS_CHIRP,
                    vossSuspicionDelta = 8,
                    vossTrustDelta = -3,
                    pilotScoreDelta = 4,
                    targetCompanionId = "cmp_hale",
                    companionRespectDelta = 5,
                    replySpeakerId = "voss",
                    replySpeakerName = "GUNTHER WEST",
                    replyRole = "BROKER // TENSE",
                    replyText = "...Bold tone for a lease pilot. Fine. Next brief hits the table unedited. Now get out of my war room.",
                    replyAccentHex = 0xFFB85B37
                )
            )
        }

        val debtChange = if (story.victory) -contract.debtReductionBonus else 0
        val pilotDelta = (if (story.victory) 5 else -1) + story.pilotScoreDeltaAcc

        return WarRoomDebriefState(
            contract = contract,
            outcomeLabel = outcomeLabel,
            victory = story.victory,
            playerEjected = story.playerEjected,
            playerKia = story.playerKia,
            methodTags = story.methodTags.ifEmpty { listOf("STANDARD") },
            companyReactionHeadline = companyHeadline,
            companyReactionBody = companyBody,
            companyDelta = baseCompanyDelta,
            invoiceLines = invoiceLines,
            netCredits = net,
            debtChange = debtChange,
            pilotScoreDelta = pilotDelta,
            trustDelta = story.trustDeltaAcc,
            suspicionDelta = story.suspicionDeltaAcc,
            companionDeltas = story.pendingCompanionDeltas,
            pendingStoryFlags = story.pendingStoryFlags,
            tableDialogue = tableLines,
            closingChoices = closingChoices,
            clueDiscovered = story.clueDiscovered,
            enemiesDown = story.enemiesDown,
            dronesIntercepted = story.dronesIntercepted,
            crisisEscalationTriggered = story.crisisEscalationTriggered,
            defiantCallsigns = story.defiantCallsigns,
            retreatedCallsigns = story.retreatedCallsigns,
            recentReactions = story.recentReactions,
            wingmanId = ledger.wingman?.id,
            tableAttendeeIds = ledger.roster.filter { it.alive && it.recruited }.map { it.id }.toSet(),
            hackAlertLine = story.hackAlertLine
        )
    }
}
