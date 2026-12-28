package com.example.domain

enum class Origin(
    val displayName: String,
    val badge: String,
    val summary: String,
    val startingDebt: Int,
    val startingCredits: Int,
    val bonusGunnery: Int,
    val bonusReflexes: Int,
    val bonusThermal: Int,
    val bonusNerve: Int,
    val dialogueHook: String
) {
    LEASE_BOUND(
        displayName = "Lease-Bound",
        badge = "DEBTOR",
        summary = "Bought out of corporate servitude. Every sortie pays down the collar on your ledger.",
        startingDebt = 180_000,
        startingCredits = 22_000,
        bonusGunnery = 0,
        bonusReflexes = 1,
        bonusThermal = 2,
        bonusNerve = 1,
        dialogueHook = "You know what an unpaid contract actually costs."
    ),
    RIM_SCAVENGER(
        displayName = "Rim Scavenger",
        badge = "SALVOR",
        summary = "Raised stripping wrecks along the Sinkhole border. You read broken metal better than manuals.",
        startingDebt = 95_000,
        startingCredits = 34_000,
        bonusGunnery = 0,
        bonusReflexes = 2,
        bonusThermal = 1,
        bonusNerve = 1,
        dialogueHook = "You spot weld-lines and ambush lanes before the radar sweeps."
    ),
    CASHIERED_REGULAR(
        displayName = "Cashiered Regular",
        badge = "EX-LINE",
        summary = "Disgraced regular army pilot. Only private Brokers will let you strap into a 35-ton frame.",
        startingDebt = 135_000,
        startingCredits = 26_000,
        bonusGunnery = 2,
        bonusReflexes = 0,
        bonusThermal = 0,
        bonusNerve = 2,
        dialogueHook = "Old doctrine still lives in your trigger finger."
    )
}

enum class StakesMode(
    val displayName: String,
    val code: String,
    val description: String
) {
    CONTRACTOR(
        displayName = "Contractor",
        code = "STD",
        description = "Auto-eject on hull failure. You live, lose salvage, and absorb brutal repair debt."
    ),
    MANUAL_EJECT(
        displayName = "Manual-Eject",
        code = "TAC",
        description = "Trigger Eject yourself before hull collapse. Fail to bail in time and the cockpit is your grave."
    ),
    IRONMAN(
        displayName = "Ironman",
        code = "HRD",
        description = "Single-slot Hangar save. No bailout safety net. Hull breach ends the campaign permanently."
    )
}

enum class MechClass(
    val displayName: String,
    val chassisCode: String,
    val tonnage: Int,
    val roleLabel: String,
    val baseHull: Int,
    val baseArmor: Int,
    val baseSpeed: Float,
    val baseHeatCap: Int,
    val basePdRating: Int,
    val canBreachWalls: Boolean,
    val canFlattenBuildings: Boolean,
    val description: String
) {
    SCOUT(
        displayName = "Scout",
        chassisCode = "RJ-14 KESTREL",
        tonnage = 26,
        roleLabel = "RECON / PILE SPIKE",
        baseHull = 95,
        baseArmor = 42,
        baseSpeed = 148f,
        baseHeatCap = 80,
        basePdRating = 15,
        canBreachWalls = false,
        canFlattenBuildings = false,
        description = "Reverse-joint hydraulic walker. Paths around buildings. Autocannon + devastating pneumatic Pile Spike."
    ),
    ASSAULT(
        displayName = "Assault",
        chassisCode = "BP-32 BASTION",
        tonnage = 38,
        roleLabel = "STORM / POINT-DEFENSE",
        baseHull = 150,
        baseArmor = 84,
        baseSpeed = 96f,
        baseHeatCap = 100,
        basePdRating = 85,
        canBreachWalls = true,
        canFlattenBuildings = false,
        description = "Sloped boxy armor storm unit. Heaviest point-defense auto-turret suite intercepts tethered drones mid-flight."
    ),
    ARTILLERY(
        displayName = "Artillery",
        chassisCode = "QS-51 ANVIL",
        tonnage = 54,
        roleLabel = "QUAD SIEGE / DEMOLITION",
        baseHull = 135,
        baseArmor = 68,
        baseSpeed = 62f,
        baseHeatCap = 115,
        basePdRating = 22,
        canBreachWalls = true,
        canFlattenBuildings = true,
        description = "Wide-stance quad siege walker. Flattens ruined structures with rifled cannon & mortars. Needs escort."
    )
}

