package com.ngntd.liveactivity.surface.standby

import com.ngntd.liveactivity.model.LiveActivityId
import com.ngntd.liveactivity.model.LiveActivityPriority
import com.ngntd.liveactivity.model.LiveActivityStatus
import com.ngntd.liveactivity.model.LiveActivityType

data class StandByLiveActivityState(
    val cards: List<StandByCardState>,
    val focusedActivity: StandByCardState?,
    val dashboard: StandByDashboardState
) {
    companion object {
        val Empty = StandByLiveActivityState(
            cards = emptyList(),
            focusedActivity = null,
            dashboard = StandByDashboardState(activeCount = 0, focusedId = null)
        )
    }
}

data class StandByCardState(
    val id: LiveActivityId,
    val type: LiveActivityType,
    val title: String,
    val subtitle: String,
    val progressFraction: Float,
    val primaryText: String,
    val secondaryText: String,
    val iconKey: String?,
    val status: LiveActivityStatus,
    val priority: LiveActivityPriority
)

data class StandByDashboardState(
    val activeCount: Int,
    val focusedId: LiveActivityId?
)
