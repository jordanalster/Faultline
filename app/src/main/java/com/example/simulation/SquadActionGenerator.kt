package com.example.simulation

import com.example.domain.AutonomousWingmanCallout
import com.example.domain.BossSubsystemState
import com.example.domain.CampaignLedger
import com.example.domain.Companion
import com.example.domain.CompanionPersonality
import com.example.domain.CompanyClient
import com.example.domain.Contract
import com.example.domain.StoryBeatKind
import com.example.domain.StorySpeakerLine

/**
 * Deterministic, offline squad action generator for story sorties.
 *
 * Replaces static per-personality actions with situation-aware, non-repeating
 * third-person wingman maneuvers that react to:
 *  - current beat kind, location landmarks, and narrative hazards
 *  - player's previous tactical choice and method tags
 *  - live hull, heat, ammo, and boss crisis state
 *  - accumulated storyFlags from earlier beats and sorties
 */
object SquadActionGenerator {

    enum class SituationTag {
        INSERTION,
        DRONE_SWARM,
        WINDOW_SPOTTERS,
        RIVAL_STANDOFF,
        DUEL_PRESSURE,
        MORTAR_BARRAGE,
        SULFUR_FOG,
        PIPE_HAZARD,
        SINKHOLE_CRISIS,
        CLINIC_PROXIMITY,
        CIVILIANS_NEARBY,
        TREMBLE_PLINTH,
        SALVAGE_TENSION,
        HEAVY_DAMAGE,
        HIGH_HEAT,
        LOW_AMMO,
        AFTERMATH,
        BOSS_CRISIS,
        REACT_PROTECTIVE,
        REACT_FLANK,
        REACT_BOLD,
        REACT_CLEAN,
        REACT_RUTHLESS,
        REACT_VENT_HEAT,
        REACT_SMOKE,
        REACT_INTEL
    }

    data class SquadSituationContext(
        val ledger: CampaignLedger,
        val contract: Contract,
        val beatId: String,
        val beatIndex: Int,
        val beatKind: StoryBeatKind,
        val beatTitle: String,
        val locationBanner: String,
        val narration: String,
        val dialogueLines: List<StorySpeakerLine>,
        val hull: Int,
        val maxHull: Int,
        val heat: Int,
        val heatCap: Int,
        val ammo: Int,
        val maxAmmo: Int,
        val enemyProgress: Int,
        val enemiesDown: Int,
        val bossSubsystems: List<BossSubsystemState>,
        val activeFlags: Set<String>,
        val recentActionKeys: Map<String, List<String>>,
        val lastChoiceId: String? = null,
        val lastChoiceBadge: String? = null,
        val lastChoiceMethods: List<String> = emptyList(),
        val lastChoiceHeatDelta: Int = 0,
        val isBossCrisis: Boolean = false
    )

    data class GenerationResult(
        val callouts: List<AutonomousWingmanCallout>,
        val defiantCallsigns: List<String>,
        val retreatedCallsigns: List<String>,
        val updatedRecentKeys: Map<String, List<String>>
    )

    private data class CandidateAction(
        val key: String,
        val tags: Set<SituationTag>,
        val requiredBeatIds: Set<String> = emptySet(),
        val requiredFlags: Set<String> = emptySet(),
        val aftermathOnly: Boolean = false,
        val actionTitle: String,
        val actionDetail: String,
        val hullDelta: Int = 0,
        val enemyPressureDelta: Int = 0,
        val bonusMethodTag: String? = null,
        val priorityBoost: Int = 0
    )

    fun generate(ctx: SquadSituationContext): GenerationResult {
        val crew = activeCombatSquad(ctx.ledger)
        if (crew.isEmpty()) {
            return GenerationResult(
                callouts = emptyList(),
                defiantCallsigns = emptyList(),
                retreatedCallsigns = emptyList(),
                updatedRecentKeys = ctx.recentActionKeys
            )
        }

        val tags = detectTags(ctx)
        val landmark = extractLandmark(ctx)
        val callouts = mutableListOf<AutonomousWingmanCallout>()
        val defiant = mutableListOf<String>()
        val retreated = mutableListOf<String>()
        val nextRecent = ctx.recentActionKeys.toMutableMap()

        crew.forEachIndexed { slotIdx, cmp ->
            if (ctx.isBossCrisis) {
                val (callout, isDefiant) = buildBossCrisisCallout(ctx, cmp, landmark)
                if (isDefiant) defiant.add(cmp.callsign) else retreated.add(cmp.callsign)
                callouts.add(callout)
                val history = (nextRecent[cmp.id].orEmpty() + "boss_${cmp.id}_${if (isDefiant) "hold" else "pull"}").takeLast(6)
                nextRecent[cmp.id] = history
                return@forEachIndexed
            }

            val candidates = candidatesForCompanion(cmp, ctx, landmark)
            val isAftermath = ctx.beatKind == StoryBeatKind.AFTERMATH
            val filteredByPhase = candidates.filter { cand ->
                if (isAftermath) cand.aftermathOnly else !cand.aftermathOnly
            }
            val eligible = filteredByPhase.filter { cand ->
                (cand.requiredBeatIds.isEmpty() || ctx.beatId in cand.requiredBeatIds) &&
                    (cand.requiredFlags.isEmpty() || cand.requiredFlags.any { it in ctx.activeFlags })
            }.ifEmpty { filteredByPhase }

            val recentForCmp = nextRecent[cmp.id].orEmpty()
            val lastKey = recentForCmp.lastOrNull()
            val nonRecent = eligible.filter { it.key !in recentForCmp }
            val pool = when {
                nonRecent.isNotEmpty() -> nonRecent
                else -> eligible.filter { it.key != lastKey }.ifEmpty { eligible }
            }

            val scored = pool.map { cand ->
                val tagMatches = cand.tags.count { it in tags }
                val beatBonus = if (cand.requiredBeatIds.isNotEmpty() && ctx.beatId in cand.requiredBeatIds) 9 else 0
                val flagBonus = if (cand.requiredFlags.isNotEmpty() && cand.requiredFlags.any { it in ctx.activeFlags }) 5 else 0
                val freshBonus = if (cand.key !in recentForCmp) 3 else 0
                val score = tagMatches * 4 + beatBonus + flagBonus + freshBonus + cand.priorityBoost
                cand to score
            }
            val maxScore = scored.maxOf { it.second }
            val topTier = scored.filter { it.second >= maxScore - 2 }.map { it.first }
            val seed = deterministicHash("${ctx.contract.id}|${ctx.beatId}|${ctx.beatIndex}|${cmp.id}|${ctx.lastChoiceId.orEmpty()}|$slotIdx")
            val chosen = topTier[seed % topTier.size]

            val history = (recentForCmp + chosen.key).takeLast(6)
            nextRecent[cmp.id] = history

            callouts.add(
                AutonomousWingmanCallout(
                    companionId = cmp.id,
                    callsign = cmp.callsign,
                    personalityTag = cmp.personality.shortLabel,
                    actionTitle = chosen.actionTitle,
                    actionDetail = chosen.actionDetail,
                    hullDelta = chosen.hullDelta,
                    enemyPressureDelta = chosen.enemyPressureDelta,
                    bonusMethodTag = chosen.bonusMethodTag,
                    isDefiant = false,
                    accentHex = accentForCompanion(cmp)
                )
            )
        }

        return GenerationResult(
            callouts = callouts,
            defiantCallsigns = defiant,
            retreatedCallsigns = retreated,
            updatedRecentKeys = nextRecent
        )
    }