enum class WeaponSlotType { PRIMARY, SECONDARY }

data class WeaponModule(
    val id: String,
    val name: String,
    val slot: WeaponSlotType,
    val allowedClasses: Set<MechClass>,
    val damage: Int,
    val range: Float,
    val heat: Int,
    val armorPierce: Int,
    val ammoMax: Int,
    val weightTons: Float,
    val isPileSpike: Boolean = false,
    val isSiege: Boolean = false,
    val isRocketPod: Boolean = false,
    val costCredits: Int = 0,
    val tag: String
)

data class ArmorModule(
    val id: String,
    val name: String,
    val hullBonus: Int,
    val armorBonus: Int,
    val speedPenalty: Float,
    val weightTons: Float,
    val pdBonus: Int = 0,
    val costCredits: Int = 0,
    val description: String
)

data class ReactorModule(
    val id: String,
    val name: String,
    val heatCapBonus: Int,
    val coolingBonus: Int,
    val speedBonus: Float,
    val weightTons: Float,
    val costCredits: Int = 0,
    val description: String
)

enum class CockpitBrand(
    val displayName: String,
    val shortCode: String,
    val styleHint: String,
    val accentHex: Long
) {
    SURPLUS("Surplus Militia", "SRPL", "Olive-drab military tub with worn analog toggles", 0xFF7DA36B),
    HELIOS("Helios Geothermal", "HELIOS", "Olive-bronze CRT bay with brass pressure dials", 0xFFD69A3A),
    IRONWAY("Ironway Logistics", "IRONWAY", "Heavy cast-iron freight cab with hazard switches", 0xFFB85B37),
    RIMLINE("Rimline Compact", "RIMLINE", "Patched welded steel tub & green phosphor radar", 0xFF8AA87A),
    K_TRUST("K-Trust Salvage", "K-TRUST", "Angular matte composite canopy & twin throttles", 0xFF8C9BA5);

    companion object {
        fun fromCompany(company: CompanyClient): CockpitBrand = when (company) {
            CompanyClient.HELIOS -> HELIOS
            CompanyClient.IRONWAY -> IRONWAY
            CompanyClient.RIMLINE -> RIMLINE
            CompanyClient.K_TRUST -> K_TRUST
        }
    }
}

data class LoadoutConfig(
    val mechClass: MechClass,
    val primaryWeaponId: String,
    val secondaryWeaponId: String,
    val armorId: String,
    val reactorId: String,
    val pdTurretTier: Int = 1,
    val paintScheme: PaintScheme = PaintScheme.OLIVE_DRAB,
    val headId: String = "hd_hood_std",
    val cockpitId: String = "ck_cage_std",
    val armsId: String = "arm_util_std",
    val legsId: String = "leg_bipe_std",
    val generatorId: String = "gen_diesel_3",
    val shoulderId: String = "sh_rkt_9",
    val handheldId: String = "hw_ac35",
    val ordnanceId: String = "ord_spike_1",
    val cockpitBrand: CockpitBrand = CockpitBrand.SURPLUS
)

enum class PaintScheme(val label: String, val bodyHex: Long, val trimHex: Long) {
    OLIVE_DRAB("Olive-Drab", 0xFF4A533E, 0xFFD69A3A),
    SOOT_SLATE("Soot Slate", 0xFF393E3B, 0xFF9EA69A),
    RUST_OXIDE("Rust Oxide", 0xFF6B3E2B, 0xFFCDB99C),
    RIM_ASH("Rim Ash", 0xFF636860, 0xFFB84537)
}

data class DerivedMechStats(
    val maxHull: Int,
    val armor: Int,
    val speed: Float,
    val heatCap: Int,
    val coolingPerSec: Int,
    val pdRating: Int,
    val totalWeight: Float,
    val weightLimit: Float,
    val primary: WeaponModule,
    val secondary: WeaponModule,
    val sensorRating: Int = 1
)

