package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import com.example.domain.Building
import com.example.domain.BuildingKind
import com.example.domain.CameraMode
import com.example.domain.CatalogData
import com.example.domain.CombatUnit
import com.example.domain.FiberDrone
import com.example.domain.FloatingCallout
import com.example.domain.FxParticle
import com.example.domain.MechClass
import com.example.domain.OrderAction
import com.example.domain.Projectile
import com.example.domain.ProjectileKind
import com.example.domain.ScorchDecal
import com.example.domain.TelegraphedZone
import com.example.domain.UnitOrder
import com.example.domain.UnitTeam
import com.example.domain.Vec2
import com.example.ui.theme.AmberTelemetry
import com.example.ui.theme.HazardRed
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.RustedSteel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Grounded 2.5D Industrial Tactical Canvas (Chromehounds / Metro / S.T.A.L.K.E.R. tone).
 * Renders textured slag terrain, geothermal fissures, extruded concrete ruins & debris,
 * multi-part class-accurate mech silhouettes, directional cover shield arcs, flank warnings,
 * boss subsystems, tether cables, muzzle/rocket FX, scorch craters, and floating damage callouts.
 */
@Composable
fun TacticalMapCanvas(
    units: List<CombatUnit>,
    buildings: List<Building>,
    drones: List<FiberDrone>,
    projectiles: List<Projectile>,
    particles: List<FxParticle>,
    telegraphedZones: List<TelegraphedZone>,
    orders: Map<String, UnitOrder>,
    selectedUnitId: String?,
    cameraMode: CameraMode,
    isPlanning: Boolean,
    isMegastructure: Boolean,
    screenShake: Float = 0f,
    scorchDecals: List<ScorchDecal> = emptyList(),
    callouts: List<FloatingCallout> = emptyList(),
    selectedSubsystemId: String? = null,
    contractAct: Int = 1,
    onMapTap: (Vec2) -> Unit = {},
    onWaypointDrag: (Vec2) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var canvasSize by remember { mutableStateOf(Size(1f, 1f)) }

    fun toWorld(pt: Offset): Vec2 {
        val sx = canvasSize.width / CatalogData.WORLD_WIDTH
        val sy = canvasSize.height / CatalogData.WORLD_HEIGHT
        val sc = min(sx, sy).coerceAtLeast(0.01f)
        val ox = (canvasSize.width - CatalogData.WORLD_WIDTH * sc) * 0.5f
        val oy = (canvasSize.height - CatalogData.WORLD_HEIGHT * sc) * 0.5f
        return Vec2(
            ((pt.x - ox) / sc).coerceIn(28f, CatalogData.WORLD_WIDTH - 28f),
            ((pt.y - oy) / sc).coerceIn(28f, CatalogData.WORLD_HEIGHT - 28f)
        )
    }

    Canvas(
        modifier = modifier
            .pointerInput(isPlanning) {
                if (isPlanning) {
                    detectTapGestures { offset -> onMapTap(toWorld(offset)) }
                }
            }
            .pointerInput(isPlanning) {
                if (isPlanning) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        onWaypointDrag(toWorld(change.position))
                    }
                }
            }
    ) {
        canvasSize = size
        val sx = size.width / CatalogData.WORLD_WIDTH
        val sy = size.height / CatalogData.WORLD_HEIGHT
        val sc = min(sx, sy)
        val ox = (size.width - CatalogData.WORLD_WIDTH * sc) * 0.5f
        val oy = (size.height - CatalogData.WORLD_HEIGHT * sc) * 0.5f

        val shakeX = if (screenShake > 0f) sin(System.nanoTime() / 2_000_000.0).toFloat() * 7.5f * screenShake else 0f
        val shakeY = if (screenShake > 0f) cos(System.nanoTime() / 2_400_000.0).toFloat() * 5.5f * screenShake else 0f
        val pulse = ((sin(System.nanoTime() / 160_000_000.0) + 1.0) * 0.5).toFloat()

        // Outer ambient substrate (overcast ash / deep turbine steel)
        drawRect(
            brush = Brush.radialGradient(
                colors = when {
                    isMegastructure && contractAct >= 4 -> listOf(Color(0xFF2B221D), Color(0xFF141312))
                    isMegastructure -> listOf(Color(0xFF222723), Color(0xFF111411))
                    contractAct >= 4 -> listOf(Color(0xFF332720), Color(0xFF1A1613))
                    contractAct == 3 -> listOf(Color(0xFF2A2E29), Color(0xFF161915))
                    else -> listOf(Color(0xFF34382E), Color(0xFF1C1F19))
                },
                center = Offset(size.width * 0.5f, size.height * 0.45f),
                radius = size.maxDimension * 0.72f
            )
        )

        withTransform({
            translate(ox + shakeX, oy + shakeY)
            if (cameraMode == CameraMode.THIRD_PERSON) {
                scale(
                    1f,
                    0.83f,
                    pivot = Offset(CatalogData.WORLD_WIDTH * sc * 0.5f, CatalogData.WORLD_HEIGHT * sc * 0.5f)
                )
            }
            scale(sc, sc, pivot = Offset.Zero)
        }) {
            drawTerrainBase(isMegastructure, contractAct, pulse)
            drawScorchDecals(scorchDecals)
            drawTelegraphedZones(telegraphedZones, pulse)
            drawBuildings(buildings, selectedUnitId, units, isPlanning, pulse)
            if (isPlanning) drawPlannedOrders(units, orders, selectedUnitId, buildings)
            drawFiberDrones(drones, pulse)
            drawUnits(units, selectedUnitId, selectedSubsystemId, orders, pulse)
            drawProjectiles(projectiles)
            drawParticles(particles)
            drawFloatingCallouts(callouts)
        }
    }
}

