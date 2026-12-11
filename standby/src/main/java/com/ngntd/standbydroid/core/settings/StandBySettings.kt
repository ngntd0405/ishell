package com.ngntd.standbydroid.core.settings

/**
 * Persisted MVP settings.
 *
 * StandByDroid is intentionally fixed to an OLED dark theme in this MVP, so no
 * mutable dark-mode setting is exposed here. A future iShell-level theme system
 * should own light/dark behavior for the whole suite.
 */
data class StandBySettings(
    val standByEnabled: Boolean = true,
    val dimVisual: Boolean = false,
    val nightModeVisual: Boolean = false,
    val keepScreenAwake: Boolean = true
)