data class PilotStats(
    val gunnery: Int = 5,
    val reflexes: Int = 5,
    val thermalDiscipline: Int = 5,
    val nerve: Int = 5,
    val unspentXp: Int = 1
)

enum class ReputationTitle(val label: String) {
    BURNER("BURNER"),
    PILOT("PILOT")
}

enum class PilotSex(
    val label: String,
    val subject: String,
    val objectPronoun: String,
    val possessive: String
) {
    MALE("Male", "he", "him", "his"),
    FEMALE("Female", "she", "her", "her"),
    NON_BINARY("Non-Binary", "they", "them", "their")
}

enum class PilotOrientation(
    val label: String,
    val summary: String
) {
    STRAIGHT("Straight", "Drawn to the opposite sex."),
    GAY_LESBIAN("Gay / Lesbian", "Drawn to the same sex."),
    BISEXUAL("Bisexual", "Open to men and women."),
    PANSEXUAL("Pansexual", "Open to anyone, regardless of label."),
    ASEXUAL("Asexual", "No interest in romance—just loyalty and steel.");

    fun isAttractedTo(playerSex: PilotSex, targetSex: PilotSex): Boolean = when (this) {
        ASEXUAL -> false
        PANSEXUAL -> true
        BISEXUAL -> targetSex == PilotSex.MALE || targetSex == PilotSex.FEMALE
        STRAIGHT -> when (playerSex) {
            PilotSex.MALE -> targetSex == PilotSex.FEMALE
            PilotSex.FEMALE -> targetSex == PilotSex.MALE
            PilotSex.NON_BINARY -> true
        }
        GAY_LESBIAN -> when (playerSex) {
            PilotSex.MALE -> targetSex == PilotSex.MALE
            PilotSex.FEMALE -> targetSex == PilotSex.FEMALE
            PilotSex.NON_BINARY -> true
        }
    }
}

enum class AvatarTrait {
    MASKED, SCARRED, INKED, BEARDED, REDHEAD, SILVER_HAIR, GLASSES, CLEAN
}

/**
 * 30 pre-rendered portraits — exactly 10 choices per PilotSex.
 * worldHook is intentionally vague with ZERO spoilers about which characters react.
 */
