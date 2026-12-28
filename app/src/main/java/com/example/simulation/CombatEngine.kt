package com.example.simulation

import com.example.domain.ActiveCommsScene
import com.example.domain.BossSubsystem
import com.example.domain.Building
import com.example.domain.BuildingKind
import com.example.domain.CampaignLedger
import com.example.domain.CatalogData
import com.example.domain.CombatUnit
import com.example.domain.Contract
import com.example.domain.EjectOutcome
import com.example.domain.FiberDrone
import com.example.domain.FloatingCallout
import com.example.domain.FxParticle
import com.example.domain.MechClass
import com.example.domain.MissionReplay
import com.example.domain.MissionSummary
import com.example.domain.OrderAction
import com.example.domain.Projectile
import com.example.domain.ProjectileKind
import com.example.domain.RadioSubtitle
import com.example.domain.ReplayTick
import com.example.domain.RollOutcome
import com.example.domain.ScorchDecal
import com.example.domain.ShotOddsBreakdown
import com.example.domain.StakesMode
import com.example.domain.TelegraphedZone
import com.example.domain.UnitOrder
import com.example.domain.UnitTeam
import com.example.domain.Vec2
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

data class MissionSimState(
    val contract: Contract,
    val turnNumber: Int = 1,
    val turnElapsedSec: Float = 0f,
    val turnDurationSec: Float = 4.4f,
    val totalElapsedSec: Float = 0f,
    val units: List<CombatUnit> = emptyList(),
    val buildings: List<Building> = emptyList(),
    val drones: List<FiberDrone> = emptyList(),
    val projectiles: List<Projectile> = emptyList(),
    val particles: List<FxParticle> = emptyList(),
    val scorchDecals: List<ScorchDecal> = emptyList(),
    val callouts: List<FloatingCallout> = emptyList(),
    val telegraphedZones: List<TelegraphedZone> = emptyList(),
    val orders: Map<String, UnitOrder> = emptyMap(),
    val subtitle: RadioSubtitle? = null,
    val combatLog: List<String> = emptyList(),
    val recordedTicks: List<ReplayTick> = emptyList(),
    val enemiesDestroyed: Int = 0,
    val dronesIntercepted: Int = 0,
    val buildingsBreached: Int = 0,
    val crisisEscalationTriggered: Boolean = false,
    val defiantCallsigns: List<String> = emptyList(),
    val retreatedCallsigns: List<String> = emptyList(),
    val screenShake: Float = 0f,
    val bossHazardFired: Boolean = false,
    val bracePatchedIds: Set<String> = emptySet(),
    val activeCommsScene: ActiveCommsScene? = null,
    val triggeredBeatIds: Set<String> = emptySet()
)

object CombatEngine {

    private var idSeq = 1
    private fun nextId(prefix: String): String = "${prefix}_${idSeq++}"

    fun initializeMission(ledger: CampaignLedger, contract: Contract): MissionSimState {
        val buildings = buildMapGeometry(contract)
        val playerLoadout = ledger.loadoutsByClass[ledger.activeMechClass]
            ?: CatalogData.STARTER_LOADOUTS.getValue(ledger.activeMechClass)
        val pStats = CatalogData.deriveStats(playerLoadout)

        val playerUnit = CombatUnit(
            id = "u_player",
            callsign = ledger.callsign,
            team = UnitTeam.PLAYER,
            mechClass = ledger.activeMechClass,
            isPlayerControlled = true,
            pos = Vec2(125f, 320f),
            facingAngle = 0f,
            hull = pStats.maxHull,
            maxHull = pStats.maxHull,
            armor = pStats.armor,
            heatCap = pStats.heatCap,
            speed = pStats.speed,
            pdRating = pStats.pdRating,
            primaryName = pStats.primary.name,
            primaryDamage = pStats.primary.damage,
            primaryRange = pStats.primary.range,
            primaryPierce = pStats.primary.armorPierce,
            primaryHeat = pStats.primary.heat.toFloat(),
            ammo = pStats.primary.ammoMax,
            secondaryName = pStats.secondary.name,
            hasPileSpike = pStats.secondary.isPileSpike,
            hasSiegeCannon = pStats.primary.isSiege,
            gunnery = ledger.pilotStats.gunnery,
            reflexes = ledger.pilotStats.reflexes,
            thermalDiscipline = ledger.pilotStats.thermalDiscipline,
            nerve = ledger.pilotStats.nerve,
            paintHex = playerLoadout.paintScheme.bodyHex,
            trimHex = playerLoadout.paintScheme.trimHex
        )

        val squadUnits = ledger.activeSquadIds
            .mapNotNull { id -> ledger.roster.firstOrNull { it.id == id && it.alive && it.recruited && !it.isNonCombat && it.sidelinedDrops == 0 } }
            .take(2)
            .mapIndexed { idx, cmp ->
                val lo = ledger.loadoutsByClass[cmp.mechClass] ?: CatalogData.STARTER_LOADOUTS.getValue(cmp.mechClass)
                val st = CatalogData.deriveStats(lo)
                CombatUnit(
                    id = "u_cmp_${cmp.id}",
                    callsign = cmp.callsign,
                    team = UnitTeam.PLAYER,
                    mechClass = cmp.mechClass,
                    companionId = cmp.id,
                    pos = Vec2(108f + idx * 16f, if (idx == 0) 205f else 435f),
                    facingAngle = 0f,
                    hull = (st.maxHull * (cmp.hullConditionPct / 100f)).roundToInt().coerceAtLeast(55),
                    maxHull = st.maxHull,
                    armor = st.armor,
                    heatCap = st.heatCap,
                    speed = st.speed,
                    pdRating = st.pdRating,
                    primaryName = st.primary.name,
                    primaryDamage = st.primary.damage,
                    primaryRange = st.primary.range,
                    primaryPierce = st.primary.armorPierce,
                    primaryHeat = st.primary.heat.toFloat(),
                    ammo = st.primary.ammoMax,
                    secondaryName = st.secondary.name,
                    hasPileSpike = st.secondary.isPileSpike,
                    hasSiegeCannon = st.primary.isSiege,
                    gunnery = cmp.gunnery,
                    reflexes = cmp.reflexes,
                    nerve = cmp.nerve,
                    paintHex = lo.paintScheme.bodyHex,
                    trimHex = lo.paintScheme.trimHex
                )
            }

        val enemies = buildEnemies(contract)
        val initialUnits = listOf(playerUnit) + squadUnits + enemies
        val updatedUnits = updateAllCoverFlags(initialUnits, buildings)
        val telegraphed = if (contract.hasBoss) createBossZones(updatedUnits, 1) else emptyList()

        val introSub = RadioSubtitle(
            speaker = "GUNTHER WEST",
            text = when {
                contract.hasBoss -> "Core 00 is live. Tap RDR, PDT, or CLG to target fortress subsystems. Dodge red kill-zones!"
                contract.isMegastructure -> "${contract.sector}—colossal spans, solid pillars. Tuck behind cover facing the shooter!"
                else -> "Boots on concrete, ${ledger.callsign}. Keep walls between you and enemy guns; watch for fiber drone tethers."
            },
            accentHex = 0xFFD69A3A,
            timeSec = 0f
        )

        val initial = MissionSimState(
            contract = contract,
            units = updatedUnits,
            buildings = buildings,
            telegraphedZones = telegraphed,
            subtitle = introSub,
            combatLog = listOf("SORTIE // ${contract.code} — ${contract.sector}")
        )
        return initial.copy(recordedTicks = listOf(snapshot(initial)))
    }

