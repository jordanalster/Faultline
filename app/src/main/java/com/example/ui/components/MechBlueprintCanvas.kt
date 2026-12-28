package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.unit.dp
import com.example.domain.LoadoutConfig
import com.example.domain.MechClass
import com.example.ui.theme.AmberTelemetry
import com.example.ui.theme.BunkerObsidian
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.SteelBorder

/**
 * Grounded industrial mech schematic renderer for the Hangar Loadout Panel.
 * Visually differentiates Scout (reverse-joint), Assault (sloped boxy bipedal + PD),
 * and Artillery (wide quad siege walker + rifled cannon).
 */
@Composable
fun MechBlueprintCanvas(
    loadout: LoadoutConfig,
    modifier: Modifier = Modifier
) {
    val bodyColor = Color(loadout.paintScheme.bodyHex)
    val trimColor = Color(loadout.paintScheme.trimHex)
    val darkPlate = Color(0xFF1E221D)
    val highlight = Color(0xFF8C9286)

    Canvas(
        modifier = modifier
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF232B21), BunkerObsidian)
                )
            )
            .border(1.dp, SteelBorder)
    ) {
        val w = size.width
        val h = size.height

        // Technical drafting grid
        val step = (w / 14f).coerceAtLeast(18f)
        val gridCol = PhosphorGreen.copy(alpha = 0.08f)
        var gx = 0f
        while (gx < w) {
            drawLine(gridCol, Offset(gx, 0f), Offset(gx, h), 1f)
            gx += step
        }
        var gy = 0f
        while (gy < h) {
            drawLine(gridCol, Offset(0f, gy), Offset(w, gy), 1f)
            gy += step
        }

        // Floor shadow plate
        drawOval(
            color = Color.Black.copy(alpha = 0.55f),
            topLeft = Offset(w * 0.22f, h * 0.78f),
            size = Size(w * 0.56f, h * 0.10f)
        )

        val cx = w * 0.5f
        val cy = h * 0.50f
        val scale = (minOf(w, h) / 220f)

        when (loadout.mechClass) {
            MechClass.SCOUT -> drawScoutMech(cx, cy, scale, bodyColor, trimColor, darkPlate, highlight, loadout)
            MechClass.ASSAULT -> drawAssaultMech(cx, cy, scale, bodyColor, trimColor, darkPlate, highlight, loadout)
            MechClass.ARTILLERY -> drawArtilleryMech(cx, cy, scale, bodyColor, trimColor, darkPlate, highlight, loadout)
        }

        // Corner calibration crosshairs
        val tick = 10f
        drawLine(AmberTelemetry.copy(alpha = 0.7f), Offset(10f, 10f), Offset(10f + tick, 10f), 1.5f)
        drawLine(AmberTelemetry.copy(alpha = 0.7f), Offset(10f, 10f), Offset(10f, 10f + tick), 1.5f)
        drawLine(AmberTelemetry.copy(alpha = 0.7f), Offset(w - 10f, 10f), Offset(w - 10f - tick, 10f), 1.5f)
        drawLine(AmberTelemetry.copy(alpha = 0.7f), Offset(w - 10f, 10f), Offset(w - 10f, 10f + tick), 1.5f)
        drawLine(AmberTelemetry.copy(alpha = 0.7f), Offset(10f, h - 10f), Offset(10f + tick, h - 10f), 1.5f)
        drawLine(AmberTelemetry.copy(alpha = 0.7f), Offset(10f, h - 10f), Offset(10f, h - 10f - tick), 1.5f)
        drawLine(AmberTelemetry.copy(alpha = 0.7f), Offset(w - 10f, h - 10f), Offset(w - 10f - tick, h - 10f), 1.5f)
        drawLine(AmberTelemetry.copy(alpha = 0.7f), Offset(w - 10f, h - 10f), Offset(w - 10f, h - 10f - tick), 1.5f)
    }
}

