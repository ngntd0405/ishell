package com.ngntd.dynamicisland

import org.junit.Assert.assertEquals
import org.junit.Test

class MediaArtworkSizingTest {
    @Test
    fun `uses largest media surface at current density`() {
        assertEquals(52, MediaArtworkSizing.targetPixelSize(1f))
        assertEquals(104, MediaArtworkSizing.targetPixelSize(2f))
        assertEquals(143, MediaArtworkSizing.targetPixelSize(2.75f))
    }

    @Test
    fun `rounds fractional pixels up to avoid undersizing artwork`() {
        assertEquals(137, MediaArtworkSizing.targetPixelSize(2.625f))
    }

    @Test
    fun `falls back to baseline density for invalid values`() {
        assertEquals(52, MediaArtworkSizing.targetPixelSize(0f))
        assertEquals(52, MediaArtworkSizing.targetPixelSize(Float.NaN))
    }
}