    private fun buildMapGeometry(contract: Contract): List<Building> = when (contract.id) {
        "act1_a_viaduct" -> listOf(
            Building("b_v1", "Viaduct Barrier", 235f, 235f, 28f, 120f, 999, 999, BuildingKind.HARD_COVER_SLAB),
            Building("b_v2", "Switchhouse Ruin", 425f, 125f, 118f, 88f, 70, 70, BuildingKind.LIGHT_RUIN, hasInfantryNest = true, infantryAlive = true),
            Building("b_v3", "West Retaining Wall", 455f, 395f, 32f, 110f, 999, 999, BuildingKind.HARD_COVER_SLAB),
            Building("b_v4", "Collapsed Pier", 635f, 255f, 34f, 115f, 999, 999, BuildingKind.HARD_COVER_SLAB)
        )
        "act1_b_scrapyard" -> listOf(
            Building("b_s1", "Freight Bulkhead", 250f, 150f, 30f, 105f, 999, 999, BuildingKind.HARD_COVER_SLAB),
            Building("b_s2", "Scrap Crane Base", 250f, 380f, 30f, 105f, 999, 999, BuildingKind.HARD_COVER_SLAB),
            Building("b_s3", "Sorting Shed", 440f, 255f, 115f, 105f, 72, 72, BuildingKind.LIGHT_RUIN, hasInfantryNest = true, infantryAlive = true),
            Building("b_s4", "Barge Wall", 635f, 140f, 95f, 82f, 120, 120, BuildingKind.HEAVY_RUIN),
            Building("b_s5", "East Slab", 645f, 435f, 32f, 95f, 999, 999, BuildingKind.HARD_COVER_SLAB)
        )
        "act1_c_rail" -> listOf(
            Building("b_r1", "Depot Platform", 240f, 260f, 32f, 120f, 999, 999, BuildingKind.HARD_COVER_SLAB),
            Building("b_r2", "Signal Box N", 405f, 110f, 115f, 90f, 76, 76, BuildingKind.LIGHT_RUIN, hasInfantryNest = true, infantryAlive = true),
            Building("b_r3", "Rail Shed S", 425f, 420f, 122f, 92f, 76, 76, BuildingKind.LIGHT_RUIN, hasInfantryNest = true, infantryAlive = true),
            Building("b_r4", "Relay Bunker", 675f, 255f, 88f, 110f, 130, 130, BuildingKind.HEAVY_RUIN)
        )
        "act2_a_block4" -> listOf(
            Building("b_a1", "Roadblock Slab", 235f, 155f, 30f, 98f, 999, 999, BuildingKind.HARD_COVER_SLAB),
            Building("b_a2", "Median Wall", 235f, 395f, 30f, 98f, 999, 999, BuildingKind.HARD_COVER_SLAB),
            Building("b_a3", "Block 4A Tenement", 400f, 95f, 128f, 102f, 80, 80, BuildingKind.LIGHT_RUIN, hasInfantryNest = true, infantryAlive = true),
            Building("b_a4", "Block 4B Tenement", 400f, 435f, 128f, 102f, 80, 80, BuildingKind.LIGHT_RUIN, hasInfantryNest = true, infantryAlive = true),
            Building("b_a5", "Culvert Slab", 615f, 260f, 32f, 118f, 999, 999, BuildingKind.HARD_COVER_SLAB)
        )
        "act2_b_overpass" -> listOf(
            Building("b_o1", "Jersey Barrier N", 255f, 185f, 30f, 95f, 999, 999, BuildingKind.HARD_COVER_SLAB),
            Building("b_o2", "Jersey Barrier S", 255f, 375f, 30f, 95f, 999, 999, BuildingKind.HARD_COVER_SLAB),
            Building("b_o3", "Ramp Pier", 460f, 265f, 108f, 95f, 125, 125, BuildingKind.HEAVY_RUIN),
            Building("b_o4", "Tollhouse Ruin", 590f, 100f, 105f, 86f, 75, 75, BuildingKind.LIGHT_RUIN, hasInfantryNest = true, infantryAlive = true),
            Building("b_o5", "Service Bay", 590f, 455f, 105f, 86f, 75, 75, BuildingKind.LIGHT_RUIN, hasInfantryNest = true, infantryAlive = true)
        )
        "act2_c_relay", "act2_f_relay" -> listOf(
            Building("b_rc1", "Blast Curb N", 230f, 150f, 30f, 100f, 999, 999, BuildingKind.HARD_COVER_SLAB),
            Building("b_rc2", "Blast Curb S", 230f, 405f, 30f, 100f, 999, 999, BuildingKind.HARD_COVER_SLAB),
            Building("b_rc3", "Relay Block", 465f, 225f, 105f, 155f, 130, 130, BuildingKind.HEAVY_RUIN, hasInfantryNest = true, infantryAlive = true),
            Building("b_rc4", "Dish Shed", 650f, 110f, 98f, 82f, 78, 78, BuildingKind.LIGHT_RUIN, hasInfantryNest = true, infantryAlive = true)
        )
        else -> when {
            contract.hasBoss -> listOf(
                Building("b_fc1", "Blast Shield N", 265f, 155f, 34f, 105f, 999, 999, BuildingKind.HARD_COVER_SLAB),
                Building("b_fc2", "Blast Shield S", 265f, 385f, 34f, 105f, 999, 999, BuildingKind.HARD_COVER_SLAB),
                Building("b_fc3", "Reactor Pylon N", 455f, 95f, 68f, 68f, 999, 999, BuildingKind.MEGASTRUCTURE_PILLAR),
                Building("b_fc4", "Reactor Pylon S", 455f, 475f, 68f, 68f, 999, 999, BuildingKind.MEGASTRUCTURE_PILLAR),
                Building("b_fc5", "Drone Silo", 545f, 270f, 66f, 96f, 68, 68, BuildingKind.LIGHT_RUIN, hasInfantryNest = true, infantryAlive = true)
            )
            contract.isMegastructure && contract.id.hashCode() % 2 == 0 -> listOf(
                Building("b_mp1", "Gantry Pier W", 260f, 250f, 72f, 120f, 999, 999, BuildingKind.MEGASTRUCTURE_PILLAR),
                Building("b_mp2", "Bulkhead N", 495f, 105f, 98f, 76f, 999, 999, BuildingKind.MEGASTRUCTURE_PILLAR),
                Building("b_mp3", "Bulkhead S", 495f, 455f, 98f, 76f, 999, 999, BuildingKind.MEGASTRUCTURE_PILLAR),
                Building("b_mp4", "Foreman Annex", 640f, 260f, 84f, 110f, 78, 78, BuildingKind.LIGHT_RUIN, hasInfantryNest = true, infantryAlive = true)
            )
            contract.isMegastructure -> listOf(
                Building("b_pil1", "Turbine Pillar N1", 270f, 125f, 68f, 68f, 999, 999, BuildingKind.MEGASTRUCTURE_PILLAR),
                Building("b_pil2", "Turbine Pillar S1", 270f, 435f, 68f, 68f, 999, 999, BuildingKind.MEGASTRUCTURE_PILLAR),
                Building("b_pil3", "Turbine Pillar N2", 555f, 125f, 68f, 68f, 999, 999, BuildingKind.MEGASTRUCTURE_PILLAR),
                Building("b_pil4", "Turbine Pillar S2", 555f, 435f, 68f, 68f, 999, 999, BuildingKind.MEGASTRUCTURE_PILLAR),
                Building("b_office", "Control Annex", 410f, 255f, 90f, 110f, 75, 75, BuildingKind.LIGHT_RUIN, hasInfantryNest = true, infantryAlive = true)
            )
            contract.id.hashCode() % 2 == 0 -> listOf(
                Building("b_v1x", "Ridge Wall N", 240f, 150f, 32f, 112f, 999, 999, BuildingKind.HARD_COVER_SLAB),
                Building("b_v2x", "Pipe House", 425f, 130f, 112f, 90f, 74, 74, BuildingKind.LIGHT_RUIN, hasInfantryNest = true, infantryAlive = true),
                Building("b_v3x", "Retaining Curb", 465f, 405f, 116f, 84f, 110, 110, BuildingKind.HEAVY_RUIN),
                Building("b_v4x", "Far Barrier", 665f, 255f, 32f, 115f, 999, 999, BuildingKind.HARD_COVER_SLAB)
            )
            else -> listOf(
                Building("b_f1", "Basalt Slab N", 255f, 175f, 34f, 100f, 999, 999, BuildingKind.HARD_COVER_SLAB),
                Building("b_f2", "Basalt Slab S", 255f, 385f, 34f, 100f, 999, 999, BuildingKind.HARD_COVER_SLAB),
                Building("b_f3", "Survey Bunker", 460f, 240f, 105f, 120f, 115, 115, BuildingKind.HEAVY_RUIN, hasInfantryNest = true, infantryAlive = true),
                Building("b_f4", "East Ridge Slab", 675f, 260f, 34f, 115f, 999, 999, BuildingKind.HARD_COVER_SLAB)
            )
        }
    }

