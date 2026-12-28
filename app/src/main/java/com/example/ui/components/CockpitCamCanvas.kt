package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import com.example.domain.Building
import com.example.domain.CombatUnit
import com.example.domain.FiberDrone
import com.example.domain.MechClass
import com.example.domain.RadioSubtitle
import com.example.domain.UnitTeam
import com.example.ui.theme.AmberTelemetry
import com.example.ui.theme.HazardRed
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.RustedSteel
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * First-Person Armored Cockpit Cam Renderer.
 * Projects parallax industrial ruins, geothermal haze, ash drifts, class-accurate 3D-projected
 * mech silhouettes (Scout lance, Assault rocket pod, Artillery quad, Boss fortress core),
 * riveted canopy frame, segmented analog-style hull/heat/ammo gauges, and sweeping radar.
 */
@Composable
fun CockpitCamCanvas(
    cameraUnit: CombatUnit?,
    units: List<CombatUnit>,
    buildings: List<Building>,
    drones: List<FiberDrone>,
    emIntensity: Float,
    screenShake: Float,
    subtitle: RadioSubtitle?,
    timeSec: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val u = cameraUnit ?: return@Canvas
        val bobY = sin(timeSec * 6.5f) * 4f
        val shakeX = if (screenShake > 0f) sin(timeSec * 52f) * 14f * screenShake else 0f
        val shakeY = if (screenShake > 0f) cos(timeSec * 46f) * 10f * screenShake else 0f
        val horizonY = h * 0.46f + bobY + shakeY
        val isHotZone = emIntensity > 0.6f

        // Overcast ash-gray / geothermal sky gradient
        drawRect(
            brush = Brush.verticalGradient(
                if (isHotZone) listOf(Color(0xFF2F231E), Color(0xFF6B3E28), Color(0xFF261E19))
                else listOf(Color(0xFF333834), Color(0xFF5D6158), Color(0xFF262A24)),
                startY = 0f,
                endY = horizonY + 42f
            ),
            size = Size(w, horizonY + 42f)
        )
        // Horizon geothermal glow band in Fracture zones
        if (isHotZone) {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0xFFFF7A33).copy(alpha = 0.25f), Color.Transparent),
                    startY = horizonY - 90f,
                    endY = horizonY + 25f
                ),
                topLeft = Offset(0f, horizonY - 90f),
                size = Size(w, 115f)
            )
        }

        // Wet concrete & slag ground plane with receding perspective lines
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF2E3129), Color(0xFF171A15)),
                startY = horizonY,
                endY = h
            ),
            topLeft = Offset(0f, horizonY),
            size = Size(w, h - horizonY)
        )
        for (i in -4..4) {
            drawLine(
                Color(0xFF42473B).copy(alpha = 0.28f),
                Offset(w * 0.5f + i * 24f, horizonY),
                Offset(w * 0.5f + i * 210f, h),
                1.5f
            )
        }

        // Far parallax industrial skyline silhouettes + overhead crane booms
        val ridge = Path().apply {
            moveTo(0f, horizonY)
            for (x in 0..w.toInt() step 44) {
                val shift = u.facingAngle * 90f
                val tower = if (((x + shift.toInt()) / 88) % 3 == 0) 64f else 22f
                val peak = ((sin(x * 0.021f + u.facingAngle * 3.5f) + 1f) * 18f) + tower * 0.55f
                lineTo(x.toFloat(), horizonY - peak)
            }
            lineTo(w, horizonY)
            close()
        }
        drawPath(ridge, Color(0xFF252823))

        val fov = 1.05f
        fun projectAngleDist(px: Float, py: Float): Pair<Float, Float>? {
            val dx = px - u.pos.x
            val dy = py - u.pos.y
            val dist = hypot(dx, dy).coerceAtLeast(18f)
            var rel = atan2(dy, dx) - u.facingAngle
            while (rel > PI) rel -= (2f * PI).toFloat()
            while (rel < -PI) rel += (2f * PI).toFloat()
            if (rel < -fov * 0.78f || rel > fov * 0.78f) return null
            val sx = w * 0.5f + (rel / (fov * 0.5f)) * (w * 0.5f) + shakeX
            return sx to dist
        }

        // Project concrete ruins sorted far-to-near with shattered window grids
        buildings.filter { !it.collapsed }
            .sortedByDescending { it.center.distanceTo(u.pos) }
            .forEach { b ->
                val proj = projectAngleDist(b.center.x, b.center.y) ?: return@forEach
                val (sx, dist) = proj
                val scale = (265f / dist).coerceIn(0.22f, 2.2f)
                val bw = b.w * scale * 0.92f
                val isSlab = b.kind.name.contains("SLAB")
                val bh = (if (isSlab) 32f else 92f) * scale
                val left = sx - bw * 0.5f
                val top = horizonY - bh * 0.72f
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF42463E), Color(0xFF232621)), startY = top, endY = top + bh),
                    topLeft = Offset(left, top),
                    size = Size(bw, bh)
                )
                drawRect(RustedSteel.copy(alpha = 0.6f), Offset(left, top), Size(bw, bh), style = Stroke(2f))
                if (!isSlab && bw > 34f && bh > 36f) {
                    val cols = (bw / 18f).toInt().coerceIn(2, 6)
                    val rows = (bh / 22f).toInt().coerceIn(2, 4)
                    for (r in 0 until rows) for (c in 0 until cols) {
                        val wx = left + 7f + c * ((bw - 14f) / cols)
                        val wy = top + 9f + r * ((bh - 18f) / rows)
                        val lit = b.infantryAlive && ((r + c) % 3 == 0)
                        drawRect(
                            if (lit) AmberTelemetry.copy(alpha = 0.75f) else Color(0xFF141612),
                            Offset(wx, wy),
                            Size(7f, 10f)
                        )
                    }
                }
            }

        // Project enemy & ally walkers with distinct silhouettes matching class concepts
        units.filter { it.id != u.id && it.isActive }
            .sortedByDescending { it.pos.distanceTo(u.pos) }
            .forEach { other ->
                val proj = projectAngleDist(other.pos.x, other.pos.y) ?: return@forEach
                val (sx, dist) = proj
                val scale = (280f / dist).coerceIn(0.28f, 2.35f) * (if (other.isBoss) 2.25f else 1f)
                val mw = 40f * scale
                val mh = 56f * scale
                val top = horizonY - mh * 0.64f
                val isEnemy = other.team != UnitTeam.PLAYER
                val frameColor = if (other.hitFlash > 0.3f) Color(0xFFEAE7D6) else if (isEnemy) Color(0xFF563329) else Color(0xFF3E4C37)
                val bracketCol = if (isEnemy) HazardRed else PhosphorGreen

                drawProjectedMech(sx, top, mw, mh, other, frameColor, Color(0xFF1B1E1A))

                // Tactical bracket corners
                val bx = sx - mw * 0.62f
                val by = top - 8f
                val bw = mw * 1.24f
                val bh = mh + 16f
                val cl = 10f
                drawLine(bracketCol, Offset(bx, by), Offset(bx + cl, by), 2.5f)
                drawLine(bracketCol, Offset(bx, by), Offset(bx, by + cl), 2.5f)
                drawLine(bracketCol, Offset(bx + bw, by), Offset(bx + bw - cl, by), 2.5f)
                drawLine(bracketCol, Offset(bx + bw, by), Offset(bx + bw, by + cl), 2.5f)
                drawLine(bracketCol, Offset(bx, by + bh), Offset(bx + cl, by + bh), 2.5f)
                drawLine(bracketCol, Offset(bx, by + bh), Offset(bx, by + bh - cl), 2.5f)
                drawLine(bracketCol, Offset(bx + bw, by + bh), Offset(bx + bw - cl, by + bh), 2.5f)
                drawLine(bracketCol, Offset(bx + bw, by + bh), Offset(bx + bw, by + bh - cl), 2.5f)

                // Target callsign + distance + HP sliver
                val hpFrac = (other.hull.toFloat() / other.maxHull.coerceAtLeast(1)).coerceIn(0f, 1f)
                drawRect(Color.Black, Offset(sx - 28f, by - 6f), Size(56f, 4f))
                drawRect(bracketCol, Offset(sx - 28f, by - 6f), Size(56f * hpFrac, 4f))
                drawContext.canvas.nativeCanvas.drawText(
                    "${other.callsign} ${dist.toInt()}m",
                    sx,
                    by - 12f,
                    android.graphics.Paint().apply {
                        color = if (isEnemy) android.graphics.Color.rgb(245, 118, 96) else android.graphics.Color.rgb(125, 195, 128)
                        textSize = 20f
                        textAlign = android.graphics.Paint.Align.CENTER
                        typeface = android.graphics.Typeface.MONOSPACE
                        isFakeBoldText = true
                    }
                )
            }

        // Incoming tethered drones
        drones.filter { it.alive }.forEach { d ->
            val proj = projectAngleDist(d.pos.x, d.pos.y) ?: return@forEach
            val (sx, dist) = proj
            val r = (1800f / dist).coerceIn(5f, 18f)
            drawLine(AmberTelemetry.copy(alpha = 0.55f), Offset(sx, horizonY - 40f), Offset(sx + 10f, horizonY + 18f), 1.6f)
            drawCircle(HazardRed.copy(alpha = 0.35f), r * 1.8f, Offset(sx, horizonY - 40f))
            drawCircle(HazardRed, r, Offset(sx, horizonY - 40f))
            drawCircle(Color.White, r * 0.35f, Offset(sx, horizonY - 40f))
        }

        // Drifting volcanic ash / steam motes
        for (i in 0..14) {
            val ax = ((i * 97f + timeSec * (18f + i * 2.5f)) % w)
            val ay = ((i * 61f + timeSec * 14f) % (h * 0.78f))
            drawCircle(
                (if (isHotZone && i % 3 == 0) AmberTelemetry else Color(0xFFC4C6BA)).copy(alpha = 0.32f),
                if (i % 3 == 0) 2.2f else 1.4f,
                Offset(ax, ay)
            )
        }

        // EM Static Scanlines & rolling phosphor band
        val staticAlpha = (0.06f + emIntensity * 0.14f).coerceAtMost(0.24f)
        val bandY = ((timeSec * 195f) % h)
        drawRect(Color(0xFF7DA36B).copy(alpha = staticAlpha), Offset(0f, bandY), Size(w, 12f))
        for (sy in 0..h.toInt() step 8) {
            drawLine(Color.Black.copy(alpha = 0.16f), Offset(0f, sy.toFloat()), Offset(w, sy.toFloat()), 1f)
        }

        // Center ballistic reticle + stadiametric ticks
        val cx = w * 0.5f
        val cy = h * 0.48f
        drawCircle(AmberTelemetry.copy(alpha = 0.85f), 28f, Offset(cx, cy), style = Stroke(2f))
        drawLine(AmberTelemetry, Offset(cx - 48f, cy), Offset(cx - 14f, cy), 2f)
        drawLine(AmberTelemetry, Offset(cx + 14f, cy), Offset(cx + 48f, cy), 2f)
        drawLine(AmberTelemetry, Offset(cx, cy - 38f), Offset(cx, cy - 12f), 2f)
        drawLine(AmberTelemetry, Offset(cx, cy + 12f), Offset(cx, cy + 38f), 2f)
        drawCircle(AmberTelemetry, 2.5f, Offset(cx, cy))

        // Heavy riveted armored canopy struts & glass vignette
        val strutCol = Color(0xFF141813)
        val bevelCol = Color(0xFF31372E)
        val leftStrut = Path().apply {
            moveTo(0f, 0f); lineTo(w * 0.13f, 0f); lineTo(w * 0.045f, h); lineTo(0f, h); close()
        }
        val rightStrut = Path().apply {
            moveTo(w, 0f); lineTo(w * 0.87f, 0f); lineTo(w * 0.955f, h); lineTo(w, h); close()
        }
        drawPath(leftStrut, strutCol)
        drawPath(rightStrut, strutCol)
        drawRect(strutCol, Offset(0f, 0f), Size(w, h * 0.09f))
        drawRect(strutCol, Offset(0f, h * 0.77f), Size(w, h * 0.23f))
        drawLine(bevelCol, Offset(w * 0.13f, 0f), Offset(w * 0.045f, h), 3.2f)
        drawLine(bevelCol, Offset(w * 0.87f, 0f), Offset(w * 0.955f, h), 3.2f)
        drawLine(bevelCol, Offset(0f, h * 0.77f), Offset(w, h * 0.77f), 3f)
        // Corner rivets
        listOf(
            Offset(w * 0.04f, h * 0.045f), Offset(w * 0.96f, h * 0.045f),
            Offset(w * 0.08f, h * 0.80f), Offset(w * 0.92f, h * 0.80f)
        ).forEach { drawCircle(Color(0xFF474E42), 3.5f, it) }

        // Sweeping corner phosphor radar scope with directional FOV cone
        val rr = minOf(w, h) * 0.125f
        val rcx = w * 0.86f
        val rcy = h * 0.63f
        drawCircle(Color(0xFF0C120B).copy(alpha = 0.92f), rr, Offset(rcx, rcy))
        drawCircle(PhosphorGreen.copy(alpha = 0.68f), rr, Offset(rcx, rcy), style = Stroke(2f))
        drawCircle(PhosphorGreen.copy(alpha = 0.25f), rr * 0.55f, Offset(rcx, rcy), style = Stroke(1f))
        drawArc(
            color = PhosphorGreen.copy(alpha = 0.16f),
            startAngle = -120f,
            sweepAngle = 60f,
            useCenter = true,
            topLeft = Offset(rcx - rr, rcy - rr),
            size = Size(rr * 2f, rr * 2f)
        )
        val sweep = (timeSec * 2.4f) % (2f * PI.toFloat())
        drawLine(PhosphorGreen, Offset(rcx, rcy), Offset(rcx + cos(sweep) * rr, rcy + sin(sweep) * rr), 2f)
        units.filter { it.id != u.id && it.isActive }.forEach { other ->
            val dx = (other.pos.x - u.pos.x) / 480f
            val dy = (other.pos.y - u.pos.y) / 480f
            val bx = (rcx + dx * rr).coerceIn(rcx - rr + 4f, rcx + rr - 4f)
            val by = (rcy + dy * rr).coerceIn(rcy - rr + 4f, rcy + rr - 4f)
            drawCircle(if (other.team == UnitTeam.PLAYER) PhosphorGreen else HazardRed, 3.8f, Offset(bx, by))
        }

        // Bottom Armored Console: Segmented analog-style gauges + callsign + radio subtitle
        val dashY = h * 0.82f
        val gaugeW = w * 0.24f
        drawSegmentedBar("HULL", u.hull.toFloat() / u.maxHull.coerceAtLeast(1), w * 0.06f, dashY, gaugeW, PhosphorGreen)
        drawSegmentedBar("HEAT", u.heat / u.heatCap.coerceAtLeast(1), w * 0.34f, dashY, gaugeW, if (u.heat > 75f) HazardRed else AmberTelemetry)
        drawSegmentedBar("AMMO", (u.ammo / 36f).coerceIn(0f, 1f), w * 0.62f, dashY, gaugeW, Color(0xFFDFD8BF))

        if (subtitle != null) {
            val subPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.rgb(225, 224, 208)
                textSize = 21f
                typeface = android.graphics.Typeface.SANS_SERIF
            }
            val clipped = "${subtitle.speaker}: ${subtitle.text}".take(86)
            drawContext.canvas.nativeCanvas.drawText(clipped, w * 0.06f, h * 0.945f, subPaint)
        } else {
            val infoPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.rgb(168, 174, 158)
                textSize = 18f
                typeface = android.graphics.Typeface.MONOSPACE
            }
            drawContext.canvas.nativeCanvas.drawText(
                "UNIT ${u.callsign} · ${u.mechClass.chassisCode} · ${if (u.bracing) "BRACED" else if (u.sprinting) "SPRINTING" else "COMBAT READY"}",
                w * 0.06f,
                h * 0.945f,
                infoPaint
            )
        }
    }
}

