package com.ngntd.sharedruntime.liveactivity

import com.ngntd.liveactivity.core.LiveActivityManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object LiveActivityRuntimeHost {
    private val mutableManagerFlow = MutableStateFlow<LiveActivityManager?>(LiveActivityManager())

    val manager: LiveActivityManager
        get() = requireNotNull(mutableManagerFlow.value) {
            "LiveActivityRuntimeHost.manager has not been installed."
        }

    val managerFlow: StateFlow<LiveActivityManager?> = mutableManagerFlow.asStateFlow()

    fun install(manager: LiveActivityManager) {
        mutableManagerFlow.value = manager
    }
}
