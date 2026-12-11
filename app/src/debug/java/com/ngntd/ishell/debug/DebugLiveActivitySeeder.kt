package com.ngntd.ishell.debug

import com.ngntd.liveactivity.core.LiveActivityManager
import com.ngntd.liveactivity.model.LiveActivity
import com.ngntd.liveactivity.model.LiveActivityAction
import com.ngntd.liveactivity.model.LiveActivityId
import com.ngntd.liveactivity.model.LiveActivityMetadata
import com.ngntd.liveactivity.model.LiveActivityPriority
import com.ngntd.liveactivity.model.LiveActivityProgress
import com.ngntd.liveactivity.model.LiveActivityStatus
import com.ngntd.liveactivity.model.LiveActivityType
import com.ngntd.sharedruntime.liveactivity.LiveActivityRuntimeHost

object DebugLiveActivitySeeder {
    val manager: LiveActivityManager
        get() = LiveActivityRuntimeHost.manager

    @JvmStatic
    fun seedDemoActivities() {
        seedDemoActivities(nowMillis = System.currentTimeMillis())
    }

    fun seedDemoActivities(nowMillis: Long) {
        clearDemoActivities()

        manager.start(
            LiveActivity(
                id = TIMER_ID,
                type = LiveActivityType.Timer,
                title = "Focus timer",
                subtitle = "Deep work session",
                status = LiveActivityStatus.Created,
                priority = LiveActivityPriority.High,
                createdAtMillis = nowMillis,
                updatedAtMillis = nowMillis,
                progress = LiveActivityProgress.Percent(0.42f),
                metadata = LiveActivityMetadata(
                    sourcePackage = "com.ngntd.ishell",
                    sourceName = "iShell",
                    iconKey = "timer"
                ),
                actions = setOf(
                    LiveActivityAction.Open,
                    LiveActivityAction.Pause,
                    LiveActivityAction.Cancel
                )
            )
        )
    }

    @JvmStatic
    fun clearDemoActivities() {
        demoIds.forEach(manager::cancel)
    }

    private val TIMER_ID = LiveActivityId("ishell-demo-timer")
    private val demoIds = listOf(TIMER_ID)
}
