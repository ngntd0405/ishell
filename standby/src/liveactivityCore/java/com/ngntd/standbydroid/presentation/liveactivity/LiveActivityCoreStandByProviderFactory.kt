package com.ngntd.standbydroid.presentation.liveactivity

import kotlinx.coroutines.CoroutineScope

/**
 * Factory loaded reflectively from main source so the standalone app remains
 * buildable when :liveactivity-core is not present.
 *
 * When this class exists, :liveactivity-core is present. Return the real core
 * provider backed by LiveActivityRuntimeHost.managerFlow. The provider emits
 * empty state if no shared manager is available yet; falling back to debug data
 * here would mask integration-order bugs in the iShell merge.
 */
class LiveActivityCoreStandByProviderFactory {
    fun create(coroutineScope: CoroutineScope): StandByLiveActivityProvider {
        return LiveActivityCoreStandByProvider(coroutineScope = coroutineScope)
    }
}
