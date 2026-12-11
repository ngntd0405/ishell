package com.ngntd.dynamicisland

internal object MediaBridgePublishPolicy {
    const val ProgressIntervalMs = 1_000L

    fun shouldPublish(
        lastPublishedAtMs: Long,
        nowMs: Long,
        identityChanged: Boolean,
        force: Boolean = false
    ): Boolean = force || identityChanged || lastPublishedAtMs <= 0L ||
        nowMs - lastPublishedAtMs >= ProgressIntervalMs
}
