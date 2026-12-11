package com.ngntd.dynamicisland

internal class IslandMonitorEventCoalescer(
    private val windowMs: Long = IslandAnimationTokens.EventCoalesceWindowMs
) {
    private val lastEvents = mutableMapOf<String, LastEvent>()

    fun shouldDispatch(event: IslandEvent, nowMs: Long): Boolean {
        val key = eventKey(event)
        val last = lastEvents[key]
        if (last != null && last.event == event && nowMs - last.dispatchedAtMs < windowMs) {
            return false
        }

        lastEvents[key] = LastEvent(event, nowMs)
        return true
    }

    private fun eventKey(event: IslandEvent): String = event::class.qualifiedName ?: event::class.java.name

    private data class LastEvent(
        val event: IslandEvent,
        val dispatchedAtMs: Long
    )
}
