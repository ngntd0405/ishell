package com.ngntd.ishell.debug

import com.ngntd.ishell.LiveActivityRuntimeDiagnostics
import com.ngntd.liveactivity.core.LiveActivityManager
import com.ngntd.sharedruntime.liveactivity.LiveActivityRuntimeHost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SharedRuntimeUiSyncTest {
    @Test
    fun appSeededTimerAppearsInIslandAndStandBySurfaceState() {
        val manager = LiveActivityRuntimeHost.manager
        clearAllActivities(manager)

        DebugLiveActivitySeeder.seedDemoActivities(nowMillis = 1_000L)

        assertSame(manager, DebugLiveActivitySeeder.manager)

        val islandState = manager.observeForIsland().value
        val islandIds = listOfNotNull(
            islandState.primaryActivity?.id?.value,
            islandState.compact?.id?.value,
            islandState.expanded?.id?.value
        ) + islandState.secondaryActivities.map { it.id.value }
        val islandText = islandState.expanded?.primaryText
            ?: islandState.compact?.title
            ?: ""

        assertTrue(islandIds.contains(DEMO_ACTIVITY_ID))
        assertFalse(islandText.isBlank())

        val standByState = manager.observeForStandBy().value
        val standByCard = standByState.cards.single { it.id.value == DEMO_ACTIVITY_ID }

        assertFalse(standByCard.title.isBlank())
        assertFalse(standByCard.primaryText.isBlank())
        assertTrue(standByCard.progressFraction in 0f..1f)

        val diagnostics = LiveActivityRuntimeDiagnostics.snapshot(manager)

        assertEquals(1, diagnostics.activeActivityCount)
        assertEquals(DEMO_ACTIVITY_ID, diagnostics.firstActivityId)
        assertEquals("Focus timer", diagnostics.firstActivityTitle)
        assertTrue(diagnostics.islandHasActivity)
        assertTrue(diagnostics.standByHasCards)

        DebugLiveActivitySeeder.clearDemoActivities()

        val emptyDiagnostics = LiveActivityRuntimeDiagnostics.snapshot(manager)

        assertEquals(0, emptyDiagnostics.activeActivityCount)
        assertEquals(null, emptyDiagnostics.firstActivityId)
        assertEquals(null, emptyDiagnostics.firstActivityTitle)
        assertFalse(emptyDiagnostics.islandHasActivity)
        assertFalse(emptyDiagnostics.standByHasCards)
    }

    private fun clearAllActivities(manager: LiveActivityManager) {
        manager.observeAll().value
            .map { it.id }
            .forEach(manager::cancel)
    }

    private companion object {
        const val DEMO_ACTIVITY_ID = "ishell-demo-timer"
    }
}