    private fun buildEnemies(contract: Contract): List<CombatUnit> = when {
        contract.hasBoss -> {
            // Fair, thrilling, completely winnable Act 4C boss battle!
            val boss = CombatUnit(
                id = "boss_fortress",
                callsign = "AEGIS-00 FORTRESS",
                team = UnitTeam.BOSS,
                mechClass = MechClass.ARTILLERY,
                pos = Vec2(785f, 320f),
                facingAngle = PI.toFloat(),
                hull = 240,
                maxHull = 240,
                armor = 72,
                speed = 0f,
                pdRating = 60,
                primaryName = "Rail-Siege Battery",
                primaryDamage = 22,
                primaryRange = 540f,
                primaryPierce = 18,
                ammo = 99,
                secondaryName = "Thermal Sweep",
                isBoss = true,
                gunnery = 6,
                reflexes = 2,
                nerve = 10,
                paintHex = 0xFF474945,
                trimHex = 0xFFB84537,
                subsystems = listOf(
                    BossSubsystem("ss_radar", "Radar Array", "RDR", Vec2(-22f, -46f), 50, 50, false, "Boss accuracy -35%"),
                    BossSubsystem("ss_pd", "PD Battery", "PDT", Vec2(-36f, 0f), 50, 50, false, "Opens core to missiles & Spike"),
                    BossSubsystem("ss_vents", "Cooling Vents", "CLG", Vec2(-22f, 46f), 55, 55, false, "Exposes weakpoint (2x CRIT)")
                )
            )
            listOf(boss)
        }
        contract.act == 1 && contract.id.endsWith("viaduct") -> listOf(
            enemyUnit("e_brn1", "BURNER-JACKAL", MechClass.SCOUT, Vec2(690f, 235f), 78, 32, 13, 240f, 4),
            enemyUnit("e_brn2", "BURNER-CINDER", MechClass.ASSAULT, Vec2(760f, 370f), 112, 54, 16, 250f, 4)
        )
        contract.act == 1 -> listOf(
            enemyUnit("e_brn1", "BURNER-MITE", MechClass.SCOUT, Vec2(665f, 175f), 82, 34, 14, 245f, 5),
            enemyUnit("e_brn2", "BURNER-SLAG", MechClass.ASSAULT, Vec2(755f, 335f), 118, 56, 17, 255f, 4)
        )
        contract.act == 2 -> listOf(
            enemyUnit("e_brn1", "BURNER-SHRIEK", MechClass.SCOUT, Vec2(650f, 140f), 86, 36, 15, 250f, 5),
            enemyUnit("e_brn2", "BURNER-MORTAR", MechClass.ARTILLERY, Vec2(825f, 315f), 115, 52, 22, 430f, 5),
            enemyUnit("e_brn3", "BURNER-WARD", MechClass.ASSAULT, Vec2(725f, 465f), 124, 62, 18, 260f, 5)
        )
        contract.act == 3 -> listOf(
            enemyUnit("e_tag1", "HUNTER-1", MechClass.SCOUT, Vec2(695f, 165f), 94, 42, 17, 260f, 5),
            enemyUnit("e_tag2", "HUNTER-2", MechClass.ASSAULT, Vec2(735f, 325f), 138, 68, 20, 270f, 5),
            enemyUnit("e_tag3", "HUNTER-3", MechClass.ARTILLERY, Vec2(835f, 465f), 122, 56, 24, 445f, 5)
        )
        else -> listOf(
            enemyUnit("e_tag1", "SENTRY-1", MechClass.SCOUT, Vec2(685f, 165f), 96, 44, 17, 260f, 6),
            enemyUnit("e_tag2", "SENTRY-2", MechClass.ASSAULT, Vec2(740f, 330f), 140, 68, 20, 270f, 6),
            enemyUnit("e_tag3", "SENTRY-3", MechClass.ASSAULT, Vec2(710f, 475f), 132, 64, 19, 265f, 5)
        )
    }

    private fun enemyUnit(
        id: String, callsign: String, cls: MechClass, pos: Vec2,
        hull: Int, armor: Int, dmg: Int, range: Float, gunnery: Int
    ) = CombatUnit(
        id = id, callsign = callsign, team = UnitTeam.ENEMY, mechClass = cls,
        pos = pos, facingAngle = PI.toFloat(), hull = hull, maxHull = hull, armor = armor,
        speed = cls.baseSpeed * 0.85f,
        pdRating = if (cls == MechClass.ASSAULT) 35 else 10,
        primaryName = when (cls) {
            MechClass.SCOUT -> "20mm Burst Cannon"
            MechClass.ASSAULT -> "35mm Combat Gun"
            MechClass.ARTILLERY -> "120mm Siege Gun"
        },
        primaryDamage = dmg, primaryRange = range,
        primaryPierce = if (cls == MechClass.ARTILLERY) 18 else 10,
        ammo = 40, hasSiegeCannon = cls == MechClass.ARTILLERY,
        gunnery = gunnery, reflexes = if (cls == MechClass.SCOUT) 6 else 4,
        paintHex = 0xFF5A372B, trimHex = 0xFFB84537
    )

    /** Finds nearest cover edge and angle toward it (exact rectangle edge distance!). */
    fun computeCoverForUnit(unit: CombatUnit, buildings: List<Building>): Pair<Float, Float?> {
        var best = 0f
        var bestAngle: Float? = null
        for (b in buildings) {
            if (b.collapsed) continue
            val edgeDist = b.distanceToEdge(unit.pos)
            if (edgeDist <= 38f) {
                val bonus = when (b.kind) {
                    BuildingKind.HARD_COVER_SLAB -> 0.55f
                    BuildingKind.MEGASTRUCTURE_PILLAR -> 0.55f
                    BuildingKind.HEAVY_RUIN -> 0.45f
                    BuildingKind.LIGHT_RUIN -> 0.35f
                }
                if (bonus > best) {
                    best = bonus
                    bestAngle = unit.pos.angleTo(b.center)
                }
            }
        }
        return best to bestAngle
    }

    /** True directional ray-vs-AABB intersection check: does a wall sit BETWEEN attacker and defender? */
    fun getDirectionalCoverBetween(
        attackerPos: Vec2,
        defenderPos: Vec2,
        buildings: List<Building>
    ): Float {
        var best = 0f
        for (b in buildings) {
            if (b.collapsed) continue
            if (b.distanceToEdge(defenderPos) > 46f) continue
            if (segmentIntersectsRect(attackerPos, defenderPos, b)) {
                val bonus = when (b.kind) {
                    BuildingKind.HARD_COVER_SLAB -> 0.55f
                    BuildingKind.MEGASTRUCTURE_PILLAR -> 0.55f
                    BuildingKind.HEAVY_RUIN -> 0.45f
                    BuildingKind.LIGHT_RUIN -> 0.35f
                }
                if (bonus > best) best = bonus
            }
        }
        return best
    }