private fun DrawScope.drawTerrainBase(isMegastructure: Boolean, contractAct: Int, pulse: Float) {
    val w = CatalogData.WORLD_WIDTH
    val h = CatalogData.WORLD_HEIGHT

    // Ground strata base inside playable bounds
    drawRect(
        brush = Brush.linearGradient(
            colors = when {
                isMegastructure && contractAct >= 4 -> listOf(Color(0xFF221D1A), Color(0xFF191816), Color(0xFF261E19))
                isMegastructure -> listOf(Color(0xFF1E221F), Color(0xFF181C19), Color(0xFF202521))
                contractAct >= 4 -> listOf(Color(0xFF2C2621), Color(0xFF231F1B), Color(0xFF2A211B))
                else -> listOf(Color(0xFF2E3228), Color(0xFF262A22), Color(0xFF2C2E25))
            },
            start = Offset.Zero,
            end = Offset(w, h)
        ),
        topLeft = Offset.Zero,
        size = Size(w, h)
    )

    // Deterministic slag patches, concrete slabs & ash drifts
    val patchColor = if (isMegastructure) Color(0xFF2C312D) else Color(0xFF393D31)
    val darkPatch = if (isMegastructure) Color(0xFF141714) else Color(0xFF1D201A)
    for (i in 0..17) {
        val px = ((i * 173 + 60) % 900).toFloat()
        val py = ((i * 119 + 40) % 580).toFloat()
        val rx = 44f + (i % 4) * 26f
        val ry = 22f + (i % 3) * 18f
        drawOval(
            color = if (i % 2 == 0) patchColor.copy(alpha = 0.34f) else darkPatch.copy(alpha = 0.35f),
            topLeft = Offset(px - rx * 0.5f, py - ry * 0.5f),
            size = Size(rx, ry)
        )
    }

    // Subtle elevation contour lines (topographic map feel)
    val contourCol = if (isMegastructure) Color(0xFF3A413B) else Color(0xFF43473A)
    if (!isMegastructure) {
        val ridge1 = Path().apply {
            moveTo(0f, 118f); cubicTo(220f, 80f, 380f, 195f, 640f, 145f); cubicTo(790f, 115f, 880f, 165f, w, 130f)
        }
        val ridge2 = Path().apply {
            moveTo(0f, 520f); cubicTo(250f, 470f, 440f, 560f, 690f, 505f); cubicTo(820f, 480f, 900f, 535f, w, 510f)
        }
        drawPath(ridge1, contourCol.copy(alpha = 0.28f), style = Stroke(2f))
        drawPath(ridge2, contourCol.copy(alpha = 0.26f), style = Stroke(2f))

        // Cracked sunken asphalt road / viaduct spine
        drawRect(Color(0xFF21231F).copy(alpha = 0.85f), Offset(0f, 275f), Size(w, 88f))
        val roadDash = PathEffect.dashPathEffect(floatArrayOf(22f, 24f), 0f)
        drawLine(AmberTelemetry.copy(alpha = 0.22f), Offset(0f, 319f), Offset(w, 319f), 2.5f, pathEffect = roadDash)
        drawLine(Color(0xFF4D5146).copy(alpha = 0.45f), Offset(0f, 275f), Offset(w, 275f), 2f)
        drawLine(Color(0xFF4D5146).copy(alpha = 0.45f), Offset(0f, 363f), Offset(w, 363f), 2f)

        // Tectonic fracture chasm cutting vertically across the sector
        val fissure = Path().apply {
            moveTo(210f, 0f); lineTo(238f, 142f); lineTo(218f, 278f); lineTo(246f, 430f); lineTo(222f, h)
        }
        drawPath(fissure, Color(0xFF10120F), style = Stroke(18f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        if (contractAct >= 4) {
            drawPath(
                fissure,
                Color(0xFFE06224).copy(alpha = 0.36f + pulse * 0.26f),
                style = Stroke(5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                fissure,
                Color(0xFFFFB24A).copy(alpha = 0.35f + pulse * 0.25f),
                style = Stroke(1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        } else {
            drawPath(fissure, Color(0xFF4D5245).copy(alpha = 0.45f), style = Stroke(2f))
        }
    } else {
        // Colossal industrial hangar/turbine steel floor plates & gantry rails
        for (gx in 0..w.toInt() step 96) {
            drawLine(Color(0xFF2D332D).copy(alpha = 0.55f), Offset(gx.toFloat(), 0f), Offset(gx.toFloat(), h), 1.4f)
        }
        for (gy in 0..h.toInt() step 96) {
            drawLine(Color(0xFF2D332D).copy(alpha = 0.55f), Offset(0f, gy.toFloat()), Offset(w, gy.toFloat()), 1.4f)
        }
        // Heavy crane rails & yellow/black hazard edging
        val rails = listOf(165f, 475f)
        rails.forEach { ry ->
            drawRect(Color(0xFF151815), Offset(0f, ry - 9f), Size(w, 18f))
            drawLine(RustedSteel.copy(alpha = 0.55f), Offset(0f, ry - 5f), Offset(w, ry - 5f), 2.5f)
            drawLine(RustedSteel.copy(alpha = 0.55f), Offset(0f, ry + 5f), Offset(w, ry + 5f), 2.5f)
            drawLine(
                AmberTelemetry.copy(alpha = 0.28f),
                Offset(0f, ry - 11f),
                Offset(w, ry - 11f),
                1.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f))
            )
        }
        if (contractAct >= 4) {
            // Geothermal stabilizer core conduits glowing under floor grating
            val glowAlpha = 0.22f + pulse * 0.22f
            drawLine(Color(0xFFDF5E25).copy(alpha = glowAlpha), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), 24f)
            drawLine(Color(0xFFFFAE42).copy(alpha = glowAlpha * 0.9f), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), 5f)
            // Grating cross-slats
            for (gx in 12..w.toInt() step 28) {
                drawLine(Color(0xFF1D1A18), Offset(gx.toFloat(), h * 0.5f - 14f), Offset(gx.toFloat(), h * 0.5f + 14f), 3f)
            }
        }
    }

    // Crisp range-telemetry tactical crosshairs (NOT a movement grid!)
    val gridCol = if (isMegastructure) Color(0xFF566057) else Color(0xFF585E4E)
    for (x in 120..840 step 120) {
        for (y in 120..520 step 120) {
            drawLine(gridCol.copy(alpha = 0.28f), Offset(x - 6f, y.toFloat()), Offset(x + 6f, y.toFloat()), 1.2f)
            drawLine(gridCol.copy(alpha = 0.28f), Offset(x.toFloat(), y - 6f), Offset(x.toFloat(), y + 6f), 1.2f)
        }
    }
    // Perimeter framing border
    drawRect(
        color = RustedSteel.copy(alpha = 0.45f),
        topLeft = Offset(2f, 2f),
        size = Size(w - 4f, h - 4f),
        style = Stroke(3f)
    )
    // Corner sector markers
    drawLabel("SEC-N", 46f, 22f, android.graphics.Color.argb(140, 214, 154, 58), 11f)
    drawLabel("960m RANGE", w - 58f, h - 12f, android.graphics.Color.argb(120, 168, 174, 158), 10f)
}

private fun DrawScope.drawScorchDecals(decals: List<ScorchDecal>) {
    decals.forEach { d ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF0A0908).copy(alpha = d.alpha),
                    Color(0xFF282018).copy(alpha = d.alpha * 0.55f),
                    Color.Transparent
                ),
                center = Offset(d.pos.x, d.pos.y),
                radius = d.radius
            ),
            radius = d.radius,
            center = Offset(d.pos.x, d.pos.y)
        )
    }
}

