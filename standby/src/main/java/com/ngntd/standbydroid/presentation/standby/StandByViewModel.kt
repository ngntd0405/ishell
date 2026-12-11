package com.ngntd.standbydroid.presentation.standby

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ngntd.standbydroid.core.battery.BatteryMonitor
import com.ngntd.standbydroid.core.time.TimeProvider
import com.ngntd.standbydroid.domain.repository.SettingsRepository
import com.ngntd.standbydroid.presentation.liveactivity.StandByLiveActivityProvider
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetBounds
import com.ngntd.standbydroid.presentation.standby.widgets.StandByWidgetPageEdge
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class StandByViewModel(
    settingsRepository: SettingsRepository,
    batteryMonitor: BatteryMonitor,
    timeProvider: TimeProvider,
    liveActivityProvider: StandByLiveActivityProvider
) : ViewModel() {

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
    private val secondsFormatter = DateTimeFormatter.ofPattern("ss", Locale.getDefault())
    private val dateFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault())
    private val dashboardState = MutableStateFlow(StandByDashboardUiState())

    val uiState: StateFlow<StandByUiState> = combine(
        timeProvider.observeTime(),
        batteryMonitor.observeBatteryState(),
        settingsRepository.settings,
        liveActivityProvider.state,
        dashboardState
    ) { time, batteryState, settings, activityState, dashboard ->
        StandByUiState(
            timeText = time.toTimeText(),
            secondsText = time.format(secondsFormatter),
            dateText = time.format(dateFormatter).uppercase(Locale.getDefault()),
            batteryState = batteryState,
            settings = settings,
            liveActivityCards = activityState.cards,
            dashboard = dashboard
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StandByUiState()
    )

    private fun LocalDateTime.toTimeText(): String = format(timeFormatter)

    fun selectDashboardWidget(widgetId: String) {
        dashboardState.update { StandByDashboardStateReducer.onWidgetSelected(it, widgetId) }
    }

    fun longPressDashboardWidget(widgetId: String) {
        dashboardState.update { StandByDashboardStateReducer.onWidgetLongPress(it, widgetId) }
    }

    fun deleteDashboardWidget(widgetId: String) {
        dashboardState.update { StandByDashboardStateReducer.onWidgetDelete(it, widgetId) }
    }

    fun moveDashboardWidget(widgetId: String, targetBounds: StandByWidgetBounds) {
        dashboardState.update {
            StandByDashboardStateReducer.onWidgetMove(
                state = it,
                widgetId = widgetId,
                targetBounds = targetBounds
            )
        }
    }

    fun resizeDashboardWidget(widgetId: String, widthCells: Int, heightCells: Int) {
        dashboardState.update {
            StandByDashboardStateReducer.onWidgetResize(
                state = it,
                widgetId = widgetId,
                widthCells = widthCells,
                heightCells = heightCells
            )
        }
    }

    fun moveDashboardWidgetAcrossEdge(
        widgetId: String,
        edge: StandByWidgetPageEdge,
        targetBounds: StandByWidgetBounds
    ) {
        dashboardState.update {
            StandByDashboardStateReducer.onWidgetMoveAcrossEdge(
                state = it,
                widgetId = widgetId,
                edge = edge,
                targetBounds = targetBounds
            )
        }
    }

    fun finishDashboardEditing() {
        dashboardState.update(StandByDashboardStateReducer::onEditDone)
    }
}
