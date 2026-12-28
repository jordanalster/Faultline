package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.ArmorModule
import com.example.domain.CampaignLedger
import com.example.domain.CatalogData
import com.example.domain.CockpitBrand
import com.example.domain.MechClass
import com.example.domain.PaintScheme
import com.example.domain.ReactorModule
import com.example.domain.ShopCatalog
import com.example.domain.ShopPartCategory
import com.example.domain.WeaponModule
import com.example.domain.WeaponSlotType
import com.example.simulation.ShopEconomyEngine
import com.example.ui.components.BunkerImage
import com.example.ui.components.BunkerPanel
import com.example.ui.components.MechBlueprintCanvas
import com.example.ui.components.StencilBadge
import com.example.ui.components.TelemetryStatBar
import com.example.ui.components.cockpitBrandDrawableRes
import com.example.ui.components.mechConceptDrawableRes
import com.example.ui.theme.AmberTelemetry
import com.example.ui.theme.AmberTint
import com.example.ui.theme.HazardRed
import com.example.ui.theme.OliveDrab
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.PhosphorTint
import com.example.ui.theme.RustedSteel
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.StencilCream
import com.example.ui.theme.StencilMuted
import com.example.ui.theme.VoidCoal

@Composable
fun HangarLoadoutTab(
    ledger: CampaignLedger,
    onSelectClass: (MechClass) -> Unit,
    onEquipWeapon: (MechClass, WeaponModule) -> Unit,
    onEquipArmor: (MechClass, ArmorModule) -> Unit,
    onEquipReactor: (MechClass, ReactorModule) -> Unit,
    onSelectPaint: (MechClass, PaintScheme) -> Unit,
    onUpgradePd: (MechClass) -> Unit,
    onSelectCockpitBrand: (MechClass, CockpitBrand) -> Unit = { _, _ -> },
    onJumpToShop: () -> Unit = {}
) {
    val activeClass = ledger.activeMechClass
    val loadout = ledger.loadoutsByClass[activeClass] ?: CatalogData.STARTER_LOADOUTS.getValue(activeClass)
    val stats = CatalogData.deriveStats(loadout)
    val overweight = stats.totalWeight > stats.weightLimit
    var showBlueprint by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Chassis class selector (Scout / Assault / Artillery) with concept thumbnails
        BunkerPanel(title = "CHASSIS BAY", rightTag = "${activeClass.tonnage}T // ${activeClass.chassisCode}") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MechClass.entries.forEach { cls ->
                    val sel = cls == activeClass
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectClass(cls) }
                            .testTag("chassis_${cls.name.lowercase()}"),
                        color = if (sel) OliveDrab else VoidCoal,
                        border = BorderStroke(if (sel) 2.dp else 1.dp, if (sel) AmberTelemetry else SteelBorder),
                        shape = RoundedCornerShape(3.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f)
                            ) {
                                BunkerImage(
                                    resId = mechConceptDrawableRes(cls),
                                    contentDescription = "${cls.displayName} mech concept",
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.Transparent,
                                                    if (sel) VoidCoal.copy(alpha = 0.72f) else VoidCoal.copy(alpha = 0.86f)
                                                )
                                            )
                                        )
                                )
                                Text(
                                    "${cls.tonnage}T",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (sel) AmberTelemetry else StencilMuted,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .background(VoidCoal.copy(alpha = 0.8f))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    cls.displayName.uppercase(),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (sel) AmberTelemetry else StencilCream
                                )
                                Text(
                                    when (cls) {
                                        MechClass.SCOUT -> "PILE SPIKE"
                                        MechClass.ASSAULT -> "PD / STORM"
                                        MechClass.ARTILLERY -> "QUAD SIEGE"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (sel) PhosphorGreen else StencilMuted
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Main Concept Render / Blueprint Schematic toggleable viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(3.dp))
                    .border(1.dp, if (showBlueprint) PhosphorGreen.copy(alpha = 0.6f) else SteelBorder, RoundedCornerShape(3.dp))
            ) {
                if (showBlueprint) {
                    MechBlueprintCanvas(
                        loadout = loadout,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    BunkerImage(
                        resId = mechConceptDrawableRes(activeClass),
                        contentDescription = "${activeClass.chassisCode} hangar inspection view",
                        modifier = Modifier.fillMaxSize()
                    )
                    // Subtle industrial vignette & telemetry overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        VoidCoal.copy(alpha = 0.35f),
                                        Color.Transparent,
                                        VoidCoal.copy(alpha = 0.86f)
                                    )
                                )
                            )
                    )
                    // Active chassis callout stamp
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            activeClass.chassisCode,
                            style = MaterialTheme.typography.headlineMedium,
                            color = StencilCream
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StencilBadge(text = activeClass.roleLabel, color = AmberTelemetry)
                            StencilBadge(
                                text = loadout.paintScheme.label.uppercase(),
                                color = Color(loadout.paintScheme.trimHex),
                                backgroundColor = Color(loadout.paintScheme.bodyHex).copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                // View mode switch: CONCEPT / SCHEMATIC
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(VoidCoal.copy(alpha = 0.88f), RoundedCornerShape(2.dp))
                        .border(1.dp, SteelBorder, RoundedCornerShape(2.dp)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "BAY CAM",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (!showBlueprint) VoidCoal else StencilMuted,
                        modifier = Modifier
                            .background(if (!showBlueprint) AmberTelemetry else Color.Transparent)
                            .clickable { showBlueprint = false }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                    Text(
                        text = "SCHEMATIC",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (showBlueprint) VoidCoal else StencilMuted,
                        modifier = Modifier
                            .background(if (showBlueprint) PhosphorGreen else Color.Transparent)
                            .clickable { showBlueprint = true }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }

                // Top-left bay tag
                Text(
                    text = if (showBlueprint) "WIREFRAME // LIVE HARDPOINTS" else "GANTRY 0${activeClass.ordinal + 1} // INSPECTION",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (showBlueprint) PhosphorGreen else AmberTelemetry,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .background(VoidCoal.copy(alpha = 0.82f))
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(activeClass.description, style = MaterialTheme.typography.bodySmall, color = StencilMuted)
            Spacer(Modifier.height(8.dp))
            // Paint trim swatches
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("COAT:", style = MaterialTheme.typography.labelSmall, color = StencilMuted)
                PaintScheme.entries.forEach { ps ->
                    val sel = ps == loadout.paintScheme
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onSelectPaint(activeClass, ps) },
                        color = Color(ps.bodyHex),
                        border = BorderStroke(if (sel) 2.dp else 1.dp, if (sel) AmberTelemetry else SteelBorder),
                        shape = RoundedCornerShape(2.dp)
                    ) {
                        Text(
                            ps.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = StencilCream,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Persistent Brand-Based Cockpit Interior Preview & Selector
        BunkerPanel(
            title = "PERSISTENT COCKPIT INTERIOR",
            accentColor = Color(loadout.cockpitBrand.accentHex),
            rightTag = "${loadout.cockpitBrand.shortCode} TUB"
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(3.dp))
                    .border(1.dp, Color(loadout.cockpitBrand.accentHex).copy(alpha = 0.65f), RoundedCornerShape(3.dp))
            ) {
                BunkerImage(
                    resId = cockpitBrandDrawableRes(loadout.cockpitBrand),
                    contentDescription = "${loadout.cockpitBrand.displayName} cockpit interior",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, VoidCoal.copy(alpha = 0.88f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Text(
                        loadout.cockpitBrand.displayName.uppercase(),
                        style = MaterialTheme.typography.titleSmall,
                        color = StencilCream
                    )
                    Text(
                        loadout.cockpitBrand.styleHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = StencilMuted
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CockpitBrand.entries.forEach { brand ->
                    val sel = brand == loadout.cockpitBrand
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onSelectCockpitBrand(activeClass, brand) }
                            .testTag("cockpit_brand_${brand.name.lowercase()}"),
                        color = if (sel) Color(brand.accentHex).copy(alpha = 0.22f) else VoidCoal,
                        border = BorderStroke(if (sel) 1.5.dp else 1.dp, if (sel) Color(brand.accentHex) else SteelBorder),
                        shape = RoundedCornerShape(2.dp)
                    ) {
                        Text(
                            brand.shortCode,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sel) Color(brand.accentHex) else StencilCream,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Derived Combat Telemetry Bars
        BunkerPanel(
            title = "CHASSIS TELEMETRY",
            accentColor = if (overweight) HazardRed else PhosphorGreen,
            rightTag = "MASS ${"%.1f".format(stats.totalWeight)}/${"%.1f".format(stats.weightLimit)}T"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                TelemetryStatBar("HULL INTEGRITY", "${stats.maxHull} HP", stats.maxHull / 190f, PhosphorGreen)
                TelemetryStatBar("ARMOR PLATING", "${stats.armor} RHA", stats.armor / 110f, AmberTelemetry)
                TelemetryStatBar("ACTUATOR SPEED", "${stats.speed.toInt()} m/s", stats.speed / 190f, Color(0xFF8AA6A8))
                TelemetryStatBar("THERMAL CAP", "${stats.heatCap} K", stats.heatCap / 150f, RustedSteel)
                TelemetryStatBar("POINT-DEFENSE TURRET", "RATING ${stats.pdRating}", stats.pdRating / 120f, PhosphorGreen)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StencilBadge(
                    text = if (activeClass.canFlattenBuildings) "FLATTENS BUILDINGS" else if (activeClass.canBreachWalls) "BREACHES RUINS" else "PATHS AROUND WALLS",
                    color = if (activeClass.canBreachWalls) AmberTelemetry else StencilMuted
                )
                StencilBadge(
                    text = if (stats.pdRating >= 70) "DRONE INTERCEPTOR" else "LIMITED PD",
                    color = if (stats.pdRating >= 70) PhosphorGreen else HazardRed,
                    backgroundColor = if (stats.pdRating >= 70) PhosphorTint else Color(0xFF2B1715)
                )
            }
        }

        // Equipped Modular Rig Summary (all 8 shop slots)
        val sensorLvl = remember(ledger.activeMechClass, ledger.loadoutsByClass, ledger.origin) {
            ShopEconomyEngine.playerSensorLevel(ledger)
        }
        val modularSlots = listOf(
            ShopPartCategory.HEAD to loadout.headId,
            ShopPartCategory.COCKPIT to loadout.cockpitId,
            ShopPartCategory.ARMS to loadout.armsId,
            ShopPartCategory.LEGS to loadout.legsId,
            ShopPartCategory.GENERATOR to loadout.generatorId,
            ShopPartCategory.SHOULDER to loadout.shoulderId,
            ShopPartCategory.HANDHELD to loadout.handheldId,
            ShopPartCategory.ORDNANCE to loadout.ordnanceId
        )
        BunkerPanel(
            title = "EQUIPPED MODULAR RIG",
            accentColor = AmberTelemetry,
            rightTag = "OPTICS LVL $sensorLvl"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                modularSlots.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        pair.forEach { (cat, partId) ->
                            val partName = ShopCatalog.BY_ID[partId]?.name ?: partId
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(VoidCoal, RoundedCornerShape(2.dp))
                                    .border(1.dp, SteelBorder, RoundedCornerShape(2.dp))
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(cat.shortLabel, style = MaterialTheme.typography.labelSmall, color = AmberTelemetry)
                                Text(partName, style = MaterialTheme.typography.bodySmall, color = StencilCream, maxLines = 1)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onJumpToShop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("loadout_open_shop_button"),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AmberTelemetry, contentColor = VoidCoal)
                ) {
                    Icon(Icons.Filled.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("OPEN BAY 04 EXCHANGE SHOP", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Primary Weapon Config
        WeaponSlotPanel(
            title = "PRIMARY HARDPOINT",
            weapons = CatalogData.WEAPONS.filter { activeClass in it.allowedClasses && it.slot == WeaponSlotType.PRIMARY },
            equippedId = loadout.primaryWeaponId,
            ledger = ledger,
            onEquip = { onEquipWeapon(activeClass, it) }
        )

        // Secondary Weapon Config
        WeaponSlotPanel(
            title = "SECONDARY HARDPOINT",
            weapons = CatalogData.WEAPONS.filter { activeClass in it.allowedClasses && it.slot == WeaponSlotType.SECONDARY },
            equippedId = loadout.secondaryWeaponId,
            ledger = ledger,
            onEquip = { onEquipWeapon(activeClass, it) }
        )

        // Armor & Reactor Modules
        BunkerPanel(title = "ARMOR PLATING", rightTag = "RHA PROTECTION") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CatalogData.ARMORS.forEach { arm ->
                    val eq = arm.id == loadout.armorId
                    val unlocked = arm.id in ledger.unlockedModuleIds || arm.costCredits == 0
                    ModuleRow(
                        name = arm.name,
                        detail = "${arm.description}  (${if (arm.hullBonus >= 0) "+" else ""}${arm.hullBonus} HP, ${arm.weightTons}T)",
                        equipped = eq,
                        unlocked = unlocked,
                        cost = arm.costCredits,
                        canAfford = ledger.credits >= arm.costCredits,
                        onClick = { onEquipArmor(activeClass, arm) }
                    )
                }
            }
        }

        BunkerPanel(title = "REACTOR & POINT-DEFENSE SUITE", rightTag = "PD TIER ${loadout.pdTurretTier}/3") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CatalogData.REACTORS.forEach { rx ->
                    val eq = rx.id == loadout.reactorId
                    val unlocked = rx.id in ledger.unlockedModuleIds || rx.costCredits == 0
                    ModuleRow(
                        name = rx.name,
                        detail = "${rx.description}  (+${rx.heatCapBonus} K, ${rx.weightTons}T)",
                        equipped = eq,
                        unlocked = unlocked,
                        cost = rx.costCredits,
                        canAfford = ledger.credits >= rx.costCredits,
                        onClick = { onEquipReactor(activeClass, rx) }
                    )
                }
                Spacer(Modifier.height(6.dp))
                val upgradeCost = 11_000 * loadout.pdTurretTier
                val canUpgrade = loadout.pdTurretTier < 3 && ledger.credits >= upgradeCost
                Button(
                    onClick = { onUpgradePd(activeClass) },
                    enabled = canUpgrade,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("upgrade_pd_button"),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OliveDrab,
                        contentColor = PhosphorGreen
                    ),
                    border = BorderStroke(1.dp, if (canUpgrade) PhosphorGreen else SteelBorder)
                ) {
                    Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (loadout.pdTurretTier >= 3) "POINT-DEFENSE AUTO-TURRET MAXED (T3)"
                        else "UPGRADE PD AUTO-TURRET -> T${loadout.pdTurretTier + 1} (${CatalogData.formatCredits(upgradeCost)})",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun WeaponSlotPanel(
    title: String,
    weapons: List<WeaponModule>,
    equippedId: String,
    ledger: CampaignLedger,
    onEquip: (WeaponModule) -> Unit
) {
    BunkerPanel(title = title, rightTag = "COMPATIBLE MOUNTS") {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            weapons.forEach { w ->
                val eq = w.id == equippedId
                val unlocked = w.id in ledger.unlockedModuleIds || w.costCredits == 0
                ModuleRow(
                    name = "${w.name}  [${w.tag}]",
                    detail = "DMG ${w.damage} · RNG ${w.range.toInt()}m · AP ${w.armorPierce} · HEAT ${w.heat} · ${w.weightTons}T",
                    equipped = eq,
                    unlocked = unlocked,
                    cost = w.costCredits,
                    canAfford = ledger.credits >= w.costCredits,
                    onClick = { onEquip(w) }
                )
            }
        }
    }
}

@Composable
private fun ModuleRow(
    name: String,
    detail: String,
    equipped: Boolean,
    unlocked: Boolean,
    cost: Int,
    canAfford: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = unlocked || canAfford) { onClick() },
        color = if (equipped) AmberTint else VoidCoal,
        border = BorderStroke(1.dp, if (equipped) AmberTelemetry else SteelBorder),
        shape = RoundedCornerShape(3.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    name,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (equipped) AmberTelemetry else StencilCream
                )
                Spacer(Modifier.height(2.dp))
                Text(detail, style = MaterialTheme.typography.bodySmall, color = StencilMuted)
            }
            Spacer(Modifier.width(8.dp))
            when {
                equipped -> Icon(Icons.Filled.Check, contentDescription = "Equipped", tint = AmberTelemetry)
                !unlocked -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = if (canAfford) PhosphorGreen else HazardRed, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        CatalogData.formatCredits(cost),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (canAfford) PhosphorGreen else HazardRed
                    )
                }
                else -> Text("EQUIP", style = MaterialTheme.typography.labelSmall, color = PhosphorGreen)
            }
        }
    }
}
