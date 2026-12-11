package com.ngntd.dynamicisland

import com.ngntd.liveactivity.model.LiveActivityType as CoreLiveActivityType
import com.ngntd.liveactivity.surface.island.IslandLiveActivityState

object LiveActivityVisibilityPolicy {
    fun shouldShow(config: IslandConfig, activity: LiveActivity): Boolean {
        if (!config.enableLiveActivities) return false
        return when (activity.type) {
            LiveActivityType.MEDIA -> config.enableMediaLiveActivities
            LiveActivityType.PROGRESS -> config.enableProgressLiveActivities
            LiveActivityType.TIMER,
            LiveActivityType.RECORDING,
            LiveActivityType.CALL -> config.enableTimerRecordingLiveActivities
            LiveActivityType.CHARGING,
            LiveActivityType.GENERIC -> true
        }
    }

    fun shouldShow(config: IslandConfig, state: IslandLiveActivityState): Boolean {
        if (!config.enableLiveActivities) return false
        val type = state.primaryActivity?.type ?: return false
        return when (type) {
            CoreLiveActivityType.Music -> config.enableMediaLiveActivities
            CoreLiveActivityType.Download -> config.enableProgressLiveActivities
            CoreLiveActivityType.Timer -> config.enableTimerRecordingLiveActivities
            CoreLiveActivityType.Charging -> true
        }
    }
}