enum class PlayerAvatar(
    val sex: PilotSex,
    val label: String,
    val isMasked: Boolean,
    val trait: AvatarTrait,
    val worldHook: String
) {
    // ── MALE (10) ──
    M_STANDARD(PilotSex.MALE, "Line Pilot", false, AvatarTrait.CLEAN,
        "Unremarkable on a hangar manifest. Easy to blend in until your guns talk."),
    M_VET(PilotSex.MALE, "Gray Veteran", false, AvatarTrait.SCARRED,
        "Silver hair and old shrapnel lines draw quiet respect from some, unease from others."),
    M_GINGER(PilotSex.MALE, "Red Beard", false, AvatarTrait.REDHEAD,
        "Copper hair and a full beard—some love the look, others can't stand it."),
    M_INKED(PilotSex.MALE, "Neck Ink", false, AvatarTrait.INKED,
        "Heavy ink marks old business along the rim. Some relate; others keep their distance."),
    M_BLONDE_SCAR(PilotSex.MALE, "Scarred Ash", false, AvatarTrait.SCARRED,
        "The scars of past battles draw respect from some, fear from others."),
    M_BEARD_DARK(PilotSex.MALE, "Heavy Beard", false, AvatarTrait.BEARDED,
        "Weathered and broad-shouldered. Reads as steady to a few, intimidating to most."),
    M_YOUNG_ACE(PilotSex.MALE, "Sharp Fade", false, AvatarTrait.CLEAN,
        "Calm, unbothered eyes. Some see promise; others assume you haven't been hit hard yet."),
    M_HELMET(PilotSex.MALE, "Flight Helmet", true, AvatarTrait.MASKED,
        "Keeps your face off every bay camera. Comforting to a few, suspicious to most."),
    M_MASK_HALF(PilotSex.MALE, "Steel Respirator", true, AvatarTrait.MASKED,
        "Nothing behind the steel to read. Rumors fill whatever silence you leave."),
    M_SHADOW(PilotSex.MALE, "Blacked Out", true, AvatarTrait.MASKED,
        "No photo on file. Leaves people inventing their own stories about who's inside."),

    // ── FEMALE (10) ──
    F_STANDARD(PilotSex.FEMALE, "Line Pilot", false, AvatarTrait.CLEAN,
        "Steady open gaze—no mask to hide behind when the room goes quiet."),
    F_INKED(PilotSex.FEMALE, "Rim Ink", false, AvatarTrait.INKED,
        "Sharp ink hints at old docks and older debts. Draws mixed looks across the bays."),
    F_BRAID(PilotSex.FEMALE, "Auburn Braid", false, AvatarTrait.REDHEAD,
        "Copper-auburn braid and weathered grit—catches eyes quickly, for better or worse."),
    F_SILVER_VET(PilotSex.FEMALE, "Silver Vet", false, AvatarTrait.SILVER_HAIR,
        "Silver hair in a merc hangar makes people assume you've outlived worse odds than them."),
    F_GOTH_MASK(PilotSex.FEMALE, "Dropped Mask", false, AvatarTrait.CLEAN,
        "Respirator always within reach. Suggests you're used to bad air and worse company."),
    F_BLONDE_SCAR(PilotSex.FEMALE, "Cheek Scar", false, AvatarTrait.SCARRED,
        "The scars of past battles draw respect from some, fear from others."),
    F_CURLY_ACE(PilotSex.FEMALE, "Coiled Ace", false, AvatarTrait.CLEAN,
        "Quiet poise under harsh lights. Some find it reassuring; others read it as arrogance."),
    F_HELMET(PilotSex.FEMALE, "Flight Helmet", true, AvatarTrait.MASKED,
        "Keeps your face off every bay camera. Comforting to a few, suspicious to most."),
    F_MASK_HALF(PilotSex.FEMALE, "Steel Respirator", true, AvatarTrait.MASKED,
        "Nothing behind the steel to read. Rumors fill whatever silence you leave."),
    F_SHADOW(PilotSex.FEMALE, "Blacked Out", true, AvatarTrait.MASKED,
        "No photo on file. Leaves people inventing their own stories about who's inside."),

    // ── NON-BINARY (10) ──
    NB_STANDARD(PilotSex.NON_BINARY, "Dropped Rig", false, AvatarTrait.CLEAN,
        "Composed and half-geared, like you expect alarms halfway through a sentence."),
    NB_SILVER(PilotSex.NON_BINARY, "Silver Marks", false, AvatarTrait.SILVER_HAIR,
        "Pale hair and quiet marks near the temple—people wonder what each notch counts."),
    NB_COPPER_INK(PilotSex.NON_BINARY, "Serial Ink", false, AvatarTrait.INKED,
        "Serial ink along the jaw hints at a past left off the official ledger."),
    NB_BUZZ_SCAR(PilotSex.NON_BINARY, "Temple Scar", false, AvatarTrait.SCARRED,
        "The scars of past battles draw respect from some, fear from others."),
    NB_DARK_BRAID(PilotSex.NON_BINARY, "Half-Bun", false, AvatarTrait.CLEAN,
        "Unreadable gaze. Hard to tell what you're thinking until your barrels spin up."),
    NB_ASH_GLASSES(PilotSex.NON_BINARY, "Amber Optics", false, AvatarTrait.GLASSES,
        "Tinted wire optics indoors—some call it sharp, others hate not seeing your eyes."),
    NB_FRECKLES_RED(PilotSex.NON_BINARY, "Copper Hair", false, AvatarTrait.REDHEAD,
        "Bright copper hair stands out against gray steel—some love it, some can't stand it."),
    NB_HELMET(PilotSex.NON_BINARY, "Flight Helmet", true, AvatarTrait.MASKED,
        "Keeps your face off every bay camera. Comforting to a few, suspicious to most."),
    NB_MASK_HALF(PilotSex.NON_BINARY, "Steel Respirator", true, AvatarTrait.MASKED,
        "Nothing behind the steel to read. Rumors fill whatever silence you leave."),
    NB_SHADOW(PilotSex.NON_BINARY, "Blacked Out", true, AvatarTrait.MASKED,
        "No photo on file. Leaves people inventing their own stories about who's inside.");

    companion object {
        fun forSex(sex: PilotSex): List<PlayerAvatar> = entries.filter { it.sex == sex }
        fun defaultFor(sex: PilotSex): PlayerAvatar = when (sex) {
            PilotSex.MALE -> M_STANDARD
            PilotSex.FEMALE -> F_STANDARD
            PilotSex.NON_BINARY -> NB_STANDARD
        }
        fun fromLegacyName(raw: String?, fallbackSex: PilotSex): PlayerAvatar {
            if (raw.isNullOrBlank()) return defaultFor(fallbackSex)
            runCatching { valueOf(raw) }.getOrNull()?.let { return it }
            return when (raw) {
                "HELMET_VISOR" -> forSex(fallbackSex).first { it == M_HELMET || it == F_HELMET || it == NB_HELMET }
                "MASK_HALF" -> forSex(fallbackSex).first { it == M_MASK_HALF || it == F_MASK_HALF || it == NB_MASK_HALF }
                "MASK_SHADOW" -> forSex(fallbackSex).first { it == M_SHADOW || it == F_SHADOW || it == NB_SHADOW }
                "UNMASKED_MALE" -> M_STANDARD
                "UNMASKED_MALE_VET" -> M_VET
                "UNMASKED_FEMALE" -> F_STANDARD
                "UNMASKED_FEMALE_INK" -> F_INKED
                "UNMASKED_NB" -> NB_STANDARD
                "UNMASKED_NB_SILVER" -> NB_SILVER
                else -> defaultFor(fallbackSex)
            }
        }
    }
}

