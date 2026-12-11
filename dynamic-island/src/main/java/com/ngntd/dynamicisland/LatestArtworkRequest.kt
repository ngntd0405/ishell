package com.ngntd.dynamicisland

internal class LatestArtworkRequest {
    private var generation = 0L

    fun begin(): Long {
        generation += 1L
        return generation
    }

    fun invalidate() {
        generation += 1L
    }

    fun isCurrent(requestGeneration: Long): Boolean = requestGeneration == generation
}
