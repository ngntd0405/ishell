package com.ngntd.standbydroid.presentation.standby

import com.ngntd.standbydroid.core.battery.BatteryState
import com.ngntd.standbydroid.core.settings.StandBySettings
import com.ngntd.standbydroid.presentation.liveactivity.StandByLiveActivityCardUiState

data class StandByUiState(
    val timeText: String = "--:--",
    val secondsText: String = "--",
    val dateText: String = "Loading date",
    val batteryState: BatteryState = BatteryState(),
    val settings: StandBySettings = StandBySettings(),
    val liveActivityCards: List<StandByLiveActivityCardUiState> = emptyList(),
    val dashboard: StandByDashboardUiState = StandByDashboardUiState()
) {
    val modes: List<StandByMode> = if (liveActivityCards.isEmpty()) {
        listOf(StandByMode.Dashboard, StandByMode.Photos, StandByMode.Clock)
    } else {
        listOf(StandByMode.Dashboard, StandByMode.Photos, StandByMode.Clock, StandByMode.ActivityCards)
    }
}