private fun DrawScope.drawTelegraphedZones(zones: List<TelegraphedZone>, pulse: Float) {
    val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
    zones.forEach { z ->
        val fillA = 0.14f + pulse * 0.12f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(HazardRed.copy(alpha = fillA * 1.4f), HazardRed.copy(alpha = fillA * 0.45f)),
                center = Offset(z.center.x, z.center.y),
                radius = z.radius
            ),
            radius = z.radius,
            center = Offset(z.center.x, z.center.y)
        )
        drawCircle(
            color = HazardRed.copy(alpha = 0.85f),
            radius = z.radius,
            center = Offset(z.center.x, z.center.y),
            style = Stroke(2.8f, pathEffect = dash)
        )
        // Crosshair inside impact zone
        drawLine(HazardRed.copy(alpha = 0.5f), Offset(z.center.x - 14f, z.center.y), Offset(z.center.x + 14f, z.center.y), 1.6f)
        drawLine(HazardRed.copy(alpha = 0.5f), Offset(z.center.x, z.center.y - 14f), Offset(z.center.x, z.center.y + 14f), 1.6f)
        drawLabel(z.label, z.center.x, z.center.y - 16f, android.graphics.Color.rgb(255, 118, 96), 11f)
    }
}

private fun DrawScope.drawBuildings(
    buildings: List<Building>,
    selectedUnitId: String?,
    units: List<CombatUnit>,
    isPlanning: Boolean,
    pulse: Float
) {
    val selectedUnit = units.firstOrNull { it.id == selectedUnitId && it.isActive }

    buildings.forEach { b ->
        if (b.collapsed) {
            // Detailed rubble crater + bent rebar rods
            drawOval(
                Color(0xFF1A1916),
                Offset(b.x + 2f, b.y + 4f),
                Size(b.w - 4f, b.h - 8f)
            )
            for (k in 0..5) {
                val rx = b.x + 12f + ((k * 29) % (b.w - 24f).coerceAtLeast(10f).toInt())
                val ry = b.y + 10f + ((k * 19) % (b.h - 20f).coerceAtLeast(10f).toInt())
                drawRect(Color(0xFF3E3B34), Offset(rx - 6f, ry - 5f), Size(13f, 9f))
                drawRect(Color(0xFF23211C), Offset(rx - 6f, ry - 5f), Size(13f, 9f), style = Stroke(1f))
            }
            drawLine(RustedSteel.copy(alpha = 0.6f), Offset(b.x + 14f, b.y + b.h * 0.5f), Offset(b.x + b.w - 16f, b.y + b.h * 0.35f), 2f)
            drawLabel("RUBBLE", b.center.x, b.center.y + 4f, android.graphics.Color.argb(120, 160, 155, 140), 9f)
            return@forEach
        }

        val roofHeight = when (b.kind) {
            BuildingKind.HARD_COVER_SLAB -> 5f
            BuildingKind.LIGHT_RUIN -> 9f
            BuildingKind.HEAVY_RUIN -> 12f
            BuildingKind.MEGASTRUCTURE_PILLAR -> 14f
        }
        val sideColor = when (b.kind) {
            BuildingKind.LIGHT_RUIN -> Color(0xFF292B25)
            BuildingKind.HEAVY_RUIN -> Color(0xFF20231E)
            BuildingKind.HARD_COVER_SLAB -> Color(0xFF383C34)
            BuildingKind.MEGASTRUCTURE_PILLAR -> Color(0xFF1A1D19)
        }
        val roofTop = when (b.kind) {
            BuildingKind.LIGHT_RUIN -> Color(0xFF53574D)
            BuildingKind.HEAVY_RUIN -> Color(0xFF40443D)
            BuildingKind.HARD_COVER_SLAB -> Color(0xFF64695D)
            BuildingKind.MEGASTRUCTURE_PILLAR -> Color(0xFF353A33)
        }
        val roofBot = when (b.kind) {
            BuildingKind.LIGHT_RUIN -> Color(0xFF3E4239)
            BuildingKind.HEAVY_RUIN -> Color(0xFF2F332C)
            BuildingKind.HARD_COVER_SLAB -> Color(0xFF4C5047)
            BuildingKind.MEGASTRUCTURE_PILLAR -> Color(0xFF262A25)
        }
        val rim = when (b.kind) {
            BuildingKind.LIGHT_RUIN -> RustedSteel
            BuildingKind.HEAVY_RUIN -> Color(0xFF757B6F)
            BuildingKind.HARD_COVER_SLAB -> AmberTelemetry.copy(alpha = 0.85f)
            BuildingKind.MEGASTRUCTURE_PILLAR -> Color(0xFF81877B)
        }

        // Cast ground shadow (directional sunlight from NW)
        drawRect(
            color = Color.Black.copy(alpha = 0.44f),
            topLeft = Offset(b.x + roofHeight * 1.1f, b.y + roofHeight * 1.25f),
            size = Size(b.w, b.h)
        )
        // Extruded South/East vertical concrete walls (2.5D depth)
        drawRect(sideColor, Offset(b.x, b.y), Size(b.w, b.h))
        // Raised parapet rooftop shifted slightly up-left
        val ry = b.y - roofHeight
        drawRect(
            brush = Brush.verticalGradient(listOf(roofTop, roofBot), startY = ry, endY = ry + b.h),
            topLeft = Offset(b.x, ry),
            size = Size(b.w, b.h)
        )
        // Inner recessed roof bevel
        if (b.w > 26f && b.h > 24f) {
            drawRect(
                Color(0xFF1F221C).copy(alpha = 0.45f),
                Offset(b.x + 5f, ry + 5f),
                Size(b.w - 10f, b.h - 10f),
                style = Stroke(1.5f)
            )
        }
        // Highlight cover edge when selected unit is nearby during planning
        val nearCover = isPlanning && selectedUnit != null && b.distanceToEdge(selectedUnit.pos) <= 56f
        drawRect(
            color = if (nearCover) PhosphorGreen else rim,
            topLeft = Offset(b.x, ry),
            size = Size(b.w, b.h),
            style = Stroke(if (nearCover) 3f else 2f)
        )

        // Architectural rooftop details
        when (b.kind) {
            BuildingKind.LIGHT_RUIN, BuildingKind.HEAVY_RUIN -> {
                // Rooftop HVAC unit / vent hatch
                drawRect(Color(0xFF282B25), Offset(b.x + 10f, ry + 9f), Size(16f, 12f))
                drawRect(Color(0xFF5D6257), Offset(b.x + 10f, ry + 9f), Size(16f, 12f), style = Stroke(1f))
                drawLine(Color(0xFF1B1E19), Offset(b.x + 13f, ry + 13f), Offset(b.x + 23f, ry + 13f), 1.4f)
                drawLine(Color(0xFF1B1E19), Offset(b.x + 13f, ry + 17f), Offset(b.x + 23f, ry + 17f), 1.4f)
                // Skylight / breach cracks
                if (b.hp < b.maxHp) {
                    val frac = (b.hp.toFloat() / b.maxHp).coerceIn(0f, 1f)
                    drawLine(Color(0xFF161814), Offset(b.x + b.w * 0.4f, ry + 6f), Offset(b.x + b.w * 0.6f, ry + b.h * 0.55f), 2f)
                    drawRect(Color.Black, Offset(b.x + 6f, ry + b.h - 10f), Size(b.w - 12f, 5f))
                    drawRect(AmberTelemetry, Offset(b.x + 6f, ry + b.h - 10f), Size((b.w - 12f) * frac, 5f))
                }
                // Lit amber window slits along south facade wall
                val slits = ((b.w - 12f) / 16f).toInt().coerceIn(2, 6)
                for (si in 0 until slits) {
                    val wx = b.x + 8f + si * ((b.w - 16f) / slits.coerceAtLeast(1))
                    val lit = b.infantryAlive && (si % 2 == 0)
                    drawRect(
                        color = if (lit) AmberTelemetry.copy(alpha = 0.65f + pulse * 0.35f) else Color(0xFF141713),
                        topLeft = Offset(wx, b.y + b.h - roofHeight + 2f),
                        size = Size(6f, (roofHeight - 3f).coerceAtLeast(2f))
                    )
                }
            }
            BuildingKind.HARD_COVER_SLAB -> {
                // Steel reinforcement hazard stripes
                for (hx in 0 until ((b.w / 14f).toInt().coerceAtLeast(1))) {
                    val sx = b.x + 4f + hx * 14f
                    drawLine(
                        AmberTelemetry.copy(alpha = 0.35f),
                        Offset(sx, ry + 3f),
                        Offset((sx + 7f).coerceAtMost(b.x + b.w - 3f), ry + b.h - 3f),
                        2f
                    )
                }
                drawLabel("CVR", b.center.x, ry + b.h * 0.5f + 4f, android.graphics.Color.rgb(235, 178, 72), 10f)
            }
            BuildingKind.MEGASTRUCTURE_PILLAR -> {
                // Riveted turbine column cross-beams
                drawLine(Color(0xFF1A1E19), Offset(b.x + 4f, ry + 4f), Offset(b.x + b.w - 4f, ry + b.h - 4f), 2.5f)
                drawLine(Color(0xFF1A1E19), Offset(b.x + b.w - 4f, ry + 4f), Offset(b.x + 4f, ry + b.h - 4f), 2.5f)
                drawCircle(Color(0xFF494F45), 6f, Offset(b.center.x, ry + b.h * 0.5f))
            }
        }

        // Active fiber-drone infantry nest marker
        if (b.infantryAlive) {
            val r = 16f + pulse * 6f
            drawCircle(HazardRed.copy(alpha = 0.24f), r, Offset(b.center.x, ry + b.h * 0.5f))
            drawCircle(HazardRed, 6f, Offset(b.center.x, ry + b.h * 0.5f))
            drawCircle(Color(0xFFFFD0B0), 2.2f, Offset(b.center.x, ry + b.h * 0.5f))
            drawLabel("NEST", b.center.x, ry + b.h * 0.5f - 12f, android.graphics.Color.rgb(255, 138, 92), 10f)
        }
    }
}

