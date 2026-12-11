package com.ngntd.dynamicisland

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal class VolumeDismissScheduler(
    private val scope: CoroutineScope,
    private val timeoutMs: Long,
    private val isAutoHideEnabled: () -> Boolean,
    private val onTimeout: (generation: Long) -> Unit
) {
    private var dismissJob: Job? = null
    private var generation = 0L

    fun restart(): Long {
        dismissJob?.cancel()
        generation += 1L
        val scheduledGeneration = generation
        if (!isAutoHideEnabled()) return scheduledGeneration

        dismissJob = scope.launch {
            delay(timeoutMs)
            dismissJob = null
            onTimeout(scheduledGeneration)
        }
        return scheduledGeneration
    }

    fun cancel() {
        dismissJob?.cancel()
        dismissJob = null
        generation += 1L
    }

    fun isCurrent(eventGeneration: Long): Boolean = eventGeneration == generation
}
