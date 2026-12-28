package com.example.domain

/**
 * Full grounded modular catalog covering all 8 requested hardware categories:
 * Heads, Cockpits, Arms, Legs, Generators, Shoulder-Mounted Weapons, Handheld Weapons, and Heavy Ordnance.
 */
object ShopCatalog {

    val PARTS: List<ShopPart> = listOf(
        // LEGS (Mobility & Weight Capacity)
        ShopPart(
            id = "leg_bipe_std", name = "B-14 Welded Bipedal Legs",
            category = ShopPartCategory.LEGS, sponsorCompany = CompanyClient.HELIOS,
            basePrice = 8_500, defaultMaxStock = 4, weightTons = 0f,
            hullBonus = 10, armorBonus = 6, weightLimitBonus = 0f, speedBonus = 0f,
            tag = "BALANCED", description = "Standard rim-grade actuators. Easy to field-weld after mortar hits.",
            preferredPersonalities = setOf(CompanionPersonality.STEADY_VETERAN, CompanionPersonality.SHIELD_BEARER)
        ),
        ShopPart(
            id = "leg_rj_kestrel", name = "RJ-22 Reverse-Joint Sprinters",
            category = ShopPartCategory.LEGS, sponsorCompany = CompanyClient.K_TRUST,
            basePrice = 16_500, defaultMaxStock = 3, weightTons = 0f,
            hullBonus = -8, speedBonus = 24f, weightLimitBonus = -1.5f,
            tag = "AGILE", description = "Spring-loaded knee pistons built for flanking sprints and sudden dives.",
            preferredPersonalities = setOf(CompanionPersonality.BOLD_FLANKER, CompanionPersonality.PRAGMATIC_SOLOIST),
            isSensitive = true
        ),
        ShopPart(
            id = "leg_bipe_hvy", name = "BP-40 Braced Assault Striders",
            category = ShopPartCategory.LEGS, sponsorCompany = CompanyClient.IRONWAY,
            basePrice = 18_000, defaultMaxStock = 3, weightTons = 0f,
            hullBonus = 28, armorBonus = 14, speedBonus = -8f, weightLimitBonus = 3.5f,
            tag = "HEAVY", description = "Wide ankle dampers that carry heavy armor skirts without buckling.",
            preferredPersonalities = setOf(CompanionPersonality.STEADY_VETERAN, CompanionPersonality.SHIELD_BEARER)
        ),
        ShopPart(
            id = "leg_quad_anvil", name = "QS-60 Quad Siege Carriage",
            category = ShopPartCategory.LEGS, sponsorCompany = CompanyClient.IRONWAY,
            basePrice = 24_500, defaultMaxStock = 2, weightTons = 0f,
            hullBonus = 36, armorBonus = 16, speedBonus = -18f, weightLimitBonus = 7.0f,
            tag = "QUAD", description = "Four hydraulic outriggers that shrug off 155mm recoil on cracked asphalt.",
            preferredPersonalities = setOf(CompanionPersonality.TEAM_ANCHOR),
            isSensitive = true
        ),

        // COCKPITS (Survivability & Armor Cage)
        ShopPart(
            id = "ck_cage_std", name = "MK-I Riveted Utility Tub",
            category = ShopPartCategory.COCKPIT, sponsorCompany = CompanyClient.RIMLINE,
            basePrice = 7_000, defaultMaxStock = 4, weightTons = 2.0f,
            hullBonus = 0, armorBonus = 0,
            tag = "STOCK", description = "Cramped steel cabin with thick ballistic glass and manual wiper arm.",
            preferredPersonalities = setOf(CompanionPersonality.STEADY_VETERAN)
        ),
        ShopPart(
            id = "ck_pod_eject", name = "SR-9 Fast-Shear Eject Pod",
            category = ShopPartCategory.COCKPIT, sponsorCompany = CompanyClient.RIMLINE,
            basePrice = 14_000, defaultMaxStock = 3, weightTons = 2.3f,
            hullBonus = 14, armorBonus = 8, coolingBonus = 2,
            tag = "SAFE", description = "Explosive bolts tested twice. Saves pilots who lose track of heat.",
            preferredPersonalities = setOf(CompanionPersonality.PRAGMATIC_SOLOIST, CompanionPersonality.BOLD_FLANKER)
        ),
        ShopPart(
            id = "ck_sloped_era", name = "Bastion ERA Command Shell",
            category = ShopPartCategory.COCKPIT, sponsorCompany = CompanyClient.IRONWAY,
            basePrice = 19_500, defaultMaxStock = 2, weightTons = 3.2f,
            hullBonus = 32, armorBonus = 20, speedBonus = -5f,
            tag = "ARMORED", description = "Sloped laminated glacis plates welded over reactive brick cassettes.",
            preferredPersonalities = setOf(CompanionPersonality.SHIELD_BEARER, CompanionPersonality.STEADY_VETERAN),
            isSensitive = true
        ),
        ShopPart(
            id = "ck_bunker_core", name = "Aegis-Cut Vault Cockpit",
            category = ShopPartCategory.COCKPIT, sponsorCompany = CompanyClient.K_TRUST,
            basePrice = 27_000, defaultMaxStock = 1, weightTons = 3.6f,
            hullBonus = 44, armorBonus = 26, heatCapBonus = 10, speedBonus = -7f,
            tag = "RARE", description = "Salvaged pre-collapse core capsule. Almost impossible to find whole.",
            preferredPersonalities = setOf(CompanionPersonality.SHIELD_BEARER, CompanionPersonality.TEAM_ANCHOR),
            isSensitive = true
        ),

        // GENERATORS (Heat Capacity & Cooling)
        ShopPart(
            id = "gen_diesel_3", name = "Geotherm-III Diesel-Hybrid",
            category = ShopPartCategory.GENERATOR, sponsorCompany = CompanyClient.HELIOS,
            basePrice = 8_000, defaultMaxStock = 4, weightTons = 3.5f,
            heatCapBonus = 0, coolingBonus = 0,
            tag = "STOUT", description = "Noisy, oil-thirsty workhorse that runs fine through heavy EM squalls.",
            preferredPersonalities = setOf(CompanionPersonality.STEADY_VETERAN)
        ),
        ShopPart(
            id = "gen_torque_ht", name = "HT-8 High-Torque Turbine",
            category = ShopPartCategory.GENERATOR, sponsorCompany = CompanyClient.IRONWAY,
            basePrice = 15_500, defaultMaxStock = 3, weightTons = 4.1f,
            heatCapBonus = 14, coolingBonus = 4, speedBonus = 14f,
            tag = "TORQUE", description = "Feeds extra surge into leg actuators for aggressive flanking cuts.",
            preferredPersonalities = setOf(CompanionPersonality.BOLD_FLANKER)
        ),
        ShopPart(
            id = "gen_cryo_baffle", name = "Cryo-Baffle Overclock Core",
            category = ShopPartCategory.GENERATOR, sponsorCompany = CompanyClient.HELIOS,
            basePrice = 19_000, defaultMaxStock = 3, weightTons = 4.6f,
            heatCapBonus = 32, coolingBonus = 9,
            tag = "COOL", description = "Liquid-baffle manifold built to survive Fracture steam trenches.",
            preferredPersonalities = setOf(CompanionPersonality.TEAM_ANCHOR, CompanionPersonality.PRAGMATIC_SOLOIST),
            isSensitive = true
        ),
        ShopPart(
            id = "gen_fracture_x", name = "Sink-Zero Geothermal Tap",
            category = ShopPartCategory.GENERATOR, sponsorCompany = CompanyClient.K_TRUST,
            basePrice = 28_500, defaultMaxStock = 1, weightTons = 5.0f,
            heatCapBonus = 45, coolingBonus = 13, speedBonus = 10f,
            tag = "PROTO", description = "Unlisted syndicate powerpack pulled from Vault 07. Huge thermal headroom.",
            preferredPersonalities = setOf(CompanionPersonality.BOLD_FLANKER, CompanionPersonality.TEAM_ANCHOR),
            isSensitive = true
        ),

        // HEADS & OPTICS (PD Tracking + Encrypted Trade Tape Decryption!)
        ShopPart(
            id = "hd_hood_std", name = "H-04 Periscope Sensor Hood",
            category = ShopPartCategory.HEAD, sponsorCompany = CompanyClient.RIMLINE,
            basePrice = 5_500, defaultMaxStock = 4, weightTons = 1.0f,
            pdBonus = 0, sensorRating = 1,
            tag = "OPTICS", description = "Simple armored slit-hood with twin glass periscopes.",
            preferredPersonalities = setOf(CompanionPersonality.STEADY_VETERAN)
        ),
        ShopPart(
            id = "hd_pd_dome", name = "PD-12 Tracking Dome",
            category = ShopPartCategory.HEAD, sponsorCompany = CompanyClient.HELIOS,
            basePrice = 11_500, defaultMaxStock = 3, weightTons = 1.4f,
            pdBonus = 16, armorBonus = 4, sensorRating = 2,
            tag = "INTERCEPT", description = "Rotates auto-turret fire fast enough to shred fiber-optic drones.",
            preferredPersonalities = setOf(CompanionPersonality.SHIELD_BEARER, CompanionPersonality.STEADY_VETERAN)
        ),
        ShopPart(
            id = "hd_wire_mast", name = "S-9 Signal Intercept Mast",
            category = ShopPartCategory.HEAD, sponsorCompany = CompanyClient.K_TRUST,
            basePrice = 16_000, defaultMaxStock = 2, weightTons = 1.3f,
            pdBonus = 8, sensorRating = 4,
            tag = "DECRYPT", description = "Reveals partial clues inside masked exchange trades & ambush bands.",
            preferredPersonalities = setOf(CompanionPersonality.PRAGMATIC_SOLOIST),
            isSensitive = true
        ),
        ShopPart(
            id = "hd_crown_em", name = "Valkyrie EM-Hardened Crown",
            category = ShopPartCategory.HEAD, sponsorCompany = CompanyClient.HELIOS,
            basePrice = 22_500, defaultMaxStock = 2, weightTons = 1.8f,
            pdBonus = 24, armorBonus = 8, sensorRating = 5,
            tag = "ELITE", description = "Military-grade phased array. Reads relay ciphers through sulfur fog.",
            preferredPersonalities = setOf(CompanionPersonality.PRAGMATIC_SOLOIST, CompanionPersonality.TEAM_ANCHOR),
            isSensitive = true
        ),

        // ARMS & MOUNTS
        ShopPart(
            id = "arm_util_std", name = "U-12 Welded Utility Arms",
            category = ShopPartCategory.ARMS, sponsorCompany = CompanyClient.RIMLINE,
            basePrice = 6_500, defaultMaxStock = 4, weightTons = 2.1f,
            armorBonus = 2,
            tag = "STD", description = "Basic twin manipulators fitted for standard ammo drums.",
            preferredPersonalities = setOf(CompanionPersonality.STEADY_VETERAN)
        ),
        ShopPart(
            id = "arm_damp_gun", name = "G-7 Recoil-Damped Gunners",
            category = ShopPartCategory.ARMS, sponsorCompany = CompanyClient.IRONWAY,
            basePrice = 13_500, defaultMaxStock = 3, weightTons = 2.8f,
            hullBonus = 8, armorBonus = 8, coolingBonus = 2,
            tag = "RECOIL", description = "Twin shock struts keep rotary and sabot fire grouped tightly.",
            preferredPersonalities = setOf(CompanionPersonality.TEAM_ANCHOR, CompanionPersonality.STEADY_VETERAN)
        ),
        ShopPart(
            id = "arm_pneum_brk", name = "PK-4 Pneumatic Breaker Arms",
            category = ShopPartCategory.ARMS, sponsorCompany = CompanyClient.K_TRUST,
            basePrice = 17_000, defaultMaxStock = 2, weightTons = 3.0f,
            hullBonus = 12, armorBonus = 6, speedBonus = 4f,
            tag = "SPIKE", description = "Reinforced shoulder locks rated for full-speed Pile Spike impacts.",
            preferredPersonalities = setOf(CompanionPersonality.BOLD_FLANKER),
            isSensitive = true
        ),
        ShopPart(
            id = "arm_era_bulwark", name = "Bulwark Shielded Arms",
            category = ShopPartCategory.ARMS, sponsorCompany = CompanyClient.HELIOS,
            basePrice = 20_500, defaultMaxStock = 2, weightTons = 3.7f,
            hullBonus = 24, armorBonus = 16, pdBonus = 10,
            tag = "SHIELD", description = "Wide steel forearm skirts designed to soak incoming autocannon arcs.",
            preferredPersonalities = setOf(CompanionPersonality.SHIELD_BEARER),
            isSensitive = true
        ),

        // SHOULDER-MOUNTED WEAPONS
        ShopPart(
            id = "sh_rkt_9", name = "Shoulder Rocket Pod x9",
            category = ShopPartCategory.SHOULDER, sponsorCompany = CompanyClient.IRONWAY,
            basePrice = 9_500, defaultMaxStock = 4, weightTons = 4.0f,
            weaponDamage = 30, weaponHeat = 18,
            tag = "SALVO", description = "Unguided rack. Loud, messy, and great for clearing rubble cover.",
            preferredPersonalities = setOf(CompanionPersonality.BOLD_FLANKER, CompanionPersonality.STEADY_VETERAN)
        ),
        ShopPart(
            id = "sh_pd_twin", name = "Twin 15mm PD Auto-Turret",
            category = ShopPartCategory.SHOULDER, sponsorCompany = CompanyClient.HELIOS,
            basePrice = 13_000, defaultMaxStock = 3, weightTons = 3.2f,
            pdBonus = 28, weaponDamage = 18, weaponHeat = 8,
            tag = "ANTI-DRONE", description = "Tracks incoming fiber-optic drones independently while you fire.",
            preferredPersonalities = setOf(CompanionPersonality.SHIELD_BEARER, CompanionPersonality.STEADY_VETERAN)
        ),
        ShopPart(
            id = "sh_thermo_pod", name = "Thermobaric Nest-Buster",
            category = ShopPartCategory.SHOULDER, sponsorCompany = CompanyClient.IRONWAY,
            basePrice = 20_500, defaultMaxStock = 2, weightTons = 4.8f,
            weaponDamage = 40, weaponHeat = 24,
            tag = "FLUSH", description = "Overpressure warheads that gut switchhouses in one brutal volley.",
            preferredPersonalities = setOf(CompanionPersonality.BOLD_FLANKER, CompanionPersonality.TEAM_ANCHOR),
            isSensitive = true
        ),
        ShopPart(
            id = "sh_mortar_81", name = "Airburst 81mm Box Mortar",
            category = ShopPartCategory.SHOULDER, sponsorCompany = CompanyClient.K_TRUST,
            basePrice = 19_000, defaultMaxStock = 2, weightTons = 5.2f,
            weaponDamage = 35, weaponHeat = 19,
            tag = "INDIRECT", description = "High-arc shrapnel shells that drop straight behind concrete slabs.",
            preferredPersonalities = setOf(CompanionPersonality.TEAM_ANCHOR),
            isSensitive = true
        ),

        // HANDHELD WEAPONS
        ShopPart(
            id = "hw_ac20", name = "20mm Light Autocannon",
            category = ShopPartCategory.HANDHELD, sponsorCompany = CompanyClient.RIMLINE,
            basePrice = 7_500, defaultMaxStock = 4, weightTons = 3.0f,
            weaponDamage = 18, weaponHeat = 8,
            tag = "RAPID", description = "Compact, dependable drum feeder carried comfortably by Scout frames.",
            preferredPersonalities = setOf(CompanionPersonality.PRAGMATIC_SOLOIST, CompanionPersonality.BOLD_FLANKER)
        ),
        ShopPart(
            id = "hw_ac35", name = "35mm Rotary Autocannon",
            category = ShopPartCategory.HANDHELD, sponsorCompany = CompanyClient.HELIOS,
            basePrice = 11_000, defaultMaxStock = 4, weightTons = 4.8f,
            weaponDamage = 26, weaponHeat = 12,
            tag = "SUSTAIN", description = "Six screaming barrels tearing concrete curbs into drifting dust.",
            preferredPersonalities = setOf(CompanionPersonality.STEADY_VETERAN, CompanionPersonality.SHIELD_BEARER)
        ),
        ShopPart(
            id = "hw_sabot_25", name = "25mm Sabot Carbine",
            category = ShopPartCategory.HANDHELD, sponsorCompany = CompanyClient.K_TRUST,
            basePrice = 14_500, defaultMaxStock = 3, weightTons = 3.6f,
            weaponDamage = 25, weaponHeat = 13,
            tag = "AP", description = "High-velocity dart rounds prized by soloists hunting armored hips.",
            preferredPersonalities = setOf(CompanionPersonality.PRAGMATIC_SOLOIST),
            isSensitive = true
        ),
        ShopPart(
            id = "hw_slug_40", name = "40mm Rifled Slugger",
            category = ShopPartCategory.HANDHELD, sponsorCompany = CompanyClient.IRONWAY,
            basePrice = 18_500, defaultMaxStock = 2, weightTons = 5.6f,
            weaponDamage = 36, weaponHeat = 16,
            tag = "BREACH", description = "Heavy semi-auto cannon that punches clean craters in ERA bricks.",
            preferredPersonalities = setOf(CompanionPersonality.STEADY_VETERAN, CompanionPersonality.SHIELD_BEARER),
            isSensitive = true
        ),

        // HEAVY ORDNANCE / SPECIAL WEAPONS
        ShopPart(
            id = "ord_spike_1", name = "Pneumatic Pile Spike Mk.I",
            category = ShopPartCategory.ORDNANCE, sponsorCompany = CompanyClient.K_TRUST,
            basePrice = 12_000, defaultMaxStock = 3, weightTons = 3.8f,
            weaponDamage = 64, weaponHeat = 14,
            tag = "MELEE AP", description = "Close-range hydraulic stake that cracks bunker doors and cockpit struts.",
            preferredPersonalities = setOf(CompanionPersonality.BOLD_FLANKER)
        ),
        ShopPart(
            id = "ord_spike_2", name = "Tungsten Core Driver Mk.II",
            category = ShopPartCategory.ORDNANCE, sponsorCompany = CompanyClient.K_TRUST,
            basePrice = 23_000, defaultMaxStock = 2, weightTons = 4.6f,
            weaponDamage = 86, weaponHeat = 19,
            tag = "BREAKER", description = "Teague's dream rig. One point-blank punch splits composite chests open.",
            preferredPersonalities = setOf(CompanionPersonality.BOLD_FLANKER),
            isSensitive = true
        ),
        ShopPart(
            id = "ord_120mm", name = "120mm Rifled Siege Cannon",
            category = ShopPartCategory.ORDNANCE, sponsorCompany = CompanyClient.IRONWAY,
            basePrice = 16_000, defaultMaxStock = 3, weightTons = 7.4f,
            weaponDamage = 48, weaponHeat = 22,
            tag = "DEMO", description = "Quarry-grade breach tube built to flatten masonry sniper nests.",
            preferredPersonalities = setOf(CompanionPersonality.TEAM_ANCHOR)
        ),
        ShopPart(
            id = "ord_155mm", name = "155mm Fault-Cracker Howitzer",
            category = ShopPartCategory.ORDNANCE, sponsorCompany = CompanyClient.IRONWAY,
            basePrice = 27_500, defaultMaxStock = 1, weightTons = 9.0f,
            weaponDamage = 64, weaponHeat = 30,
            tag = "SIEGE", description = "Thunderous pre-collapse tube. Only scarce salvage yards ever stock one.",
            preferredPersonalities = setOf(CompanionPersonality.TEAM_ANCHOR),
            isSensitive = true
        )
    )