private fun DrawScope.drawPlannedOrders(
    units: List<CombatUnit>,
    orders: Map<String, UnitOrder>,
    selectedUnitId: String?,
    buildings: List<Building>
) {
    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
    units.forEach { u ->
        if (!u.isActive || u.team != UnitTeam.PLAYER) return@forEach
        val o = orders[u.id] ?: return@forEach
        val isSel = u.id == selectedUnitId
        val lineCol = when (o.action) {
            OrderAction.MOVE -> Color(0xFF7EC8FF)
            OrderAction.BRACE -> PhosphorGreen
            OrderAction.PILE_SPIKE -> AmberTelemetry
            else -> if (isSel) AmberTelemetry else PhosphorGreen.copy(alpha = 0.7f)
        }
        if (o.waypoints.isNotEmpty()) {
            val end = o.waypoints.last()
            drawLine(
                lineCol,
                Offset(u.pos.x, u.pos.y),
                Offset(end.x, end.y),
                if (isSel) 3.2f else 2f,
                pathEffect = dash
            )
            // Outer waypoint ring + cover-lock indicator if snapping near a wall
            val snapsCover = buildings.any { !it.collapsed && it.distanceToEdge(end) <= 52f }
            drawCircle(if (snapsCover) PhosphorGreen else lineCol, 8f, Offset(end.x, end.y), style = Stroke(2.2f))
            if (snapsCover) {
                drawLabel("COVER", end.x, end.y - 12f, android.graphics.Color.rgb(125, 200, 135), 9f)
            }
        }
        val target = o.targetUnitId?.let { tid -> units.firstOrNull { it.id == tid && it.isActive } }
        if (target != null && o.action != OrderAction.MOVE && o.action != OrderAction.BRACE) {
            val tgtPt = o.targetSubsystemId?.let { sid ->
                target.subsystems.firstOrNull { it.id == sid && !it.destroyed }?.let { target.pos + it.offset }
            } ?: target.pos
            drawLine(
                if (o.action == OrderAction.PILE_SPIKE) AmberTelemetry else HazardRed.copy(alpha = 0.8f),
                Offset(u.pos.x, u.pos.y),
                Offset(tgtPt.x, tgtPt.y),
                if (isSel) 2.5f else 1.6f,
                pathEffect = dash
            )
            drawCircle(HazardRed, 10f, Offset(tgtPt.x, tgtPt.y), style = Stroke(2f))
        }
        if (o.action == OrderAction.BREACH_WALL && o.targetBuildingId != null) {
            val tb = buildings.firstOrNull { it.id == o.targetBuildingId && !it.collapsed }
            if (tb != null) {
                drawLine(AmberTelemetry, Offset(u.pos.x, u.pos.y), Offset(tb.center.x, tb.center.y), 2.4f, pathEffect = dash)
                drawLabel("BREACH", tb.center.x, tb.y - 14f, android.graphics.Color.rgb(245, 175, 65), 10f)
            }
        }
    }
}

