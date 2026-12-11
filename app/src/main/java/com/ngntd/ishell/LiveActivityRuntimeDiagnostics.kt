package com.ngntd.ishell

import com.ngntd.liveactivity.core.LiveActivityManager
import com.ngntd.sharedruntime.liveactivity.LiveActivityRuntimeHost

data class LiveActivityRuntimeDiagnosticsSnapshot(
    val activeActivityCount: Int,
    val firstActivityId: String?,
    val firstActivityTitle: String?,
    val islandHasActivity: Boolean,
    val standByHasCards: Boolean
)

object LiveActivityRuntimeDiagnostics {
    fun snapshot(
        manager: LiveActivityManager = LiveActivityRuntimeHost.manager
    ): LiveActivityRuntimeDiagnosticsSnapshot {
        val activities = manager.observeAll().value
        val firstActivity = activities.firstOrNull()
        val islandState = manager.observeForIsland().value
        val standByState = manager.observeForStandBy().value

        return LiveActivityRuntimeDiagnosticsSnapshot(
            activeActivityCount = activities.size,
            firstActivityId = firstActivity?.id?.value,
            firstActivityTitle = firstActivity?.title,
            islandHasActivity = islandState.primaryActivity != null ||
                islandState.compact != null ||
                islandState.expanded != null,
            standByHasCards = standByState.cards.isNotEmpty()
        )
    }
}
