package com.ngntd.ishell.debug

import com.ngntd.sharedruntime.liveactivity.LiveActivityRuntimeHost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSharedRuntimeSmokeTest {
    @Test
    fun debugSeederUsesSharedManagerAndPublishesIslandAndStandByState() {
        val sharedManager = LiveActivityRuntimeHost.manager

        DebugLiveActivitySeeder.clearDemoActivities()
        assertSame(sharedManager, DebugLiveActivitySeeder.manager)

        DebugLiveActivitySeeder.seedDemoActivities(nowMillis = 1_000L)

        assertTrue(sharedManager.observeAll().value.isNotEmpty())
        assertNotNull(sharedManager.observeForIsland().value.primaryActivity)
        assertTrue(sharedManager.observeForStandBy().value.cards.isNotEmpty())

        DebugLiveActivitySeeder.clearDemoActivities()
        assertEquals(emptyList<Any>(), sharedManager.observeAll().value)
    }
}
