package com.ngntd.standbydroid.presentation.liveactivity

import android.util.Log
import com.ngntd.liveactivity.core.LiveActivityManager
import com.ngntd.sharedruntime.liveactivity.LiveActivityRuntimeHost
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * StandBy UI host provider backed by the shared :liveactivity-core manager.
 *
 * It observes LiveActivityManager.observeForStandBy() and maps only the surface
 * state needed by StandBy UI. It does not create timers, media state, charging
 * state, downloads, stores, or controllers.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LiveActivityCoreStandByProvider(
    coroutineScope: CoroutineScope,
    managerFlow: StateFlow<LiveActivityManager?> = LiveActivityRuntimeHost.managerFlow,
    mapper: LiveActivityCoreStandByUiMapper = LiveActivityCoreStandByUiMapper()
) : StandByLiveActivityProvider {

    override val state: StateFlow<StandByLiveActivityUiState> = managerFlow
        .flatMapLatest { manager ->
            if (manager == null) {
                Log.w(TAG, "LiveActivityCore manager is not installed; StandBy is showing empty activity state.")
                flowOf(StandByLiveActivityUiState())
            } else {
                manager.observeForStandBy().map(mapper::map)
            }
        }
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StandByLiveActivityUiState()
        )

    private companion object {
        const val TAG = "LiveActivityCoreBridge"
    }
}
