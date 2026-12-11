package com.ngntd.dynamicisland

import org.junit.Assert.assertEquals
import org.junit.Test

class IslandDisplayImpactPolicyTest {
    @Test
    fun `skips reducer for commands that await framework callbacks`() {
        assertEquals(DisplayImpact.None, IslandDisplayImpactPolicy.forEvent(IslandEvent.TogglePlayPause))
        assertEquals(DisplayImpact.None, IslandDisplayImpactPolicy.forEvent(IslandEvent.SkipNext))
        assertEquals(DisplayImpact.None, IslandDisplayImpactPolicy.forEvent(IslandEvent.OnCallEnded))
    }

    @Test
    fun `keeps reducer for optimistic seek and state mutations`() {
        assertEquals(DisplayImpact.StateChanged, IslandDisplayImpactPolicy.forEvent(IslandEvent.SeekTo(30_000L)))
        assertEquals(
            DisplayImpact.StateChanged,
            IslandDisplayImpactPolicy.forEvent(IslandEvent.OnVolumeChanged(level = 5, max = 15))
        )
    }
}
