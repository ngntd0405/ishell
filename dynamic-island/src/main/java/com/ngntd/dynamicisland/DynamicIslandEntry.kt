package com.ngntd.dynamicisland

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings

data class DynamicIslandRuntimeStatus(
    val isOverlayPermissionGranted: Boolean,
    val isNotificationAccessLikelyNeeded: Boolean,
    val isAccessibilityServiceEnabled: Boolean,
    val isNotificationAccessGranted: Boolean,
    val isRuntimeRunning: Boolean,
    val canStartRuntime: Boolean,
    val message: String
) {
    companion object {
        fun from(
            isAccessibilityServiceEnabled: Boolean,
            isNotificationAccessGranted: Boolean,
            isRuntimeRunning: Boolean
        ): DynamicIslandRuntimeStatus {
            val canStartRuntime = isAccessibilityServiceEnabled && isNotificationAccessGranted
            val message = when {
                !isAccessibilityServiceEnabled ->
                    "Enable iShell Dynamic Island Service in Accessibility Settings for the floating island overlay."

                !isNotificationAccessGranted ->
                    "Enable iShell Notification Listener in Notification Access Settings before the runtime can start."

                isRuntimeRunning ->
                    "Dynamic Island runtime is already running."

                else ->
                    "Ready to start Dynamic Island runtime."
            }

            return DynamicIslandRuntimeStatus(
                isOverlayPermissionGranted = true,
                isNotificationAccessLikelyNeeded = !isNotificationAccessGranted,
                isAccessibilityServiceEnabled = isAccessibilityServiceEnabled,
                isNotificationAccessGranted = isNotificationAccessGranted,
                isRuntimeRunning = isRuntimeRunning,
                canStartRuntime = canStartRuntime,
                message = message
            )
        }
    }
}

data class DynamicIslandRuntimeActionResult(
    val status: DynamicIslandRuntimeStatus,
    val didRequestStart: Boolean,
    val followUpIntent: Intent? = null,
    val message: String = status.message
)

data class DynamicIslandAccessibilityPermissionRoute(
    val action: String,
    val componentPackageName: String,
    val componentClassName: String
)

object DynamicIslandEntry {
    private const val ACTION_ACCESSIBILITY_DETAILS_SETTINGS =
        "android.settings.ACCESSIBILITY_DETAILS_SETTINGS"

    fun createIntent(context: Context): Intent {
        return Intent(context, MainActivity::class.java)
    }

    fun createSettingsIntent(context: Context): Intent {
        return createIntent(context)
    }

    fun canDrawOverlays(context: Context): Boolean {
        return getRuntimeStatus(context).isOverlayPermissionGranted
    }

    fun createOverlayPermissionIntent(context: Context): Intent? {
        return null
    }

    fun createAccessibilityPermissionRoute(packageName: String): DynamicIslandAccessibilityPermissionRoute {
        return DynamicIslandAccessibilityPermissionRoute(
            action = ACTION_ACCESSIBILITY_DETAILS_SETTINGS,
            componentPackageName = packageName,
            componentClassName = IslandService::class.java.name
        )
    }

    fun createAccessibilitySettingsIntent(context: Context): Intent {
        return createAccessibilitySettingsIntent()
    }

    fun accessibilitySettingsAction(): String = Settings.ACTION_ACCESSIBILITY_SETTINGS

    fun createAccessibilitySettingsIntent(): Intent {
        return Intent(accessibilitySettingsAction())
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    fun createNotificationListenerSettingsIntent(): Intent {
        return Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    fun getRuntimeStatus(context: Context): DynamicIslandRuntimeStatus {
        val appContext = context.applicationContext

        return DynamicIslandRuntimeStatus.from(
            isAccessibilityServiceEnabled = isAccessibilityServiceEnabled(appContext),
            isNotificationAccessGranted = isNotificationListenerEnabled(appContext),
            isRuntimeRunning = IslandService.instance != null
        )
    }

    fun startIslandRuntime(context: Context): DynamicIslandRuntimeActionResult {
        val appContext = context.applicationContext
        val status = getRuntimeStatus(appContext)

        if (!status.isAccessibilityServiceEnabled) {
            return DynamicIslandRuntimeActionResult(
                status = status,
                didRequestStart = false,
                followUpIntent = createAccessibilitySettingsIntent(appContext)
            )
        }

        if (!status.isNotificationAccessGranted) {
            return DynamicIslandRuntimeActionResult(
                status = status,
                didRequestStart = false,
                followUpIntent = createNotificationListenerSettingsIntent()
            )
        }

        IslandController.start(appContext)

        val updatedStatus = getRuntimeStatus(appContext).copy(
            message = if (IslandService.instance != null) {
                "Dynamic Island runtime is running."
            } else {
                "Dynamic Island controller started. Android may need a moment to connect the Accessibility service."
            }
        )

        return DynamicIslandRuntimeActionResult(
            status = updatedStatus,
            didRequestStart = true,
            message = updatedStatus.message
        )
    }

    fun stopIslandRuntime(context: Context): DynamicIslandRuntimeActionResult {
        val appContext = context.applicationContext

        if (IslandService.instance == null) {
            val status = getRuntimeStatus(appContext).copy(
                message = "Dynamic Island runtime is not connected; nothing to stop."
            )

            return DynamicIslandRuntimeActionResult(
                status = status,
                didRequestStart = false,
                message = status.message
            )
        }

        IslandService.stop()

        val status = getRuntimeStatus(appContext).copy(
            isRuntimeRunning = false,
            message = "Dynamic Island stop requested."
        )

        return DynamicIslandRuntimeActionResult(
            status = status,
            didRequestStart = false,
            message = status.message
        )
    }

    private fun isAccessibilityServiceEnabled(context: Context): Boolean {
        val component = ComponentName(context, IslandService::class.java)
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )

        return containsComponent(enabledServices, component, context.packageName)
    }

    private fun isNotificationListenerEnabled(context: Context): Boolean {
        val component = ComponentName(context, IslandNotificationListener::class.java)
        val enabledListeners = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        )

        return containsComponent(enabledListeners, component, context.packageName)
    }

    private fun containsComponent(
        enabledComponents: String?,
        component: ComponentName,
        packageName: String
    ): Boolean {
        if (enabledComponents.isNullOrBlank()) return false

        val flattened = component.flattenToString()
        val shortFlattened = component.flattenToShortString()

        return enabledComponents
            .split(':')
            .any { enabledComponent ->
                enabledComponent.equals(flattened, ignoreCase = true) ||
                    enabledComponent.equals(shortFlattened, ignoreCase = true) ||
                    enabledComponent.contains(packageName, ignoreCase = true)
            }
    }

}
