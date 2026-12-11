package com.ngntd.dynamicisland

import kotlin.math.ceil

internal object MediaArtworkSizing {
    const val MaxSurfaceSizeDp = 52f

    fun targetPixelSize(density: Float): Int {
        val safeDensity = density.takeIf { it.isFinite() && it > 0f } ?: 1f
        return ceil(MaxSurfaceSizeDp * safeDensity).toInt().coerceAtLeast(1)
    }
}