private fun DrawScope.drawFiberDrones(drones: List<FiberDrone>, pulse: Float) {
    drones.forEach { d ->
        if (!d.alive) return@forEach
        // Visible spooled fiber-optic tether cable back to building infantry nest
        drawLine(
            Color(0xFFD6BC82).copy(alpha = 0.65f),
            Offset(d.anchorPos.x, d.anchorPos.y),
            Offset(d.pos.x, d.pos.y),
            1.6f
        )
        drawCircle(HazardRed.copy(alpha = 0.25f + pulse * 0.2f), 11f, Offset(d.pos.x, d.pos.y))
        // X-frame quadcopter silhouette
        drawLine(Color(0xFF191C18), Offset(d.pos.x - 6f, d.pos.y - 6f), Offset(d.pos.x + 6f, d.pos.y + 6f), 2.2f)
        drawLine(Color(0xFF191C18), Offset(d.pos.x + 6f, d.pos.y - 6f), Offset(d.pos.x - 6f, d.pos.y + 6f), 2.2f)
        drawCircle(HazardRed, 4.5f, Offset(d.pos.x, d.pos.y))
        drawCircle(Color(0xFFFFEAD0), 1.8f, Offset(d.pos.x, d.pos.y))
    }
}

private fun DrawScope.drawUnits(
    units: List<CombatUnit>,
    selectedUnitId: String?,
    selectedSubsystemId: String?,
    orders: Map<String, UnitOrder>,
    pulse: Float
) {
    units.forEach { u ->
        if (u.pulledOutByVoss || u.ejected) return@forEach
        if (u.destroyed) {
            // Wreckage hull crater
            drawOval(Color(0xFF12110F), Offset(u.pos.x - 20f, u.pos.y - 16f), Size(40f, 32f))
            drawLine(RustedSteel.copy(alpha = 0.7f), Offset(u.pos.x - 10f, u.pos.y - 8f), Offset(u.pos.x + 11f, u.pos.y + 9f), 3f)
            drawLine(Color(0xFF3E342D), Offset(u.pos.x + 9f, u.pos.y - 9f), Offset(u.pos.x - 9f, u.pos.y + 8f), 2.5f)
            drawCircle(Color(0xFFDF6820).copy(alpha = 0.35f + pulse * 0.25f), 5f, Offset(u.pos.x + 2f, u.pos.y - 2f))
            return@forEach
        }

        val isSelected = u.id == selectedUnitId
        if (isSelected) {
            drawCircle(AmberTelemetry.copy(alpha = 0.14f), 36f, Offset(u.pos.x, u.pos.y))
            drawCircle(AmberTelemetry, 34f, Offset(u.pos.x, u.pos.y), style = Stroke(2.2f))
            // Point-Defense intercept ring for Assault chassis
            if (u.mechClass == MechClass.ASSAULT) {
                drawCircle(
                    PhosphorGreen.copy(alpha = 0.30f),
                    165f,
                    Offset(u.pos.x, u.pos.y),
                    style = Stroke(1.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f)))
                )
            }
            // Pile Spike threat ring for Scout
            if (u.hasPileSpike && orders[u.id]?.action == OrderAction.PILE_SPIKE) {
                drawCircle(
                    AmberTelemetry.copy(alpha = 0.42f),
                    125f,
                    Offset(u.pos.x, u.pos.y),
                    style = Stroke(1.8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)))
                )
            }
        }

        // Directional cover shield arc facing the cover object
        if (u.coverLevel > 0.05f && u.coverAngle != null) {
            val degStart = u.coverAngle * (180f / PI.toFloat()) - 52f
            drawArc(
                color = if (u.isFlanked) HazardRed else PhosphorGreen,
                startAngle = degStart,
                sweepAngle = 104f,
                useCenter = false,
                topLeft = Offset(u.pos.x - 30f, u.pos.y - 30f),
                size = Size(60f, 60f),
                style = Stroke(if (u.isFlanked) 3.5f else 4f, cap = StrokeCap.Round)
            )
        }

        // Subtle shadow directly underneath mech legs
        val shadowR = if (u.isBoss) 56f else when (u.mechClass) {
            MechClass.ARTILLERY -> 30f
            MechClass.ASSAULT -> 24f
            MechClass.SCOUT -> 19f
        }
        drawOval(
            Color.Black.copy(alpha = 0.48f),
            Offset(u.pos.x - shadowR + 5f, u.pos.y - shadowR * 0.72f + 8f),
            Size(shadowR * 2f, shadowR * 1.44f)
        )

        val deg = u.facingAngle * (180f / PI.toFloat())
        val baseBody = if (u.hitFlash > 0.3f) Color(0xFFEAE7D6) else Color(u.paintHex)
        val trim = Color(u.trimHex)
        val darkSteel = Color(0xFF212420)

        rotate(degrees = deg, pivot = Offset(u.pos.x, u.pos.y)) {
            if (u.isBoss) {
                drawBossFortress(u.pos, baseBody, trim, darkSteel, pulse, u.muzzleFlash)
            } else {
                when (u.mechClass) {
                    MechClass.SCOUT -> drawScoutWalker(u.pos, baseBody, trim, darkSteel, u.muzzleFlash)
                    MechClass.ASSAULT -> drawAssaultWalker(u.pos, baseBody, trim, darkSteel, u.muzzleFlash)
                    MechClass.ARTILLERY -> drawArtilleryQuad(u.pos, baseBody, trim, darkSteel, u.muzzleFlash)
                }
            }
        }

        // Bracing / Sprint visual status rings
        if (u.bracing) {
            drawCircle(PhosphorGreen.copy(alpha = 0.65f), 26f, Offset(u.pos.x, u.pos.y), style = Stroke(2.2f))
        } else if (u.sprinting) {
            drawCircle(Color(0xFF7EC8FF).copy(alpha = 0.65f), 25f, Offset(u.pos.x, u.pos.y), style = Stroke(1.8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f))))
        }

        // Boss destructible subsystems (clickable target badges)
        if (u.isBoss) {
            u.subsystems.forEach { ss ->
                val p = Offset(u.pos.x + ss.offset.x, u.pos.y + ss.offset.y)
                val isSsSelected = ss.id == selectedSubsystemId && !ss.destroyed
                if (isSsSelected) {
                    drawCircle(AmberTelemetry.copy(alpha = 0.3f + pulse * 0.25f), 16f, p)
                    drawCircle(AmberTelemetry, 16f, p, style = Stroke(2.2f))
                }
                drawCircle(
                    if (ss.destroyed) Color(0xFF282422) else if (isSsSelected) Color(0xFFFFCA5A) else AmberTelemetry,
                    10f,
                    p
                )
                drawCircle(darkSteel, 10f, p, style = Stroke(1.8f))
                if (!ss.destroyed) {
                    val sFrac = (ss.hp.toFloat() / ss.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
                    drawRect(Color.Black, Offset(p.x - 14f, p.y + 12f), Size(28f, 3.5f))
                    drawRect(AmberTelemetry, Offset(p.x - 14f, p.y + 12f), Size(28f * sFrac, 3.5f))
                }
                drawLabel(
                    ss.code,
                    p.x,
                    p.y + 3.5f,
                    if (ss.destroyed) android.graphics.Color.LTGRAY else android.graphics.Color.rgb(18, 20, 16),
                    9f
                )
            }
        }

        // Hull bar + armor pip + Callsign
        val frac = (u.hull.toFloat() / u.maxHull.coerceAtLeast(1)).coerceIn(0f, 1f)
        val barCol = if (u.team == UnitTeam.PLAYER) PhosphorGreen else HazardRed
        val bw = if (u.isBoss) 88f else 46f
        val by = if (u.isBoss) u.pos.y + 68f else u.pos.y + 28f
        drawRect(Color(0xFF0E100D), Offset(u.pos.x - bw * 0.5f - 1f, by - 1f), Size(bw + 2f, 7f))
        drawRect(barCol, Offset(u.pos.x - bw * 0.5f, by), Size(bw * frac, 5f))

        // Heat bar right below hull bar for player units
        if (u.team == UnitTeam.PLAYER && u.heat > 5f) {
            val hFrac = (u.heat / u.heatCap.coerceAtLeast(1)).coerceIn(0f, 1f)
            drawRect(Color(0xFF0E100D), Offset(u.pos.x - bw * 0.5f, by + 6f), Size(bw, 3f))
            drawRect(if (hFrac > 0.75f) HazardRed else AmberTelemetry, Offset(u.pos.x - bw * 0.5f, by + 6f), Size(bw * hFrac, 3f))
        }

        drawLabel(
            u.callsign,
            u.pos.x,
            if (u.isBoss) u.pos.y - 68f else u.pos.y - 27f,
            if (u.team == UnitTeam.PLAYER) android.graphics.Color.rgb(225, 224, 208) else android.graphics.Color.rgb(245, 128, 110),
            11f
        )

        // Cover / Flanked micro badge
        if (u.isFlanked) {
            drawLabel("FLANKED!", u.pos.x, by + 18f, android.graphics.Color.rgb(255, 102, 86), 9f)
        } else if (u.coverLevel >= 0.5f) {
            drawLabel("HARD CVR", u.pos.x, by + 18f, android.graphics.Color.rgb(125, 205, 130), 8.5f)
        } else if (u.coverLevel >= 0.3f) {
            drawLabel("COVER", u.pos.x, by + 18f, android.graphics.Color.rgb(214, 175, 86), 8.5f)
        }
    }
}

