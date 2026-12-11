package com.ngntd.standbydroid.presentation.standby

/**
 * Top-level StandBy surfaces. These mirror the simple StandBy surface model:
 * widgets, ambient photo, clock faces, and live activity focus when runtime cards exist.
 */
enum class StandByMode(
    val title: String
) {
    Dashboard("Widgets"),
    Photos("Photos"),
    Clock("Clocks"),
    ActivityCards("Cards")
}
