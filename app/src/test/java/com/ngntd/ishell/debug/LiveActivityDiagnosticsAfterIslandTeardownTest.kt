package com.ngntd.ishell.debug

import com.ngntd.dynamicisland.IslandController
import com.ngntd.ishell.LiveActivityRuntimeDiagnostics
import com.ngntd.sharedruntime.liveactivity.LiveActivityRuntimeHost
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveActivityDiagnosticsAfterIslandTeardownTest {
    @After
    fun tearDown() {
        DebugLiveActivitySeeder.clearDemoActivities()
        IslandController.destroy()
    }

    @Test
    fun diagnosticsStillSeeSeededActivityAfterIslandControllerDestroy() {
        DebugLiveActivitySeeder.clearDemoActivities()
        DebugLiveActivitySeeder.seedDemoActivities(nowMillis = 1_000L)

        IslandController.destroy()

        val diagnostics = LiveActivityRuntimeDiagnostics.snapshot(LiveActivityRuntimeHost.manager)

        assertEquals(1, diagnostics.activeActivityCount)
        assertEquals(DEMO_ACTIVITY_ID, diagnostics.firstActivityId)
        assertEquals("Focus timer", diagnostics.firstActivityTitle)
        assertTrue(diagnostics.islandHasActivity)
        assertTrue(diagnostics.standByHasCards)
    }

    private companion object {
        const val DEMO_ACTIVITY_ID = "ishell-demo-timer"
    }
}
