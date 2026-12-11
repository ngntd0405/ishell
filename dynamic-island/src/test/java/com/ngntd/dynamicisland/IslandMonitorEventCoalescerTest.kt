package com.ngntd.dynamicisland

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandMonitorEventCoalescerTest {
    @Test
    fun `suppresses duplicate monitor event inside coalesce window`() {
        val coalescer = IslandMonitorEventCoalescer(windowMs = 80L)
        val event = IslandEvent.OnBluetoothUpdate("Buds", 90)

        assertTrue(coalescer.shouldDispatch(event, nowMs = 1_000L))
        assertFalse(coalescer.shouldDispatch(event, nowMs = 1_040L))
    }

    @Test
    fun `allows same monitor event after coalesce window`() {
        val coalescer = IslandMonitorEventCoalescer(windowMs = 80L)
        val event = IslandEvent.OnWifiConnected("Home")

        assertTrue(coalescer.shouldDispatch(event, nowMs = 1_000L))
        assertTrue(coalescer.shouldDispatch(event, nowMs = 1_081L))
    }

    @Test
    fun `allows changed event payload inside coalesce window`() {
        val coalescer = IslandMonitorEventCoalescer(windowMs = 80L)

        assertTrue(coalescer.shouldDispatch(IslandEvent.OnVolumeChanged(4, 15), nowMs = 1_000L))
        assertTrue(coalescer.shouldDispatch(IslandEvent.OnVolumeChanged(5, 15), nowMs = 1_020L))
    }
}
