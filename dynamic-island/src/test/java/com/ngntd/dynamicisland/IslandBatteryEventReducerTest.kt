package com.ngntd.dynamicisland

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandBatteryEventReducerTest {
    @Test
    fun `emits charging only when plugged state changes`() {
        val (state, events) = IslandBatteryEventReducer.reduce(
            IslandBatterySnapshot(percent = 82, isPlugged = true, isFull = false),
            IslandBatteryMonitorState()
        )

        assertEquals(IslandBatteryMonitorState(lastSentPlugged = true), state)
        assertEquals(listOf(IslandEvent.OnCharging(percent = 82, isFull = false)), events)

        val (_, repeatedEvents) = IslandBatteryEventReducer.reduce(
            IslandBatterySnapshot(percent = 83, isPlugged = true, isFull = false),
            state
        )

        assertTrue(repeatedEvents.isEmpty())
    }

    @Test
    fun `emits unplugged when charger is removed`() {
        val (_, events) = IslandBatteryEventReducer.reduce(
            IslandBatterySnapshot(percent = 77, isPlugged = false, isFull = false),
            IslandBatteryMonitorState(lastSentPlugged = true)
        )

        assertEquals(listOf(IslandEvent.OnUnplugged(percent = 77)), events)
    }

    @Test
    fun `emits low battery once per threshold while unplugged`() {
        val (state, events) = IslandBatteryEventReducer.reduce(
            IslandBatterySnapshot(percent = 20, isPlugged = false, isFull = false),
            IslandBatteryMonitorState()
        )

        assertEquals(listOf(IslandEvent.OnLowBattery(percent = 20)), events)

        val (_, repeatedEvents) = IslandBatteryEventReducer.reduce(
            IslandBatterySnapshot(percent = 20, isPlugged = false, isFull = false),
            state
        )

        assertTrue(repeatedEvents.isEmpty())
    }

    @Test
    fun `resets low battery threshold after plugging in`() {
        val (state, _) = IslandBatteryEventReducer.reduce(
            IslandBatterySnapshot(percent = 50, isPlugged = true, isFull = false),
            IslandBatteryMonitorState(lastLowBatteryAlertPercent = 20)
        )

        assertEquals(-1, state.lastLowBatteryAlertPercent)
    }
}
