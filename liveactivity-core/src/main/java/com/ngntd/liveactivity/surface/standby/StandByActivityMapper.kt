package com.ngntd.liveactivity.surface.standby

import com.ngntd.liveactivity.model.LiveActivity

class StandByActivityMapper {
    fun map(activities: List<LiveActivity>): StandByLiveActivityState {
        if (activities.isEmpty()) return StandByLiveActivityState.Empty

        val cards = activities.map { it.toCardState() }
        val focused = cards.firstOrNull()
        return StandByLiveActivityState(
            cards = cards,
            focusedActivity = focused,
            dashboard = StandByDashboardState(
                activeCount = cards.size,
                focusedId = focused?.id
            )
        )
    }

    private fun LiveActivity.toCardState(): StandByCardState =
        StandByCardState(
            id = id,
            type = type,
            title = title,
            subtitle = subtitle,
            progressFraction = progress.fraction,
            primaryText = title,
            secondaryText = subtitle,
            iconKey = metadata.iconKey,
            status = status,
            priority = priority
        )
}
