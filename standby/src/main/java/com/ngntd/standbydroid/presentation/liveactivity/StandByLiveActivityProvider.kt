package com.ngntd.standbydroid.presentation.liveactivity

import kotlinx.coroutines.flow.StateFlow

interface StandByLiveActivityProvider {
    val state: StateFlow<StandByLiveActivityUiState>
}
