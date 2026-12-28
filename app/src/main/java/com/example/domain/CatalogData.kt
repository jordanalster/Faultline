package com.example.domain

object CatalogData {

    val WORLD_WIDTH = 960f
    val WORLD_HEIGHT = 640f

    val WEAPONS: List<WeaponModule> = listOf(
        // Scout Primary
        WeaponModule(
            id = "sc_ac20",
            name = "20mm Light Autocannon",
            slot = WeaponSlotType.PRIMARY,
            allowedClasses = setOf(MechClass.SCOUT),
            damage = 17,
            range = 265f,
            heat = 8,
            armorPierce = 7,
            ammoMax = 32,
            weightTons = 3.2f,
            costCredits = 0,
            tag = "RAPID"
        ),
        WeaponModule(
            id = "sc_coil",
            name = "25mm Sabot Carbine",
            slot = WeaponSlotType.PRIMARY,
            allowedClasses = setOf(MechClass.SCOUT),
            damage = 24,
            range = 290f,
            heat = 13,
            armorPierce = 15,
            ammoMax = 20,
            weightTons = 4.0f,
            costCredits = 14_500,
            tag = "AP"
        ),
        // Scout Secondary
        WeaponModule(
            id = "sc_pile_mk1",
            name = "Pneumatic Pile Spike Mk.I",
            slot = WeaponSlotType.SECONDARY,
            allowedClasses = setOf(MechClass.SCOUT),
            damage = 64,
            range = 92f,
            heat = 14,
            armorPierce = 42,
            ammoMax = 6,
            weightTons = 4.5f,
            isPileSpike = true,
            costCredits = 0,
            tag = "MELEE AP"
        ),
        WeaponModule(
            id = "sc_pile_mk2",
            name = "Tungsten Core Driver Mk.II",
            slot = WeaponSlotType.SECONDARY,
            allowedClasses = setOf(MechClass.SCOUT),
            damage = 84,
            range = 100f,
            heat = 19,
            armorPierce = 55,
            ammoMax = 6,
            weightTons = 5.4f,
            isPileSpike = true,
            costCredits = 22_000,
            tag = "BREAKER"
        ),
        // Assault Primary
        WeaponModule(
            id = "as_ac35",
            name = "35mm Rotary Autocannon",
            slot = WeaponSlotType.PRIMARY,
            allowedClasses = setOf(MechClass.ASSAULT),
            damage = 25,
            range = 285f,
            heat = 12,
            armorPierce = 12,
            ammoMax = 28,
            weightTons = 6.2f,
            costCredits = 0,
            tag = "SUSTAIN"
        ),
        WeaponModule(
            id = "as_heavy_slug",
            name = "40mm Rifled Slugger",
            slot = WeaponSlotType.PRIMARY,
            allowedClasses = setOf(MechClass.ASSAULT),
            damage = 34,
            range = 310f,
            heat = 16,
            armorPierce = 19,
            ammoMax = 20,
            weightTons = 7.4f,
            costCredits = 18_000,
            tag = "BREACH"
        ),
        // Assault Secondary
        WeaponModule(
            id = "as_rkt6",
            name = "Shoulder Rocket Pod x9",
            slot = WeaponSlotType.SECONDARY,
            allowedClasses = setOf(MechClass.ASSAULT),
            damage = 30,
            range = 320f,
            heat = 18,
            armorPierce = 14,
            ammoMax = 12,
            weightTons = 5.1f,
            isRocketPod = true,
            costCredits = 0,
            tag = "SALVO"
        ),
        WeaponModule(
            id = "as_thermobaric",
            name = "Thermobaric Nest-Buster",
            slot = WeaponSlotType.SECONDARY,
            allowedClasses = setOf(MechClass.ASSAULT),
            damage = 38,
            range = 295f,
            heat = 24,
            armorPierce = 16,
            ammoMax = 8,
            weightTons = 6.0f,
            isRocketPod = true,
            costCredits = 20_500,
            tag = "FLUSH"
        ),
        // Artillery Primary
        WeaponModule(
            id = "ar_120mm",
            name = "120mm Rifled Siege Cannon",
            slot = WeaponSlotType.PRIMARY,
            allowedClasses = setOf(MechClass.ARTILLERY),
            damage = 46,
            range = 490f,
            heat = 22,
            armorPierce = 26,
            ammoMax = 14,
            weightTons = 11.5f,
            isSiege = true,
            costCredits = 0,
            tag = "DEMO"
        ),
        WeaponModule(
            id = "ar_155mm",
            name = "155mm Fault-Cracker Howitzer",
            slot = WeaponSlotType.PRIMARY,
            allowedClasses = setOf(MechClass.ARTILLERY),
            damage = 60,
            range = 540f,
            heat = 30,
            armorPierce = 34,
            ammoMax = 10,
            weightTons = 13.8f,
            isSiege = true,
            costCredits = 26_000,
            tag = "SIEGE"
        ),
        // Artillery Secondary
        WeaponModule(
            id = "ar_mortar",
            name = "81mm Box Mortar Array",
            slot = WeaponSlotType.SECONDARY,
            allowedClasses = setOf(MechClass.ARTILLERY),
            damage = 28,
            range = 460f,
            heat = 15,
            armorPierce = 10,
            ammoMax = 16,
            weightTons = 6.8f,
            isSiege = true,
            costCredits = 0,
            tag = "INDIRECT"
        ),
        WeaponModule(
            id = "ar_airburst",
            name = "Airburst Shrapnel Mortar",
            slot = WeaponSlotType.SECONDARY,
            allowedClasses = setOf(MechClass.ARTILLERY),
            damage = 34,
            range = 480f,
            heat = 19,
            armorPierce = 12,
            ammoMax = 12,
            weightTons = 7.6f,
            isSiege = true,
            costCredits = 19_000,
            tag = "ANTI-NEST"
        )
    )

