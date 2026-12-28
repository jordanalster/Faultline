package com.example.domain

enum class CodexCategory(val label: String) {
    WORLD("THE SINKS"),
    FACTIONS("CLIENTS"),
    TECH("HARDWARE"),
    DOSSIERS("DOSSIERS")
}

data class CodexEntry(
    val id: String,
    val category: CodexCategory,
    val title: String,
    val subtitle: String,
    val body: String,
    val starterUnlocked: Boolean = false,
    val unlockContractId: String? = null,
    val unlockFlag: String? = null,
    val unlockAct: Int? = null
)

object CodexCatalog {

    val ENTRIES: List<CodexEntry> = listOf(
        // WORLD (THE SINKS)
        CodexEntry(
            id = "codex_sinks",
            category = CodexCategory.WORLD,
            title = "The Sinks",
            subtitle = "REGIONAL SURVEY // RIM BASIN",
            body = "A forty-kilometer subsidence basin carved by three generations of strip-mining and geothermal over-extraction. Rain never drains out of the Sinks—it pools black with iron oxide and slag dust between sunken rail viaducts and drowned sorting yards. Nobody lives here by choice; people live here because the corporate freight lines stop taking passengers at the Rim.",
            starterUnlocked = true
        ),
        CodexEntry(
            id = "codex_fracture",
            category = CodexCategory.WORLD,
            title = "The Fracture",
            subtitle = "DEEP CORE // GEOTHERMAL FAULT",
            body = "At the bottom of the Sinks lies a vertical tectonic rift tapped by megastructure stabilizer vaults. Helios and K-Trust treat it like a bottomless furnace. Old surveyors say the deep rock has been groaning at lower frequencies every winter—and that the corporate seismographs stopped publishing raw charts two years ago.",
            starterUnlocked = true
        ),
        CodexEntry(
            id = "codex_burners_pilots",
            category = CodexCategory.WORLD,
            title = "Burners vs. Pilots",
            subtitle = "BROKERAGE CUSTOM // RANK",
            body = "Every unproven driver strapped into a leased frame is called a Burner—cheap, replaceable, expected to cook out before their debt clears. Nobody hands you the title Pilot on a contract sheet. You earn it the day veterans stop looking through you in the mess hall and rival aces bother learning your gait.",
            starterUnlocked = true
        ),
        CodexEntry(
            id = "codex_bay2",
            category = CodexCategory.WORLD,
            title = "Bay 2 (Voss Brokerage)",
            subtitle = "INDEPENDENT STABLE // RIMLINE",
            body = "A leaking corrugated-iron hangar bolted into a disused ore siding. Four gantry stalls, a humming amber map table, a med-bay that smells of bleach and rye, and an EW console held together with electrical tape. Bay 2 survives on thin margins, borrowed parts, and Gunther Voss's stubborn refusal to fold under a corporate banner.",
            starterUnlocked = true
        ),
        CodexEntry(
            id = "codex_kestrel_ridge",
            category = CodexCategory.WORLD,
            title = "Kestrel Ridge",
            subtitle = "REGULAR ARMY ARCHIVE // REDACTED",
            body = "A mud-choked holding action six winters ago where a regular-army mech platoon was ordered to hold a collapsing rail berm without air cover or relief. Sgt. Marcus Hale walked off the ridge with half a burn-scarred forearm. His platoon medic, Damien Woods—now called Doc—spent fourteen hours working under tarps in freezing sleet. Neither man talks about who signed the withdrawal order.",
            unlockContractId = "act1_a_viaduct"
        ),
        CodexEntry(
            id = "codex_corporate_squeeze",
            category = CodexCategory.WORLD,
            title = "The Supply-Line Squeeze",
            subtitle = "INTERCEPTED MANIFEST // K-TRUST",
            body = "Priya's siphoned K-Trust relay log reveals a quiet regional buyout: fuel depots, hydraulic seal suppliers, and spare-part brokers along the Rim are being absorbed under shell companies. Independent stables aren't being outgunned—they're being starved until they sign corporate umbrellas or rust shut.",
            unlockFlag = "1b_siphoned_manifest"
        ),
        CodexEntry(
            id = "codex_seismic_drift",
            category = CodexCategory.WORLD,
            title = "Deep-Core Seismic Drift",
            subtitle = "BLACK-BOX TELEMETRY // OP-1F",
            body = "The Signal Switchyard black box wasn't an Ironway rail log. Sub-surface strain readings beneath the Sinks show accelerating slip along the Fracture wall—stamped RESTRICTED by Helios months before anyone warned the Rimline towns.",
            unlockContractId = "act1_f_rail"
        ),

        // FACTIONS (CLIENTS)
        CodexEntry(
            id = "codex_ironway",
            category = CodexCategory.FACTIONS,
            title = "Ironway Logistics",
            subtitle = "RAIL FREIGHT MONOPOLY",
            body = "Owns the elevated ore viaducts and armored freight trains linking the Sinks to the upland smelters. Ironway pays cleanly and on time, provided the deck is empty when the headlamp hits the curve. They do not ask how you cleared the span, and they do not care who lived under it.",
            starterUnlocked = true
        ),
        CodexEntry(
            id = "codex_ktrust",
            category = CodexCategory.FACTIONS,
            title = "K-Trust Salvage",
            subtitle = "HEAVY RECOVERY & ASSET BROKER",
            body = "Black-hulled canal barges, crane crawlers, and cold-eyed adjusters who value a dead mech's gyro cell higher than the kid strapped behind it. K-Trust is quietly buying up Rimline scrapyards and independent debt ledgers faster than any salvage market justifies.",
            starterUnlocked = true
        ),
        CodexEntry(
            id = "codex_helios",
            category = CodexCategory.FACTIONS,
            title = "Helios Geothermal",
            subtitle = "ENERGY & CORE OPERATIONS",
            body = "Controls the pressurized coolant pipelines and deep-core thermal taps feeding the upland grid. Clean bronze telemetry, spotless corporate bulletins, and ruthless silence whenever a pipeline ruptures or a Rimline town's wells turn sulfurous.",
            starterUnlocked = true
        ),
        CodexEntry(
            id = "codex_rimline",
            category = CodexCategory.FACTIONS,
            title = "Rimline Compact",
            subtitle = "SETTLEMENT COALITION",
            body = "A frayed mutual-aid compact of quarry towns, clinics, and water-pumping stations clinging to the lip of the Sinks. Their checks are small and sometimes late, paid out of pooled municipal scrips—but they are the only client in the basin still trying to keep ordinary people alive.",
            starterUnlocked = true
        ),

        // TECH (HARDWARE)
        CodexEntry(
            id = "codex_drones",
            category = CodexCategory.TECH,
            title = "Fiber-Optic Tethered Drones",
            subtitle = "INFANTRY ANTI-MECH THREAT",
            body = "Because heavy EM static and cheap jammers blind radio-controlled munitions in the Sinks, infantry teams crouch inside brick switchhouses and sorting sheds reeling out hair-thin glass fiber spools. Immune to jamming, cheap enough to tape to a shaped charge, and lethal to exposed knee actuators—only point-defense auto-turrets or suppressing the window sill stops them.",
            starterUnlocked = true
        ),
        CodexEntry(
            id = "codex_frames",
            category = CodexCategory.TECH,
            title = "Sink-Spec Mech Frames",
            subtitle = "MODULAR WALKERS // 26–54 TONS",
            body = "Not sleek parade machines—thirty-ton diesel-electric and compact-reactor coffins welded from surplus armor plate. Cockpits smell of hot hydraulic oil, burnt ozone, and the sweat of whoever sat in the harness before auction. Standard human buildings cannot hold them; mechs fight in the streets, viaducts, and quarry steps while infantry hunts them from windows and roofs.",
            starterUnlocked = true
        ),

        // DOSSIERS
        CodexEntry(
            id = "codex_gunther",
            category = CodexCategory.DOSSIERS,
            title = "Gunther Voss",
            subtitle = "BROKER // BAY 2",
            body = "Exhausted, ink-stained, and brutally honest about the ledger. Gunther doesn't sell speeches about glory—he counts fuel drums, hydraulic seals, and repair margins so Bay 2's lights stay on another week. Whatever ugly math he puts on the War Room table, he puts it face-up.",
            starterUnlocked = true
        ),
        CodexEntry(
            id = "codex_hale",
            category = CodexCategory.DOSSIERS,
            title = "Sgt. Marcus Hale (HALE-02)",
            subtitle = "ASSAULT // LANCE NCO",
            body = "Twelve years holding bridgeheads and watching fresh hires die from sloppy habits. Quiet, worn-down, and allergic to wasted motion. He and Doc rarely share a room without trading barbs—and neither would trust anyone else to pull them out of a burning hull.",
            starterUnlocked = true
        ),
        CodexEntry(
            id = "codex_vex",
            category = CodexCategory.DOSSIERS,
            title = "Talia \"Vex\" Kora (VEX-09)",
            subtitle = "SCOUT // FLANKER",
            body = "Sharp, coiled, and tired in a way nobody her age should be. She hides raw nerves behind dry gallows humor and flies a scarred reverse-joint Scout with half its warning lamps taped over because she'd rather die fast on her own terms than rot under a corporate lease.",
            starterUnlocked = true
        ),
        CodexEntry(
            id = "codex_priya",
            category = CodexCategory.DOSSIERS,
            title = "Priya Nair (STATIC-4)",
            subtitle = "EW / COMMS // BAY 2",
            body = "Calm, dry, and permanently half-fried from twelve-hour shifts watching EM signal waterfalls. Never climbs into a mech cockpit—instead she sits behind three flickering CRTs in Bay 2, spotting fiber-optic glints and jamming rival locks before anyone on the ground even hears the shot.",
            starterUnlocked = true
        ),
        CodexEntry(
            id = "codex_doc",
            category = CodexCategory.DOSSIERS,
            title = "Doc",
            subtitle = "BAY MEDIC // FORMER REGULAR ARMY",
            body = "Faded F.A.M.E. ink on the right side of his neck, a pack of cheap cigarettes in his coat, and rye in his tin mug when the bay is quiet. Off-duty he's dry comic relief who needles Hale just to watch his jaw tighten; the second someone comes down the gantry bleeding or shaking, the jokes vanish and his hands don't twitch a millimeter.",
            starterUnlocked = true
        ),
        CodexEntry(
            id = "codex_ashhound",
            category = CodexCategory.DOSSIERS,
            title = "Kael Rourke (ASHHOUND)",
            subtitle = "INDEPENDENT RIVAL PILOT",
            body = "A scarred, rain-slicked frame running an old military thermal baffle. Rourke doesn't waste ammo on speeches or vendettas—he measures every opposing driver by their gait, ankle spacing, and whether they flinch when concrete dust blinds their glass.",
            unlockContractId = "act1_a_viaduct"
        )
    )

    fun isUnlocked(
        entry: CodexEntry,
        ledger: CampaignLedger,
        activeFlags: Set<String> = ledger.storyFlags
    ): Boolean =
        entry.starterUnlocked ||
            (entry.unlockContractId != null && entry.unlockContractId in ledger.completedContractIds) ||
            (entry.unlockFlag != null && entry.unlockFlag in activeFlags) ||
            (entry.unlockAct != null && ledger.act >= entry.unlockAct)

    fun lockHint(entry: CodexEntry): String = when {
        entry.unlockContractId != null -> {
            val contract = CatalogData.CONTRACTS.firstOrNull { it.id == entry.unlockContractId }
            if (contract != null) "Complete ${contract.code} (${contract.sector})" else "Complete field contract"
        }
        entry.unlockAct != null -> "Reach Act 0${entry.unlockAct}"
        entry.unlockFlag != null -> "Uncover field intel"
        else -> "Field data required"
    }
}
