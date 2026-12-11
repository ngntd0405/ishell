package com.ngntd.dynamicisland

object IslandAnimationTokens {
    const val FrameClockMs = 16L
    const val MediaProgressTickMs = 250L
    const val EventCoalesceWindowMs = 80L
    const val VolumeCoalesceWindowMs = 48L
    const val VolumeHudTimeoutMs = 2_000L

    const val ContentFadeInMs = 220
    const val ContentFadeOutMs = 150
    const val PressDownDamping = 0.60f
    const val PressDownStiffness = 500f
    const val PressUpDamping = 0.40f
    const val PressUpStiffness = 400f

    const val SizeSpringDamping = 0.55f
    const val SizeSpringStiffness = 250f
    const val PositionSpringDamping = 0.65f
    const val PositionSpringStiffness = 400f
    const val CornerSpringDamping = 0.65f
    const val CornerSpringStiffness = 300f
}
