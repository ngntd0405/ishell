package com.ngntd.dynamicisland

object IslandEventCoalescer {
    fun shouldDispatchVolume(lastDispatchAtMs: Long, nowMs: Long): Boolean =
        shouldDispatch(lastDispatchAtMs, nowMs, IslandAnimationTokens.VolumeCoalesceWindowMs)

    fun shouldDispatchMediaProgress(
        lastDispatchAtMs: Long,
        nowMs: Long,
        changedIdentity: Boolean
    ): Boolean =
        changedIdentity || shouldDispatch(lastDispatchAtMs, nowMs, IslandAnimationTokens.MediaProgressTickMs)

    private fun shouldDispatch(lastDispatchAtMs: Long, nowMs: Long, windowMs: Long): Boolean =
        lastDispatchAtMs <= 0L || nowMs - lastDispatchAtMs >= windowMs
}
