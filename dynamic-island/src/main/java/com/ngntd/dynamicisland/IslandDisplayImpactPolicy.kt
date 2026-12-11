package com.ngntd.dynamicisland

internal enum class DisplayImpact {
    None,
    StateChanged
}

internal object IslandDisplayImpactPolicy {
    fun forEvent(event: IslandEvent): DisplayImpact = when (event) {
        IslandEvent.TogglePlayPause,
        IslandEvent.SkipNext,
        IslandEvent.SkipPrev,
        IslandEvent.OnCallEnded -> DisplayImpact.None
        is IslandEvent.OnLiveActivityAction -> when (event.action) {
            LiveActivityAction.OPEN,
            LiveActivityAction.PLAY_PAUSE,
            LiveActivityAction.SKIP_NEXT,
            LiveActivityAction.SKIP_PREVIOUS,
            LiveActivityAction.PAUSE,
            LiveActivityAction.RESUME -> DisplayImpact.None
            LiveActivityAction.DISMISS,
            LiveActivityAction.STOP -> DisplayImpact.StateChanged
        }
        else -> DisplayImpact.StateChanged
    }
}
