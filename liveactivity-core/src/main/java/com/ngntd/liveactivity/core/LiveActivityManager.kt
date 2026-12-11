package com.ngntd.liveactivity.core

import com.ngntd.liveactivity.model.LiveActivity
import com.ngntd.liveactivity.model.LiveActivityId
import com.ngntd.liveactivity.model.LiveActivityProgress
import com.ngntd.liveactivity.model.LiveActivityStatus
import com.ngntd.liveactivity.renderer.LiveActivitySurface
import com.ngntd.liveactivity.renderer.LiveActivitySurfaceState
import com.ngntd.liveactivity.surface.island.IslandActivityMapper
import com.ngntd.liveactivity.surface.island.IslandLiveActivityState
import com.ngntd.liveactivity.surface.standby.StandByActivityMapper
import com.ngntd.liveactivity.surface.standby.StandByLiveActivityState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LiveActivityUpdate(
    val title: String? = null,
    val subtitle: String? = null,
    val progress: LiveActivityProgress? = null,
    val expiresAtMillis: Long? = null
)

class LiveActivityManager(
    private val clock: LiveActivityClock = SystemLiveActivityClock,
    private val store: LiveActivityStore = LiveActivityStore(),
    private val priorityResolver: LiveActivityPriorityResolver = LiveActivityPriorityResolver(),
    private val islandMapper: IslandActivityMapper = IslandActivityMapper(),
    private val standByMapper: StandByActivityMapper = StandByActivityMapper()
) {
    private val allActivities = MutableStateFlow<List<LiveActivity>>(emptyList())
    private val islandState = MutableStateFlow(IslandLiveActivityState.Empty)
    private val standByState = MutableStateFlow(StandByLiveActivityState.Empty)
    private val genericSurfaceStates = LiveActivitySurface.entries.associateWith {
        MutableStateFlow(LiveActivitySurfaceState(surface = it))
    }
    private val activityFlows = mutableMapOf<LiveActivityId, MutableStateFlow<LiveActivity?>>()

    fun start(activity: LiveActivity) {
        val nowMillis = clock.nowMillis()
        val active = activity.copy(
            status = LiveActivityStatus.Active,
            updatedAtMillis = nowMillis
        )
        store.upsert(active)
        publish()
    }

    fun update(id: LiveActivityId, update: LiveActivityUpdate) {
        val current = store.get(id) ?: return
        store.upsert(
            current.copy(
                title = update.title ?: current.title,
                subtitle = update.subtitle ?: current.subtitle,
                progress = update.progress ?: current.progress,
                expiresAtMillis = update.expiresAtMillis ?: current.expiresAtMillis,
                updatedAtMillis = clock.nowMillis()
            )
        )
        publish()
    }

    fun pause(id: LiveActivityId) {
        setStatus(id, LiveActivityStatus.Paused)
    }

    fun resume(id: LiveActivityId) {
        setStatus(id, LiveActivityStatus.Active)
    }

    fun complete(id: LiveActivityId) {
        setStatus(id, LiveActivityStatus.Completed)
    }

    fun cancel(id: LiveActivityId) {
        store.remove(id)
        publish()
    }

    fun observeAll(): StateFlow<List<LiveActivity>> = allActivities.asStateFlow()

    fun observeById(id: LiveActivityId): StateFlow<LiveActivity?> =
        activityFlows.getOrPut(id) { MutableStateFlow(store.get(id)) }.asStateFlow()

    fun observeForIsland(): StateFlow<IslandLiveActivityState> = islandState.asStateFlow()

    fun observeForStandBy(): StateFlow<StandByLiveActivityState> = standByState.asStateFlow()

    fun observeForSurface(surface: LiveActivitySurface): StateFlow<LiveActivitySurfaceState> =
        genericSurfaceStates.getValue(surface).asStateFlow()

    private fun setStatus(id: LiveActivityId, status: LiveActivityStatus) {
        val current = store.get(id) ?: return
        store.upsert(
            current.copy(
                status = status,
                updatedAtMillis = clock.nowMillis()
            )
        )
        publish()
    }

    private fun publish() {
        val sorted = priorityResolver.sort(store.values(), clock.nowMillis())
        allActivities.value = sorted
        islandState.value = islandMapper.map(sorted)
        standByState.value = standByMapper.map(sorted)
        genericSurfaceStates.forEach { (surface, flow) ->
            flow.value = LiveActivitySurfaceState(
                surface = surface,
                primaryId = if (surface == LiveActivitySurface.DynamicIsland || surface == LiveActivitySurface.StandBy) {
                    sorted.firstOrNull()?.id
                } else {
                    null
                },
                activityIds = if (surface == LiveActivitySurface.DynamicIsland || surface == LiveActivitySurface.StandBy) {
                    sorted.map { it.id }
                } else {
                    emptyList()
                }
            )
        }
        activityFlows.forEach { (id, flow) ->
            flow.update { sorted.firstOrNull { it.id == id } }
        }
    }
}