    val BY_ID: Map<String, ShopPart> = PARTS.associateBy { it.id }

    fun defaultPartFor(category: ShopPartCategory, mechClass: MechClass): String = when (category) {
        ShopPartCategory.LEGS -> when (mechClass) {
            MechClass.SCOUT -> "leg_rj_kestrel"
            MechClass.ASSAULT -> "leg_bipe_std"
            MechClass.ARTILLERY -> "leg_quad_anvil"
        }
        ShopPartCategory.COCKPIT -> "ck_cage_std"
        ShopPartCategory.GENERATOR -> when (mechClass) {
            MechClass.SCOUT -> "gen_torque_ht"
            MechClass.ARTILLERY -> "gen_cryo_baffle"
            else -> "gen_diesel_3"
        }
        ShopPartCategory.HEAD -> "hd_hood_std"
        ShopPartCategory.ARMS -> "arm_util_std"
        ShopPartCategory.SHOULDER -> when (mechClass) {
            MechClass.ARTILLERY -> "sh_mortar_81"
            else -> "sh_rkt_9"
        }
        ShopPartCategory.HANDHELD -> when (mechClass) {
            MechClass.SCOUT -> "hw_ac20"
            else -> "hw_ac35"
        }
        ShopPartCategory.ORDNANCE -> when (mechClass) {
            MechClass.SCOUT -> "ord_spike_1"
            MechClass.ARTILLERY -> "ord_120mm"
            else -> "hw_ac35"
        }
    }
}