    private fun activeCombatSquad(ledger: CampaignLedger): List<Companion> {
        val assigned = ledger.roster.filter { !it.isNonCombat && it.alive && it.recruited && it.id in ledger.activeSquadIds }
        return assigned.ifEmpty { ledger.roster.filter { !it.isNonCombat && it.alive && it.recruited }.take(1) }
    }

    private fun accentForCompanion(cmp: Companion): Long = when (cmp.personality) {
        CompanionPersonality.STEADY_VETERAN,
        CompanionPersonality.SHIELD_BEARER -> 0xFF7DA36B
        CompanionPersonality.PRAGMATIC_SOLOIST -> 0xFF8C9BA5
        else -> 0xFFD69A3A
    }

    private fun deterministicHash(input: String): Int {
        var h = 2166136261L
        for (c in input) {
            h = (h xor c.code.toLong()) * 16777619L
        }
        return (h and 0x7FFFFFFFL).toInt()
    }

    private fun detectTags(ctx: SquadSituationContext): Set<SituationTag> {
        val tags = mutableSetOf<SituationTag>()
        val blob = buildString {
            append(ctx.beatId).append(' ')
            append(ctx.beatTitle).append(' ')
            append(ctx.locationBanner).append(' ')
            append(ctx.narration).append(' ')
            ctx.dialogueLines.forEach {
                append(it.speakerName).append(' ').append(it.text).append(' ')
            }
        }.lowercase()

        when (ctx.beatKind) {
            StoryBeatKind.INSERTION -> tags.add(SituationTag.INSERTION)
            StoryBeatKind.AFTERMATH -> tags.add(SituationTag.AFTERMATH)
            StoryBeatKind.BOSS_CLIMAX -> tags.add(SituationTag.BOSS_CRISIS)
            else -> Unit
        }
        if (ctx.isBossCrisis) tags.add(SituationTag.BOSS_CRISIS)

        if ("drone" in blob || "fiber" in blob || "spool" in blob || "tether" in blob) {
            tags.add(SituationTag.DRONE_SWARM)
        }
        if ("window" in blob || "parapet" in blob || "roofline" in blob || "switchhouse" in blob || "sorting shed" in blob || "signal hut" in blob || "signalman" in blob || "culvert" in blob) {
            tags.add(SituationTag.WINDOW_SPOTTERS)
        }
        if ("ashhound" in blob || "rourke" in blob || "rivet-8" in blob || "silt-2" in blob || "crane-9" in blob || "open band" in blob || ctx.beatKind == StoryBeatKind.COMMS_EXCHANGE) {
            tags.add(SituationTag.RIVAL_STANDOFF)
        }
        if ("duel" in blob || "rail capacitor" in blob || "pressure test" in blob || "sniper" in blob || "crossfire" in blob || "counterweight" in blob) {
            tags.add(SituationTag.DUEL_PRESSURE)
        }
        if ("mortar" in blob || "shell" in blob || "barrage" in blob || "artillery" in blob) {
            tags.add(SituationTag.MORTAR_BARRAGE)
        }
        if ("sulfur" in blob || "fog" in blob || "yellow steam" in blob || "mist" in blob) {
            tags.add(SituationTag.SULFUR_FOG)
        }
        if ("pipe" in blob || "conduit" in blob || "flange" in blob || "valve" in blob || "pump" in blob) {
            tags.add(SituationTag.PIPE_HAZARD)
        }
        if ("sinkhole" in blob || "grate" in blob || "wedged" in blob || "sump" in blob) {
            tags.add(SituationTag.SINKHOLE_CRISIS)
        }
        if ("clinic" in blob || "oakhaven" in blob || "generator" in blob || "respirator" in blob) {
            tags.add(SituationTag.CLINIC_PROXIMITY)
        }
        if ("civilian" in blob || "flatbed" in blob || "orderlies" in blob || "kid" in blob || "parka" in blob || "nurse" in blob) {
            tags.add(SituationTag.CIVILIANS_NEARBY)
        }
        if ("tremor" in blob || "plinth" in blob || "mast" in blob || "seismograph" in blob) {
            tags.add(SituationTag.TREMBLE_PLINTH)
        }
        if ("manifold" in blob || "crate" in blob || "crawler" in blob || "relay shack" in blob) {
            tags.add(SituationTag.SALVAGE_TENSION)
        }

        // Fight telemetry state
        val hullPct = ctx.hull.toFloat() / ctx.maxHull.coerceAtLeast(1)
        val heatPct = ctx.heat.toFloat() / ctx.heatCap.coerceAtLeast(1)
        if (hullPct < 0.55f) tags.add(SituationTag.HEAVY_DAMAGE)
        if (heatPct >= 0.68f) tags.add(SituationTag.HIGH_HEAT)
        if (ctx.ammo <= 3) tags.add(SituationTag.LOW_AMMO)

        // Player's previous choice reaction
        val badge = ctx.lastChoiceBadge.orEmpty().uppercase()
        val cid = ctx.lastChoiceId.orEmpty().lowercase()
        val methods = ctx.lastChoiceMethods
        if ("PROTECTIVE" in methods || "SHIELD" in badge || "COVER" in badge || "SAVE" in badge || "SURGICAL" in badge || "WARN" in badge) {
            tags.add(SituationTag.REACT_PROTECTIVE)
        }
        if ("FLANK" in badge || "PROBE" in badge || "flank" in cid) {
            tags.add(SituationTag.REACT_FLANK)
        }
        if ("BOLD" in methods || "BREACH" in badge || "SLAM" in badge || "CROWD" in badge || "RETURN FIRE" in badge || "PUSH BACK" in badge) {
            tags.add(SituationTag.REACT_BOLD)
        }
        if ("CLEAN" in methods || "DISCIPLINE" in badge || "HOLD LINE" in badge || "STEADY" in badge || "PRECISION" in badge) {
            tags.add(SituationTag.REACT_CLEAN)
        }
        if ("RUTHLESS" in methods || "COLLATERAL" in methods || "SHELL" in badge || "VALVE" in badge || "FINISH HIM" in badge || "AMBUSH" in badge) {
            tags.add(SituationTag.REACT_RUTHLESS)
        }
        if (ctx.lastChoiceHeatDelta <= -8 || "VENT" in badge || "SILENCE" in badge) {
            tags.add(SituationTag.REACT_VENT_HEAT)
        }
        if ("SMOKE" in badge || "BLIND" in badge || "smoke" in cid) {
            tags.add(SituationTag.REACT_SMOKE)
        }
        if ("SIPHON" in badge || "INTEL" in badge || "EW" in badge) {
            tags.add(SituationTag.REACT_INTEL)
        }

        return tags
    }