    val ARMORS: List<ArmorModule> = listOf(
        ArmorModule(
            id = "arm_std",
            name = "Rolled Homogeneous Steel",
            hullBonus = 0,
            armorBonus = 0,
            speedPenalty = 0f,
            weightTons = 6.0f,
            costCredits = 0,
            description = "Reliable welded plates. Easy to patch in wet bunker bays."
        ),
        ArmorModule(
            id = "arm_era",
            name = "Sloped Composite + ERA Bricks",
            hullBonus = 28,
            armorBonus = 18,
            speedPenalty = 10f,
            weightTons = 8.4f,
            pdBonus = 10,
            costCredits = 15_000,
            description = "Heavy angled skirts reduce drone & autocannon penetration."
        ),
        ArmorModule(
            id = "arm_light",
            name = "Stripped Titanium Recon Skin",
            hullBonus = -12,
            armorBonus = -8,
            speedPenalty = -18f, // Speed boost!
            weightTons = 3.8f,
            costCredits = 12_000,
            description = "Sheds dead mass for faster dashes between concrete cover."
        )
    )

    val REACTORS: List<ReactorModule> = listOf(
        ReactorModule(
            id = "rx_std",
            name = "Geotherm-III Diesel-Hybrid",
            heatCapBonus = 0,
            coolingBonus = 0,
            speedBonus = 0f,
            weightTons = 4.0f,
            costCredits = 0,
            description = "Stout industrial powerpack. Tolerates EM squalls."
        ),
        ReactorModule(
            id = "rx_sink",
            name = "Cryo-Baffle Overclock Core",
            heatCapBonus = 30,
            coolingBonus = 8,
            speedBonus = 6f,
            weightTons = 5.2f,
            costCredits = 16_500,
            description = "Sustains high fire rates inside thermal Fracture vents."
        ),
        ReactorModule(
            id = "rx_torque",
            name = "High-Torque Hydraulic Drive",
            heatCapBonus = 10,
            coolingBonus = 3,
            speedBonus = 18f,
            weightTons = 4.6f,
            costCredits = 14_000,
            description = "Pushes actuator cadence for flanking and breach maneuvers."
        )
    )

    val STARTER_LOADOUTS: Map<MechClass, LoadoutConfig> = mapOf(
        MechClass.SCOUT to LoadoutConfig(
            mechClass = MechClass.SCOUT,
            primaryWeaponId = "sc_ac20",
            secondaryWeaponId = "sc_pile_mk1",
            armorId = "arm_light",
            reactorId = "rx_torque",
            pdTurretTier = 1,
            paintScheme = PaintScheme.SOOT_SLATE,
            headId = "hd_hood_std",
            cockpitId = "ck_cage_std",
            armsId = "arm_util_std",
            legsId = "leg_rj_kestrel",
            generatorId = "gen_torque_ht",
            shoulderId = "sh_rkt_9",
            handheldId = "hw_ac20",
            ordnanceId = "ord_spike_1"
        ),
        MechClass.ASSAULT to LoadoutConfig(
            mechClass = MechClass.ASSAULT,
            primaryWeaponId = "as_ac35",
            secondaryWeaponId = "as_rkt6",
            armorId = "arm_std",
            reactorId = "rx_std",
            pdTurretTier = 2,
            paintScheme = PaintScheme.OLIVE_DRAB,
            headId = "hd_hood_std",
            cockpitId = "ck_cage_std",
            armsId = "arm_util_std",
            legsId = "leg_bipe_std",
            generatorId = "gen_diesel_3",
            shoulderId = "sh_rkt_9",
            handheldId = "hw_ac35",
            ordnanceId = "ord_spike_1"
        ),
        MechClass.ARTILLERY to LoadoutConfig(
            mechClass = MechClass.ARTILLERY,
            primaryWeaponId = "ar_120mm",
            secondaryWeaponId = "ar_mortar",
            armorId = "arm_std",
            reactorId = "rx_sink",
            pdTurretTier = 1,
            paintScheme = PaintScheme.RUST_OXIDE,
            headId = "hd_hood_std",
            cockpitId = "ck_cage_std",
            armsId = "arm_util_std",
            legsId = "leg_quad_anvil",
            generatorId = "gen_cryo_baffle",
            shoulderId = "sh_mortar_81",
            handheldId = "hw_ac35",
            ordnanceId = "ord_120mm"
        )
    )