    private fun segmentIntersectsRect(a: Vec2, b: Vec2, rect: Building): Boolean {
        val steps = 14
        for (i in 1 until steps) {
            val t = i.toFloat() / steps
            val px = a.x + (b.x - a.x) * t
            val py = a.y + (b.y - a.y) * t
            if (px >= rect.x && px <= rect.x + rect.w && py >= rect.y && py <= rect.y + rect.h) {
                return true
            }
        }
        return false
    }

    private fun updateAllCoverFlags(units: List<CombatUnit>, buildings: List<Building>): List<CombatUnit> {
        val enemies = units.filter { it.team != UnitTeam.PLAYER && it.isActive }
        return units.map { u ->
            val (lvl, angle) = computeCoverForUnit(u, buildings)
            val flanked = if (lvl > 0f && u.team == UnitTeam.PLAYER && enemies.isNotEmpty()) {
                enemies.any { e -> getDirectionalCoverBetween(e.pos, u.pos, buildings) == 0f }
            } else false
            u.copy(coverLevel = lvl, coverAngle = angle, isFlanked = flanked)
        }
    }

    /** Transparent bounded RNG odds factoring REAL directional cover, sprint evasion, heat, and subsystems! */
    fun computeShotOdds(
        attacker: CombatUnit,
        defender: CombatUnit,
        buildings: List<Building>,
        isPileSpike: Boolean = false
    ): ShotOddsBreakdown {
        val dist = attacker.pos.distanceTo(defender.pos)
        val rangeFactor = (dist / attacker.primaryRange.coerceAtLeast(80f)).coerceIn(0f, 1.4f)
        val gunMod = (attacker.gunnery - 5) * 4
        val reflexMod = (defender.reflexes - 5) * 3
        val dirCover = if (isPileSpike) 0f else getDirectionalCoverBetween(attacker.pos, defender.pos, buildings)
        val coverMod = (dirCover * 48f).roundToInt() // 55% slab => -26% hit chance!
        val sprintMod = if (defender.sprinting) -20 else 0
        val heatMod = if (attacker.heat > attacker.heatCap * 0.72f) -12 else 0
        val braceMod = if (defender.bracing) -14 else 0
        val bossRadarDown = attacker.isBoss && attacker.subsystems.any { it.id == "ss_radar" && it.destroyed }
        val radarMod = if (bossRadarDown) -35 else 0
        val ventsExposed = defender.isBoss && defender.subsystems.any { it.id == "ss_vents" && it.destroyed }

        val rawHit = if (isPileSpike) {
            (80 + attacker.reflexes * 2 - defender.reflexes * 3 - (if (dist > 125f) 24 else 0)).coerceIn(25, 94)
        } else {
            (76 + gunMod - reflexMod - coverMod + sprintMod + heatMod + braceMod + radarMod - ((rangeFactor - 0.65f) * 26f).roundToInt())
                .coerceIn(16, 94)
        }

        val critBase = when {
            isPileSpike && ventsExposed -> 52
            isPileSpike -> 32
            ventsExposed -> 34
            else -> (8 + attacker.gunnery * 2).coerceIn(8, 24)
        }
        val critPct = critBase.coerceAtMost(rawHit / 2)
        val hitPct = (rawHit - critPct).coerceAtLeast(10)
        val missPct = ((100 - rawHit) * 0.50f).roundToInt().coerceIn(4, 48)
        val grazePct = (100 - critPct - hitPct - missPct).coerceAtLeast(0)

        val baseDmg = if (isPileSpike) 76 else attacker.primaryDamage
        val armorMit = ((defender.armor - attacker.primaryPierce).coerceAtLeast(0) * 0.30f).roundToInt()
        val braceScale = if (defender.bracing) 0.50f else 1.0f
        val expected = ((baseDmg - armorMit).coerceAtLeast(8) * braceScale).roundToInt()

        val nearCoverNoBlock = !isPileSpike && defender.coverLevel > 0f && dirCover == 0f
        val mods = buildList {
            if (coverMod > 0) add("COVER -$coverMod%")
            if (nearCoverNoBlock) add("FLANKED!")
            if (sprintMod < 0) add("SPRINT $sprintMod%")
            if (heatMod < 0) add("HEAT $heatMod%")
            if (braceMod < 0) add("BRACE -50% DMG")
            if (ventsExposed) add("VENTS OPEN 2x CRIT")
            if (bossRadarDown) add("RDR DOWN -35%")
            if (isPileSpike) add("PILE SPIKE AP")
        }.joinToString(" · ").ifBlank { "CLEAR LOS" }

        return ShotOddsBreakdown(
            missPct = missPct,
            grazePct = grazePct,
            hitPct = hitPct,
            critPct = critPct,
            expectedDamage = expected,
            modifierSummary = mods,
            coverActive = coverMod > 0,
            flanked = nearCoverNoBlock
        )
    }

    private fun rollOutcome(odds: ShotOddsBreakdown): RollOutcome {
        val r = Random.nextInt(100)
        return when {
            r < odds.missPct -> RollOutcome.MISS
            r < odds.missPct + odds.grazePct -> RollOutcome.GRAZE
            r < odds.missPct + odds.grazePct + odds.hitPct -> RollOutcome.DIRECT_HIT
            else -> RollOutcome.WEAKPOINT_CRIT
        }
    }

    private fun createBossZones(units: List<CombatUnit>, turn: Int): List<TelegraphedZone> {
        val players = units.filter { it.team == UnitTeam.PLAYER && it.isActive }
        val target = players.randomOrNull()?.pos ?: Vec2(280f, 320f)
        val zones = mutableListOf(TelegraphedZone(nextId("tz"), "BARRAGE ALPHA", target, 62f, 0))
        if (turn >= 2 && players.size >= 2) {
            val second = players.firstOrNull { it.pos.distanceTo(target) > 90f }?.pos
            if (second != null) {
                zones.add(TelegraphedZone(nextId("tz"), "BARRAGE BRAVO", second, 56f, 0))
            }
        }
        return zones
    }