    private fun extractLandmark(ctx: SquadSituationContext): String {
        val text = "${ctx.beatTitle} ${ctx.locationBanner} ${ctx.narration}".lowercase()
        return when {
            "switchhouse" in text -> "the switchhouse lane"
            "viaduct" in text || "west span" in text -> "the viaduct span"
            "crane pit" in text || "gantry" in text -> "the gantry pit"
            "boxcar" in text || "freight" in text || "slab row" in text -> "the boxcar lane"
            "salvage basin" in text -> "the basin floor"
            "pump manifold" in text || "conduit" in text -> "the coolant conduit"
            "sulfur trench" in text -> "the sulfur trench"
            "sorting shed" in text -> "the sorting-shed wall"
            "clinic" in text -> "the clinic windbreak"
            "basalt" in text || "quarry" in text || "crusher" in text -> "the basalt terrace"
            "culvert" in text -> "the spur culvert"
            "crawler" in text || "gravel spur" in text -> "the gravel spur"
            "plinth" in text || "relay mast" in text -> "the relay plinth"
            "switchyard" in text || "track 3" in text -> "the switchyard tracks"
            "vault" in text || "aegis" in text -> "the vault floor"
            else -> ctx.contract.sector.lowercase()
        }
    }

    private fun buildBossCrisisCallout(
        ctx: SquadSituationContext,
        cmp: Companion,
        landmark: String
    ): Pair<AutonomousWingmanCallout, Boolean> {
        val stays = cmp.respectScore >= 55 || ctx.ledger.pilotScore >= 65 || (cmp.id == "cmp_kestrel" && cmp.respectScore >= 52)
        val playerCall = ctx.ledger.callsign
        if (stays) {
            val (title, detail) = when (cmp.id) {
                "cmp_kestrel" -> "Spikes the blast shutter open." to
                    "Teague cuts straight through the corporate jamming wall, jams her frame under the descending lift gate, and holds an exit angle beside $playerCall."
                "cmp_hale" -> "Anchors on your blast flank." to
                    "Rossi plants his heels on $landmark and angles his torso armor to split the core fire arc off $playerCall's cockpit."
                "cmp_droz" -> "Locks stabilizers across the vault floor." to
                    "Droz digs his heavy spades into fractured concrete and hammers the core baffles so $playerCall can clear the firing lane."
                "cmp_sato" -> "Pins the sentry optics from high steel." to
                    "Sato ignores the lift countdown and walks precision bursts across AEGIS-00's upper sensor ring to spoil its lock on $playerCall."
                "cmp_bram" -> "Steps squarely into the sentry arc." to
                    "Bram plants his heavy plate shield across $playerCall's left shoulder, eating falling concrete and shrapnel without yielding a step."
                else -> "Holds position beside $playerCall." to
                    "${cmp.callsign} rides out the seismic surge across $landmark and locks overlapping fire onto your left arc."
            }
            return AutonomousWingmanCallout(
                companionId = cmp.id,
                callsign = cmp.callsign,
                personalityTag = "HOLDING THE LINE",
                actionTitle = title,
                actionDetail = detail,
                enemyPressureDelta = 12,
                bonusMethodTag = "LOYAL",
                isDefiant = true,
                accentHex = 0xFF7DA36B
            ) to true
        } else {
            val detail = "${cmp.callsign} breaks formation across $landmark and sprints for the upper lift shaft before corporate jamming seals the gate."
            return AutonomousWingmanCallout(
                companionId = cmp.id,
                callsign = cmp.callsign,
                personalityTag = "PULLING BACK",
                actionTitle = "Cuts toward the lift shaft.",
                actionDetail = detail,
                hullDelta = -6,
                accentHex = 0xFFA8A090
            ) to false
        }
    }

    private fun candidatesForCompanion(
        cmp: Companion,
        ctx: SquadSituationContext,
        landmark: String
    ): List<CandidateAction> = when (cmp.id) {
        "cmp_hale" -> rossiCandidates(ctx, landmark)
        "cmp_kestrel" -> teagueCandidates(ctx, landmark)
        "cmp_droz" -> drozCandidates(ctx, landmark)
        "cmp_sato" -> satoCandidates(ctx, landmark)
        "cmp_bram" -> bramCandidates(ctx, landmark)
        else -> when (cmp.personality) {
            CompanionPersonality.STEADY_VETERAN -> rossiCandidates(ctx, landmark, cmp.callsign)
            CompanionPersonality.BOLD_FLANKER -> teagueCandidates(ctx, landmark, cmp.callsign)
            CompanionPersonality.TEAM_ANCHOR -> drozCandidates(ctx, landmark, cmp.callsign)
            CompanionPersonality.PRAGMATIC_SOLOIST -> satoCandidates(ctx, landmark, cmp.callsign)
            CompanionPersonality.SHIELD_BEARER -> bramCandidates(ctx, landmark, cmp.callsign)
            else -> rossiCandidates(ctx, landmark, cmp.callsign)
        }
    }

