package com.ngntd.standbydroid.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val StandByColorScheme = darkColorScheme(
    primary = StandByColors.Accent,
    onPrimary = StandByColors.OledBlack,
    secondary = StandByColors.TextSecondary,
    onSecondary = StandByColors.OledBlack,
    background = StandByColors.OledBlack,
    onBackground = StandByColors.TextPrimary,
    surface = StandByColors.Surface,
    onSurface = StandByColors.TextPrimary,
    surfaceVariant = StandByColors.Card,
    onSurfaceVariant = StandByColors.TextSecondary,
    tertiary = StandByColors.ClockBlue
)

@Composable
fun StandByDroidTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StandByColorScheme,
        typography = StandByTypography,
        shapes = StandByShapes,
        content = content
    )
}
