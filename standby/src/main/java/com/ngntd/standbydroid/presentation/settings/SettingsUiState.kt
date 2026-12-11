package com.ngntd.standbydroid.presentation.settings

import com.ngntd.standbydroid.core.settings.StandBySettings

data class SettingsUiState(
    val settings: StandBySettings = StandBySettings()
)