    private fun rossiCandidates(
        ctx: SquadSituationContext,
        landmark: String,
        name: String = "Rossi"
    ): List<CandidateAction> = listOf(
        // OP-1A & Insertion / Drones / Windows
        CandidateAction(
            key = "rossi_1a_spacing",
            tags = setOf(SituationTag.INSERTION, SituationTag.WINDOW_SPOTTERS),
            requiredBeatIds = setOf("op1a_b1_insertion"),
            actionTitle = "Locks forty-meter spacing on the span.",
            actionDetail = "$name sweeps the brick switchhouse windows from the outside rail, keeping his point-defense dome tuned to the sleet line.",
            hullDelta = 3,
            enemyPressureDelta = 6,
            bonusMethodTag = "CLEAN",
            priorityBoost = 3
        ),
        CandidateAction(
            key = "rossi_1a_pd_screen",
            tags = setOf(SituationTag.DRONE_SWARM, SituationTag.WINDOW_SPOTTERS),
            requiredBeatIds = setOf("op1a_b2_contact"),
            actionTitle = "Shreds a trailing fiber drone.",
            actionDetail = "$name tracks a glass filament off the second-story sill and rips the shaped-charge hull apart ten meters short of your shoulder.",
            hullDelta = 4,
            enemyPressureDelta = 8,
            bonusMethodTag = "CLEAN",
            priorityBoost = 3
        ),
        CandidateAction(
            key = "rossi_1a_embankment_watch",
            tags = setOf(SituationTag.RIVAL_STANDOFF, SituationTag.SULFUR_FOG),
            requiredBeatIds = setOf("op1a_b3_escalation"),
            actionTitle = "Squares his chest plate to the mist.",
            actionDetail = "$name pivots smoothly off the downed Burner and anchors your left arc against the dark silhouette closing down the west ramp.",
            hullDelta = 3,
            enemyPressureDelta = 6,
            bonusMethodTag = "CLEAN",
            priorityBoost = 3
        ),
        CandidateAction(
            key = "rossi_1a_rourke_trigger",
            tags = setOf(SituationTag.RIVAL_STANDOFF),
            requiredBeatIds = setOf("op1a_b4_rourke"),
            actionTitle = "Holds rock-steady sights on Ashhound.",
            actionDetail = "$name keeps his barrel indexed on Rourke's rail mount without flinching, forcing the rival veteran to split his firing solution.",
            enemyPressureDelta = 8,
            bonusMethodTag = "CLEAN",
            priorityBoost = 4
        ),
        CandidateAction(
            key = "rossi_1a_dust_anchor",
            tags = setOf(SituationTag.DUEL_PRESSURE, SituationTag.CIVILIANS_NEARBY),
            requiredBeatIds = setOf("op1a_b5_pressure"),
            actionTitle = "Braces against the shockwave dust.",
            actionDetail = "$name plants his heels through the blinding concrete cloud and lays a tight suppression line across Rourke's firing lane.",
            hullDelta = 4,
            enemyPressureDelta = 9,
            bonusMethodTag = "PROTECTIVE",
            priorityBoost = 3
        ),
        CandidateAction(
            key = "rossi_1a_triangle",
            tags = setOf(SituationTag.RIVAL_STANDOFF, SituationTag.REACT_CLEAN),
            requiredBeatIds = setOf("op1a_b6_disengage"),
            actionTitle = "Closes the firing triangle.",
            actionDetail = "$name steps two paces left through the parting smoke to deny Rourke a clean exit angle until the dark frame vanishes into the mist.",
            enemyPressureDelta = 7,
            bonusMethodTag = "CLEAN",
            priorityBoost = 3
        ),
        // General combat pool
        CandidateAction(
            key = "rossi_gen_pd_curtain",
            tags = setOf(SituationTag.DRONE_SWARM, SituationTag.WINDOW_SPOTTERS),
            actionTitle = "Puts a point-defense curtain overhead.",
            actionDetail = "$name sweeps the upper masonry around $landmark from the outside and mulches two low-flying drones before they reach your vents.",
            hullDelta = 4,
            enemyPressureDelta = 7,
            bonusMethodTag = "CLEAN"
        ),
        CandidateAction(
            key = "rossi_gen_flank_cover",
            tags = setOf(SituationTag.REACT_FLANK, SituationTag.INSERTION),
            actionTitle = "Anchors the center while the flank shifts.",
            actionDetail = "$name slows his stride along $landmark and trades measured bursts to keep enemy barrels pinned off your flanker's route.",
            enemyPressureDelta = 9,
            bonusMethodTag = "CLEAN"
        ),
        CandidateAction(
            key = "rossi_gen_heavy_damage",
            tags = setOf(SituationTag.HEAVY_DAMAGE, SituationTag.REACT_PROTECTIVE),
            actionTitle = "Steps across your damaged side.",
            actionDetail = "$name sees your armor plating smoking on $landmark and shifts half a chassis width into the lane to soak the next burst.",
            hullDelta = 5,
            enemyPressureDelta = 6,
            bonusMethodTag = "PROTECTIVE",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "rossi_gen_cool_cover",
            tags = setOf(SituationTag.HIGH_HEAT, SituationTag.REACT_VENT_HEAT),
            actionTitle = "Covers your heat-vent cycle.",
            actionDetail = "$name walks disciplined three-round bursts across $landmark so you can bleed reactor heat without taking return fire.",
            hullDelta = 3,
            enemyPressureDelta = 8,
            bonusMethodTag = "CLEAN",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "rossi_gen_ammo_cadence",
            tags = setOf(SituationTag.LOW_AMMO, SituationTag.DUEL_PRESSURE),
            actionTitle = "Takes over suppression fire.",
            actionDetail = "$name notices your hopper counter dipping low and shoulders the suppression cadence across $landmark to buy you clean aimed shots.",
            enemyPressureDelta = 10,
            bonusMethodTag = "CLEAN",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "rossi_gen_fog_spacing",
            tags = setOf(SituationTag.SULFUR_FOG, SituationTag.PIPE_HAZARD),
            actionTitle = "Checks footing along the conduit shadow.",
            actionDetail = "$name keeps his radar tilted low over $landmark, flagging soft silt and keeping stray rounds well clear of the pressurized pipe.",
            hullDelta = 3,
            enemyPressureDelta = 7,
            bonusMethodTag = "CLEAN"
        ),
        CandidateAction(
            key = "rossi_gen_sump_hold",
            tags = setOf(SituationTag.SINKHOLE_CRISIS),
            actionTitle = "Keeps the center lane sealed.",
            actionDetail = "$name clears a jammed auto-turret belt under fire and locks his cannon onto the trench lip so the ambush cannot roll your flank.",
            hullDelta = 3,
            enemyPressureDelta = 9,
            bonusMethodTag = "CLEAN",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "rossi_gen_clinic_arc",
            tags = setOf(SituationTag.CLINIC_PROXIMITY),
            actionTitle = "Angles fire uphill off the clinic.",
            actionDetail = "$name shifts to the north rim of $landmark, keeping every burst angled into solid basalt well clear of the whitewashed walls below.",
            enemyPressureDelta = 8,
            bonusMethodTag = "PROTECTIVE",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "rossi_gen_mortar_pace",
            tags = setOf(SituationTag.MORTAR_BARRAGE),
            actionTitle = "Breaks stride between mortar thumps.",
            actionDetail = "$name calls the four-second shell arc over the net and staggers his footing across $landmark to pull counter-battery fire off your heels.",
            hullDelta = 4,
            enemyPressureDelta = 8,
            bonusMethodTag = "CLEAN",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "rossi_gen_tremor_brace",
            tags = setOf(SituationTag.TREMBLE_PLINTH),
            actionTitle = "Plants his heels against the tremor.",
            actionDetail = "$name drops his center of gravity as the concrete shifts underfoot and puts a clean burst into a staggered escort's shoulder mount.",
            enemyPressureDelta = 10,
            bonusMethodTag = "CLEAN",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "rossi_gen_smoke_reset",
            tags = setOf(SituationTag.REACT_SMOKE, SituationTag.RIVAL_STANDOFF),
            actionTitle = "Shifts through the phosphor haze.",
            actionDetail = "$name uses your smoke curtain on $landmark to reposition onto solid concrete, resetting the lance's crossfire line.",
            hullDelta = 3,
            enemyPressureDelta = 7,
            bonusMethodTag = "CLEAN"
        ),
        CandidateAction(
            key = "rossi_gen_bold_followup",
            tags = setOf(SituationTag.REACT_BOLD, SituationTag.DUEL_PRESSURE),
            actionTitle = "Locks down the second barrel.",
            actionDetail = "$name doesn't waste breath arguing with your charge—he pins the escort's firing arc so nothing blindsides you on $landmark.",
            enemyPressureDelta = 10,
            bonusMethodTag = "CLEAN"
        ),
        CandidateAction(
            key = "rossi_gen_ruthless_check",
            tags = setOf(SituationTag.REACT_RUTHLESS, SituationTag.SALVAGE_TENSION),
            actionTitle = "Tightens his perimeter watch.",
            actionDetail = "$name says nothing about the blast damage, just sweeps the dust cloud on $landmark with cold NCO discipline for any surviving guns.",
            enemyPressureDelta = 8,
            bonusMethodTag = "CLEAN"
        ),
        CandidateAction(
            key = "rossi_flag_1c_hold",
            tags = setOf(SituationTag.DUEL_PRESSURE, SituationTag.TREMBLE_PLINTH),
            requiredFlags = setOf("1c_held_hale_line"),
            actionTitle = "Mirrors your firing cadence cleanly.",
            actionDetail = "$name trusts your spacing without checking twice, walking paired bursts across $landmark right on your beat.",
            hullDelta = 3,
            enemyPressureDelta = 10,
            bonusMethodTag = "CLEAN",
            priorityBoost = 1
        ),
        CandidateAction(
            key = "rossi_gen_intel_cover",
            tags = setOf(SituationTag.REACT_INTEL, SituationTag.SALVAGE_TENSION),
            actionTitle = "Screens your antenna angle.",
            actionDetail = "$name keeps his chassis angled toward the open lane on $landmark while your comms mast holds steady against the outside wall.",
            hullDelta = 3,
            enemyPressureDelta = 6,
            bonusMethodTag = "PROTECTIVE"
        ),
        // AFTERMATH ONLY (no attacks)
        CandidateAction(
            key = "rossi_after_viaduct",
            tags = setOf(SituationTag.AFTERMATH, SituationTag.CIVILIANS_NEARBY),
            requiredBeatIds = setOf("op1a_b7_aftermath"),
            aftermathOnly = true,
            actionTitle = "Watches the rail curve down-valley.",
            actionDetail = "$name keeps his barrel lowered and his optics on the approaching headlamp while giving you space to settle the deck.",
            bonusMethodTag = "CLEAN",
            priorityBoost = 4
        ),
        CandidateAction(
            key = "rossi_after_perimeter",
            tags = setOf(SituationTag.AFTERMATH),
            aftermathOnly = true,
            actionTitle = "Sweeps the dead hulls on thermal.",
            actionDetail = "$name walks a slow arc around the smoking wreckage on $landmark, verifying cooled reactors before clearing the lance to extract.",
            bonusMethodTag = "CLEAN"
        ),
        CandidateAction(
            key = "rossi_after_clinic",
            tags = setOf(SituationTag.AFTERMATH, SituationTag.CLINIC_PROXIMITY),
            aftermathOnly = true,
            actionTitle = "Holds the upper ridge for extraction.",
            actionDetail = "$name watches the north service cut above $landmark, making sure Silt-2 keeps moving downhill while your frame kneels by the stoop.",
            bonusMethodTag = "PROTECTIVE",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "rossi_after_extract",
            tags = setOf(SituationTag.AFTERMATH),
            aftermathOnly = true,
            actionTitle = "Covers the climb back to Bay 2.",
            actionDetail = "$name checks his ammo counter, vents pale steam off his shoulders, and takes rear guard along the exit ramp.",
            bonusMethodTag = "CLEAN"
        )
    )

