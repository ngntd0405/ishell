package com.ngntd.sharedruntime.liveactivity

import com.ngntd.liveactivity.core.LiveActivityManager
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveActivityRuntimeHostTest {
    @Test
    fun hostCreatesAndExposesOneSharedManagerInstance() {
        val first = LiveActivityRuntimeHost.manager
        val second = LiveActivityRuntimeHost.manager

        assertSame(first, second)
        assertSame(first, LiveActivityRuntimeHost.managerFlow.value)
    }

    @Test
    fun installReplacesManagerForMigrationCompatibility() {
        val replacement = LiveActivityManager()

        LiveActivityRuntimeHost.install(replacement)

        assertSame(replacement, LiveActivityRuntimeHost.manager)
        assertSame(replacement, LiveActivityRuntimeHost.managerFlow.value)
        assertTrue(LiveActivityRuntimeHost.managerFlow.value is LiveActivityManager)
    }
}