private fun DrawScope.drawScoutMech(
    cx: Float, cy: Float, s: Float,
    body: Color, trim: Color, dark: Color, hi: Color,
    lo: LoadoutConfig
) {
    // Reverse-joint hydraulic legs
    val leftLeg = Path().apply {
        moveTo(cx - 18f * s, cy + 4f * s)
        lineTo(cx - 42f * s, cy + 26f * s)
        lineTo(cx - 20f * s, cy + 62f * s)
        lineTo(cx - 42f * s, cy + 72f * s)
    }
    val rightLeg = Path().apply {
        moveTo(cx + 18f * s, cy + 4f * s)
        lineTo(cx + 42f * s, cy + 26f * s)
        lineTo(cx + 20f * s, cy + 62f * s)
        lineTo(cx + 42f * s, cy + 72f * s)
    }
    drawPath(leftLeg, dark, style = Stroke(12f * s, cap = StrokeCap.Round))
    drawPath(leftLeg, body, style = Stroke(8f * s, cap = StrokeCap.Round))
    drawPath(rightLeg, dark, style = Stroke(12f * s, cap = StrokeCap.Round))
    drawPath(rightLeg, body, style = Stroke(8f * s, cap = StrokeCap.Round))

    // Wide tripod pads
    drawRoundRect(dark, Offset(cx - 56f * s, cy + 68f * s), Size(28f * s, 9f * s), CornerRadius(2f, 2f))
    drawRoundRect(dark, Offset(cx + 28f * s, cy + 68f * s), Size(28f * s, 9f * s), CornerRadius(2f, 2f))

    // Angular forward-hunched chassis
    val torso = Path().apply {
        moveTo(cx - 28f * s, cy - 36f * s)
        lineTo(cx + 28f * s, cy - 36f * s)
        lineTo(cx + 36f * s, cy + 8f * s)
        lineTo(cx + 18f * s, cy + 20f * s)
        lineTo(cx - 18f * s, cy + 20f * s)
        lineTo(cx - 36f * s, cy + 8f * s)
        close()
    }
    drawPath(torso, body)
    drawPath(torso, hi, style = Stroke(2f * s))

    // Cockpit slit (amber industrial glass)
    drawRect(dark, Offset(cx - 16f * s, cy - 22f * s), Size(32f * s, 10f * s))
    drawRect(AmberTelemetry.copy(alpha = 0.85f), Offset(cx - 12f * s, cy - 19f * s), Size(24f * s, 4f * s))

    // Antenna mast
    drawLine(hi, Offset(cx - 18f * s, cy - 36f * s), Offset(cx - 28f * s, cy - 72f * s), 2f * s)
    drawCircle(trim, 3f * s, Offset(cx - 28f * s, cy - 72f * s))

    // Left arm: Light autocannon
    val gunLen = if (lo.primaryWeaponId == "sc_coil") 62f else 46f
    drawRoundRect(dark, Offset(cx - 56f * s, cy - 16f * s), Size(24f * s, 14f * s), CornerRadius(2f, 2f))
    drawLine(dark, Offset(cx - 54f * s, cy - 9f * s), Offset(cx - (54f + gunLen * 0.6f) * s, cy + 2f * s), 6f * s)
    drawLine(hi, Offset(cx - 54f * s, cy - 9f * s), Offset(cx - (54f + gunLen * 0.6f) * s, cy + 2f * s), 2f * s)

    // Right arm: Pneumatic PILE SPIKE!
    val spikeLen = if (lo.secondaryWeaponId == "sc_pile_mk2") 64f else 48f
    drawRoundRect(trim, Offset(cx + 32f * s, cy - 18f * s), Size(22f * s, 18f * s), CornerRadius(2f, 2f))
    drawLine(hi, Offset(cx + 52f * s, cy - 9f * s), Offset(cx + (52f + spikeLen * 0.65f) * s, cy - 9f * s), 5f * s)
    drawCircle(AmberTelemetry, 3.5f * s, Offset(cx + 42f * s, cy - 9f * s))
}

private fun DrawScope.drawAssaultMech(
    cx: Float, cy: Float, s: Float,
    body: Color, trim: Color, dark: Color, hi: Color,
    lo: LoadoutConfig
) {
    // Heavy squared bipedal legs
    drawRoundRect(dark, Offset(cx - 38f * s, cy + 16f * s), Size(26f * s, 56f * s), CornerRadius(3f, 3f))
    drawRoundRect(body, Offset(cx - 35f * s, cy + 18f * s), Size(20f * s, 50f * s), CornerRadius(2f, 2f))
    drawRoundRect(dark, Offset(cx + 12f * s, cy + 16f * s), Size(26f * s, 56f * s), CornerRadius(3f, 3f))
    drawRoundRect(body, Offset(cx + 15f * s, cy + 18f * s), Size(20f * s, 50f * s), CornerRadius(2f, 2f))
    // Knee armor bricks
    drawRect(trim, Offset(cx - 36f * s, cy + 36f * s), Size(22f * s, 9f * s))
    drawRect(trim, Offset(cx + 14f * s, cy + 36f * s), Size(22f * s, 9f * s))
    // Heavy foot pads
    drawRoundRect(dark, Offset(cx - 44f * s, cy + 68f * s), Size(38f * s, 12f * s), CornerRadius(2f, 2f))
    drawRoundRect(dark, Offset(cx + 6f * s, cy + 68f * s), Size(38f * s, 12f * s), CornerRadius(2f, 2f))

    // Sloped boxy storm torso
    val torso = Path().apply {
        moveTo(cx - 42f * s, cy - 38f * s)
        lineTo(cx + 42f * s, cy - 38f * s)
        lineTo(cx + 48f * s, cy + 14f * s)
        lineTo(cx + 28f * s, cy + 26f * s)
        lineTo(cx - 28f * s, cy + 26f * s)
        lineTo(cx - 48f * s, cy + 14f * s)
        close()
    }
    drawPath(torso, body)
    drawPath(torso, hi, style = Stroke(2.2f * s))

    // Center sloped glacis plate
    drawRect(dark, Offset(cx - 24f * s, cy - 26f * s), Size(48f * s, 32f * s))
    drawRect(trim, Offset(cx - 22f * s, cy - 12f * s), Size(44f * s, 5f * s))
    // Armored slit visor
    drawRect(AmberTelemetry, Offset(cx - 14f * s, cy - 21f * s), Size(28f * s, 5f * s))

    // Shoulder Rocket Pod (left shoulder)
    drawRoundRect(dark, Offset(cx - 52f * s, cy - 64f * s), Size(30f * s, 26f * s), CornerRadius(2f, 2f))
    drawRect(trim, Offset(cx - 52f * s, cy - 64f * s), Size(30f * s, 5f * s))
    val tubeColor = if (lo.secondaryWeaponId == "as_thermobaric") Color(0xFFB84537) else AmberTelemetry
    for (r in 0..1) {
        for (c in 0..2) {
            drawCircle(tubeColor, 2.8f * s, Offset(cx - (45f - c * 8f) * s, cy - (52f - r * 8f) * s))
        }
    }

    // HEAVIEST POINT-DEFENSE AUTO-TURRET (right shoulder!)
    drawCircle(dark, 11f * s, Offset(cx + 34f * s, cy - 48f * s))
    drawCircle(PhosphorGreen, 4f * s, Offset(cx + 34f * s, cy - 48f * s))
    val barrels = lo.pdTurretTier.coerceIn(1, 3)
    for (b in 0 until barrels) {
        drawLine(hi, Offset(cx + 34f * s, cy - 52f * s), Offset(cx + (42f + b * 6f) * s, cy - 72f * s), 2.5f * s)
    }

    // Heavy autocannon arms
    drawRoundRect(dark, Offset(cx - 72f * s, cy - 24f * s), Size(22f * s, 32f * s), CornerRadius(2f, 2f))
    drawRoundRect(dark, Offset(cx + 50f * s, cy - 24f * s), Size(22f * s, 32f * s), CornerRadius(2f, 2f))
    val heavyBarrels = if (lo.primaryWeaponId == "as_heavy_slug") 1 else 3
    for (b in 0 until heavyBarrels) {
        drawLine(hi, Offset(cx + 61f * s, cy + (4f + b * 5f) * s), Offset(cx + 88f * s, cy + (12f + b * 4f) * s), 3.5f * s)
    }
}

