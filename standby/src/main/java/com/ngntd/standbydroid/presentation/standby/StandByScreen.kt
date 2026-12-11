package com.ngntd.standbydroid.presentation.standby

import android.app.Activity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ngntd.standbydroid.core.systemui.ImmersiveModeController
import com.ngntd.standbydroid.presentation.standby.components.StandByActivityCards
import com.ngntd.standbydroid.presentation.standby.components.StandByAmbientPhotoSurface
import com.ngntd.standbydroid.presentation.standby.components.StandByClockFacesSurface
import com.ngntd.standbydroid.presentation.standby.components.StandByDashboard
import com.ngntd.standbydroid.presentation.standby.components.StandByPageIndicator
import com.ngntd.standbydroid.presentation.theme.StandByColors
import com.ngntd.standbydroid.presentation.theme.StandBySpacing

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StandByScreen(
    viewModel: StandByViewModel,
    onExit: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalContext.current as? Activity
    val modes = state.modes

    DisposableEffect(activity, state.settings.keepScreenAwake) {
        val controller = activity?.let { ImmersiveModeController(it) }
        controller?.enterStandByMode(keepScreenAwake = state.settings.keepScreenAwake)
        onDispose { controller?.exitStandByMode() }
    }

    val pagerState = rememberPagerState(pageCount = { modes.size })
    var lastFocusedLiveActivityCardId by remember { mutableStateOf<String?>(null) }

    val firstLiveActivityCardId = state.liveActivityCards.firstOrNull()?.id

    LaunchedEffect(modes.size, firstLiveActivityCardId) {
        val shouldFocusActivityCards = firstLiveActivityCardId != null &&
            firstLiveActivityCardId != lastFocusedLiveActivityCardId
        val preferredPage = preferredStandByPage(
            modes = modes,
            currentPage = pagerState.currentPage,
            shouldFocusActivityCards = shouldFocusActivityCards
        )
        if (preferredPage != pagerState.currentPage) {
            pagerState.scrollToPage(preferredPage)
        }
        lastFocusedLiveActivityCardId = firstLiveActivityCardId
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StandByColors.OledBlack)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (modes.getOrElse(page) { modes.last() }) {
                StandByMode.Dashboard -> StandByDashboard(
                    state = state,
                    onExit = onExit,
                    onOpenSettings = onOpenSettings,
                    onWidgetSelected = viewModel::selectDashboardWidget,
                    onWidgetLongPress = viewModel::longPressDashboardWidget,
                    onWidgetDelete = viewModel::deleteDashboardWidget,
                    onWidgetMove = viewModel::moveDashboardWidget,
                    onWidgetResize = viewModel::resizeDashboardWidget,
                    onWidgetMoveAcrossEdge = viewModel::moveDashboardWidgetAcrossEdge,
                    onEditDone = viewModel::finishDashboardEditing
                )
                StandByMode.Photos -> StandByAmbientPhotoSurface(
                    state = state,
                    modifier = Modifier.fillMaxSize()
                )
                StandByMode.Clock -> StandByClockFacesSurface(
                    state = state,
                    modifier = Modifier.fillMaxSize()
                )
                StandByMode.ActivityCards -> StandByActivityCards(
                    cards = state.liveActivityCards
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = StandBySpacing.bottomIndicatorPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            StandByPageIndicator(
                pageCount = modes.size,
                currentPage = pagerState.currentPage.coerceAtMost((modes.size - 1).coerceAtLeast(0))
            )
        }

        if (state.settings.dimVisual) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StandByColors.DimOverlay)
            )
        }

        if (state.settings.nightModeVisual) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StandByColors.NightModeTint)
            )
        }
    }
}

internal fun preferredStandByPage(
    modes: List<StandByMode>,
    currentPage: Int,
    shouldFocusActivityCards: Boolean = true
): Int {
    val lastValidPage = (modes.size - 1).coerceAtLeast(0)
    val activityCardsPage = modes.indexOf(StandByMode.ActivityCards)

    return when {
        shouldFocusActivityCards && activityCardsPage >= 0 -> activityCardsPage
        currentPage > lastValidPage -> lastValidPage
        else -> currentPage
    }
}
