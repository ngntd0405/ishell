package com.ngntd.standbydroid.presentation.main

import com.ngntd.standbydroid.core.battery.BatteryState
import com.ngntd.standbydroid.core.orientation.OrientationState
import com.ngntd.standbydroid.core.settings.StandBySettings

data class MainUiState(
    val settings: StandBySettings = StandBySettings(),
    val batteryState: BatteryState = BatteryState(),
    val orientationState: OrientationState = OrientationState()
) {
    val conditionsMet: Boolean = settings.standByEnabled && batteryState.isCharging && orientationState.isLandscape
}
