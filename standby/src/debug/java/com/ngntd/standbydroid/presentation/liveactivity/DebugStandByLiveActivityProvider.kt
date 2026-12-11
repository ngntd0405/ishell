package com.ngntd.standbydroid.presentation.liveactivity

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Debug-only provider for local UI testing. This file lives in src/debug, so it
 * is not packaged into release builds.
 */
class DebugStandByLiveActivityProvider : StandByLiveActivityProvider {
    override val state: StateFlow<StandByLiveActivityUiState> = MutableStateFlow(
        StandByLiveActivityUiState(
            cards = listOf(
                StandByLiveActivityCardUiState(
                    id = "debug-timer-focus",
                    type = StandByLiveActivityCardType.Timer,
                    title = "Focus timer",
                    subtitle = "Deep work session",
                    primaryText = "18:42",
                    secondaryText = "42% complete",
                    progress = 0.42f,
                    iconKey = "timer",
                    status = StandByLiveActivityCardStatus.Active,
                    priority = StandByLiveActivityCardPriority.High
                ),
                StandByLiveActivityCardUiState(
                    id = "debug-download-map-pack",
                    type = StandByLiveActivityCardType.Download,
                    title = "Offline pack",
                    subtitle = "Map assets",
                    primaryText = "72 MB",
                    secondaryText = "Waiting on Wi-Fi",
                    progress = 0.18f,
                    iconKey = "download",
                    status = StandByLiveActivityCardStatus.Paused,
                    priority = StandByLiveActivityCardPriority.Normal
                )
            )
        )
    )
}
