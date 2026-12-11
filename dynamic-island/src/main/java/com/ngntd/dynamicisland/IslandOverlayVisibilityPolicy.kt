package com.ngntd.dynamicisland

enum class IslandOverlayVisibilityMode {
    VisibleAtPosition,
    FullScreen,
    DelayThenHide
}

object IslandOverlayVisibilityPolicy {
    const val IDLE_HIDE_ANIMATION_DELAY_MS = 360L

    fun modeFor(state: IslandState, alwaysShowPill: Boolean): IslandOverlayVisibilityMode =
        when {
            state is IslandState.MagSafeCharging -> IslandOverlayVisibilityMode.FullScreen
            state is IslandState.Idle && !alwaysShowPill -> IslandOverlayVisibilityMode.DelayThenHide
            else -> IslandOverlayVisibilityMode.VisibleAtPosition
        }
}
