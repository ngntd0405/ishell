package com.ngntd.dynamicisland

class LiveActivityStore {
    private val activitiesById = linkedMapOf<String, LiveActivity>()

    fun upsert(activity: LiveActivity) {
        activitiesById[activity.id] = activity
    }

    fun remove(id: String) {
        activitiesById.remove(id)
    }

    fun get(id: String): LiveActivity? = activitiesById[id]

    fun clear() {
        activitiesById.clear()
    }

    fun activeAt(nowMs: Long): List<LiveActivity> =
        activitiesById.values.filterNot { it.isExpired(nowMs) }

    fun bestAt(nowMs: Long): LiveActivity? =
        LiveActivityPolicy.bestOf(activeAt(nowMs), nowMs)
}

object LiveActivityPolicy {
    fun bestOf(activities: List<LiveActivity>, nowMs: Long): LiveActivity? =
        activities
            .asSequence()
            .filterNot { it.isExpired(nowMs) }
            .maxWithOrNull(compareBy<LiveActivity> { priorityRank(it) }.thenBy { it.updatedAtMs })

    private fun priorityRank(activity: LiveActivity): Int {
        if (activity.isImportant) return 10
        return when (activity.type) {
            LiveActivityType.CALL -> 9
            LiveActivityType.RECORDING -> 8
            LiveActivityType.TIMER -> 7
            LiveActivityType.MEDIA -> 6
            LiveActivityType.PROGRESS -> 5
            LiveActivityType.CHARGING -> 4
            LiveActivityType.GENERIC -> 3
        }
    }
}
