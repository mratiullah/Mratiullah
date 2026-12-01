package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val YesminDarkColorScheme = darkColorScheme(
    primary = CyanGlow,
    onPrimary = ObsidianBg,
    primaryContainer = CyanMuted,
    onPrimaryContainer = TextPrimary,
    secondary = RoseWarm,
    onSecondary = ObsidianBg,
    secondaryContainer = RoseDeep,
    onSecondaryContainer = TextPrimary,
    tertiary = AmberGold,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = DeepSlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedCardSurface,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    error = RoseDeep,
    onError = TextPrimary
)

private val YesminShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun YesminTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = YesminDarkColorScheme,
        typography = YesminTypography,
        shapes = YesminShapes,
        content = content
    )
}
