package com.ngntd.dynamicisland

object IslandStateDiffPolicy {
    fun shouldEmit(current: IslandState, next: IslandState): Boolean = current != next
}