    /** Generates smart class-appropriate orders for unassigned squadmates and enemies. */
    fun buildAutoOrders(
        state: MissionSimState,
        manualOrders: Map<String, UnitOrder>,
        playerLedger: CampaignLedger
    ): Map<String, UnitOrder> {
        val out = manualOrders.toMutableMap()
        val enemies = state.units.filter { it.team != UnitTeam.PLAYER && it.isActive }
        val players = state.units.filter { it.team == UnitTeam.PLAYER && it.isActive }

        for (u in players) {
            if (u.id in out || u.isPlayerControlled) continue
            val nearestEnemy = enemies.minByOrNull { it.pos.distanceTo(u.pos) }
            val nearestNest = state.buildings.firstOrNull { it.infantryAlive && !it.collapsed }
            val order = when (u.mechClass) {
                MechClass.SCOUT -> {
                    val target = nearestEnemy
                    val wp = if (target != null && target.pos.distanceTo(u.pos) > 115f) {
                        val dir = (target.pos - u.pos).normalized()
                        val flank = Vec2(-dir.y * 44f, dir.x * 44f)
                        listOf(clampWorld(u.pos + dir * 135f + flank))
                    } else emptyList()
                    UnitOrder(
                        waypoints = wp,
                        facingAngle = target?.let { u.pos.angleTo(it.pos) },
                        action = if (target != null && target.pos.distanceTo(u.pos) <= 130f && u.hasPileSpike) OrderAction.PILE_SPIKE else OrderAction.FIRE,
                        targetUnitId = target?.id,
                        isAiAssigned = true
                    )
                }
                MechClass.ASSAULT -> {
                    val target = nearestEnemy
                    val wp = if (target != null && u.pos.distanceTo(target.pos) > 210f) {
                        listOf(clampWorld(u.pos + (target.pos - u.pos).normalized() * 100f))
                    } else emptyList()
                    val shouldBreach = nearestNest != null && nearestNest.kind == BuildingKind.LIGHT_RUIN &&
                        u.pos.distanceTo(nearestNest.center) < 250f && target == null
                    UnitOrder(
                        waypoints = wp,
                        facingAngle = target?.let { u.pos.angleTo(it.pos) },
                        action = if (shouldBreach) OrderAction.BREACH_WALL else OrderAction.FIRE,
                        targetUnitId = target?.id,
                        targetBuildingId = if (shouldBreach) nearestNest?.id else null,
                        isAiAssigned = true
                    )
                }
                MechClass.ARTILLERY -> {
                    val nestTarget = nearestNest?.takeIf { it.kind != BuildingKind.MEGASTRUCTURE_PILLAR }
                    UnitOrder(
                        waypoints = emptyList(),
                        facingAngle = nearestEnemy?.let { u.pos.angleTo(it.pos) } ?: 0f,
                        action = if (nestTarget != null && state.turnNumber <= 2) OrderAction.BREACH_WALL else OrderAction.FIRE,
                        targetUnitId = nearestEnemy?.id,
                        targetBuildingId = nestTarget?.id,
                        isAiAssigned = true
                    )
                }
            }
            out[u.id] = order
        }

        for (e in enemies) {
            val target = players.minByOrNull { it.pos.distanceTo(e.pos) } ?: continue
            if (e.isBoss) {
                out[e.id] = UnitOrder(facingAngle = e.pos.angleTo(target.pos), action = OrderAction.FIRE, targetUnitId = target.id, isAiAssigned = true)
                continue
            }
            val d = e.pos.distanceTo(target.pos)
            val wp = when (e.mechClass) {
                MechClass.SCOUT -> if (d > 145f) {
                    val dir = (target.pos - e.pos).normalized()
                    listOf(clampWorld(e.pos + dir * 105f + Vec2(0f, if (e.pos.y > 320f) -42f else 42f)))
                } else emptyList()
                MechClass.ASSAULT -> if (d > 225f) {
                    listOf(clampWorld(e.pos + (target.pos - e.pos).normalized() * 75f))
                } else emptyList()
                MechClass.ARTILLERY -> emptyList()
            }
            out[e.id] = UnitOrder(waypoints = wp, facingAngle = e.pos.angleTo(target.pos), action = OrderAction.FIRE, targetUnitId = target.id, isAiAssigned = true)
        }
        return out
    }