data class PilotAppearance(
    val avatar: PlayerAvatar = PlayerAvatar.M_STANDARD
) {
    fun worldReactionSummary(): String = avatar.worldHook
}

val CALLSIGN_PRESETS: List<String> = listOf(
    "GRIM", "MANTIS", "GATOR", "DAGGER", "HOMUNCULUS",
    "VECTOR", "SPECTRE", "WORM", "ROACH", "DRAKE",
    "DRAGOON", "GARGOYLE", "SHADOW", "CINDER", "JACKAL",
    "HOUND", "VULTURE", "WRAITH", "VIPER", "HORNET",
    "COBALT", "SLAG", "REAPER", "BRICK", "GHOST",
    "MULE", "FANG", "BISHOP", "SHRAPNEL", "LOCUST"
)

enum class DifficultyLevel(
    val label: String,
    val shortCode: String,
    val description: String,
    val incomingDmgMult: Float,
    val payoutMult: Float
) {
    STORY("Story", "STRY", "Forgiving hull damage, generous contract margins.", 0.72f, 1.18f),
    STANDARD("Standard", "STD", "Balanced industrial survival and salvage tension.", 1.00f, 1.00f),
    VETERAN("Veteran", "VET", "Harsher incoming fire, tighter repair & debt margins.", 1.28f, 0.90f),
    LETHAL("Lethal", "LTHL", "Brutal Fracture attrition. Every mistake bleeds.", 1.55f, 0.85f)
}

data class GameSettings(
    val difficulty: DifficultyLevel = DifficultyLevel.STANDARD,
    val musicMuted: Boolean = false,
    val sfxEnabled: Boolean = true,
    val autoAiComms: Boolean = true
)

enum class EjectOutcome(val label: String) {
    CLEAN_EJECT("CLEAN EJECT"),
    WOUNDED("WOUNDED — SIDELINED"),
    KIA("KIA — LOST IN SINK")
}

