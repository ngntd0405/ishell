package com.ngntd.liveactivity.surface.island

import com.ngntd.liveactivity.model.LiveActivity

class IslandActivityMapper {
    fun map(activities: List<LiveActivity>): IslandLiveActivityState {
        val primary = activities.firstOrNull() ?: return IslandLiveActivityState.Empty
        return IslandLiveActivityState(
            primaryActivity = IslandActivitySummary(
                id = primary.id,
                type = primary.type,
                status = primary.status
            ),
            compact = primary.toCompactState(),
            expanded = primary.toExpandedState(),
            secondaryActivities = activities.drop(1).take(1).map { it.toCompactState() }
        )
    }

    private fun LiveActivity.toCompactState(): IslandCompactState =
        IslandCompactState(
            id = id,
            type = type,
            title = title,
            subtitle = subtitle,
            progressFraction = progress.fraction,
            iconKey = metadata.iconKey
        )

    private fun LiveActivity.toExpandedState(): IslandExpandedState =
        IslandExpandedState(
            id = id,
            type = type,
            title = title,
            subtitle = subtitle,
            progressFraction = progress.fraction,
            primaryText = title,
            secondaryText = subtitle,
            iconKey = metadata.iconKey
        )
}
