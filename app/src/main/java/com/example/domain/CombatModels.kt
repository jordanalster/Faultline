package com.example.domain

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class Vec2(val x: Float, val y: Float) {
    fun distanceTo(other: Vec2): Float = hypot(other.x - x, other.y - y)
    fun angleTo(other: Vec2): Float = atan2(other.y - y, other.x - x)
    fun plus(dx: Float, dy: Float): Vec2 = Vec2(x + dx, y + dy)
    operator fun plus(other: Vec2): Vec2 = Vec2(x + other.x, y + other.y)
    operator fun minus(other: Vec2): Vec2 = Vec2(x - other.x, y - other.y)
    operator fun times(scale: Float): Vec2 = Vec2(x * scale, y * scale)
    fun normalized(): Vec2 {
        val len = hypot(x, y)
        return if (len < 0.0001f) Vec2(1f, 0f) else Vec2(x / len, y / len)
    }
    companion object {
        fun fromAngle(radians: Float): Vec2 = Vec2(cos(radians), sin(radians))
    }
}

enum class UnitTeam { PLAYER, ENEMY, BOSS }

enum class OrderAction(
    val label: String,
    val short: String,
    val summary: String
) {
    MOVE(
        "Sprint",
        "MOV",
        "Sprint +45% faster with +20% evasion. Weapons stay stowed this turn."
    ),
    FIRE(
        "Engage",
        "FIR",
        "Advance at 80% combat pace and fire primary weapons at your target."
    ),
    BRACE(
        "Brace",
        "BRC",
        "Hold position & dig in: -50% incoming dmg, vents 25 heat, +6 field patch in cover."
    ),
    PILE_SPIKE(
        "Pile Spike",
        "SPK",
        "SCOUT ONLY — Charge in (<125m) for massive AP melee strike. Miss risks counter-dmg."
    ),
    BREACH_WALL(
        "Breach",
        "BRK",
        "ASSAULT / ARTY — Collapse ruined walls to flush drone nests. (Arty flattens heavy cover.)"
    ),
    MANUAL_EJECT(
        "Eject",
        "EJT",
        "Emergency bail-out. Saves your Pilot in Contractor/Manual-Eject; forfeits salvage."
    );

    companion object {
        fun availableFor(unit: CombatUnit?): List<OrderAction> {
            if (unit == null) return listOf(MOVE, FIRE, BRACE, MANUAL_EJECT)
            return buildList {
                add(MOVE)
                add(FIRE)
                add(BRACE)
                if (unit.hasPileSpike) add(PILE_SPIKE)
                if (unit.mechClass.canBreachWalls || unit.hasSiegeCannon) add(BREACH_WALL)
                add(MANUAL_EJECT)
            }
        }
    }
}

data class UnitOrder(
    val waypoints: List<Vec2> = emptyList(),
    val facingAngle: Float? = null,
    val action: OrderAction = OrderAction.FIRE,
    val targetUnitId: String? = null,
    val targetBuildingId: String? = null,
    val targetSubsystemId: String? = null,
    val isAiAssigned: Boolean = false
)

data class BossSubsystem(
    val id: String,
    val name: String,
    val code: String,
    val offset: Vec2,
    val hp: Int,
    val maxHp: Int,
    val destroyed: Boolean = false,
    val effectHint: String
)

data class TelegraphedZone(
    val id: String,
    val label: String,
    val center: Vec2,
    val radius: Float,
    val turnsUntilImpact: Int = 0
)

data class FloatingCallout(
    val id: String,
    val text: String,
    val pos: Vec2,
    val colorHex: Long,
    val life: Float,
    val maxLife: Float = 1.4f
)

data class CombatUnit(
    val id: String,
    val callsign: String,
    val team: UnitTeam,
    val mechClass: MechClass,
    val isPlayerControlled: Boolean = false,
    val companionId: String? = null,
    val pos: Vec2,
    val facingAngle: Float,
    val hull: Int,
    val maxHull: Int,
    val armor: Int,
    val heat: Float = 0f,
    val heatCap: Int = 100,
    val speed: Float = 96f,
    val pdRating: Int = 50,
    val pdCooldown: Float = 0f,
    val fireCooldown: Float = 0f,
    val primaryName: String = "30mm Autocannon",
    val primaryDamage: Int = 18,
    val primaryRange: Float = 260f,
    val primaryPierce: Int = 8,
    val primaryHeat: Float = 10f,
    val ammo: Int = 24,
    val secondaryName: String = "Missile Pod",
    val hasPileSpike: Boolean = false,
    val hasSiegeCannon: Boolean = false,
    val isBoss: Boolean = false,
    val gunnery: Int = 5,
    val reflexes: Int = 5,
    val thermalDiscipline: Int = 5,
    val nerve: Int = 5,
    val bracing: Boolean = false,
    val sprinting: Boolean = false,
    val ejected: Boolean = false,
    val destroyed: Boolean = false,
    val pulledOutByVoss: Boolean = false,
    val paintHex: Long = 0xFF4A533E,
    val trimHex: Long = 0xFFD69A3A,
    val coverLevel: Float = 0f, // 0f none, 0.35f light, 0.55f hard (when directional obstacle blocks LOS!)
    val coverAngle: Float? = null, // Direction toward the cover object providing protection
    val isFlanked: Boolean = false,
    val subsystems: List<BossSubsystem> = emptyList(),
    val lastRollLabel: String = "",
    val muzzleFlash: Float = 0f,
    val hitFlash: Float = 0f
) {
    val isActive: Boolean get() = !destroyed && !ejected && !pulledOutByVoss
}