private fun DrawScope.drawArtilleryMech(
    cx: Float, cy: Float, s: Float,
    body: Color, trim: Color, dark: Color, hi: Color,
    lo: LoadoutConfig
) {
    // Wide-stance QUAD siege legs
    val legs = listOf(-68f to 70f, -38f to 74f, 38f to 74f, 68f to 70f)
    legs.forEach { (lx, ly) ->
        val kneeX = lx * 0.85f
        val kneeY = 18f
        drawLine(dark, Offset(cx + lx * 0.35f * s, cy + 12f * s), Offset(cx + kneeX * s, cy + kneeY * s), 13f * s, StrokeCap.Round)
        drawLine(body, Offset(cx + lx * 0.35f * s, cy + 12f * s), Offset(cx + kneeX * s, cy + kneeY * s), 8f * s, StrokeCap.Round)
        drawLine(dark, Offset(cx + kneeX * s, cy + kneeY * s), Offset(cx + lx * s, cy + ly * s), 11f * s, StrokeCap.Round)
        drawLine(hi, Offset(cx + kneeX * s, cy + kneeY * s), Offset(cx + lx * s, cy + ly * s), 3f * s, StrokeCap.Round)
        drawRect(dark, Offset(cx + (lx - 11f) * s, cy + (ly - 4f) * s), Size(22f * s, 9f * s))
    }

    // Broad armored turret hull
    drawRoundRect(body, Offset(cx - 52f * s, cy - 22f * s), Size(104f * s, 40f * s), CornerRadius(4f, 4f))
    drawRoundRect(hi, Offset(cx - 52f * s, cy - 22f * s), Size(104f * s, 40f * s), CornerRadius(4f, 4f), style = Stroke(2f * s))
    drawRect(trim, Offset(cx - 46f * s, cy + 4f * s), Size(92f * s, 6f * s))

    // Mortar box rack
    drawRoundRect(dark, Offset(cx - 44f * s, cy - 50f * s), Size(34f * s, 26f * s), CornerRadius(2f, 2f))
    for (c in 0..2) {
        drawCircle(AmberTelemetry, 3.5f * s, Offset(cx - (37f - c * 10f) * s, cy - 38f * s))
    }

    // Colossal rifled siege cannon barrel!
    val barrelLen = if (lo.primaryWeaponId == "ar_155mm") 88f else 72f
    drawRoundRect(dark, Offset(cx - 10f * s, cy - 42f * s), Size(54f * s, 22f * s), CornerRadius(2f, 2f))
    drawLine(dark, Offset(cx + 38f * s, cy - 31f * s), Offset(cx + (38f + barrelLen * 0.72f) * s, cy - 64f * s), 13f * s)
    drawLine(hi, Offset(cx + 38f * s, cy - 31f * s), Offset(cx + (38f + barrelLen * 0.72f) * s, cy - 64f * s), 4f * s)
    // Muzzle brake
    drawRect(trim, Offset(cx + (32f + barrelLen * 0.70f) * s, cy - 71f * s), Size(13f * s, 13f * s))
}
