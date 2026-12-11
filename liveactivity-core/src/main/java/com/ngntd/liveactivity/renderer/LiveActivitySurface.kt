package com.ngntd.liveactivity.renderer

import com.ngntd.liveactivity.model.LiveActivityId

enum class LiveActivitySurface {
    DynamicIsland,
    StandBy,
    Notification,
    Widget,
    LockScreen
}

data class LiveActivitySurfaceState(
    val surface: LiveActivitySurface,
    val primaryId: LiveActivityId? = null,
    val activityIds: List<LiveActivityId> = emptyList()
)
