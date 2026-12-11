package com.ngntd.dynamicisland.ui.theme

import androidx.compose.material3.Typography as MaterialTypography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily

val IslandFontFamily: FontFamily = FontFamily.SansSerif

private val BaseTypography = MaterialTypography()

private fun TextStyle.withIslandFont(): TextStyle =
    copy(fontFamily = IslandFontFamily)

val Typography = MaterialTypography(
    displayLarge = BaseTypography.displayLarge.withIslandFont(),
    displayMedium = BaseTypography.displayMedium.withIslandFont(),
    displaySmall = BaseTypography.displaySmall.withIslandFont(),
    headlineLarge = BaseTypography.headlineLarge.withIslandFont(),
    headlineMedium = BaseTypography.headlineMedium.withIslandFont(),
    headlineSmall = BaseTypography.headlineSmall.withIslandFont(),
    titleLarge = BaseTypography.titleLarge.withIslandFont(),
    titleMedium = BaseTypography.titleMedium.withIslandFont(),
    titleSmall = BaseTypography.titleSmall.withIslandFont(),
    bodyLarge = BaseTypography.bodyLarge.withIslandFont(),
    bodyMedium = BaseTypography.bodyMedium.withIslandFont(),
    bodySmall = BaseTypography.bodySmall.withIslandFont(),
    labelLarge = BaseTypography.labelLarge.withIslandFont(),
    labelMedium = BaseTypography.labelMedium.withIslandFont(),
    labelSmall = BaseTypography.labelSmall.withIslandFont()
)
