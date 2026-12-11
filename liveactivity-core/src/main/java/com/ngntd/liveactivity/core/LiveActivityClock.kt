package com.ngntd.liveactivity.core

interface LiveActivityClock {
    fun nowMillis(): Long
}

object SystemLiveActivityClock : LiveActivityClock {
    override fun nowMillis(): Long = System.currentTimeMillis()
}

class FakeLiveActivityClock(
    var nowMillis: Long
) : LiveActivityClock {
    override fun nowMillis(): Long = nowMillis
}