    val BASE_UNLOCKED_MODULES: Set<String> = setOf(
        "sc_ac20", "sc_pile_mk1", "as_ac35", "as_rkt6", "ar_120mm", "ar_mortar",
        "arm_std", "arm_light", "rx_std", "rx_torque", "rx_sink"
    )

    fun deriveStats(config: LoadoutConfig): DerivedMechStats {
        val base = config.mechClass
        val primary = WEAPONS.firstOrNull { it.id == config.primaryWeaponId }
            ?: WEAPONS.first { base in it.allowedClasses && it.slot == WeaponSlotType.PRIMARY }
        val secondary = WEAPONS.firstOrNull { it.id == config.secondaryWeaponId }
            ?: WEAPONS.first { base in it.allowedClasses && it.slot == WeaponSlotType.SECONDARY }
        val armorMod = ARMORS.firstOrNull { it.id == config.armorId } ?: ARMORS.first()
        val reactor = REACTORS.firstOrNull { it.id == config.reactorId } ?: REACTORS.first()
        val head = ShopCatalog.BY_ID[config.headId]
        val cockpit = ShopCatalog.BY_ID[config.cockpitId]
        val arms = ShopCatalog.BY_ID[config.armsId]
        val legs = ShopCatalog.BY_ID[config.legsId]
        val gen = ShopCatalog.BY_ID[config.generatorId]
        val shoulder = ShopCatalog.BY_ID[config.shoulderId]
        val handheld = ShopCatalog.BY_ID[config.handheldId]
        val modParts = listOfNotNull(head, cockpit, arms, legs, gen)

        val pdTierBonus = (config.pdTurretTier - 1) * 18
        val totalWeight = primary.weightTons + secondary.weightTons + armorMod.weightTons + reactor.weightTons +
            (head?.weightTons ?: 0f) + (arms?.weightTons ?: 0f) * 0.35f + (shoulder?.weightTons ?: 0f) * 0.25f + (handheld?.weightTons ?: 0f) * 0.2f
        val weightLimit = when (base) {
            MechClass.SCOUT -> 22.5f
            MechClass.ASSAULT -> 30.0f
            MechClass.ARTILLERY -> 36.5f
        } + (legs?.weightLimitBonus ?: 0f)
        val modHull = modParts.sumOf { it.hullBonus }
        val modArmor = modParts.sumOf { it.armorBonus }
        val modSpeed = modParts.map { it.speedBonus }.sum()
        val modHeatCap = modParts.sumOf { it.heatCapBonus }
        val modCool = modParts.sumOf { it.coolingBonus }
        val modPd = modParts.sumOf { it.pdBonus } + (shoulder?.pdBonus ?: 0)
        val sensors = (head?.sensorRating ?: 1).coerceAtLeast(1)

        return DerivedMechStats(
            maxHull = (base.baseHull + armorMod.hullBonus + modHull).coerceAtLeast(60),
            armor = (base.baseArmor + armorMod.armorBonus + modArmor).coerceAtLeast(25),
            speed = (base.baseSpeed - armorMod.speedPenalty + reactor.speedBonus + modSpeed).coerceAtLeast(45f),
            heatCap = base.baseHeatCap + reactor.heatCapBonus + modHeatCap,
            coolingPerSec = (10 + reactor.coolingBonus + modCool).coerceAtLeast(6),
            pdRating = (base.basePdRating + armorMod.pdBonus + pdTierBonus + modPd).coerceIn(10, 140),
            totalWeight = totalWeight,
            weightLimit = weightLimit.coerceAtLeast(18f),
            primary = primary,
            secondary = secondary,
            sensorRating = sensors
        )
    }