    private fun teagueCandidates(
        ctx: SquadSituationContext,
        landmark: String,
        name: String = "Teague"
    ): List<CandidateAction> = listOf(
        // OP-1A specific beats
        CandidateAction(
            key = "tig_1a_low_pier",
            tags = setOf(SituationTag.INSERTION, SituationTag.WINDOW_SPOTTERS),
            requiredBeatIds = setOf("op1a_b1_insertion"),
            actionTitle = "Slips under the rusted rail deck.",
            actionDetail = "$name cuts low along the wet viaduct piers with her reactor throttled down, hunting a cross-angle behind the stalled ore car.",
            enemyPressureDelta = 11,
            bonusMethodTag = "FAST",
            priorityBoost = 3
        ),
        CandidateAction(
            key = "tig_1a_burner_flank",
            tags = setOf(SituationTag.DRONE_SWARM, SituationTag.WINDOW_SPOTTERS),
            requiredBeatIds = setOf("op1a_b2_contact"),
            actionTitle = "Herds the second Burner off cover.",
            actionDetail = "$name darts past the derailed ore car and whips a snap burst across the right Burner's shins so he cannot double-team your lane.",
            enemyPressureDelta = 12,
            bonusMethodTag = "BOLD",
            priorityBoost = 3
        ),
        CandidateAction(
            key = "tig_1a_hopper_perch",
            tags = setOf(SituationTag.RIVAL_STANDOFF, SituationTag.SULFUR_FOG),
            requiredBeatIds = setOf("op1a_b3_escalation"),
            actionTitle = "Vaults onto the rusted ore hopper.",
            actionDetail = "$name climbs the cold rail car roof to grab an elevated sightline over the gray sleet before the new contact clears the ramp.",
            enemyPressureDelta = 9,
            bonusMethodTag = "FAST",
            priorityBoost = 3
        ),
        CandidateAction(
            key = "tig_1a_rourke_creep",
            tags = setOf(SituationTag.RIVAL_STANDOFF),
            requiredBeatIds = setOf("op1a_b4_rourke"),
            actionTitle = "Creeps two meters behind the ore car.",
            actionDetail = "$name bleeds her servos to a whisper, inching toward Ashhound's blind side while his barrel stays locked on the center span.",
            enemyPressureDelta = 10,
            bonusMethodTag = "BOLD",
            priorityBoost = 4
        ),
        CandidateAction(
            key = "tig_1a_pressure_feint",
            tags = setOf(SituationTag.DUEL_PRESSURE),
            requiredBeatIds = setOf("op1a_b5_pressure"),
            actionTitle = "Feints across the rail car gap.",
            actionDetail = "$name flashes her shoulder beacon along the wet steel to tug Rourke's aim a fraction off your dust-blinded canopy.",
            hullDelta = 2,
            enemyPressureDelta = 11,
            bonusMethodTag = "BOLD",
            priorityBoost = 3
        ),
        CandidateAction(
            key = "tig_1a_high_overwatch",
            tags = setOf(SituationTag.RIVAL_STANDOFF),
            requiredBeatIds = setOf("op1a_b6_disengage"),
            actionTitle = "Tracks Rourke's retreat from high steel.",
            actionDetail = "$name keeps her Scout perched above the parting smoke, painting the dark silhouette until it dissolves past the quarry cut.",
            enemyPressureDelta = 8,
            bonusMethodTag = "FAST",
            priorityBoost = 3
        ),
        // General combat pool
        CandidateAction(
            key = "tig_gen_alley_cut",
            tags = setOf(SituationTag.INSERTION, SituationTag.REACT_FLANK),
            actionTitle = "Slips the narrow flank lane.",
            actionDetail = "$name threads her light Scout through the tight steel gap along $landmark, pulling enemy sensors sideways off your approach.",
            enemyPressureDelta = 12,
            bonusMethodTag = "FAST"
        ),
        CandidateAction(
            key = "tig_gen_spike_lunge",
            tags = setOf(SituationTag.DUEL_PRESSURE, SituationTag.REACT_BOLD),
            actionTitle = "Drives in with the pile spike.",
            actionDetail = "$name catches a staggered flanker pivoting too slow on $landmark and punches a tungsten spike straight through his hip joint.",
            enemyPressureDelta = 13,
            bonusMethodTag = "BOLD"
        ),
        CandidateAction(
            key = "tig_gen_drone_snipe",
            tags = setOf(SituationTag.DRONE_SWARM, SituationTag.WINDOW_SPOTTERS),
            actionTitle = "Shears a tether spool mid-arc.",
            actionDetail = "$name whips a rapid burst beneath the roofline outside $landmark, snapping a fiber guide wire so the drone spins blind into mud.",
            hullDelta = 2,
            enemyPressureDelta = 9,
            bonusMethodTag = "FAST"
        ),
        CandidateAction(
            key = "tig_gen_mortar_sprint",
            tags = setOf(SituationTag.MORTAR_BARRAGE),
            actionTitle = "Sprints sideways across the shell arc.",
            actionDetail = "$name refuses to walk a straight line on $landmark, drawing the spotter laser away from your slower frame as gravel erupts behind her heels.",
            hullDelta = 3,
            enemyPressureDelta = 11,
            bonusMethodTag = "FAST",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "tig_gen_fog_ghost",
            tags = setOf(SituationTag.SULFUR_FOG, SituationTag.PIPE_HAZARD),
            actionTitle = "Hops the steel conduit shadow.",
            actionDetail = "$name skirts the hissing flange valves on $landmark, vanishing into yellow mist to spot the enemy barrels from thirty meters off-axis.",
            enemyPressureDelta = 11,
            bonusMethodTag = "FAST",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "tig_gen_sump_grit",
            tags = setOf(SituationTag.SINKHOLE_CRISIS),
            actionTitle = "Torques her pinned ankle against the grate.",
            actionDetail = "$name pops emergency flare canisters from her waist rack to spoil the raider's glass shot while wrenching her Scout out of the black mud.",
            enemyPressureDelta = 9,
            bonusMethodTag = "BOLD",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "tig_gen_clinic_skirt",
            tags = setOf(SituationTag.CLINIC_PROXIMITY),
            actionTitle = "Flanks high along the basalt wall.",
            actionDetail = "$name keeps her light footfalls far uphill from the taped clinic glass, swinging wide to flush the enemy escort off its rock shelf.",
            enemyPressureDelta = 11,
            bonusMethodTag = "FAST",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "tig_gen_damage_screen",
            tags = setOf(SituationTag.HEAVY_DAMAGE, SituationTag.REACT_PROTECTIVE),
            actionTitle = "Draws fire off your smoking hull.",
            actionDetail = "$name cuts aggressively across the open lane on $landmark, lighting up her thrusters to yank enemy reticles off your cracked plating.",
            hullDelta = 3,
            enemyPressureDelta = 11,
            bonusMethodTag = "BOLD",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "tig_gen_heat_distract",
            tags = setOf(SituationTag.HIGH_HEAT, SituationTag.REACT_VENT_HEAT),
            actionTitle = "Keeps pressure on while you cool.",
            actionDetail = "$name harasses the far flank of $landmark with quick darting bursts, buying your radiators ten quiet seconds to dump steam.",
            enemyPressureDelta = 10,
            bonusMethodTag = "FAST",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "tig_gen_low_ammo",
            tags = setOf(SituationTag.LOW_AMMO),
            actionTitle = "Closes to melee range to save brass.",
            actionDetail = "$name spots your low hopper telemetry and surges forward on $landmark with her pile spike extended to crack the nearest guard.",
            enemyPressureDelta = 12,
            bonusMethodTag = "BOLD",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "tig_gen_tremor_dash",
            tags = setOf(SituationTag.TREMBLE_PLINTH),
            actionTitle = "Rides the tremor across the rails.",
            actionDetail = "$name stays light on her toes as the switchyard concrete shudders, darting behind the stumbling escort before he recovers balance.",
            enemyPressureDelta = 12,
            bonusMethodTag = "FAST",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "tig_gen_smoke_slip",
            tags = setOf(SituationTag.REACT_SMOKE, SituationTag.RIVAL_STANDOFF),
            actionTitle = "Slips through the gray smoke veil.",
            actionDetail = "$name uses the rolling phosphor cloud across $landmark to break lock and pop up twenty meters further down the rival's flank.",
            enemyPressureDelta = 10,
            bonusMethodTag = "FAST"
        ),
        CandidateAction(
            key = "tig_gen_salvage_watch",
            tags = setOf(SituationTag.SALVAGE_TENSION, SituationTag.REACT_INTEL),
            actionTitle = "Covers the crawler approach lane.",
            actionDetail = "$name parks her lean Scout beside the broken boom on $landmark, keeping her optics glued to the ridge while you work the objective.",
            enemyPressureDelta = 8,
            bonusMethodTag = "FAST"
        ),
        CandidateAction(
            key = "tig_flag_bailed_loyal",
            tags = setOf(SituationTag.DUEL_PRESSURE, SituationTag.HEAVY_DAMAGE),
            requiredFlags = setOf("1c_bailed_vex"),
            actionTitle = "Sticks tight on your blind shoulder.",
            actionDetail = "$name hasn't forgotten the sulfur sump—she stays half a stride off your flank on $landmark and snaps a flare into an incoming lock.",
            hullDelta = 4,
            enemyPressureDelta = 11,
            bonusMethodTag = "PROTECTIVE",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "tig_flag_cold_solo",
            tags = setOf(SituationTag.DUEL_PRESSURE, SituationTag.RIVAL_STANDOFF),
            requiredFlags = setOf("1c_held_hale_line"),
            actionTitle = "Runs a wide, silent solo arc.",
            actionDetail = "$name keeps her mic clipped and swings far outside your firing lane on $landmark, hunting her own kill angle without waiting for a call.",
            enemyPressureDelta = 11,
            bonusMethodTag = "BOLD",
            priorityBoost = 1
        ),
        // AFTERMATH ONLY (no attacks)
        CandidateAction(
            key = "tig_after_viaduct",
            tags = setOf(SituationTag.AFTERMATH, SituationTag.CIVILIANS_NEARBY),
            requiredBeatIds = setOf("op1a_b7_aftermath"),
            aftermathOnly = true,
            actionTitle = "Holds the far railing in silence.",
            actionDetail = "$name lowers her carbine beside the service stairs and keeps her optics fixed on the dark valley while you handle the kid.",
            bonusMethodTag = "FAST",
            priorityBoost = 4
        ),
        CandidateAction(
            key = "tig_after_wreck_scan",
            tags = setOf(SituationTag.AFTERMATH),
            aftermathOnly = true,
            actionTitle = "Checks the downed frames for live spares.",
            actionDetail = "$name circles the cooling wreckage across $landmark with her weapon safed, flagging salvageable actuators before extraction.",
            bonusMethodTag = "FAST"
        ),
        CandidateAction(
            key = "tig_after_overwatch",
            tags = setOf(SituationTag.AFTERMATH, SituationTag.CLINIC_PROXIMITY),
            aftermathOnly = true,
            actionTitle = "Keeps high watch over the exit road.",
            actionDetail = "$name perches on the rim above $landmark, checking thermal sweeps along the cut until the lance clears the gate.",
            bonusMethodTag = "CLEAN"
        ),
        CandidateAction(
            key = "tig_after_cool_down",
            tags = setOf(SituationTag.AFTERMATH),
            aftermathOnly = true,
            actionTitle = "Bleeds steam and clears her optics.",
            actionDetail = "$name wipers gray grit off her cracked viewport glass and falls in lightly on your left flank for the walk back to Bay 2.",
            bonusMethodTag = "CLEAN"
        )
    )