private fun DrawScope.drawScoutWalker(c: Vec2, body: Color, trim: Color, dark: Color, muzzle: Float) {
    // Reverse-joint hydraulic legs tucked rear-outward
    drawLine(dark, Offset(c.x - 10f, c.y - 12f), Offset(c.x - 2f, c.y - 17f), 5f, StrokeCap.Round)
    drawLine(dark, Offset(c.x - 10f, c.y + 12f), Offset(c.x - 2f, c.y + 17f), 5f, StrokeCap.Round)
    // Right arm: twin-barrel autocannon
    drawRoundRect(dark, Offset(c.x - 4f, c.y + 11f), Size(20f, 7f), CornerRadius(2f, 2f))
    drawLine(Color(0xFFC5C8BE), Offset(c.x + 14f, c.y + 13f), Offset(c.x + 25f, c.y + 13f), 2.2f, StrokeCap.Round)
    drawLine(Color(0xFFC5C8BE), Offset(c.x + 14f, c.y + 16f), Offset(c.x + 25f, c.y + 16f), 2.2f, StrokeCap.Round)
    // Left arm: signature pneumatic Pile Spike lance
    val lance = Path().apply {
        moveTo(c.x - 2f, c.y - 12f)
        lineTo(c.x + 13f, c.y - 11f)
        lineTo(c.x + 31f, c.y - 15f)
        lineTo(c.x + 13f, c.y - 19f)
        lineTo(c.x - 2f, c.y - 18f)
        close()
    }
    drawPath(lance, Color(0xFF9EA296))
    drawPath(lance, dark, style = Stroke(1.4f))
    // Tapered sloped light torso
    val hull = Path().apply {
        moveTo(c.x - 13f, c.y - 10f)
        lineTo(c.x + 8f, c.y - 12f)
        lineTo(c.x + 15f, c.y - 6f)
        lineTo(c.x + 15f, c.y + 6f)
        lineTo(c.x + 8f, c.y + 12f)
        lineTo(c.x - 13f, c.y + 10f)
        close()
    }
    drawPath(hull, body)
    drawPath(hull, trim, style = Stroke(1.8f))
    // Elevated boxy sensor turret head + dual whip antennas
    drawRoundRect(dark, Offset(c.x - 6f, c.y - 6f), Size(14f, 12f), CornerRadius(2f, 2f))
    drawCircle(AmberTelemetry, 2.3f, Offset(c.x + 5f, c.y))
    drawLine(Color(0xFFD8D7C8), Offset(c.x - 4f, c.y - 6f), Offset(c.x - 16f, c.y - 13f), 1f)
    drawLine(Color(0xFFD8D7C8), Offset(c.x - 4f, c.y + 6f), Offset(c.x - 16f, c.y + 12f), 1f)
    if (muzzle > 0.1f) {
        drawCircle(AmberTelemetry, 9f * muzzle, Offset(c.x + 27f, c.y + 14.5f))
    }
}