    val INITIAL_COMPANIONS: List<Companion> = listOf(
        Companion(
            id = "cmp_hale",
            callsign = "HALE-02",
            fullName = "Sgt. Marcus Hale",
            mechClass = MechClass.ASSAULT,
            payoutCutPct = 18,
            respectScore = 42,
            gunnery = 6,
            reflexes = 5,
            nerve = 7,
            bio = "Twelve years holding bridgeheads on the Sink rim. Trusts armor thickness over Broker promises.",
            personality = CompanionPersonality.STEADY_VETERAN,
            startingChemistry = "Weary and guarded. Doesn't open up until you prove your nerve.",
            sex = PilotSex.MALE
        ),
        Companion(
            id = "cmp_kestrel",
            callsign = "VEX-09",
            fullName = "Talia 'Vex' Kora",
            mechClass = MechClass.SCOUT,
            payoutCutPct = 16,
            respectScore = 58,
            gunnery = 6,
            reflexes = 8,
            nerve = 5,
            bio = "Runs a scarred reverse-joint chassis with half the dash warnings taped over. Lives for close-range kills.",
            personality = CompanionPersonality.BOLD_FLANKER,
            startingChemistry = "Sharp, bold, and hard to ignore.",
            sex = PilotSex.FEMALE
        ),
        Companion(
            id = "cmp_droz",
            callsign = "ANVIL-4",
            fullName = "Piotr Droz",
            mechClass = MechClass.ARTILLERY,
            payoutCutPct = 20,
            respectScore = 48,
            gunnery = 8,
            reflexes = 3,
            nerve = 6,
            bio = "Former quarry demolitions engineer. Counts masonry loads before he drops a shell and watches over the bay crew.",
            personality = CompanionPersonality.TEAM_ANCHOR,
            startingChemistry = "Easy warmth. Keeps an eye out for whoever stands beside him.",
            sex = PilotSex.MALE
        ),
        Companion(
            id = "cmp_sato",
            callsign = "NEEDLE-3",
            fullName = "Kenji Sato",
            mechClass = MechClass.SCOUT,
            payoutCutPct = 15,
            respectScore = 36,
            gunnery = 7,
            reflexes = 7,
            nerve = 6,
            recruited = false,
            hireCost = 18_000,
            bio = "Freelance wire-walker looking to buy out of a dead Broker's roster. Rarely fires unless the angle pays.",
            personality = CompanionPersonality.PRAGMATIC_SOLOIST,
            startingChemistry = "Cool and calculating. Measures everyone by survival math.",
            sex = PilotSex.MALE
        ),
        Companion(
            id = "cmp_bram",
            callsign = "IRON-6",
            fullName = "Bram Decker",
            mechClass = MechClass.ASSAULT,
            payoutCutPct = 17,
            respectScore = 50,
            gunnery = 6,
            reflexes = 4,
            nerve = 8,
            recruited = false,
            hireCost = 21_000,
            bio = "Heavy escort veteran whose point-defense array has downed 40+ tethered drones. Steps into incoming fire without blinking.",
            personality = CompanionPersonality.SHIELD_BEARER,
            startingChemistry = "Blunt and dependable. Respects straight shooters.",
            sex = PilotSex.MALE
        ),
        Companion(
            id = "cmp_priya",
            callsign = "STATIC-4",
            fullName = "Priya Nair",
            mechClass = MechClass.SCOUT,
            payoutCutPct = 0,
            respectScore = 50,
            gunnery = 3,
            reflexes = 6,
            nerve = 7,
            recruited = true,
            bio = "Bay 2's electronic warfare and signal-waterfall specialist. Calm, dry, and half-fried from twelve-hour shifts watching Rimline EM floors—never steps into a cockpit, keeps everyone in one alive.",
            personality = CompanionPersonality.EW_SPECIALIST,
            startingChemistry = "Dry, sharp, and observant. Respects pilots who actually listen on Channel 2.",
            sex = PilotSex.FEMALE,
            isNonCombat = true,
            stationRole = "EW / COMMS"
        ),
        Companion(
            id = "cmp_doc",
            callsign = "DOC",
            fullName = "Doc",
            mechClass = MechClass.ASSAULT,
            payoutCutPct = 0,
            respectScore = 52,
            gunnery = 4,
            reflexes = 5,
            nerve = 9,
            recruited = true,
            bio = "Former regular-army combat medic with a faded F.A.M.E. tattoo on the right side of his neck and a pack of cheap cigarettes in his coat. Dry comic relief and buzzed banter off-duty; dead sober and steady-handed the second someone comes back bleeding. Served alongside Marcus Hale at Kestrel Ridge—they still bicker like two stubborn vets and still trust each other with their lives.",
            personality = CompanionPersonality.FIELD_MEDIC,
            startingChemistry = "Easy gallows humor until the med-bay doors open. Notices shaky hands nobody else admits to.",
            sex = PilotSex.MALE,
            isNonCombat = true,
            stationRole = "BAY MEDIC"
        )
    )

