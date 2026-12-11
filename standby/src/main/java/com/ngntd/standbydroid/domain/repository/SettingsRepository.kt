package com.ngntd.standbydroid.domain.repository

import com.ngntd.standbydroid.core.settings.StandBySettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<StandBySettings>

    suspend fun setStandByEnabled(enabled: Boolean)
    suspend fun setDimVisual(enabled: Boolean)
    suspend fun setNightModeVisual(enabled: Boolean)
    suspend fun setKeepScreenAwake(enabled: Boolean)
}
