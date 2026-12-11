package com.ngntd.standbydroid.core.time

object StandByClockTickPolicy {
    private const val MillisPerMinute = 60_000L
    private const val MillisPerSecond = 1_000L

    fun delayUntilNextMinute(second: Int, nano: Int): Long {
        val elapsedMillis = second.coerceIn(0, 59) * MillisPerSecond + nano.coerceAtLeast(0) / 1_000_000L
        return (MillisPerMinute - elapsedMillis).coerceIn(1L, MillisPerMinute)
    }
}