private fun DrawScope.drawAssaultWalker(c: Vec2, body: Color, trim: Color, dark: Color, muzzle: Float) {
    // Broad armored feet/hips
    drawRoundRect(dark, Offset(c.x - 10f, c.y - 20f), Size(18f, 9f), CornerRadius(2f, 2f))
    drawRoundRect(dark, Offset(c.x - 10f, c.y + 11f), Size(18f, 9f), CornerRadius(2f, 2f))
    // Belt-fed heavy autocannon on right arm
    drawRoundRect(dark, Offset(c.x - 6f, c.y + 14f), Size(24f, 9f), CornerRadius(2f, 2f))
    drawLine(Color(0xFFD2D4C6), Offset(c.x + 16f, c.y + 18.5f), Offset(c.x + 33f, c.y + 18.5f), 4f, StrokeCap.Round)
    // Sloped broad boxy bipedal torso + pauldrons
    drawRoundRect(body, Offset(c.x - 15f, c.y - 16f), Size(30f, 32f), CornerRadius(3f, 3f))
    drawRoundRect(trim, Offset(c.x - 15f, c.y - 16f), Size(30f, 32f), CornerRadius(3f, 3f), style = Stroke(2f))
    // Heavy shoulder pauldrons
    drawRect(dark, Offset(c.x - 12f, c.y - 21f), Size(18f, 8f))
    drawRect(trim, Offset(c.x - 12f, c.y - 21f), Size(18f, 8f), style = Stroke(1.3f))
    // Front sloped glacis plate highlight
    drawRect(Color.White.copy(alpha = 0.08f), Offset(c.x + 4f, c.y - 11f), Size(9f, 22f))
    // 9-tube shoulder rocket pod (left rear shoulder)
    drawRect(Color(0xFF393D34), Offset(c.x - 14f, c.y - 22f), Size(14f, 12f))
    for (r in 0..2) for (col in 0..2) {
        drawCircle(Color(0xFF141512), 1.4f, Offset(c.x - 10.5f + col * 3.5f, c.y - 19f + r * 3.5f))
    }
    // Rotating PD auto-turret dome (green active glint)
    drawCircle(dark, 6.5f, Offset(c.x - 3f, c.y))
    drawCircle(PhosphorGreen, 2.5f, Offset(c.x - 3f, c.y))
    if (muzzle > 0.1f) {
        drawCircle(AmberTelemetry, 12f * muzzle, Offset(c.x + 35f, c.y + 18.5f))
    }
}

private fun DrawScope.drawArtilleryQuad(c: Vec2, body: Color, trim: Color, dark: Color, muzzle: Float) {
    // Signature 4-legged X-stance quad spider hydraulic struts
    val legs = listOf(
        Offset(c.x + 12f, c.y - 12f) to Offset(c.x + 25f, c.y - 24f),
        Offset(c.x + 12f, c.y + 12f) to Offset(c.x + 25f, c.y + 24f),
        Offset(c.x - 12f, c.y - 12f) to Offset(c.x - 26f, c.y - 24f),
        Offset(c.x - 12f, c.y + 12f) to Offset(c.x - 26f, c.y + 24f)
    )
    legs.forEach { (hip, foot) ->
        drawLine(dark, hip, foot, 6.5f, StrokeCap.Round)
        drawLine(trim.copy(alpha = 0.7f), hip, foot, 1.8f, StrokeCap.Round)
        drawCircle(Color(0xFF1B1D19), 4f, foot)
    }
    // Octagonal sloped siege turret body
    val turret = Path().apply {
        moveTo(c.x - 18f, c.y - 11f); lineTo(c.x - 8f, c.y - 18f)
        lineTo(c.x + 11f, c.y - 16f); lineTo(c.x + 19f, c.y - 7f)
        lineTo(c.x + 19f, c.y + 7f); lineTo(c.x + 11f, c.y + 16f)
        lineTo(c.x - 8f, c.y + 18f); lineTo(c.x - 18f, c.y + 11f)
        close()
    }
    drawPath(turret, body)
    drawPath(turret, trim, style = Stroke(2.2f))
    // Colossal rifled siege cannon with perforated muzzle brake
    drawLine(dark, Offset(c.x + 6f, c.y), Offset(c.x + 42f, c.y), 8f, StrokeCap.Butt)
    drawLine(Color(0xFF8E9286), Offset(c.x + 6f, c.y - 1.5f), Offset(c.x + 38f, c.y - 1.5f), 2.5f)
    drawRect(Color(0xFF282B25), Offset(c.x + 37f, c.y - 5.5f), Size(7f, 11f))
    // Twin roof AA mortar turrets & rear exhaust stacks
    drawCircle(dark, 4.5f, Offset(c.x - 3f, c.y - 8f))
    drawCircle(dark, 4.5f, Offset(c.x - 3f, c.y + 8f))
    drawCircle(Color(0xFF141512), 2.8f, Offset(c.x - 13f, c.y - 5f))
    drawCircle(Color(0xFF141512), 2.8f, Offset(c.x - 13f, c.y + 5f))
    if (muzzle > 0.1f) {
        drawCircle(AmberTelemetry, 16f * muzzle, Offset(c.x + 46f, c.y))
        drawCircle(Color(0xFFFFF0C8), 7f * muzzle, Offset(c.x + 46f, c.y))
    }
}