enum class CompanyClient(
    val shortCode: String,
    val displayName: String,
    val tagline: String,
    val accentHex: Long,
    val favoredMethods: Set<String>,
    val hatedMethods: Set<String>
) {
    HELIOS(
        shortCode = "HELIOS",
        displayName = "Helios Geothermal",
        tagline = "Power-grid syndicate. Values clean surgical clears and zero pipe damage.",
        accentHex = 0xFFD69A3A,
        favoredMethods = setOf("CLEAN", "DISCIPLINED"),
        hatedMethods = setOf("COLLATERAL", "RECKLESS")
    ),
    IRONWAY(
        shortCode = "IRONWAY",
        displayName = "Ironway Logistics",
        tagline = "Rail & haulage cartel. Pays well for ruthless speed and open tracks.",
        accentHex = 0xFFB85B37,
        favoredMethods = setOf("RUTHLESS", "BOLD", "FAST"),
        hatedMethods = setOf("HESITANT", "ABORT")
    ),
    RIMLINE(
        shortCode = "RIMLINE",
        displayName = "Rimline Compact",
        tagline = "Civilian town coalition. Remembers who spared clinics and backed their crew.",
        accentHex = 0xFF7DA36B,
        favoredMethods = setOf("PROTECTIVE", "CLEAN", "LOYAL"),
        hatedMethods = setOf("COLLATERAL", "RUTHLESS")
    ),
    K_TRUST(
        shortCode = "K-TRUST",
        displayName = "K-Trust Salvage",
        tagline = "Cold corporate wreck buyers. Loves hard results, bold gambles, and intact hardware.",
        accentHex = 0xFF8C9BA5,
        favoredMethods = setOf("BOLD", "CLEAN", "RUTHLESS"),
        hatedMethods = setOf("ABORT", "COLLATERAL")
    )
}

/** Derived silently from hidden company score — never displayed as a numeric meter. */
enum class CompanyStandingTier(val label: String, val payoutMult: Float, val repairMult: Float) {
    HOSTILE("FROZEN OUT", 0.78f, 1.30f),
    COLD("COLD SHOULDER", 0.90f, 1.15f),
    NEUTRAL("STANDARD TERMS", 1.00f, 1.00f),
    FAVORED("PREFERRED LIST", 1.12f, 0.88f),
    PREFERRED("INNER CIRCLE", 1.24f, 0.75f);

    companion object {
        fun fromScore(score: Int): CompanyStandingTier = when {
            score < 22 -> HOSTILE
            score < 40 -> COLD
            score < 62 -> NEUTRAL
            score < 82 -> FAVORED
            else -> PREFERRED
        }
    }
}

enum class CompanionPersonality(
    val shortLabel: String,
    val styleSummary: String,
    val teamPlayerBias: Int // -2 soloist .. +2 team anchor
) {
    STEADY_VETERAN("STEADY VETERAN", "Disciplined team anchor. Guarded until earned, never panics.", 2),
    BOLD_FLANKER("BOLD FLANKER", "Impulsive rim ace. Takes risky cuts and leans into chemistry.", -1),
    TEAM_ANCHOR("TEAM ANCHOR", "Methodical siege specialist. Clears problems before asking.", 2),
    PRAGMATIC_SOLOIST("SOLOIST", "Transactional wire-walker. Plays safe angles and protects payout.", -2),
    SHIELD_BEARER("SHIELD BEARER", "Fierce loyal escort. Steps into fire for squadmates.", 2),
    EW_SPECIALIST("EW SPECIALIST", "Dry, sharp signal-intel operator watching the EM floor from Bay 2.", 2),
    FIELD_MEDIC("FIELD MEDIC", "Dry off-duty comic relief; dead-sober, steady-handed medic when doors open.", 2)
}

data class Companion(
    val id: String,
    val callsign: String,
    val fullName: String,
    val mechClass: MechClass,
    val payoutCutPct: Int,
    val respectScore: Int, // Hidden! >= 65 => organically calls player "Pilot"
    val gunnery: Int,
    val reflexes: Int,
    val nerve: Int,
    val hullConditionPct: Int = 100,
    val sidelinedDrops: Int = 0,
    val alive: Boolean = true,
    val recruited: Boolean = true,
    val hireCost: Int = 0,
    val isRookieReplacement: Boolean = false,
    val bio: String,
    val personality: CompanionPersonality = CompanionPersonality.STEADY_VETERAN,
    val startingChemistry: String = "",
    val sex: PilotSex = PilotSex.MALE,
    val isNonCombat: Boolean = false,
    val stationRole: String = "MECH PILOT"
) {
    val callsPlayerPilot: Boolean get() = respectScore >= 65
    val titleForPlayer: String get() = if (callsPlayerPilot) "PILOT" else "BURNER"
}

