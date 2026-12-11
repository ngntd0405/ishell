package com.ngntd.dynamicisland

enum class PermissionGate {
    Phone,
    Notification,
    Bluetooth
}

object PermissionFlowPolicy {
    fun shouldContinueAfterSinglePermissionResult(
        gate: PermissionGate,
        granted: Boolean
    ): Boolean = when (gate) {
        PermissionGate.Phone,
        PermissionGate.Notification,
        PermissionGate.Bluetooth -> granted
    }

    fun shouldContinueAfterLocationPermissionResult(results: Map<String, Boolean>): Boolean =
        results.values.any { it }
}
