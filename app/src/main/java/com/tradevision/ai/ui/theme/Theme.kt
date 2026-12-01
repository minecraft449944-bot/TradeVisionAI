package com.tradevision.ai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ColorScheme = darkColorScheme(
    primary = TVColors.Accent,
    onPrimary = Color.White,
    secondary = TVColors.Purple,
    onSecondary = Color.White,
    tertiary = TVColors.Green,
    background = TVColors.Background,
    onBackground = TVColors.TextPrimary,
    surface = TVColors.Surface,
    onSurface = TVColors.TextPrimary,
    surfaceVariant = TVColors.SurfaceElevated,
    onSurfaceVariant = TVColors.TextSecondary,
    error = TVColors.Red,
    onError = Color.White,
    outline = TVColors.Border
)

@Composable
fun TradeVisionTheme(content: @Composable () -> Unit) {
    // The app is intentionally dark-only; system light mode never changes it.
    MaterialTheme(
        colorScheme = ColorScheme,
        typography = TVTypography,
        content = content
    )
}
