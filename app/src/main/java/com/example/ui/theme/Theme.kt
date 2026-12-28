package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FaultlineColorScheme = darkColorScheme(
    primary = AmberTelemetry,
    onPrimary = VoidCoal,
    primaryContainer = AmberTint,
    onPrimaryContainer = AmberTelemetry,
    secondary = PhosphorGreen,
    onSecondary = VoidCoal,
    secondaryContainer = PhosphorTint,
    onSecondaryContainer = PhosphorGreen,
    tertiary = RustedSteel,
    onTertiary = StencilCream,
    tertiaryContainer = RustDark,
    onTertiaryContainer = StencilCream,
    background = BunkerObsidian,
    onBackground = StencilCream,
    surface = OliveDrabDeep,
    onSurface = StencilCream,
    surfaceVariant = OliveDrab,
    onSurfaceVariant = StencilMuted,
    surfaceContainerLowest = VoidCoal,
    surfaceContainerLow = BunkerObsidian,
    surfaceContainer = OliveDrabDeep,
    surfaceContainerHigh = OliveDrab,
    surfaceContainerHighest = OliveDrabElevated,
    outline = SteelBorder,
    outlineVariant = OliveRim,
    error = HazardRed,
    onError = StencilCream,
    errorContainer = HazardRedDark,
    onErrorContainer = HazardRed
)

val FaultlineShapes = Shapes(
    extraSmall = RoundedCornerShape(1.dp),
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(3.dp),
    large = RoundedCornerShape(4.dp),
    extraLarge = RoundedCornerShape(6.dp)
)

@Composable
fun FaultlineTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FaultlineColorScheme,
        typography = FaultlineTypography,
        shapes = FaultlineShapes,
        content = content
    )
}
