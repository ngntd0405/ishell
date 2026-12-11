package com.ngntd.standbydroid.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ngntd.standbydroid.core.battery.BatteryMonitor
import com.ngntd.standbydroid.core.orientation.OrientationMonitor
import com.ngntd.standbydroid.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val settingsRepository: SettingsRepository,
    batteryMonitor: BatteryMonitor,
    orientationMonitor: OrientationMonitor
) : ViewModel() {

    val uiState: StateFlow<MainUiState> = combine(
        settingsRepository.settings,
        batteryMonitor.observeBatteryState(),
        orientationMonitor.observeOrientation()
    ) { settings, batteryState, orientationState ->
        MainUiState(
            settings = settings,
            batteryState = batteryState,
            orientationState = orientationState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    fun setStandByEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setStandByEnabled(enabled) }
    }
}
