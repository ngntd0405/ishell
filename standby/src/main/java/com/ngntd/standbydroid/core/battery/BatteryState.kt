package com.ngntd.standbydroid.core.battery

data class BatteryState(
    val percentage: Int = 100,
    val isCharging: Boolean = false
) {
    val clampedPercentage: Int = percentage.coerceIn(0, 100)
}
