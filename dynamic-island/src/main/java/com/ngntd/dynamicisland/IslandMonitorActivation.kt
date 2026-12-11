package com.ngntd.dynamicisland

internal data class IslandMonitorActivation(
    val connectivity: Boolean,
    val battery: Boolean,
    val bluetooth: Boolean,
    val phone: Boolean,
    val torch: Boolean,
    val recording: Boolean
) {
    companion object {
        fun from(config: IslandConfig): IslandMonitorActivation = IslandMonitorActivation(
            connectivity = config.showWiFi,
            battery = config.showCharging || config.showLowBattery || config.showMagSafe,
            bluetooth = config.showBluetooth,
            phone = config.showCalls,
            torch = config.showFlashlight,
            recording = config.showRecording
        )
    }
}