    private fun drozCandidates(
        ctx: SquadSituationContext,
        landmark: String,
        name: String = "Droz"
    ): List<CandidateAction> = listOf(
        CandidateAction(
            key = "droz_gen_spades",
            tags = setOf(SituationTag.INSERTION, SituationTag.DUEL_PRESSURE),
            actionTitle = "Locks recoil spades into the concrete.",
            actionDetail = "$name anchors his heavy chassis on $landmark and arcs a high-angle shell behind enemy cover to flush their spotters.",
            enemyPressureDelta = 13,
            bonusMethodTag = if (ctx.contract.company == CompanyClient.RIMLINE) "COLLATERAL" else "RUTHLESS"
        ),
        CandidateAction(
            key = "droz_gen_counterbattery",
            tags = setOf(SituationTag.MORTAR_BARRAGE),
            actionTitle = "Walks counter-battery onto the mortar.",
            actionDetail = "$name tracks the incoming shell plume across $landmark and answers with a heavy airburst that forces the rival gun to shift.",
            hullDelta = 3,
            enemyPressureDelta = 14,
            bonusMethodTag = "BOLD",
            priorityBoost = 3
        ),
        CandidateAction(
            key = "droz_gen_roof_suppress",
            tags = setOf(SituationTag.WINDOW_SPOTTERS, SituationTag.DRONE_SWARM),
            actionTitle = "Airbursts high above the parapet.",
            actionDetail = "$name times a fused shell twenty feet above the outside roofline on $landmark, rattling the spotters off the ledge without collapsing the wall.",
            enemyPressureDelta = 12,
            bonusMethodTag = "CLEAN"
        ),
        CandidateAction(
            key = "droz_gen_clinic_hold",
            tags = setOf(SituationTag.CLINIC_PROXIMITY, SituationTag.CIVILIANS_NEARBY),
            actionTitle = "Switches to inert smoke shells.",
            actionDetail = "$name racks his high-explosive tray back and lobs twin smoke canisters across $landmark so shockwaves stay off the clinic windows.",
            hullDelta = 3,
            enemyPressureDelta = 8,
            bonusMethodTag = "PROTECTIVE",
            priorityBoost = 3
        ),
        CandidateAction(
            key = "droz_gen_pipe_care",
            tags = setOf(SituationTag.PIPE_HAZARD, SituationTag.SULFUR_FOG),
            actionTitle = "Puts a direct-fire slug past the conduit.",
            actionDetail = "$name lowers his barrel into flat trajectory along $landmark, skipping splash away from the pressurized pipe flanges.",
            enemyPressureDelta = 11,
            bonusMethodTag = "CLEAN",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "droz_gen_damage_cover",
            tags = setOf(SituationTag.HEAVY_DAMAGE, SituationTag.HIGH_HEAT),
            actionTitle = "Drops a heavy screen in front of you.",
            actionDetail = "$name lays a wall of smoke and concussion shells across $landmark, forcing enemy reticles off your damaged hull while you recover.",
            hullDelta = 4,
            enemyPressureDelta = 10,
            bonusMethodTag = "PROTECTIVE",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "droz_gen_rival_pin",
            tags = setOf(SituationTag.RIVAL_STANDOFF, SituationTag.TREMBLE_PLINTH),
            actionTitle = "Brackets the rival's exit lane.",
            actionDetail = "$name ranges his breech onto the concrete behind the rival on $landmark, denying any easy fallback line.",
            enemyPressureDelta = 11,
            bonusMethodTag = "BOLD"
        ),
        CandidateAction(
            key = "droz_gen_low_ammo",
            tags = setOf(SituationTag.LOW_AMMO, SituationTag.REACT_BOLD),
            actionTitle = "Carries the heavy fire load.",
            actionDetail = "$name steps up his loading cadence on $landmark so you can conserve your last hopper rounds for the finishing shot.",
            enemyPressureDelta = 13,
            bonusMethodTag = "BOLD"
        ),
        CandidateAction(
            key = "droz_after_breech",
            tags = setOf(SituationTag.AFTERMATH),
            aftermathOnly = true,
            actionTitle = "Clears his breech and lifts spades.",
            actionDetail = "$name vents cordite haze from his turret ring on $landmark and falls in at the rear of the column for extraction.",
            bonusMethodTag = "CLEAN"
        ),
        CandidateAction(
            key = "droz_after_watch",
            tags = setOf(SituationTag.AFTERMATH),
            aftermathOnly = true,
            actionTitle = "Holds long overwatch on the rim.",
            actionDetail = "$name keeps his rangefinder sweeping the far ridgeline above $landmark until the rest of the lance clears the sector.",
            bonusMethodTag = "PROTECTIVE"
        )
    )

