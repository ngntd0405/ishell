package com.ngntd.standbydroid.presentation.liveactivity

import org.junit.Assert.assertThrows
import org.junit.Test

class StandBySharedRuntimeHostTest {
    @Test
    fun oldStandByLocalHostIsNotPackagedInIShell() {
        assertThrows(ClassNotFoundException::class.java) {
            Class.forName("com.ngntd.standbydroid.presentation.liveactivity.LiveActivityCoreHost")
        }
    }
}
