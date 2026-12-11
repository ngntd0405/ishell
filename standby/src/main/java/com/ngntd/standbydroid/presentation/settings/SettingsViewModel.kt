package com.ngntd.standbydroid.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ngntd.standbydroid.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = settingsRepository.settings
        .map { SettingsUiState(settings = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState()
        )

    fun setStandByEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setStandByEnabled(enabled) }
    }

    fun setDimVisual(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDimVisual(enabled) }
    }

    fun setNightModeVisual(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setNightModeVisual(enabled) }
    }

    fun setKeepScreenAwake(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setKeepScreenAwake(enabled) }
    }
}
