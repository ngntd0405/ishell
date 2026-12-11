package com.ngntd.liveactivity.core

import com.ngntd.liveactivity.model.LiveActivity
import com.ngntd.liveactivity.model.LiveActivityType

class LiveActivityPriorityResolver {
    fun sort(activities: List<LiveActivity>, nowMillis: Long): List<LiveActivity> =
        activities
            .filterNot { it.isExpired(nowMillis) }
            .sortedWith(
                compareByDescending<LiveActivity> { typeRank(it.type) }
                    .thenByDescending { it.priority.rank }
                    .thenByDescending { it.updatedAtMillis }
            )

    private fun typeRank(type: LiveActivityType): Int = when (type) {
        LiveActivityType.Timer -> 40
        LiveActivityType.Music -> 30
        LiveActivityType.Charging -> 20
        LiveActivityType.Download -> 10
    }
}
