package com.ngntd.standbydroid.presentation.standby

import org.junit.Assert.assertEquals
import org.junit.Test

class StandByScreenPageSelectionTest {
    @Test
    fun prefersActivityCardsPageWhenLiveCardsExist() {
        val modes = listOf(
            StandByMode.Dashboard,
            StandByMode.Photos,
            StandByMode.Clock,
            StandByMode.ActivityCards
        )

        assertEquals(3, preferredStandByPage(modes = modes, currentPage = 0))
    }

    @Test
    fun keepsCurrentPageWhenLiveCardsExistButFocusWasAlreadyHandled() {
        val modes = listOf(
            StandByMode.Dashboard,
            StandByMode.Photos,
            StandByMode.Clock,
            StandByMode.ActivityCards
        )

        assertEquals(
            1,
            preferredStandByPage(
                modes = modes,
                currentPage = 1,
                shouldFocusActivityCards = false
            )
        )
    }

    @Test
    fun clampsToLastValidPageWhenCurrentPageIsOutOfRange() {
        val modes = listOf(
            StandByMode.Dashboard,
            StandByMode.Photos,
            StandByMode.Clock
        )

        assertEquals(2, preferredStandByPage(modes = modes, currentPage = 5))
    }

    @Test
    fun keepsCurrentPageWhenActivityCardsAreNotAvailableAndPageIsValid() {
        val modes = listOf(
            StandByMode.Dashboard,
            StandByMode.Photos,
            StandByMode.Clock
        )

        assertEquals(0, preferredStandByPage(modes = modes, currentPage = 0))
    }
}
