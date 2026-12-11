package com.ngntd.ishell

import com.ngntd.dynamicisland.DynamicIslandRuntimeStatus

data class DynamicIslandHostRuntimeUiState(
    val runtimeLabel: String,
    val overlayPermissionLabel: String,
    val accessibilityLabel: String,
    val notificationAccessLabel: String,
    val message: String,
    val showAccessibilitySettingsAction: Boolean,
    val showNotificationSettingsAction: Boolean,
    val showStopRuntimeAction: Boolean
) {
    companion object {
        fun from(status: DynamicIslandRuntimeStatus): DynamicIslandHostRuntimeUiState {
            return DynamicIslandHostRuntimeUiState(
                runtimeLabel = if (status.isRuntimeRunning) "Running" else "Stopped",
                overlayPermissionLabel = "Not required",
                accessibilityLabel = if (status.isAccessibilityServiceEnabled) "Enabled" else "Disabled",
                notificationAccessLabel = if (status.isNotificationAccessGranted) "Enabled" else "Disabled",
                message = status.message,
                showAccessibilitySettingsAction = !status.isAccessibilityServiceEnabled,
                showNotificationSettingsAction = status.isNotificationAccessLikelyNeeded,
                showStopRuntimeAction = status.isRuntimeRunning
            )
        }
    }
}
