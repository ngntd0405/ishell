package com.ngntd.dynamicisland

import com.ngntd.liveactivity.core.LiveActivityManager
import com.ngntd.liveactivity.model.LiveActivity
import com.ngntd.liveactivity.model.LiveActivityId
import com.ngntd.liveactivity.model.LiveActivityPriority
import com.ngntd.liveactivity.model.LiveActivityProgress
import com.ngntd.liveactivity.model.LiveActivityStatus
import com.ngntd.liveactivity.model.LiveActivityType
import com.ngntd.sharedruntime.liveactivity.LiveActivityRuntimeHost
import org.junit.After
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandControllerSharedRuntimeTest {
    @After
    fun tearDown() {
        manager.cancel(M8_ACTIVITY_ID)
        IslandController.destroy()
    }

    @Test
    fun islandControllerUsesSharedRuntimeLiveActivityManager() {
        val managerField = IslandController::class.java.getDeclaredField("coreLiveActivityManager")
        managerField.isAccessible = true

        val controllerManager = managerField.get(IslandController) as LiveActivityManager

        assertSame(LiveActivityRuntimeHost.manager, controllerManager)
    }

    @Test
    fun destroyDoesNotClearSharedRuntimeLiveActivityManager() {
        manager.cancel(M8_ACTIVITY_ID)
        manager.start(m8TimerActivity())

        IslandController.destroy()

        val allActivities = manager.observeAll().value
        val islandActivityIds = manager.observeForIsland().value.run {
            listOfNotNull(
                primaryActivity?.id?.value,
                compact?.id?.value,
                expanded?.id?.value
            ) + secondaryActivities.map { it.id.value }
        }

        assertTrue(allActivities.any { it.id == M8_ACTIVITY_ID })
        assertTrue(islandActivityIds.contains(M8_ACTIVITY_ID.value))
    }

    private fun m8TimerActivity(): LiveActivity =
        LiveActivity(
            id = M8_ACTIVITY_ID,
            type = LiveActivityType.Timer,
            title = "M8 regression timer",
            subtitle = "Shared manager survives island teardown",
            status = LiveActivityStatus.Created,
            priority = LiveActivityPriority.High,
            createdAtMillis = 1_000L,
            updatedAtMillis = 1_000L,
            progress = LiveActivityProgress.Percent(0.5f)
        )

    private companion object {
        val manager: LiveActivityManager = LiveActivityRuntimeHost.manager
        val M8_ACTIVITY_ID = LiveActivityId("m8-island-teardown-timer")
    }
}
