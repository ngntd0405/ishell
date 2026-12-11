package com.ngntd.dynamicisland

import android.view.Display

internal data class IslandDisplaySnapshot(
    val displayId: Int,
    val flags: Int
) {
    companion object {
        fun defaultDisplay(): IslandDisplaySnapshot {
            return IslandDisplaySnapshot(
                displayId = IslandRecordingStateCalculator.DEFAULT_DISPLAY_ID,
                flags = 0
            )
        }
    }
}

internal object IslandRecordingStateCalculator {
    const val DEFAULT_DISPLAY_ID = Display.DEFAULT_DISPLAY
    val PRESENTATION_FLAG: Int = Display.FLAG_PRESENTATION

    fun isRecording(
        displays: List<IslandDisplaySnapshot>,
        isMirroring: Boolean
    ): Boolean {
        val isVirtual = displays.any {
            it.displayId != DEFAULT_DISPLAY_ID || (it.flags and PRESENTATION_FLAG) != 0
        }
        return isVirtual || isMirroring
    }
}
