package com.ngntd.dynamicisland

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaBridgePublishPolicyTest {
    @Test
    fun `throttles progress-only updates inside one second`() {
        assertFalse(
            MediaBridgePublishPolicy.shouldPublish(
                lastPublishedAtMs = 1_000L,
                nowMs = 1_500L,
                identityChanged = false
            )
        )
        assertTrue(
            MediaBridgePublishPolicy.shouldPublish(
                lastPublishedAtMs = 1_000L,
                nowMs = 2_000L,
                identityChanged = false
            )
        )
    }

    @Test
    fun `publishes identity changes and forced seek immediately`() {
        assertTrue(MediaBridgePublishPolicy.shouldPublish(1_000L, 1_010L, identityChanged = true))
        assertTrue(MediaBridgePublishPolicy.shouldPublish(1_000L, 1_010L, identityChanged = false, force = true))
    }
}
