package com.ngntd.ishell

import com.ngntd.dynamicisland.DynamicIslandRuntimeStatus
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DynamicIslandHostRuntimeUiStateTest {
    @Test
    fun fromShowsPermissionActionsOnlyWhenRuntimeNeedsThem() {
        val missingPermissions = DynamicIslandHostRuntimeUiState.from(
            DynamicIslandRuntimeStatus.from(
                isAccessibilityServiceEnabled = false,
                isNotificationAccessGranted = false,
                isRuntimeRunning = false
            )
        )

        assertTrue(missingPermissions.showAccessibilitySettingsAction)
        assertTrue(missingPermissions.showNotificationSettingsAction)
        assertFalse(missingPermissions.showStopRuntimeAction)

        val running = DynamicIslandHostRuntimeUiState.from(
            DynamicIslandRuntimeStatus.from(
                isAccessibilityServiceEnabled = true,
                isNotificationAccessGranted = true,
                isRuntimeRunning = true
            )
        )

        assertFalse(running.showAccessibilitySettingsAction)
        assertFalse(running.showNotificationSettingsAction)
        assertTrue(running.showStopRuntimeAction)
    }
}
