package com.ngntd.standbydroid.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.ngntd.standbydroid.core.settings.StandBySettings
import com.ngntd.standbydroid.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.standBySettingsDataStore by preferencesDataStore(name = "standby_settings")

class SettingsDataStore(
    private val context: Context
) : SettingsRepository {

    private object Keys {
        val StandByEnabled = booleanPreferencesKey("standby_enabled")
        val DimVisual = booleanPreferencesKey("dim_visual")
        val NightModeVisual = booleanPreferencesKey("night_mode_visual")
        val KeepScreenAwake = booleanPreferencesKey("keep_screen_awake")
    }

    override val settings: Flow<StandBySettings> = context.standBySettingsDataStore.data.map { prefs ->
        StandBySettings(
            standByEnabled = prefs[Keys.StandByEnabled] ?: true,
            dimVisual = prefs[Keys.DimVisual] ?: false,
            nightModeVisual = prefs[Keys.NightModeVisual] ?: false,
            keepScreenAwake = prefs[Keys.KeepScreenAwake] ?: true
        )
    }

    override suspend fun setStandByEnabled(enabled: Boolean) {
        context.standBySettingsDataStore.edit { prefs -> prefs[Keys.StandByEnabled] = enabled }
    }

    override suspend fun setDimVisual(enabled: Boolean) {
        context.standBySettingsDataStore.edit { prefs -> prefs[Keys.DimVisual] = enabled }
    }

    override suspend fun setNightModeVisual(enabled: Boolean) {
        context.standBySettingsDataStore.edit { prefs -> prefs[Keys.NightModeVisual] = enabled }
    }

    override suspend fun setKeepScreenAwake(enabled: Boolean) {
        context.standBySettingsDataStore.edit { prefs -> prefs[Keys.KeepScreenAwake] = enabled }
    }
}
