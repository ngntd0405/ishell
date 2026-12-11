package com.ngntd.dynamicisland

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandMonitorActivationTest {
    @Test
    fun `maps optional monitors from feature config`() {
        val activation = IslandMonitorActivation.from(
            IslandConfig(
                showWiFi = false,
                showCharging = false,
                showLowBattery = false,
                showMagSafe = false,
                showBluetooth = false,
                showCalls = false,
                showFlashlight = false,
                showRecording = false
            )
        )

        assertFalse(activation.connectivity)
        assertFalse(activation.battery)
        assertFalse(activation.bluetooth)
        assertFalse(activation.phone)
        assertFalse(activation.torch)
        assertFalse(activation.recording)
    }

    @Test
    fun `battery monitor remains active for any battery surface`() {
        assertTrue(IslandMonitorActivation.from(IslandConfig(showCharging = true)).battery)
        assertTrue(
            IslandMonitorActivation.from(
                IslandConfig(showCharging = false, showLowBattery = true, showMagSafe = false)
            ).battery
        )
    }
}
