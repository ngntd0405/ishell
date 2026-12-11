package com.ngntd.liveactivity.core

import com.ngntd.liveactivity.model.LiveActivity
import com.ngntd.liveactivity.model.LiveActivityId

class LiveActivityStore {
    private val activitiesById = linkedMapOf<LiveActivityId, LiveActivity>()

    fun upsert(activity: LiveActivity) {
        activitiesById[activity.id] = activity
    }

    fun get(id: LiveActivityId): LiveActivity? = activitiesById[id]

    fun remove(id: LiveActivityId) {
        activitiesById.remove(id)
    }

    fun values(): List<LiveActivity> = activitiesById.values.toList()
}