enum class BuildingKind {
    LIGHT_RUIN,          // Human building: infantry nest, breachable by Assault, flattenable by Artillery
    HEAVY_RUIN,          // Thick concrete block: blocks LOS, flattenable by Artillery only
    HARD_COVER_SLAB,     // Low bunker wall/slag barrier: snaps directional hard cover
    MEGASTRUCTURE_PILLAR // Colossal turbine/hangar structural pillar (indestructible)
}

data class Building(
    val id: String,
    val label: String,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val hp: Int,
    val maxHp: Int,
    val kind: BuildingKind,
    val hasInfantryNest: Boolean = false,
    val infantryAlive: Boolean = false,
    val droneCooldown: Float = 2.4f,
    val maxTetherLength: Float = 245f,
    val collapsed: Boolean = false
) {
    val center: Vec2 get() = Vec2(x + w / 2f, y + h / 2f)
    fun contains(p: Vec2, pad: Float = 0f): Boolean =
        p.x >= x - pad && p.x <= x + w + pad && p.y >= y - pad && p.y <= y + h + pad

    fun distanceToEdge(p: Vec2): Float {
        val cx = p.x.coerceIn(x, x + w)
        val cy = p.y.coerceIn(y, y + h)
        return hypot(p.x - cx, p.y - cy)
    }
}

data class FiberDrone(
    val id: String,
    val parentBuildingId: String,
    val anchorPos: Vec2,
    val pos: Vec2,
    val targetUnitId: String,
    val hp: Int = 18,
    val maxTether: Float = 245f,
    val alive: Boolean = true,
    val interceptedByPd: Boolean = false
)

enum class ProjectileKind { AUTOCANNON, SIEGE_SHELL, ROCKET, PD_TRACER, PILE_SPIKE, BOSS_BEAM }

data class Projectile(
    val id: String,
    val from: Vec2,
    val to: Vec2,
    val progress: Float,
    val kind: ProjectileKind,
    val team: UnitTeam,
    val colorHex: Long
)

data class FxParticle(
    val pos: Vec2,
    val vel: Vec2,
    val life: Float,
    val maxLife: Float,
    val radius: Float,
    val colorHex: Long
)

data class ScorchDecal(
    val pos: Vec2,
    val radius: Float,
    val alpha: Float = 0.5f
)

data class ShotOddsBreakdown(
    val missPct: Int,
    val grazePct: Int,
    val hitPct: Int,
    val critPct: Int,
    val expectedDamage: Int,
    val modifierSummary: String,
    val coverActive: Boolean = false,
    val flanked: Boolean = false
)

enum class RollOutcome(val label: String) {
    MISS("MISS"),
    GRAZE("GRAZE / RICOCHET"),
    DIRECT_HIT("DIRECT HIT"),
    WEAKPOINT_CRIT("WEAKPOINT CRIT")
}

data class RadioSubtitle(
    val speaker: String,
    val text: String,
    val accentHex: Long,
    val timeSec: Float
)

data class ReplayTick(
    val timeSec: Float,
    val turnNumber: Int,
    val units: List<CombatUnit>,
    val buildings: List<Building>,
    val drones: List<FiberDrone>,
    val projectiles: List<Projectile>,
    val telegraphedZones: List<TelegraphedZone>,
    val subtitle: RadioSubtitle? = null
)

data class MissionReplay(
    val id: String,
    val contractId: String,
    val contractTitle: String,
    val sector: String,
    val timestampMs: Long,
    val outcomeLabel: String,
    val durationSec: Float,
    val playerCallsign: String,
    val ticks: List<ReplayTick>
)

enum class MissionPhase {
    PLANNING,
    EXECUTING,
    COMMS_PAUSE,
    VICTORY,
    DEFEAT,
    EJECTED
}

data class CommsLine(
    val speaker: String,
    val role: String,
    val text: String,
    val accentHex: Long
)

data class CommsReplyChoice(
    val id: String,
    val label: String,
    val replySpeaker: String,
    val replyText: String,
    val replyAccentHex: Long = 0xFFD69A3A,
    val trustDelta: Int = 0,
    val suspicionDelta: Int = 0,
    val pilotScoreDelta: Int = 0,
    val companionId: String? = null,
    val companionRespectDelta: Int = 0,
    val romanceDelta: Int = 0,
    val triggersRomanceScene: Boolean = false
)

data class ActiveCommsScene(
    val id: String,
    val title: String,
    val channelTag: String,
    val lines: List<CommsLine>,
    val choices: List<CommsReplyChoice>
)

enum class CameraMode(val label: String) {
    OVERHEAD("OVERHEAD"),
    THIRD_PERSON("3RD-PERSON"),
    COCKPIT("COCKPIT CAM")
}

data class MissionSummary(
    val victory: Boolean,
    val playerEjected: Boolean,
    val playerKia: Boolean,
    val turnsTaken: Int,
    val enemiesDestroyed: Int,
    val dronesIntercepted: Int,
    val buildingsBreached: Int,
    val payoutEarned: Int,
    val squadCutPaid: Int,
    val repairBill: Int,
    val netCredits: Int,
    val debtChange: Int,
    val pilotScoreDelta: Int,
    val companionReports: List<String>,
    val clueDiscovered: ClueRecord?,
    val crisisEscalationTriggered: Boolean,
    val defiantCompanionCallsigns: List<String>,
    val retreatedCompanionCallsigns: List<String>,
    val replay: MissionReplay
)