private fun DrawScope.drawProjectedMech(
    cx: Float,
    top: Float,
    mw: Float,
    mh: Float,
    unit: CombatUnit,
    body: Color,
    dark: Color
) {
    when {
        unit.isBoss -> {
            // Massive bunker fortress with glowing geothermal core & twin cannons
            drawRoundRect(body, Offset(cx - mw * 0.55f, top), Size(mw * 1.1f, mh * 0.85f), CornerRadius(6f, 6f))
            drawRect(dark, Offset(cx - mw * 0.25f, top + mh * 0.2f), Size(mw * 0.5f, mh * 0.4f))
            drawCircle(Color(0xFFFF7A29), mw * 0.16f, Offset(cx, top + mh * 0.4f))
            drawCircle(AmberTelemetry, mw * 0.09f, Offset(cx, top + mh * 0.4f))
            drawRect(dark, Offset(cx - mw * 0.48f, top + mh * 0.82f), Size(mw * 0.22f, mh * 0.18f))
            drawRect(dark, Offset(cx + mw * 0.26f, top + mh * 0.82f), Size(mw * 0.22f, mh * 0.18f))
        }
        unit.mechClass == MechClass.ARTILLERY -> {
            // Wide quad spider legs + low heavy turret + central cannon barrel
            drawRect(body, Offset(cx - mw * 0.46f, top + mh * 0.12f), Size(mw * 0.92f, mh * 0.44f))
            drawCircle(dark, mw * 0.11f, Offset(cx, top + mh * 0.34f))
            drawLine(dark, Offset(cx - mw * 0.35f, top + mh * 0.54f), Offset(cx - mw * 0.56f, top + mh), 6f, StrokeCap.Round)
            drawLine(dark, Offset(cx + mw * 0.35f, top + mh * 0.54f), Offset(cx + mw * 0.56f, top + mh), 6f, StrokeCap.Round)
            drawLine(dark, Offset(cx - mw * 0.18f, top + mh * 0.54f), Offset(cx - mw * 0.24f, top + mh * 0.96f), 4f, StrokeCap.Round)
            drawLine(dark, Offset(cx + mw * 0.18f, top + mh * 0.54f), Offset(cx + mw * 0.24f, top + mh * 0.96f), 4f, StrokeCap.Round)
        }
        unit.mechClass == MechClass.SCOUT -> {
            // Elevated boxy sensor head + narrow sloped torso + Pile Spike lance arm
            drawRect(dark, Offset(cx - mw * 0.16f, top - mh * 0.14f), Size(mw * 0.32f, mh * 0.18f))
            drawCircle(AmberTelemetry, 3f, Offset(cx, top - mh * 0.05f))
            drawRect(body, Offset(cx - mw * 0.32f, top + mh * 0.04f), Size(mw * 0.64f, mh * 0.46f))
            drawLine(Color(0xFF9EA296), Offset(cx + mw * 0.38f, top + mh * 0.14f), Offset(cx + mw * 0.42f, top + mh * 0.78f), 4.5f, StrokeCap.Round)
            drawRect(dark, Offset(cx - mw * 0.30f, top + mh * 0.50f), Size(mw * 0.18f, mh * 0.50f))
            drawRect(dark, Offset(cx + mw * 0.12f, top + mh * 0.50f), Size(mw * 0.18f, mh * 0.50f))
        }
        else -> {
            // Broad bipedal Assault with shoulder rocket pod
            drawRect(dark, Offset(cx + mw * 0.22f, top - mh * 0.12f), Size(mw * 0.28f, mh * 0.22f))
            drawRect(body, Offset(cx - mw * 0.48f, top), Size(mw * 0.96f, mh * 0.58f))
            drawRect(dark, Offset(cx - mw * 0.34f, top + mh * 0.58f), Size(mw * 0.24f, mh * 0.42f))
            drawRect(dark, Offset(cx + mw * 0.10f, top + mh * 0.58f), Size(mw * 0.24f, mh * 0.42f))
        }
    }
}

private fun DrawScope.drawSegmentedBar(
    label: String,
    fraction: Float,
    x: Float,
    y: Float,
    width: Float,
    color: Color
) {
    val segments = 10
    val gap = 3f
    val segW = (width - gap * (segments - 1)) / segments
    val filled = (fraction.coerceIn(0f, 1f) * segments).toInt()
    drawContext.canvas.nativeCanvas.drawText(
        "$label ${(fraction.coerceIn(0f, 1f) * 100).toInt()}%",
        x,
        y - 6f,
        android.graphics.Paint().apply {
            this.color = android.graphics.Color.rgb(214, 154, 58)
            textSize = 17f
            typeface = android.graphics.Typeface.MONOSPACE
            isFakeBoldText = true
        }
    )
    for (i in 0 until segments) {
        drawRect(
            color = if (i < filled) color else Color(0xFF232821),
            topLeft = Offset(x + i * (segW + gap), y),
            size = Size(segW, 11f)
        )
    }
}
