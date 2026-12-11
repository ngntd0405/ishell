package com.ngntd.dynamicisland

import android.content.SharedPreferences

data class IslandUserPreferences(
    val targetFps: Int = 60,
    val isDarkMode: Boolean = true,
    val showMagSafe: Boolean = true,
    val showBluetooth: Boolean = true,
    val showNotifications: Boolean = true,
    val showCalls: Boolean = true,
    val showCharging: Boolean = true,
    val showWiFi: Boolean = true,
    val filterApps: Boolean = false,
    val allowedApps: Set<String> = emptySet(),
    val showRecording: Boolean = true,
    val showLowBattery: Boolean = true,
    val showSoundMode: Boolean = true,
    val showFlashlight: Boolean = true,
    val autoHide: Boolean = true,
    val enableDualIsland: Boolean = true,
    val enableAdvancedDualCombos: Boolean = false,
    val enableLiveActivities: Boolean = true,
    val enableMediaLiveActivities: Boolean = true,
    val enableProgressLiveActivities: Boolean = true,
    val enableTimerRecordingLiveActivities: Boolean = true,
    val alwaysShowPill: Boolean = true,
    val showPerformanceOverlay: Boolean = false
)

interface PreferenceReader {
    fun getInt(key: String, defaultValue: Int): Int
    fun getBoolean(key: String, defaultValue: Boolean): Boolean
    fun getStringSet(key: String, defaultValue: Set<String>): Set<String>
}

interface PreferenceWriter {
    fun putInt(key: String, value: Int)
    fun putBoolean(key: String, value: Boolean)
    fun putStringSet(key: String, value: Set<String>)
}

class SharedPreferencesReader(
    private val preferences: SharedPreferences
) : PreferenceReader {
    override fun getInt(key: String, defaultValue: Int): Int =
        preferences.getInt(key, defaultValue)

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        preferences.getBoolean(key, defaultValue)

    override fun getStringSet(key: String, defaultValue: Set<String>): Set<String> =
        preferences.getStringSet(key, defaultValue) ?: defaultValue
}

class SharedPreferencesWriter(
    private val editor: SharedPreferences.Editor
) : PreferenceWriter {
    override fun putInt(key: String, value: Int) {
        editor.putInt(key, value)
    }

    override fun putBoolean(key: String, value: Boolean) {
        editor.putBoolean(key, value)
    }

    override fun putStringSet(key: String, value: Set<String>) {
        editor.putStringSet(key, value)
    }
}

object IslandPreferenceStore {
    fun read(reader: PreferenceReader): IslandUserPreferences =
        IslandUserPreferences(
            targetFps = reader.getInt("fps", 60),
            isDarkMode = reader.getBoolean("dark_mode", true),
            showMagSafe = reader.getBoolean("f_magsafe", true),
            showBluetooth = reader.getBoolean("f_blue", true),
            showNotifications = reader.getBoolean("f_notif", true),
            showCalls = reader.getBoolean("f_call", true),
            showCharging = reader.getBoolean("f_char", true),
            showWiFi = reader.getBoolean("f_wifi", true),
            filterApps = reader.getBoolean("filter_apps", false),
            allowedApps = reader.getStringSet("allowed_apps", emptySet()),
            showRecording = reader.getBoolean("f_rec", true),
            showLowBattery = reader.getBoolean("f_low_bat", true),
            showSoundMode = reader.getBoolean("f_sound", true),
            showFlashlight = reader.getBoolean("f_flash", true),
            autoHide = reader.getBoolean("f_auto_hide", true),
            enableDualIsland = reader.getBoolean("f_dual", true),
            enableAdvancedDualCombos = reader.getBoolean("f_dual_adv", false),
            enableLiveActivities = reader.getBoolean("f_live", true),
            enableMediaLiveActivities = reader.getBoolean("f_live_media", true),
            enableProgressLiveActivities = reader.getBoolean("f_live_progress", true),
            enableTimerRecordingLiveActivities = reader.getBoolean("f_live_timer_recording", true),
            alwaysShowPill = reader.getBoolean("f_always_show", true),
            showPerformanceOverlay = reader.getBoolean("dev_perf_overlay", false)
        )

    fun write(writer: PreferenceWriter, preferences: IslandUserPreferences) {
        writer.putInt("fps", preferences.targetFps)
        writer.putBoolean("dark_mode", preferences.isDarkMode)
        writer.putBoolean("f_magsafe", preferences.showMagSafe)
        writer.putBoolean("f_blue", preferences.showBluetooth)
        writer.putBoolean("f_notif", preferences.showNotifications)
        writer.putBoolean("f_call", preferences.showCalls)
        writer.putBoolean("f_char", preferences.showCharging)
        writer.putBoolean("f_wifi", preferences.showWiFi)
        writer.putBoolean("filter_apps", preferences.filterApps)
        writer.putStringSet("allowed_apps", preferences.allowedApps)
        writer.putBoolean("f_rec", preferences.showRecording)
        writer.putBoolean("f_low_bat", preferences.showLowBattery)
        writer.putBoolean("f_sound", preferences.showSoundMode)
        writer.putBoolean("f_flash", preferences.showFlashlight)
        writer.putBoolean("f_auto_hide", preferences.autoHide)
        writer.putBoolean("f_dual", preferences.enableDualIsland)
        writer.putBoolean("f_dual_adv", preferences.enableAdvancedDualCombos)
        writer.putBoolean("f_live", preferences.enableLiveActivities)
        writer.putBoolean("f_live_media", preferences.enableMediaLiveActivities)
        writer.putBoolean("f_live_progress", preferences.enableProgressLiveActivities)
        writer.putBoolean("f_live_timer_recording", preferences.enableTimerRecordingLiveActivities)
        writer.putBoolean("f_always_show", preferences.alwaysShowPill)
        writer.putBoolean("dev_perf_overlay", preferences.showPerformanceOverlay)
    }

    fun applyToConfig(config: IslandConfig, preferences: IslandUserPreferences): IslandConfig =
        config.copy(
            targetFps = preferences.targetFps,
            isDarkMode = preferences.isDarkMode,
            showMagSafe = preferences.showMagSafe,
            showBluetooth = preferences.showBluetooth,
            showNotifications = preferences.showNotifications,
            showCalls = preferences.showCalls,
            showCharging = preferences.showCharging,
            showWiFi = preferences.showWiFi,
            filterApps = preferences.filterApps,
            allowedApps = preferences.allowedApps,
            showRecording = preferences.showRecording,
            showLowBattery = preferences.showLowBattery,
            showSoundMode = preferences.showSoundMode,
            showFlashlight = preferences.showFlashlight,
            autoHide = preferences.autoHide,
            enableDualIsland = preferences.enableDualIsland,
            enableAdvancedDualCombos = preferences.enableAdvancedDualCombos,
            enableLiveActivities = preferences.enableLiveActivities,
            enableMediaLiveActivities = preferences.enableMediaLiveActivities,
            enableProgressLiveActivities = preferences.enableProgressLiveActivities,
            enableTimerRecordingLiveActivities = preferences.enableTimerRecordingLiveActivities,
            alwaysShowPill = preferences.alwaysShowPill,
            showPerformanceOverlay = preferences.showPerformanceOverlay
        )
}
