package com.ngntd.standbydroid.presentation.standby

import com.ngntd.standbydroid.presentation.liveactivity.StandByLiveActivityCardUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StandByUiStateModeTest {
    @Test
    fun exposesActivityCardsModeOnlyWhenLiveCardsExist() {
        val emptyState = StandByUiState()

        assertFalse(emptyState.modes.contains(StandByMode.ActivityCards))

        val liveCardState = StandByUiState(
            liveActivityCards = listOf(
                StandByLiveActivityCardUiState(
                    id = "test-card",
                    title = "Test card"
                )
            )
        )

        assertTrue(liveCardState.modes.contains(StandByMode.ActivityCards))
        assertEquals(
            listOf(StandByMode.Dashboard, StandByMode.Photos, StandByMode.Clock, StandByMode.ActivityCards),
            liveCardState.modes
        )
    }
}