    private fun satoCandidates(
        ctx: SquadSituationContext,
        landmark: String,
        name: String = "Sato"
    ): List<CandidateAction> = listOf(
        CandidateAction(
            key = "sato_gen_ridge_angle",
            tags = setOf(SituationTag.INSERTION, SituationTag.RIVAL_STANDOFF),
            actionTitle = "Takes a cold long-wire angle.",
            actionDetail = "$name stays clear of the main choke on $landmark and picks off a flanker's sensor mast from long range.",
            enemyPressureDelta = 10,
            bonusMethodTag = "CLEAN"
        ),
        CandidateAction(
            key = "sato_gen_spool_cut",
            tags = setOf(SituationTag.DRONE_SWARM, SituationTag.WINDOW_SPOTTERS),
            actionTitle = "Picks the drone relay off the sill.",
            actionDetail = "$name threads a single precision shot across the exterior lintel on $landmark, cutting the fiber feed without touching the masonry.",
            hullDelta = 3,
            enemyPressureDelta = 9,
            bonusMethodTag = "CLEAN",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "sato_gen_actuator_shot",
            tags = setOf(SituationTag.DUEL_PRESSURE, SituationTag.TREMBLE_PLINTH),
            actionTitle = "Tags an enemy knee actuator.",
            actionDetail = "$name waits out the smoke on $landmark and puts two surgical slugs into a moving frame's exposed hip piston.",
            enemyPressureDelta = 12,
            bonusMethodTag = "CLEAN"
        ),
        CandidateAction(
            key = "sato_gen_spotter_blind",
            tags = setOf(SituationTag.MORTAR_BARRAGE, SituationTag.CLINIC_PROXIMITY),
            actionTitle = "Snipes the laser rangefinder.",
            actionDetail = "$name spots the faint glint outside $landmark and shatters the spotter's tripod optic with one cold shot.",
            hullDelta = 4,
            enemyPressureDelta = 9,
            bonusMethodTag = "CLEAN",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "sato_gen_fog_thermal",
            tags = setOf(SituationTag.SULFUR_FOG, SituationTag.PIPE_HAZARD),
            actionTitle = "Reads barrel bloom through the mist.",
            actionDetail = "$name ignores the thermal ghosts on $landmark and tracks muzzle flashes directly, forcing an enemy gunner back behind cover.",
            enemyPressureDelta = 10,
            bonusMethodTag = "CLEAN"
        ),
        CandidateAction(
            key = "sato_gen_damage_relief",
            tags = setOf(SituationTag.HEAVY_DAMAGE, SituationTag.HIGH_HEAT, SituationTag.LOW_AMMO),
            actionTitle = "Punishes the lead barrel from afar.",
            actionDetail = "$name cracks the weapon housing of the hostile pressing you on $landmark, buying you breathing room without risking her own paint.",
            hullDelta = 3,
            enemyPressureDelta = 10,
            bonusMethodTag = "CLEAN"
        ),
        CandidateAction(
            key = "sato_gen_intel_overwatch",
            tags = setOf(SituationTag.SALVAGE_TENSION, SituationTag.REACT_INTEL),
            actionTitle = "Logs approach bearings from high ground.",
            actionDetail = "$name holds quiet overwatch above $landmark, marking recovery vehicles and rival silhouettes well before they crest the rise.",
            enemyPressureDelta = 7,
            bonusMethodTag = "CLEAN"
        ),
        CandidateAction(
            key = "sato_after_thermal",
            tags = setOf(SituationTag.AFTERMATH),
            aftermathOnly = true,
            actionTitle = "Audits the ridge on cold optics.",
            actionDetail = "$name stays perched off the main road above $landmark, confirming zero trailing thermal signatures before heading back.",
            bonusMethodTag = "CLEAN"
        ),
        CandidateAction(
            key = "sato_after_clean_exit",
            tags = setOf(SituationTag.AFTERMATH),
            aftermathOnly = true,
            actionTitle = "Packs her long barrel and trails the lance.",
            actionDetail = "$name cycles her coolant louvers shut and keeps wide spacing along the rim road out of $landmark.",
            bonusMethodTag = "CLEAN"
        )
    )

