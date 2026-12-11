package com.ngntd.dynamicisland

import com.ngntd.liveactivity.core.LiveActivityManager
import android.provider.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DynamicIslandEntryTest {
    @Test
    fun runtimeStatusBlocksStartUntilAccessibilityAndNotificationAccessAreReady() {
        val missingAccessibility = DynamicIslandRuntimeStatus.from(
            isAccessibilityServiceEnabled = false,
            isNotificationAccessGranted = true,
            isRuntimeRunning = false
        )

        assertFalse(missingAccessibility.canStartRuntime)
        assertTrue(missingAccessibility.isOverlayPermissionGranted)
        assertFalse(missingAccessibility.isAccessibilityServiceEnabled)
        assertTrue(missingAccessibility.message.contains("Accessibility"))

        val missingNotificationAccess = DynamicIslandRuntimeStatus.from(
            isAccessibilityServiceEnabled = true,
            isNotificationAccessGranted = false,
            isRuntimeRunning = false
        )

        assertFalse(missingNotificationAccess.canStartRuntime)
        assertTrue(missingNotificationAccess.isNotificationAccessLikelyNeeded)
        assertTrue(missingNotificationAccess.message.contains("Notification Listener"))
    }

    @Test
    fun runtimeStatusAllowsStartWhenExistingRuntimePermissionsAreReady() {
        val ready = DynamicIslandRuntimeStatus.from(
            isAccessibilityServiceEnabled = true,
            isNotificationAccessGranted = true,
            isRuntimeRunning = false
        )

        assertTrue(ready.isOverlayPermissionGranted)
        assertTrue(ready.canStartRuntime)
        assertEquals("Ready to start Dynamic Island runtime.", ready.message)
    }

    @Test
    fun dynamicIslandEntryDoesNotOwnLiveActivityManager() {
        val managerFields = DynamicIslandEntry::class.java.declaredFields
            .filter { it.type == LiveActivityManager::class.java }

        assertTrue(managerFields.isEmpty())
    }

    @Test
    fun accessibilitySettingsActionUsesPublicSettingsIntent() {
        val action = DynamicIslandEntry.accessibilitySettingsAction()

        assertEquals(Settings.ACTION_ACCESSIBILITY_SETTINGS, action)
    }
}