    val CONTRACTS: List<Contract> = listOf(
        // ACT 1 — THE SINK RIM (6 Sorties)
        Contract(
            id = "act1_a_viaduct", act = 1, code = "OP-1A // SINK RIM", title = "Viaduct Clearance",
            sector = "SECTOR 04A — BROKEN VIADUCT", biome = "Overcast Slag Flats",
            payoutCredits = 20_000, debtReductionBonus = 6_000, difficultyRating = 1,
            briefingSummary = "Push rival scavs off the west viaduct approach. Watch the switchhouse windows for fiber-optic drone launches.",
            emIntensity = 0.16f, thermalHazard = 0.08f,
            company = CompanyClient.IRONWAY, rivalCallsign = "ASHHOUND", rivalName = "Kael Rourke"
        ),
        Contract(
            id = "act1_b_scrapyard", act = 1, code = "OP-1B // SINK RIM", title = "Scrapyard Flank",
            sector = "SECTOR 04B — SALVAGE BASIN", biome = "Rusted Freight Yard",
            payoutCredits = 23_000, debtReductionBonus = 7_500, difficultyRating = 1,
            briefingSummary = "Use concrete slabs to flank two light frames while your Assault auto-turret screens incoming drones.",
            emIntensity = 0.20f, thermalHazard = 0.10f,
            company = CompanyClient.K_TRUST, rivalCallsign = "RIVET-8", rivalName = "Jules Mercer"
        ),
        Contract(
            id = "act1_c_ashpipe", act = 1, code = "OP-1C // SINK RIM", title = "Ash-Pipe Escort",
            sector = "SECTOR 04C — COOLANT CONDUIT", biome = "Sulfur Trench",
            payoutCredits = 25_000, debtReductionBonus = 8_500, difficultyRating = 1,
            briefingSummary = "Sweep a two-mech raider team camped along the collapsed rim pipeline before dawn fog lifts.",
            emIntensity = 0.22f, thermalHazard = 0.14f,
            company = CompanyClient.HELIOS, rivalCallsign = "ASHHOUND", rivalName = "Kael Rourke"
        ),
        Contract(
            id = "act1_d_quarry", act = 1, code = "OP-1D // SINK RIM", title = "Quarry Line Sweep",
            sector = "SECTOR 04D — OPEN PIT STEP", biome = "Basalt Terrace",
            payoutCredits = 28_000, debtReductionBonus = 9_500, difficultyRating = 2,
            briefingSummary = "Rival mercenaries dug into terraced stone blocks beside clinic housing. Flush their spotter nest out of the sorting shed windows without collapsing the clinic block.",
            emIntensity = 0.25f, thermalHazard = 0.16f,
            company = CompanyClient.RIMLINE, rivalCallsign = "SILT-2", rivalName = "Hana Kestrel"
        ),
        Contract(
            id = "act1_e_convoy", act = 1, code = "OP-1E // SINK RIM", title = "Salvage Convoy Cut",
            sector = "SECTOR 04E — GRAVEL SPUR", biome = "Ash Flats",
            payoutCredits = 31_000, debtReductionBonus = 11_000, difficultyRating = 2,
            briefingSummary = "Intercept a rival Broker's heavy walker protecting a downed crane crawler. Bring your frames home intact.",
            emIntensity = 0.27f, thermalHazard = 0.16f,
            company = CompanyClient.K_TRUST, rivalCallsign = "CRANE-9", rivalName = "Tomas Varga"
        ),
        Contract(
            id = "act1_f_rail", act = 1, code = "OP-1F // SINK RIM", title = "Rail Relay Hold",
            sector = "SECTOR 04F — SIGNAL SWITCHYARD", biome = "Wet Concrete Depot",
            payoutCredits = 36_000, debtReductionBonus = 14_000, difficultyRating = 2,
            briefingSummary = "Clear an entrenched lance protecting a seized relay mast. Voss wants the black-box telemetry intact.",
            emIntensity = 0.30f, thermalHazard = 0.18f, clueId = "clue_telemetry",
            company = CompanyClient.IRONWAY, rivalCallsign = "ASHHOUND", rivalName = "Kael Rourke"
        ),
        // ACT 2 — MID-SINK CORRIDOR (6 Sorties)
        Contract(
            id = "act2_a_block4", act = 2, code = "OP-2A // MID-SINK", title = "Block 4A Breach",
            sector = "SECTOR 11A — TENEMENT ROW", biome = "Ruined Concrete Blocks",
            payoutCredits = 36_000, debtReductionBonus = 13_000, difficultyRating = 2,
            briefingSummary = "Two ruined blocks shelter tethered drone nests above rimline families. Breach cleanly or flatten the concrete.",
            emIntensity = 0.32f, thermalHazard = 0.20f,
            company = CompanyClient.RIMLINE, rivalCallsign = "CROW-5", rivalName = "Sera Vance"
        ),
        Contract(
            id = "act2_b_overpass", act = 2, code = "OP-2B // MID-SINK", title = "Overpass Ambush",
            sector = "SECTOR 11B — SUNKEN ARTERIAL", biome = "Ash Highway Canyon",
            payoutCredits = 39_000, debtReductionBonus = 14_500, difficultyRating = 2,
            briefingSummary = "Rival flankers and a siege mortar hold the east ramp. Hug hard slabs to deny their firing arcs.",
            emIntensity = 0.35f, thermalHazard = 0.22f,
            company = CompanyClient.IRONWAY, rivalCallsign = "CROW-5", rivalName = "Sera Vance"
        ),
        Contract(
            id = "act2_c_siltbed", act = 2, code = "OP-2C // MID-SINK", title = "Silt-Bed Recovery",
            sector = "SECTOR 11C — FLOODED BASIN", biome = "Wet Concrete Flats",
            payoutCredits = 42_000, debtReductionBonus = 16_000, difficultyRating = 2,
            briefingSummary = "Secure the collapsed pumping station before a storm front scrambles short-range optics.",
            emIntensity = 0.38f, thermalHazard = 0.24f,
            company = CompanyClient.HELIOS, rivalCallsign = "ASHHOUND", rivalName = "Kael Rourke"
        ),
        Contract(
            id = "act2_d_drydock", act = 2, code = "OP-2D // MID-SINK", title = "Dry-Dock Crossfire",
            sector = "SECTOR 11D — BARGE CRADLE", biome = "Rusted Hull Yard",
            payoutCredits = 45_000, debtReductionBonus = 17_500, difficultyRating = 3,
            briefingSummary = "Heavy escorts pin down the north lane while drone teams work the roofs. Coordinate flanking arcs with your crew.",
            emIntensity = 0.40f, thermalHazard = 0.26f,
            company = CompanyClient.K_TRUST, rivalCallsign = "CROW-5", rivalName = "Sera Vance"
        ),
        Contract(
            id = "act2_e_railyard", act = 2, code = "OP-2E // MID-SINK", title = "Sunken Rail Yard",
            sector = "SECTOR 11E — FREIGHT SPINE", biome = "Broken Rail Canyon",
            payoutCredits = 48_000, debtReductionBonus = 19_000, difficultyRating = 3,
            briefingSummary = "Dislodge a veteran merc trio holding the bridge crane. Watch for mortar barrages across open concrete.",
            emIntensity = 0.42f, thermalHazard = 0.28f,
            company = CompanyClient.IRONWAY, rivalCallsign = "WELD-0", rivalName = "Niko Orlov"
        ),
        Contract(
            id = "act2_f_relay", act = 2, code = "OP-2F // MID-SINK", title = "Relay Bench Siege",
            sector = "SECTOR 11F — COMMS BENCH", biome = "High-Tension Ridge",
            payoutCredits = 52_000, debtReductionBonus = 22_000, difficultyRating = 3,
            briefingSummary = "Crack the fortified relay compound. Corporate supply manifests buried inside explain why independent stables are running dry on fuel and spare parts.",
            emIntensity = 0.45f, thermalHazard = 0.30f, clueId = "clue_sector",
            company = CompanyClient.HELIOS, rivalCallsign = "ASHHOUND", rivalName = "Kael Rourke"
        ),
        // ACT 3 — MEGASTRUCTURE VAULTS (6 Sorties)
        Contract(
            id = "act3_a_hangar", act = 3, code = "OP-3A // MEGASTRUCTURE", title = "Hangar Approach",
            sector = "VAULT 07A — GANTRY BAY", biome = "Mech-Scale Interior",
            payoutCredits = 52_000, debtReductionBonus = 20_000, difficultyRating = 3,
            briefingSummary = "Massive steel bay built for 50-ton frames. Use gantry pillars for directional cover against hunter teams.",
            isMegastructure = true, emIntensity = 0.47f, thermalHazard = 0.32f,
            company = CompanyClient.K_TRUST, rivalCallsign = "WELD-0", rivalName = "Niko Orlov"
        ),
        Contract(
            id = "act3_b_coolant", act = 3, code = "OP-3B // MEGASTRUCTURE", title = "Coolant Concourse",
            sector = "VAULT 07B — STEAM GALLERY", biome = "Geothermal Manifold",
            payoutCredits = 56_000, debtReductionBonus = 22_000, difficultyRating = 3,
            briefingSummary = "Thermal pipes push weapon heat quickly. Stay disciplined around the pressurized mains or Helios cuts our rates.",
            isMegastructure = true, emIntensity = 0.50f, thermalHazard = 0.40f,
            company = CompanyClient.HELIOS, rivalCallsign = "WELD-0", rivalName = "Niko Orlov"
        ),
        Contract(
            id = "act3_c_substation", act = 3, code = "OP-3C // MEGASTRUCTURE", title = "Substation Lockout",
            sector = "VAULT 07C — BREAKER FLOOR", biome = "Mech-Scale Interior",
            payoutCredits = 58_000, debtReductionBonus = 24_000, difficultyRating = 3,
            briefingSummary = "Clear rival salvors tapping the underground grid before the pressure surge seals the lift shaft.",
            isMegastructure = true, emIntensity = 0.54f, thermalHazard = 0.38f,
            company = CompanyClient.RIMLINE, rivalCallsign = "CROW-5", rivalName = "Sera Vance"
        ),
        Contract(
            id = "act3_d_smelter", act = 3, code = "OP-3D // MEGASTRUCTURE", title = "Smelter Floor Push",
            sector = "VAULT 07D — FOUNDRY SPAN", biome = "Slag Crucible Hall",
            payoutCredits = 62_000, debtReductionBonus = 26_000, difficultyRating = 4,
            briefingSummary = "Open steel decks punish anyone caught flanked. Advance slab-to-slab and protect Ironway's winch rails.",
            isMegastructure = true, emIntensity = 0.56f, thermalHazard = 0.44f,
            company = CompanyClient.IRONWAY, rivalCallsign = "ASHHOUND", rivalName = "Kael Rourke"
        ),
        Contract(
            id = "act3_e_cranebay", act = 3, code = "OP-3E // MEGASTRUCTURE", title = "Crane Bay Standoff",
            sector = "VAULT 07E — HOIST GALLERY", biome = "Mech-Scale Interior",
            payoutCredits = 66_000, debtReductionBonus = 28_000, difficultyRating = 4,
            briefingSummary = "Elite hunter lance pinned down the lower hoist floor. Break their mortar support early or eat heavy fire.",
            isMegastructure = true, emIntensity = 0.58f, thermalHazard = 0.46f,
            company = CompanyClient.K_TRUST, rivalCallsign = "WELD-0", rivalName = "Niko Orlov"
        ),
        Contract(
            id = "act3_f_turbine", act = 3, code = "OP-3F // MEGASTRUCTURE", title = "Turbine Hall Kill-Box",
            sector = "VAULT 07F — TURBINE HALL", biome = "Mech-Scale Interior",
            payoutCredits = 72_000, debtReductionBonus = 32_000, difficultyRating = 4,
            briefingSummary = "Corporate contractor lance springs a crossfire around the hall. Seize the relay cipher and learn where Gunther's missing bay margin has actually been going.",
            isMegastructure = true, emIntensity = 0.62f, thermalHazard = 0.48f, clueId = "clue_comms",
            company = CompanyClient.HELIOS, rivalCallsign = "ASHHOUND", rivalName = "Kael Rourke"
        ),
        // ACT 4 — THE FRACTURE CORE (6 Sorties)
        Contract(
            id = "act4_a_descent", act = 4, code = "OP-4A // THE FRACTURE", title = "Ash Shelf Descent",
            sector = "CORE 00A — FAULT LEDGE", biome = "Seismic Fracture Rim",
            payoutCredits = 70_000, debtReductionBonus = 28_000, difficultyRating = 4,
            briefingSummary = "First push past the rim cordon. EM squalls howl through the gorge—trust ballistic sights and point-defense.",
            emIntensity = 0.66f, thermalHazard = 0.54f,
            company = CompanyClient.RIMLINE, rivalCallsign = "WELD-0", rivalName = "Niko Orlov"
        ),
        Contract(
            id = "act4_b_bridge", act = 4, code = "OP-4B // THE FRACTURE", title = "Fissure Bridge Run",
            sector = "CORE 00B — CRUST SPAN", biome = "Thermal Rift",
            payoutCredits = 74_000, debtReductionBonus = 30_000, difficultyRating = 4,
            briefingSummary = "Automated scouts patrol the cracked span above the magma glow. Cross fast before the ridge gives way.",
            emIntensity = 0.68f, thermalHazard = 0.58f,
            company = CompanyClient.IRONWAY, rivalCallsign = "CROW-5", rivalName = "Sera Vance"
        ),
        Contract(
            id = "act4_c_vents", act = 4, code = "OP-4C // THE FRACTURE", title = "Fault Vent Skirmish",
            sector = "CORE 00C — STEAM CHIMNEY", biome = "Volcanic Trench",
            payoutCredits = 78_000, debtReductionBonus = 33_000, difficultyRating = 4,
            briefingSummary = "Steam vents climb reactor heat fast. Brace in cover between volleys to bleed off waste heat safely.",
            emIntensity = 0.72f, thermalHazard = 0.62f,
            company = CompanyClient.HELIOS, rivalCallsign = "ASHHOUND", rivalName = "Kael Rourke"
        ),
        Contract(
            id = "act4_d_trench", act = 4, code = "OP-4D // THE FRACTURE", title = "Magma Trench Screening",
            sector = "CORE 00D — RED BASIN", biome = "Geothermal Fault",
            payoutCredits = 82_000, debtReductionBonus = 36_000, difficultyRating = 4,
            briefingSummary = "Pre-collapse perimeter drones surge from the survey bunker. Crack the nest before advancing on the heavy frames.",
            emIntensity = 0.74f, thermalHazard = 0.66f,
            company = CompanyClient.K_TRUST, rivalCallsign = "WELD-0", rivalName = "Niko Orlov"
        ),
        Contract(
            id = "act4_e_gauntlet", act = 4, code = "OP-4E // THE FRACTURE", title = "Outer Pylon Gauntlet",
            sector = "CORE 00E — SEAL APPROACH", biome = "Mech-Scale Vault",
            payoutCredits = 88_000, debtReductionBonus = 40_000, difficultyRating = 4,
            briefingSummary = "Break the final automated sentries guarding Core 00's blast doors. Keep your crew upright for the final push.",
            isMegastructure = true, emIntensity = 0.76f, thermalHazard = 0.68f,
            company = CompanyClient.RIMLINE, rivalCallsign = "ASHHOUND", rivalName = "Kael Rourke"
        ),
        Contract(
            id = "act4_f_fortress", act = 4, code = "OP-4F // THE FRACTURE", title = "Stabilizer Core — AEGIS-00",
            sector = "CORE 00F — GEO-STABILIZER VAULT", biome = "Seismic Fracture Core",
            payoutCredits = 120_000, debtReductionBonus = 65_000, difficultyRating = 4,
            briefingSummary = "Target AEGIS-00's Radar (RDR), Point-Defense (PDT), or Cooling Vents (CLG) directly. Hold the line while the seal arms.",
            hasBoss = true, isMegastructure = true, emIntensity = 0.82f, thermalHazard = 0.76f,
            company = CompanyClient.RIMLINE, rivalCallsign = "AEGIS-00", rivalName = "AEGIS-00 Core"
        )
    )