data class ClueRecord(
    val id: String,
    val title: String,
    val summary: String,
    val actDiscovered: Int
)

data class LedgerEvent(
    val timestampLabel: String,
    val tag: String,
    val text: String,
    val isPositive: Boolean
)

data class WarRoomLogEntry(
    val id: String,
    val contractTitle: String,
    val companyName: String,
    val outcomeLabel: String,
    val methodSummary: String,
    val reactionSummary: String,
    val netCredits: Int,
    val timestampMs: Long
)

data class Contract(
    val id: String,
    val act: Int,
    val code: String,
    val title: String,
    val sector: String,
    val biome: String,
    val payoutCredits: Int,
    val debtReductionBonus: Int,
    val difficultyRating: Int,
    val briefingSummary: String,
    val hasBoss: Boolean = false,
    val isMegastructure: Boolean = false,
    val emIntensity: Float = 0.25f,
    val thermalHazard: Float = 0.15f,
    val clueId: String? = null,
    val company: CompanyClient = CompanyClient.HELIOS,
    val rivalCallsign: String = "ASHHOUND",
    val rivalName: String = "Kael Rourke"
)

enum class EndingChoice(
    val code: String,
    val title: String,
    val summary: String
) {
    THE_BUYOUT(
        "A",
        "The Buyout — The Stable Splits",
        "Take a corporate umbrella to fund the Fracture fix and keep Bay 2's lights on. Everyone gets paid and survives, but the crew fractures over selling their independence—and the people who came to the Sinks to stay free walk out the bay doors for good."
    ),
    INHERIT_THE_CHAIR(
        "B",
        "Inherit the Chair — Outlaw Bay",
        "Refuse to fold. The corporate squeeze hits Gunther directly—a retaliation hit puts him in Doc's med-bay while warrants lock him out. You step into the Broker's chair, take Bay 2 off-grid, and inherit the ugly math of keeping ammo in Rossi's hopper and power on Priya's console yourself."
    ),
    BAD_MATH(
        "C",
        "Bad Math — Burn the Ledger",
        "Reject both corporate terms and Gunther's survival math to protect the Rimline settlements directly. Whoever trusts you enough marches into the Fracture beside you anyway—saving thousands on the Rim while torching Bay 2's credit, contracts, and half the crew's future."
    );

    companion object {
        fun fromLegacyName(raw: String?): EndingChoice? {
            if (raw.isNullOrBlank()) return null
            runCatching { valueOf(raw) }.getOrNull()?.let { return it }
            return when (raw) {
                "FINISH_SEAL" -> THE_BUYOUT
                "HUNT_VOSS" -> INHERIT_THE_CHAIR
                "BURN_BROKERAGE" -> BAD_MATH
                else -> null
            }
        }
    }
}

