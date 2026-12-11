package com.ngntd.dynamicisland

import kotlin.math.roundToInt

object IslandLayoutMetrics {
    private const val MIN_EXPANDED_MEDIA_WIDTH = 240
    private const val EXPANDED_MEDIA_SCREEN_RATIO = 0.884f
    private const val INCOMING_CALL_SCREEN_RATIO = 0.86f

    const val HIDDEN_CAMERA_DIAMETER_DP = 34
    const val INCOMING_CALL_HEIGHT_DP = 72

    fun expandedMediaWidthDp(configuredWidth: Int, screenWidth: Int): Int {
        val maxWidth = (screenWidth * EXPANDED_MEDIA_SCREEN_RATIO)
            .toInt()
            .coerceAtLeast(MIN_EXPANDED_MEDIA_WIDTH)
        return configuredWidth.coerceIn(MIN_EXPANDED_MEDIA_WIDTH, maxWidth)
    }

    fun expandedMediaHeightDp(expandedWidth: Int): Int =
        (expandedWidth * 0.5f)
            .roundToInt()
            .coerceIn(150, 172)

    fun incomingCallWidthDp(screenWidth: Int): Int =
        (screenWidth * INCOMING_CALL_SCREEN_RATIO)
            .roundToInt()
            .coerceIn(300, 340)

    fun idleWidthDp(configuredIdleWidth: Int, alwaysShowPill: Boolean): Int =
        if (alwaysShowPill) configuredIdleWidth else HIDDEN_CAMERA_DIAMETER_DP

    fun idleHeightDp(configuredHeight: Int, alwaysShowPill: Boolean): Int =
        if (alwaysShowPill) configuredHeight else HIDDEN_CAMERA_DIAMETER_DP
}