    private fun bramCandidates(
        ctx: SquadSituationContext,
        landmark: String,
        name: String = "Bram"
    ): List<CandidateAction> = listOf(
        CandidateAction(
            key = "bram_gen_era_block",
            tags = setOf(SituationTag.DUEL_PRESSURE, SituationTag.HEAVY_DAMAGE),
            actionTitle = "Body-blocks an incoming burst.",
            actionDetail = "$name steps smoothly across your lane on $landmark, letting his reactive plates soak tracers aimed at your cockpit glass.",
            hullDelta = 6,
            enemyPressureDelta = 6,
            bonusMethodTag = "PROTECTIVE",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "bram_gen_point_walk",
            tags = setOf(SituationTag.INSERTION, SituationTag.WINDOW_SPOTTERS, SituationTag.DRONE_SWARM),
            actionTitle = "Leads with his sloped glacis plate.",
            actionDetail = "$name angles his heavy shield armor toward the exterior windows on $landmark, drawing drone locks away from the lighter frames.",
            hullDelta = 5,
            enemyPressureDelta = 7,
            bonusMethodTag = "PROTECTIVE"
        ),
        CandidateAction(
            key = "bram_gen_clinic_wall",
            tags = setOf(SituationTag.CLINIC_PROXIMITY, SituationTag.CIVILIANS_NEARBY),
            actionTitle = "Parks steel between fire and bystanders.",
            actionDetail = "$name wedges his heavy frame across the firing arc on $landmark so stray splinters hammer his shoulder plate instead of civilian cover.",
            hullDelta = 4,
            enemyPressureDelta = 7,
            bonusMethodTag = "PROTECTIVE",
            priorityBoost = 3
        ),
        CandidateAction(
            key = "bram_gen_cool_shield",
            tags = setOf(SituationTag.HIGH_HEAT, SituationTag.REACT_VENT_HEAT, SituationTag.LOW_AMMO),
            actionTitle = "Holds a steel umbrella while you vent.",
            actionDetail = "$name plants both feet in front of your chassis on $landmark, absorbing shrapnel while your vents dump white steam.",
            hullDelta = 5,
            enemyPressureDelta = 6,
            bonusMethodTag = "PROTECTIVE",
            priorityBoost = 2
        ),
        CandidateAction(
            key = "bram_gen_mortar_brace",
            tags = setOf(SituationTag.MORTAR_BARRAGE, SituationTag.TREMBLE_PLINTH),
            actionTitle = "Leans into the blast concussion.",
            actionDetail = "$name locks his heavy knee joints against the shockwave on $landmark and keeps steady short-range fire on the pushing escorts.",
            hullDelta = 4,
            enemyPressureDelta = 8,
            bonusMethodTag = "PROTECTIVE"
        ),
        CandidateAction(
            key = "bram_gen_sump_pull",
            tags = setOf(SituationTag.SINKHOLE_CRISIS, SituationTag.SULFUR_FOG, SituationTag.PIPE_HAZARD),
            actionTitle = "Covers the muddy trench edge.",
            actionDetail = "$name plants himself on solid concrete beside $landmark, screening the squad's flank while footing stabilizes.",
            hullDelta = 5,
            enemyPressureDelta = 7,
            bonusMethodTag = "PROTECTIVE"
        ),
        CandidateAction(
            key = "bram_gen_standoff_wall",
            tags = setOf(SituationTag.RIVAL_STANDOFF, SituationTag.SALVAGE_TENSION),
            actionTitle = "Squares his shield to the rival.",
            actionDetail = "$name shifts half a pace forward on $landmark, giving the enemy pilot nothing clean to aim at except sloped slab steel.",
            hullDelta = 4,
            enemyPressureDelta = 7,
            bonusMethodTag = "PROTECTIVE"
        ),
        CandidateAction(
            key = "bram_after_rearguard",
            tags = setOf(SituationTag.AFTERMATH),
            aftermathOnly = true,
            actionTitle = "Takes heavy rear guard for extraction.",
            actionDetail = "$name checks his scored reactive blocks on $landmark and holds the rear of the column until every frame clears the gate.",
            bonusMethodTag = "PROTECTIVE"
        ),
        CandidateAction(
            key = "bram_after_civilian_watch",
            tags = setOf(SituationTag.AFTERMATH, SituationTag.CLINIC_PROXIMITY, SituationTag.CIVILIANS_NEARBY),
            aftermathOnly = true,
            actionTitle = "Stands quiet watch by the perimeter.",
            actionDetail = "$name powers his weapons to standby on $landmark and shields the lane while the lance finishes its post-fight checks.",
            bonusMethodTag = "PROTECTIVE"
        )
    )
}
