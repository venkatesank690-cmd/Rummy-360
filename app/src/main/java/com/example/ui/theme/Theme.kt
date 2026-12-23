package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RummyColorScheme = darkColorScheme(
    primary = BrassGold,
    onPrimary = FeltVoid,
    primaryContainer = BrassGoldContainer,
    onPrimaryContainer = BrassGoldBright,
    secondary = FeltCenterGlow,
    onSecondary = IvoryText,
    secondaryContainer = SurfaceCardPanel,
    onSecondaryContainer = IvoryText,
    tertiary = StatusPure,
    onTertiary = FeltVoid,
    tertiaryContainer = StatusPureContainer,
    onTertiaryContainer = StatusPure,
    background = FeltDeep,
    onBackground = IvoryText,
    surface = SurfaceObsidian,
    onSurface = IvoryText,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = IvoryMuted,
    outline = SurfaceOutline,
    outlineVariant = SurfaceOutlineSubtle,
    error = StatusDanger,
    onError = IvoryText,
    errorContainer = StatusDangerContainer,
    onErrorContainer = StatusDanger
)

private val RummyShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun Rummy249Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RummyColorScheme,
        typography = RummyTypography,
        shapes = RummyShapes,
        content = content
    )
}

@Composable
fun MyApplicationTheme(content: @Composable () -> Unit) {
    Rummy249Theme(content = content)
}