    val CLUES: Map<String, ClueRecord> = mapOf(
        "clue_telemetry" to ClueRecord(
            id = "clue_telemetry",
            title = "Deep-Core Seismic Drift",
            summary = "The black-box telemetry from the Signal Switchyard wasn't an Ironway rail log. Sub-surface strain readings beneath the Sinks are spiking toward a cascading Fracture slip—and Helios already stamped it RESTRICTED.",
            actDiscovered = 1
        ),
        "clue_sector" to ClueRecord(
            id = "clue_sector",
            title = "Supply-Line Stranglehold",
            summary = "Encrypted K-Trust and Helios manifests show both corps quietly buying up independent fuel depots and spare-part brokers across the Rim, starving stables like Bay 2 before the Fracture news leaks.",
            actDiscovered = 2
        ),
        "clue_comms" to ClueRecord(
            id = "clue_comms",
            title = "Oakhaven Rim Retainers",
            summary = "Intercepted burst from a civilian clinic in Oakhaven Rim: Gunther Voss has been quietly wiring his own margin into emergency evacuation buses while telling Bay 2 the ledger was dry.",
            actDiscovered = 3
        )
    )

    fun createNewCampaign(
        callsign: String,
        origin: Origin,
        mode: StakesMode,
        firstName: String = "Alex",
        lastName: String = "Mercer",
        sex: PilotSex = PilotSex.NON_BINARY,
        orientation: PilotOrientation = PilotOrientation.BISEXUAL,
        appearance: PilotAppearance = PilotAppearance(PlayerAvatar.defaultFor(sex)),
        saveSlotId: String = "SLOT_1",
        startingMechClass: MechClass = MechClass.ASSAULT
    ): CampaignLedger {
        val cleanCallsign = callsign.trim().uppercase().ifBlank { "GRIM" }.take(12)
        val cleanFirst = firstName.trim().ifBlank { "Alex" }.take(18)
        val cleanLast = lastName.trim().ifBlank { "Mercer" }.take(20)
        return CampaignLedger(
            callsign = cleanCallsign,
            firstName = cleanFirst,
            lastName = cleanLast,
            sex = sex,
            orientation = orientation,
            appearance = appearance,
            saveSlotId = saveSlotId,
            origin = origin,
            mode = mode,
            act = 1,
            credits = origin.startingCredits,
            brokerDebt = origin.startingDebt,
            pilotScore = if (origin == Origin.CASHIERED_REGULAR) 36 else 28,
            vossTrust = 54,
            vossSuspicion = if (origin == Origin.RIM_SCAVENGER) 24 else 14,
            companyScores = mapOf(
                CompanyClient.HELIOS.name to 50,
                CompanyClient.IRONWAY.name to if (origin == Origin.LEASE_BOUND) 44 else 52,
                CompanyClient.RIMLINE.name to if (origin == Origin.RIM_SCAVENGER) 58 else 50,
                CompanyClient.K_TRUST.name to if (origin == Origin.CASHIERED_REGULAR) 56 else 48
            ),
            pilotStats = PilotStats(
                gunnery = 4 + origin.bonusGunnery,
                reflexes = 4 + origin.bonusReflexes,
                thermalDiscipline = 4 + origin.bonusThermal,
                nerve = 4 + origin.bonusNerve,
                unspentXp = 2
            ),
            activeMechClass = startingMechClass,
            unlockedModuleIds = BASE_UNLOCKED_MODULES,
            loadoutsByClass = STARTER_LOADOUTS,
            roster = INITIAL_COMPANIONS,
            activeSquadIds = listOf("cmp_hale", "cmp_kestrel"),
            eventsLog = listOf(
                LedgerEvent(
                    timestampLabel = "DAY 001",
                    tag = "CONTRACT",
                    text = "Inducted into Gunther Voss's brokerage as ${origin.displayName}, assigned ${startingMechClass.chassisCode}. Debt logged at ${origin.startingDebt} CR.",
                    isPositive = false
                )
            ),
            lastSavedMs = System.currentTimeMillis()
        )
    }

    fun formatCredits(amount: Int): String {
        val s = kotlin.math.abs(amount).toString()
        val formatted = s.reversed().chunked(3).joinToString(",").reversed()
        return if (amount < 0) "-$formatted CR" else "$formatted CR"
    }
}