    /** Steps the real-time WEGO turn simulation by dt seconds. */
    fun stepSimulation(state: MissionSimState, ledger: CampaignLedger, dt: Float): MissionSimState {
        var units = state.units.toMutableList()
        var buildings = state.buildings.toMutableList()
        var drones = state.drones.toMutableList()
        var projectiles = state.projectiles.mapNotNull { p ->
            val np = p.progress + dt * when (p.kind) {
                ProjectileKind.PD_TRACER -> 5.2f
                ProjectileKind.BOSS_BEAM -> 3.0f
                ProjectileKind.SIEGE_SHELL -> 1.9f
                else -> 3.4f
            }
            if (np >= 1f) null else p.copy(progress = np)
        }.toMutableList()
        var particles = state.particles.mapNotNull { pt ->
            val life = pt.life - dt
            if (life <= 0f) null else pt.copy(pos = pt.pos + pt.vel * dt, life = life)
        }.toMutableList()
        var scorchDecals = state.scorchDecals.toMutableList()
        var callouts = state.callouts.mapNotNull { c ->
            val nl = c.life - dt
            if (nl <= 0f) null else c.copy(life = nl, pos = c.pos.plus(0f, -20f * dt))
        }.toMutableList()
        val logs = state.combatLog.toMutableList()
        var subtitle = state.subtitle
        var enemiesKilled = state.enemiesDestroyed
        var dronesDown = state.dronesIntercepted
        var breached = state.buildingsBreached
        var shake = (state.screenShake - dt * 2.5f).coerceAtLeast(0f)
        var crisisTriggered = state.crisisEscalationTriggered
        var defiantList = state.defiantCallsigns
        var retreatedList = state.retreatedCallsigns
        var bossHazardFired = state.bossHazardFired
        val bracePatched = state.bracePatchedIds.toMutableSet()

        val turnElapsed = state.turnElapsedSec + dt
        val totalElapsed = state.totalElapsedSec + dt

        // Act 4 Corporate Jamming & Fracture Escalation (multi-speaker exchange pauses sortie via DialogueEngine!)
        val bossUnit = units.firstOrNull { it.isBoss }
        val shouldTriggerCrisis = state.contract.hasBoss && !crisisTriggered && (
            state.turnNumber >= 3 || (bossUnit != null && bossUnit.hull <= bossUnit.maxHull * 0.65f)
        )
        if (shouldTriggerCrisis && turnElapsed > 0.7f) {
            crisisTriggered = true
            val defiant = mutableListOf<String>()
            val retreated = mutableListOf<String>()
            for (idx in units.indices) {
                val u = units[idx]
                if (u.team == UnitTeam.PLAYER && u.companionId != null && u.isActive) {
                    val cmp = ledger.roster.firstOrNull { it.id == u.companionId }
                    if (cmp != null && (cmp.respectScore >= 55 || ledger.pilotScore >= 65)) {
                        defiant.add(u.callsign)
                    } else {
                        retreated.add(u.callsign)
                        units[idx] = u.copy(pulledOutByVoss = true)
                    }
                }
            }
            defiantList = defiant
            retreatedList = retreated
            logs.add(0, "COMMS // Corporate jamming hit the lift relay! Holding: ${defiant.ifEmpty { listOf("NONE") }.joinToString()}")
            shake = 0.7f
        }

        // Boss telegraphed kill-zone detonation (balanced 20 dmg / 10 dmg when bracing!)
        if (state.contract.hasBoss && !bossHazardFired && turnElapsed > 2.4f && state.telegraphedZones.isNotEmpty()) {
            bossHazardFired = true
            if (units.any { it.isBoss && it.isActive }) {
                for (z in state.telegraphedZones) {
                    particles.addAll(spawnExplosion(z.center, 12, 0xFFD69A3A))
                    scorchDecals.add(ScorchDecal(z.center, z.radius * 0.55f, 0.45f))
                    shake = max(shake, 0.75f)
                    for (i in units.indices) {
                        val u = units[i]
                        if (u.team == UnitTeam.PLAYER && u.isActive && u.pos.distanceTo(z.center) <= z.radius) {
                            val dmg = if (u.bracing) 10 else if (u.sprinting) 14 else 20
                            val newHull = (u.hull - dmg).coerceAtLeast(0)
                            units[i] = u.copy(hull = newHull, hitFlash = 1f, destroyed = newHull == 0, lastRollLabel = "BARRAGE -$dmg")
                            callouts.add(FloatingCallout(nextId("fc"), "BARRAGE -$dmg", u.pos.plus(0f, -28f), 0xFFB84537, 1.4f))
                            logs.add(0, "BOSS // ${u.callsign} hit by ${z.label} (-$dmg)")
                        }
                    }
                }
            }
        }

        for (i in units.indices) {
            val u = units[i]
            if (!u.isActive) continue
            val order = state.orders[u.id] ?: UnitOrder()
            val isSprinting = order.action == OrderAction.MOVE
            val isBracing = order.action == OrderAction.BRACE
            var nextPos = u.pos
            var nextFacing = u.facingAngle
            val coolBonus = if (isBracing) 14f else 0f
            var nextHeat = (u.heat - dt * (8f + u.thermalDiscipline * 0.9f + coolBonus)).coerceAtLeast(0f)
            var nextAmmo = u.ammo
            var nextHull = u.hull
            var nextPdCd = (u.pdCooldown - dt).coerceAtLeast(0f)
            var nextFireCd = (u.fireCooldown - dt).coerceAtLeast(0f)
            val nextMuzzle = (u.muzzleFlash - dt * 4f).coerceAtLeast(0f)
            val nextHit = (u.hitFlash - dt * 3.5f).coerceAtLeast(0f)

            // One-time emergency field patch when Bracing in cover!
            if (isBracing && u.coverLevel > 0f && u.id !in bracePatched && turnElapsed > 0.5f) {
                bracePatched.add(u.id)
                if (nextHull < u.maxHull) {
                    nextHull = (nextHull + 6).coerceAtMost(u.maxHull)
                    callouts.add(FloatingCallout(nextId("fc"), "BRACE +6 PATCH", u.pos.plus(0f, -34f), 0xFF7DA36B, 1.4f))
                } else {
                    callouts.add(FloatingCallout(nextId("fc"), "HEAT VENTED", u.pos.plus(0f, -34f), 0xFF7DA36B, 1.2f))
                }
            }

            if (order.action == OrderAction.MANUAL_EJECT && turnElapsed > 0.35f) {
                units[i] = u.copy(ejected = true, lastRollLabel = "EJECTED")
                subtitle = RadioSubtitle(u.callsign, "Punching out! Chute deployed!", 0xFFD69A3A, totalElapsed)
                logs.add(0, "EJECT // ${u.callsign} bailed out.")
                continue
            }

            // Movement speeds differ clearly: MOVE = 1.45x sprint, FIRE = 0.80x combat pace, BRACE = hold
            if (!isBracing && order.waypoints.isNotEmpty() && u.speed > 1f) {
                val speedMult = when {
                    isSprinting -> 1.45f
                    order.action == OrderAction.PILE_SPIKE -> 1.35f
                    else -> 0.80f
                }
                val targetWp = order.waypoints.last()
                val dist = nextPos.distanceTo(targetWp)
                if (dist > 6f) {
                    val dir = (targetWp - nextPos).normalized()
                    val step = min(dist, u.speed * speedMult * dt)
                    val candidate = clampWorld(nextPos + dir * step)
                    val blocked = buildings.firstOrNull { !it.collapsed && it.contains(candidate, 18f) }
                    if (blocked == null) {
                        nextPos = candidate
                        nextFacing = atan2(dir.y, dir.x)
                    } else {
                        val slideX = clampWorld(Vec2(candidate.x, nextPos.y))
                        val slideY = clampWorld(Vec2(nextPos.x, candidate.y))
                        nextPos = when {
                            buildings.none { !it.collapsed && it.contains(slideX, 18f) } -> slideX
                            buildings.none { !it.collapsed && it.contains(slideY, 18f) } -> slideY
                            else -> nextPos
                        }
                    }
                }
            } else if (order.facingAngle != null) {
                nextFacing = order.facingAngle
            }

            // Point-defense auto-turrets intercept tethered drones mid-flight!
            if (nextPdCd <= 0f && u.pdRating >= 30 && u.team == UnitTeam.PLAYER) {
                val threatIdx = drones.indexOfFirst { d -> d.alive && d.pos.distanceTo(nextPos) < 175f }
                if (threatIdx >= 0) {
                    val d = drones[threatIdx]
                    val interceptChance = (u.pdRating - 5).coerceIn(30, 96)
                    projectiles.add(Projectile(nextId("pd"), nextPos, d.pos, 0f, ProjectileKind.PD_TRACER, u.team, 0xFF7DA36B))
                    nextPdCd = if (u.mechClass == MechClass.ASSAULT) 0.50f else 1.1f
                    if (Random.nextInt(100) < interceptChance) {
                        drones[threatIdx] = d.copy(alive = false, interceptedByPd = true)
                        particles.addAll(spawnExplosion(d.pos, 6, 0xFF7DA36B))
                        callouts.add(FloatingCallout(nextId("fc"), "PD KILL", d.pos.plus(0f, -18f), 0xFF7DA36B, 1.1f))
                        dronesDown++
                        logs.add(0, "PD // ${u.callsign} shredded tethered drone!")
                    }
                }
            }

            var didFire = false
            // Wall Breach / Demolition (Assault & Artillery only)
            if (order.action == OrderAction.BREACH_WALL && nextFireCd <= 0f && (u.mechClass.canBreachWalls || u.hasSiegeCannon)) {
                val bIdx = buildings.indexOfFirst { it.id == order.targetBuildingId && !it.collapsed }
                    .takeIf { it >= 0 }
                    ?: buildings.indexOfFirst { !it.collapsed && it.kind == BuildingKind.LIGHT_RUIN && it.center.distanceTo(nextPos) < 360f }
                if (bIdx >= 0) {
                    val b = buildings[bIdx]
                    if (b.kind != BuildingKind.MEGASTRUCTURE_PILLAR && b.kind != BuildingKind.HARD_COVER_SLAB) {
                        val dmg = if (u.mechClass == MechClass.ARTILLERY) 58 else 38
                        val newHp = (b.hp - dmg).coerceAtLeast(0)
                        val collapsedNow = newHp == 0
                        buildings[bIdx] = b.copy(hp = newHp, collapsed = collapsedNow, infantryAlive = if (collapsedNow) false else b.infantryAlive)
                        if (u.mechClass == MechClass.ASSAULT && nextPos.distanceTo(b.center) < 105f) {
                            nextHull = (nextHull - 3).coerceAtLeast(1)
                        }
                        projectiles.add(Projectile(nextId("br"), nextPos, b.center, 0f, if (u.hasSiegeCannon) ProjectileKind.SIEGE_SHELL else ProjectileKind.ROCKET, u.team, 0xFFD69A3A))
                        particles.addAll(spawnExplosion(b.center, 14, 0xFF8D4E2F))
                        scorchDecals.add(ScorchDecal(b.center, max(b.w, b.h) * 0.42f, 0.55f))
                        nextFireCd = 1.5f
                        nextHeat += 12f
                        didFire = true
                        shake = max(shake, 0.5f)
                        if (collapsedNow) {
                            breached++
                            callouts.add(FloatingCallout(nextId("fc"), "COLLAPSED!", b.center.plus(0f, -20f), 0xFFD69A3A, 1.5f))
                            logs.add(0, "BREACH // ${u.callsign} collapsed ${b.label}!")
                            subtitle = RadioSubtitle(u.callsign, "${b.label} down—nest neutralized!", 0xFF7DA36B, totalElapsed)
                        } else {
                            callouts.add(FloatingCallout(nextId("fc"), "WALL -$dmg", b.center.plus(0f, -20f), 0xFFD69A3A, 1.1f))
                        }
                    }
                }
            }

            // Combat fire / Pile Spike (NEVER fires when sprinting MOVE or bracing BRACE!)
            if (!didFire && !isSprinting && !isBracing && (order.action == OrderAction.FIRE || order.action == OrderAction.PILE_SPIKE) && nextFireCd <= 0f && nextAmmo > 0) {
                val targetIdx = order.targetUnitId
                    ?.let { tid -> units.indexOfFirst { it.id == tid && it.isActive && it.team != u.team } }
                    ?.takeIf { it >= 0 }
                    ?: units.indices.filter { units[it].isActive && units[it].team != u.team }
                        .minByOrNull { units[it].pos.distanceTo(nextPos) }
                if (targetIdx != null) {
                    val target = units[targetIdx]
                    val dist = nextPos.distanceTo(target.pos)
                    val wantSpike = order.action == OrderAction.PILE_SPIKE && u.hasPileSpike
                    val canReach = if (wantSpike) dist <= 135f else dist <= u.primaryRange * 1.15f
                    if (canReach) {
                        val odds = computeShotOdds(u, target, buildings, isPileSpike = wantSpike)
                        val outcome = rollOutcome(odds)
                        val dmgMult = when (outcome) {
                            RollOutcome.MISS -> 0f
                            RollOutcome.GRAZE -> 0.45f
                            RollOutcome.DIRECT_HIT -> 1.0f
                            RollOutcome.WEAKPOINT_CRIT -> if (target.isBoss && target.subsystems.any { it.id == "ss_vents" && it.destroyed }) 2.0f else 1.65f
                        }
                        val dealt = (odds.expectedDamage * dmgMult).roundToInt()
                        nextFacing = nextPos.angleTo(target.pos)
                        nextFireCd = if (wantSpike) 2.0f else if (u.mechClass == MechClass.ARTILLERY) 1.85f else 1.1f
                        nextHeat = (nextHeat + u.primaryHeat).coerceAtMost(u.heatCap + 20f)
                        nextAmmo = (nextAmmo - 1).coerceAtLeast(0)
                        didFire = true

                        val kind = when {
                            wantSpike -> ProjectileKind.PILE_SPIKE
                            u.isBoss -> ProjectileKind.BOSS_BEAM
                            u.hasSiegeCannon -> ProjectileKind.SIEGE_SHELL
                            else -> ProjectileKind.AUTOCANNON
                        }
                        projectiles.add(Projectile(nextId("p"), nextPos, target.pos, 0f, kind, u.team, if (u.team == UnitTeam.PLAYER) 0xFFD69A3A else 0xFFB84537))

                        if (wantSpike && outcome == RollOutcome.MISS) {
                            val counter = 12
                            nextHull = (nextHull - counter).coerceAtLeast(0)
                            callouts.add(FloatingCallout(nextId("fc"), "COUNTER -$counter", nextPos.plus(0f, -26f), 0xFFB84537, 1.3f))
                            logs.add(0, "RISK // ${u.callsign} missed Pile Spike (-$counter counter-dmg)")
                        }

                        var updatedSubs = target.subsystems
                        var bonusCascadeDmg = 0
                        if (dealt > 0) {
                            if (target.isBoss && target.subsystems.any { !it.destroyed }) {
                                val ssIdx = order.targetSubsystemId
                                    ?.let { sid -> target.subsystems.indexOfFirst { it.id == sid && !it.destroyed } }
                                    ?.takeIf { it >= 0 }
                                    ?: target.subsystems.indexOfFirst { !it.destroyed }
                                val ss = target.subsystems[ssIdx]
                                val ssDmg = (dealt * 0.90f).roundToInt()
                                val newSsHp = (ss.hp - ssDmg).coerceAtLeast(0)
                                updatedSubs = target.subsystems.toMutableList().apply {
                                    this[ssIdx] = ss.copy(hp = newSsHp, destroyed = newSsHp == 0)
                                }
                                if (newSsHp == 0) {
                                    bonusCascadeDmg = 25
                                    callouts.add(FloatingCallout(nextId("fc"), "${ss.code} SHATTERED!", target.pos.plus(ss.offset.x, ss.offset.y - 24f), 0xFF7DA36B, 1.6f))
                                    logs.add(0, "SUBSYSTEM // ${ss.name} DESTROYED! ${ss.effectHint} (-25 cascade)")
                                    subtitle = RadioSubtitle(u.callsign, "${ss.name} down! ${ss.effectHint}!", 0xFF7DA36B, totalElapsed)
                                }
                            }
                            val totalDealt = dealt + bonusCascadeDmg
                            val newTargetHull = (target.hull - totalDealt).coerceAtLeast(0)
                            val killed = newTargetHull == 0
                            units[targetIdx] = target.copy(
                                hull = newTargetHull, destroyed = killed, hitFlash = 1f,
                                subsystems = updatedSubs, lastRollLabel = "${outcome.label} -$totalDealt"
                            )
                            val tagCol = when (outcome) {
                                RollOutcome.WEAKPOINT_CRIT -> 0xFFD69A3A
                                RollOutcome.GRAZE -> 0xFFA2A496
                                else -> if (target.team == UnitTeam.PLAYER) 0xFFB84537 else 0xFFD8D7C8
                            }
                            callouts.add(FloatingCallout(nextId("fc"), if (outcome == RollOutcome.WEAKPOINT_CRIT) "CRIT -$totalDealt!" else "-$totalDealt", target.pos.plus(0f, -26f), tagCol, 1.25f))
                            particles.addAll(spawnExplosion(target.pos, if (wantSpike || killed) 16 else 7, if (outcome == RollOutcome.WEAKPOINT_CRIT) 0xFFD69A3A else 0xFF8D4E2F))
                            if (killed) {
                                scorchDecals.add(ScorchDecal(target.pos, if (target.isBoss) 72f else 28f, 0.65f))
                                shake = max(shake, 0.9f)
                                if (target.team != UnitTeam.PLAYER) enemiesKilled++
                                logs.add(0, "KILL // ${u.callsign} destroyed ${target.callsign}")
                                subtitle = RadioSubtitle(u.callsign, "${target.callsign} down. ${outcome.label}.", 0xFF7DA36B, totalElapsed)
                            }
                        } else {
                            callouts.add(FloatingCallout(nextId("fc"), "MISS", target.pos.plus(0f, -24f), 0xFF8C9187, 1.0f))
                        }
                    }
                }
            }

            units[i] = u.copy(
                pos = nextPos, facingAngle = nextFacing, hull = nextHull, destroyed = nextHull == 0,
                heat = nextHeat, ammo = nextAmmo, pdCooldown = nextPdCd, fireCooldown = nextFireCd,
                bracing = isBracing, sprinting = isSprinting,
                muzzleFlash = if (didFire) 1f else nextMuzzle, hitFlash = nextHit
            )
        }

        // Infantry nests spawn tethered fiber-optic drones
        val activePlayers = units.filter { it.team == UnitTeam.PLAYER && it.isActive }
        for (bi in buildings.indices) {
            val b = buildings[bi]
            if (!b.infantryAlive || b.collapsed) continue
            val cd = b.droneCooldown - dt
            if (cd <= 0f && drones.count { it.alive && it.parentBuildingId == b.id } < 1) {
                val target = activePlayers.minByOrNull { it.pos.distanceTo(b.center) }
                if (target != null && target.pos.distanceTo(b.center) <= b.maxTetherLength) {
                    drones.add(FiberDrone(nextId("dr"), b.id, b.center, b.center, target.id, maxTether = b.maxTetherLength))
                    logs.add(0, "ALERT // Fiber-optic drone launched from ${b.label}!")
                }
                buildings[bi] = b.copy(droneCooldown = 3.6f)
            } else {
                buildings[bi] = b.copy(droneCooldown = cd)
            }
        }

        // Advance tethered drones
        for (di in drones.indices) {
            val d = drones[di]
            if (!d.alive) continue
            val tgtIdx = units.indexOfFirst { it.id == d.targetUnitId && it.isActive }
            if (tgtIdx < 0) {
                drones[di] = d.copy(alive = false)
                continue
            }
            val tgt = units[tgtIdx]
            if (d.pos.distanceTo(d.anchorPos) > d.maxTether) {
                drones[di] = d.copy(alive = false)
                continue
            }
            val dir = (tgt.pos - d.pos).normalized()
            val np = d.pos + dir * (66f * dt)
            if (np.distanceTo(tgt.pos) < 22f) {
                val dmg = if (tgt.bracing) 6 else 11
                val newHull = (tgt.hull - dmg).coerceAtLeast(0)
                units[tgtIdx] = tgt.copy(hull = newHull, hitFlash = 1f, destroyed = newHull == 0, lastRollLabel = "DRONE -$dmg")
                callouts.add(FloatingCallout(nextId("fc"), "DRONE -$dmg", np.plus(0f, -22f), 0xFFB84537, 1.2f))
                drones[di] = d.copy(alive = false, pos = np)
                particles.addAll(spawnExplosion(np, 8, 0xFFB84537))
                shake = max(shake, 0.4f)
            } else {
                drones[di] = d.copy(pos = np)
            }
        }

        val updatedUnitsWithCover = updateAllCoverFlags(units, buildings)
        var nextState = state.copy(
            turnElapsedSec = turnElapsed, totalElapsedSec = totalElapsed,
            units = updatedUnitsWithCover, buildings = buildings,
            drones = drones.filter { it.alive || it.interceptedByPd }.takeLast(12),
            projectiles = projectiles, particles = particles,
            scorchDecals = scorchDecals.takeLast(24),
            callouts = callouts.takeLast(12),
            subtitle = subtitle, combatLog = logs.take(16),
            enemiesDestroyed = enemiesKilled, dronesIntercepted = dronesDown,
            buildingsBreached = breached, crisisEscalationTriggered = crisisTriggered,
            defiantCallsigns = defiantList, retreatedCallsigns = retreatedList,
            screenShake = shake, bossHazardFired = bossHazardFired,
            bracePatchedIds = bracePatched
        )

        // Check for dramatic mid-sortie comms beat that pauses the firefight for live dialogue
        if (nextState.activeCommsScene == null) {
            val beat = DialogueEngine.checkMidSortieBeat(nextState, ledger, nextState.triggeredBeatIds)
            if (beat != null) {
                nextState = nextState.copy(
                    activeCommsScene = beat,
                    triggeredBeatIds = nextState.triggeredBeatIds + beat.id
                )
            }
        }

        val shouldRecord = nextState.recordedTicks.isEmpty() ||
            (totalElapsed - nextState.recordedTicks.last().timeSec) >= 0.12f
        return if (shouldRecord) {
            nextState.copy(recordedTicks = nextState.recordedTicks + snapshot(nextState))
        } else nextState
    }

