package com.ngntd.dynamicisland

enum class DualIslandAnimationMode {
    ClassicSplit,
    MediaToDualDetach
}

object DualIslandTransitionPlanner {
    fun mode(previous: IslandState?, target: IslandState.Dual): DualIslandAnimationMode {
        val cameFromMedia = previous is IslandState.Media || previous is IslandState.MediaExpanded
        val keepsMusicOnLeft = target.left is DualSlot.Music
        return if (cameFromMedia && keepsMusicOnLeft) {
            DualIslandAnimationMode.MediaToDualDetach
        } else {
            DualIslandAnimationMode.ClassicSplit
        }
    }
}