private fun DrawScope.drawBossFortress(
    c: Vec2,
    body: Color,
    trim: Color,
    dark: Color,
    pulse: Float,
    muzzle: Float
) {
    // Brutalist sloped armored bunker hull + side sponsons
    val outer = Path().apply {
        moveTo(c.x - 42f, c.y - 56f); lineTo(c.x + 32f, c.y - 50f)
        lineTo(c.x + 48f, c.y - 30f); lineTo(c.x + 48f, c.y + 30f)
        lineTo(c.x + 32f, c.y + 50f); lineTo(c.x - 42f, c.y + 56f)
        close()
    }
    drawPath(outer, body)
    drawPath(outer, HazardRed, style = Stroke(3.2f))
    // Inner armored casemate
    drawRoundRect(dark, Offset(c.x - 28f, c.y - 34f), Size(56f, 68f), CornerRadius(4f, 4f))
    drawRoundRect(trim.copy(alpha = 0.7f), Offset(c.x - 28f, c.y - 34f), Size(56f, 68f), CornerRadius(4f, 4f), style = Stroke(1.8f))
    // Pulsing geothermal reactor core
    drawCircle(Color(0xFFFF5E24).copy(alpha = 0.35f + pulse * 0.35f), 20f, Offset(c.x - 2f, c.y))
    drawCircle(Color(0xFFFFB242), 10f + pulse * 2f, Offset(c.x - 2f, c.y))
    drawCircle(Color(0xFFFFF3CC), 4.5f, Offset(c.x - 2f, c.y))
    // Twin rail-siege cannons pointing toward squad
    drawLine(dark, Offset(c.x + 16f, c.y - 14f), Offset(c.x + 62f, c.y - 14f), 8f)
    drawLine(dark, Offset(c.x + 16f, c.y + 14f), Offset(c.x + 62f, c.y + 14f), 8f)
    drawLine(Color(0xFF9EA296), Offset(c.x + 18f, c.y - 14f), Offset(c.x + 58f, c.y - 14f), 2.5f)
    drawLine(Color(0xFF9EA296), Offset(c.x + 18f, c.y + 14f), Offset(c.x + 58f, c.y + 14f), 2.5f)
    if (muzzle > 0.1f) {
        drawCircle(HazardRed, 18f * muzzle, Offset(c.x + 64f, c.y))
        drawCircle(AmberTelemetry, 9f * muzzle, Offset(c.x + 64f, c.y))
    }
}

private fun DrawScope.drawProjectiles(projectiles: List<Projectile>) {
    projectiles.forEach { p ->
        val x = p.from.x + (p.to.x - p.from.x) * p.progress
        val y = p.from.y + (p.to.y - p.from.y) * p.progress
        val tail = (p.progress - if (p.kind == ProjectileKind.BOSS_BEAM) 0.35f else 0.16f).coerceAtLeast(0f)
        val tx = p.from.x + (p.to.x - p.from.x) * tail
        val ty = p.from.y + (p.to.y - p.from.y) * tail
        val width = when (p.kind) {
            ProjectileKind.SIEGE_SHELL -> 6.5f
            ProjectileKind.BOSS_BEAM -> 9f
            ProjectileKind.PILE_SPIKE -> 8f
            ProjectileKind.ROCKET -> 4.5f
            ProjectileKind.PD_TRACER -> 2.2f
            else -> 3.8f
        }
        drawLine(Color(p.colorHex).copy(alpha = 0.35f), Offset(tx, ty), Offset(x, y), width * 2.1f, StrokeCap.Round)
        drawLine(Color(p.colorHex), Offset(tx, ty), Offset(x, y), width, StrokeCap.Round)
        drawCircle(Color(0xFFFFF6DC), width * 0.65f, Offset(x, y))
    }
}

private fun DrawScope.drawParticles(particles: List<FxParticle>) {
    particles.forEach { pt ->
        val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
        drawCircle(
            Color(pt.colorHex).copy(alpha = alpha * 0.9f),
            pt.radius * (1.4f - alpha * 0.45f),
            Offset(pt.pos.x, pt.pos.y)
        )
    }
}

private fun DrawScope.drawFloatingCallouts(callouts: List<FloatingCallout>) {
    callouts.forEach { c ->
        val frac = (c.life / c.maxLife).coerceIn(0f, 1f)
        val alpha = (frac * 255f).toInt().coerceIn(0, 255)
        val rgb = c.colorHex.toInt()
        val argb = android.graphics.Color.argb(
            alpha,
            android.graphics.Color.red(rgb),
            android.graphics.Color.green(rgb),
            android.graphics.Color.blue(rgb)
        )
        val yLift = (1f - frac) * 24f
        drawLabel(c.text, c.pos.x, c.pos.y - yLift, argb, 12f)
    }
}

private fun DrawScope.drawLabel(text: String, x: Float, y: Float, color: Int, sizePx: Float) {
    drawContext.canvas.nativeCanvas.apply {
        val shadowPaint = android.graphics.Paint().apply {
            this.color = android.graphics.Color.argb(200, 0, 0, 0)
            this.textSize = sizePx
            this.isAntiAlias = true
            this.textAlign = android.graphics.Paint.Align.CENTER
            this.typeface = android.graphics.Typeface.MONOSPACE
            this.isFakeBoldText = true
        }
        val paint = android.graphics.Paint(shadowPaint).apply {
            this.color = color
        }
        drawText(text, x + 1f, y + 1f, shadowPaint)
        drawText(text, x, y, paint)
    }
}