data class CampaignLedger(
    val callsign: String = "GRIM",
    val firstName: String = "Alex",
    val lastName: String = "Mercer",
    val sex: PilotSex = PilotSex.NON_BINARY,
    val orientation: PilotOrientation = PilotOrientation.BISEXUAL,
    val appearance: PilotAppearance = PilotAppearance(),
    val saveSlotId: String = "SLOT_1",
    val origin: Origin = Origin.LEASE_BOUND,
    val mode: StakesMode = StakesMode.CONTRACTOR,
    val act: Int = 1,
    val completedContractIds: Set<String> = emptySet(),
    val credits: Int = 22_000,
    val brokerDebt: Int = 180_000,
    val pilotScore: Int = 28, // Hidden! >= 65 => world recognizes you as "Pilot"
    val vossTrust: Int = 52, // Hidden!
    val vossSuspicion: Int = 18, // Hidden!
    val companyScores: Map<String, Int> = CompanyClient.entries.associate { it.name to 50 }, // Hidden!
    val usedDialogueBeatIds: Set<String> = emptySet(),
    val recentMethodTags: List<String> = emptyList(),
    val debriefLog: List<WarRoomLogEntry> = emptyList(),
    val shopEconomy: ShopEconomyState? = null,
    val cluesFound: List<ClueRecord> = emptyList(),
    val pilotStats: PilotStats = PilotStats(),
    val activeMechClass: MechClass = MechClass.ASSAULT,
    val unlockedModuleIds: Set<String> = emptySet(),
    val loadoutsByClass: Map<MechClass, LoadoutConfig> = emptyMap(),
    val roster: List<Companion> = emptyList(),
    val activeSquadIds: List<String> = emptyList(),
    val eventsLog: List<LedgerEvent> = emptyList(),
    val fallenCompanions: List<String> = emptyList(),
    val dropsCompleted: Int = 0,
    val enemiesDestroyed: Int = 0,
    val dronesIntercepted: Int = 0,
    val endingChosen: EndingChoice? = null,
    val permadied: Boolean = false,
    val lastSavedMs: Long = 0L,
    val romanceScores: Map<String, Int> = emptyMap(), // Hidden — never shown numerically!
    val activeRomanceId: String? = null,
    val unlockedRomanceStillIds: Set<String> = emptySet(),
    val storyFlags: Set<String> = emptySet(),
    val activeSortie: ActiveSortieSnapshot? = null,
    val lastSavedAtMs: Long = 0L,
    val lastSaveLabel: String = "HANGAR"
) {
    val reputationTitle: ReputationTitle
        get() = if (pilotScore >= 65) ReputationTitle.PILOT else ReputationTitle.BURNER

    val fullName: String
        get() = "$firstName $lastName".trim().ifBlank { callsign }

    /**
     * Organic name progression:
     * - Distant/new ally -> Callsign (e.g. "GRIM")
     * - Growing close (>= 58) -> Last name (e.g. "Mercer")
     * - Very close (>= 76) -> First name (e.g. "Alex")
     */
    fun addressFor(companion: Companion?): String = when {
        companion == null -> callsign
        companion.respectScore >= 76 && firstName.isNotBlank() -> firstName
        companion.respectScore >= 58 && lastName.isNotBlank() -> lastName
        else -> callsign
    }

    /** Organic address for Gunther Voss based on hidden vossTrust. */
    fun addressForVoss(): String = when {
        vossTrust >= 78 && firstName.isNotBlank() -> firstName
        vossTrust >= 60 && lastName.isNotBlank() -> lastName
        else -> callsign
    }

    /** Current best friend among living, recruited companions (hidden score >= 48). Never displays numbers. */
    val wingman: Companion?
        get() = roster
            .filter { it.alive && it.recruited && it.respectScore >= 48 }
            .maxByOrNull { it.respectScore }

    fun isWingman(companionId: String?): Boolean = companionId != null && wingman?.id == companionId
    fun isPartner(companionId: String?): Boolean = companionId != null && activeRomanceId == companionId
    fun romanceScoreFor(companionId: String): Int = romanceScores[companionId] ?: 0
    fun hasRomanceStill(companionId: String): Boolean = companionId in unlockedRomanceStillIds

    fun companyScore(client: CompanyClient): Int = companyScores[client.name] ?: 50
    fun companyTier(client: CompanyClient): CompanyStandingTier =
        CompanyStandingTier.fromScore(companyScore(client))
}

val ROMANCEABLE_COMPANION_IDS: Set<String> = setOf("cmp_kestrel", "cmp_priya", "cmp_hale", "cmp_droz", "cmp_sato")

data class DialogueChoice(
    val id: String,
    val label: String,
    val tone: String,
    val lockedReason: String? = null,
    val originTag: String? = null,
    val pilotTag: Boolean = false
)

data class DmMessage(
    val id: String,
    val speaker: String,
    val roleLabel: String,
    val body: String,
    val sourceBadge: String, // "LOCAL SCRIPT" or "GEMINI AI DM"
    val choices: List<DialogueChoice> = emptyList()
)
