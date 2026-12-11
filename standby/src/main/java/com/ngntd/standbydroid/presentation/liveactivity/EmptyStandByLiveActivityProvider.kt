package com.ngntd.standbydroid.presentation.liveactivity

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class EmptyStandByLiveActivityProvider : StandByLiveActivityProvider {
    override val state: StateFlow<StandByLiveActivityUiState> = MutableStateFlow(StandByLiveActivityUiState())
}