    fun advanceTurn(state: MissionSimState): MissionSimState {
        val nextTurn = state.turnNumber + 1
        val zones = if (state.contract.hasBoss && state.units.any { it.isBoss && it.isActive }) {
            createBossZones(state.units, nextTurn)
        } else emptyList()
        return state.copy(
            turnNumber = nextTurn, turnElapsedSec = 0f, orders = emptyMap(),
            telegraphedZones = zones, bossHazardFired = false,
            projectiles = emptyList(), bracePatchedIds = emptySet()
        )
    }

    fun buildMissionSummary(
        state: MissionSimState, ledger: CampaignLedger, victory: Boolean, playerEjected: Boolean
    ): MissionSummary {
        val playerUnit = state.units.firstOrNull { it.isPlayerControlled }
        val playerDestroyed = playerUnit?.destroyed == true
        val playerKia = when (ledger.mode) {
            StakesMode.CONTRACTOR -> false
            StakesMode.MANUAL_EJECT -> playerDestroyed && !playerEjected
            StakesMode.IRONMAN -> playerDestroyed
        } && playerDestroyed

        val payoutEarned = if (victory) state.contract.payoutCredits else 0
        val activeCompanions = state.units.filter { it.companionId != null }
        val squadCutPct = activeCompanions.sumOf { u ->
            ledger.roster.firstOrNull { it.id == u.companionId }?.payoutCutPct ?: 0
        }.coerceAtMost(40)
        val squadCutPaid = (payoutEarned * (squadCutPct / 100f)).roundToInt()

        val dmgPct = if (playerUnit != null) {
            1f - (playerUnit.hull.toFloat() / playerUnit.maxHull.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        } else 0.5f
        val repairBill = if (playerDestroyed || playerEjected) 22_000 else (dmgPct * 12_000f).roundToInt()
        val netCredits = payoutEarned - squadCutPaid - repairBill
        val debtChange = if (victory) -state.contract.debtReductionBonus else if (playerEjected || playerDestroyed) 16_000 else 6_000
        val pilotDelta = when {
            victory && state.crisisEscalationTriggered -> 22
            victory -> 12 + state.enemiesDestroyed * 3
            else -> -4
        }

        val reports = activeCompanions.map { u ->
            val cmp = ledger.roster.firstOrNull { it.id == u.companionId }
            when {
                u.destroyed && cmp != null -> {
                    val roll = Random.nextInt(100) + cmp.reflexes * 4 + cmp.nerve * 3
                    val outcome = when {
                        roll >= 85 -> EjectOutcome.CLEAN_EJECT
                        roll >= 50 -> EjectOutcome.WOUNDED
                        else -> EjectOutcome.KIA
                    }
                    "${u.callsign}: ${outcome.label}"
                }
                u.pulledOutByVoss -> "${u.callsign}: Broke for the lift shaft before corporate jamming locked the cage."
                else -> "${u.callsign}: Survived at ${((u.hull * 100f) / u.maxHull).roundToInt()}% hull."
            }
        }

        val clue = state.contract.clueId?.let { cid ->
            if (victory && ledger.cluesFound.none { it.id == cid }) CatalogData.CLUES[cid] else null
        }

        val replay = MissionReplay(
            id = "rep_${state.contract.id}_${System.currentTimeMillis()}",
            contractId = state.contract.id, contractTitle = state.contract.title,
            sector = state.contract.sector, timestampMs = System.currentTimeMillis(),
            outcomeLabel = when {
                playerKia -> "KIA"
                playerEjected -> "EJECTED"
                victory -> "VICTORY"
                else -> "DEFEAT"
            },
            durationSec = state.totalElapsedSec.coerceAtLeast(1f),
            playerCallsign = ledger.callsign, ticks = state.recordedTicks
        )

        return MissionSummary(
            victory = victory, playerEjected = playerEjected, playerKia = playerKia,
            turnsTaken = state.turnNumber, enemiesDestroyed = state.enemiesDestroyed,
            dronesIntercepted = state.dronesIntercepted, buildingsBreached = state.buildingsBreached,
            payoutEarned = payoutEarned, squadCutPaid = squadCutPaid, repairBill = repairBill,
            netCredits = netCredits, debtChange = debtChange, pilotScoreDelta = pilotDelta,
            companionReports = reports, clueDiscovered = clue,
            crisisEscalationTriggered = state.crisisEscalationTriggered,
            defiantCompanionCallsigns = state.defiantCallsigns,
            retreatedCompanionCallsigns = state.retreatedCallsigns,
            replay = replay
        )
    }

    private fun spawnExplosion(center: Vec2, count: Int, colorHex: Long): List<FxParticle> =
        (0 until count).map {
            val a = Random.nextFloat() * (2f * PI.toFloat())
            val sp = 24f + Random.nextFloat() * 88f
            FxParticle(center, Vec2(cos(a) * sp, sin(a) * sp), 0.45f + Random.nextFloat() * 0.45f, 0.90f, 2.5f + Random.nextFloat() * 5.5f, colorHex)
        }

    private fun clampWorld(p: Vec2): Vec2 = Vec2(
        p.x.coerceIn(36f, CatalogData.WORLD_WIDTH - 36f),
        p.y.coerceIn(36f, CatalogData.WORLD_HEIGHT - 36f)
    )

    private fun snapshot(state: MissionSimState): ReplayTick = ReplayTick(
        state.totalElapsedSec, state.turnNumber, state.units, state.buildings,
        state.drones, state.projectiles, state.telegraphedZones, state.subtitle
    )
}
