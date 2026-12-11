package com.ngntd.liveactivity.surface.island

import com.ngntd.liveactivity.model.LiveActivityId
import com.ngntd.liveactivity.model.LiveActivityStatus
import com.ngntd.liveactivity.model.LiveActivityType

data class IslandLiveActivityState(
    val primaryActivity: IslandActivitySummary?,
    val compact: IslandCompactState?,
    val expanded: IslandExpandedState?,
    val secondaryActivities: List<IslandCompactState>
) {
    companion object {
        val Empty = IslandLiveActivityState(
            primaryActivity = null,
            compact = null,
            expanded = null,
            secondaryActivities = emptyList()
        )
    }
}

data class IslandActivitySummary(
    val id: LiveActivityId,
    val type: LiveActivityType,
    val status: LiveActivityStatus
)

data class IslandCompactState(
    val id: LiveActivityId,
    val type: LiveActivityType,
    val title: String,
    val subtitle: String,
    val progressFraction: Float,
    val iconKey: String?
)

data class IslandExpandedState(
    val id: LiveActivityId,
    val type: LiveActivityType,
    val title: String,
    val subtitle: String,
    val progressFraction: Float,
    val primaryText: String,
    val secondaryText: String,
    val iconKey: String?
)
