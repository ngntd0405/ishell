package com.ngntd.standbydroid.presentation.standby.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ngntd.standbydroid.presentation.theme.StandByColors
import com.ngntd.standbydroid.presentation.theme.StandByPillShape
import com.ngntd.standbydroid.presentation.theme.StandBySpacing

@Composable
fun StandByPageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(StandBySpacing.small)
    ) {
        repeat(pageCount) { index ->
            Box(
                modifier = Modifier
                    .width(
                        if (index == currentPage) {
                            StandBySpacing.pageIndicatorActiveWidth
                        } else {
                            StandBySpacing.pageIndicatorInactiveWidth
                        }
                    )
                    .height(StandBySpacing.pageIndicatorHeight)
                    .background(
                        color = if (index == currentPage) StandByColors.TextPrimary else StandByColors.Glass,
                        shape = StandByPillShape
                    )
            )
        }
    }
}
