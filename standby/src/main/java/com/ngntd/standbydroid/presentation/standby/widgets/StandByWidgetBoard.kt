package com.ngntd.standbydroid.presentation.standby.widgets

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.ngntd.standbydroid.presentation.liveactivity.StandByLiveActivityCardUiState
import com.ngntd.standbydroid.presentation.standby.StandByUiState
import com.ngntd.standbydroid.presentation.theme.StandByColors
import com.ngntd.standbydroid.presentation.theme.StandByPillShape
import com.ngntd.standbydroid.presentation.theme.StandBySpacing
import kotlin.math.roundToInt

@Composable
fun StandByWidgetBoard(
    state: StandByUiState,
    layout: StandByWidgetLayout,
    modifier: Modifier = Modifier,
    mode: StandByWidgetBoardMode = StandByWidgetBoardMode.View,
    selectedWidgetId: String? = null,
    onWidgetSelected: (String) -> Unit = {},
    onWidgetLongPress: (String) -> Unit = {},
    onWidgetDelete: (String) -> Unit = {},
    onWidgetMove: (String, StandByWidgetBounds) -> Unit = { _, _ -> },
    onWidgetResize: (String, Int, Int) -> Unit = { _, _, _ -> },
    onWidgetMoveAcrossEdge: (String, StandByWidgetPageEdge, StandByWidgetBounds) -> Unit = { _, _, _ -> }
) {
    BoxWithConstraints(modifier = modifier) {
        val density = LocalDensity.current
        val gap = StandBySpacing.widgetGridGap
        val cellWidth = gridCellWidth(
            maxWidth = maxWidth,
            gap = gap,
            columns = layout.grid.columns
        )
        val cellHeight = gridCellHeight(
            maxHeight = maxHeight,
            gap = gap,
            rows = layout.grid.rows
        )
        val cellStepX = with(density) { (cellWidth + gap).toPx() }
        val cellStepY = with(density) { (cellHeight + gap).toPx() }
        val resizeGestureExclusionPx = with(density) {
            StandBySpacing.widgetResizeGestureExclusion.toPx()
        }
        val resizePreviewBounds = remember { mutableStateMapOf<String, StandByWidgetBounds>() }

        Box(modifier = Modifier.fillMaxSize()) {
            layout.widgets.forEach { widget ->
                val displayBounds = resizePreviewBounds[widget.id] ?: widget.bounds
                val widgetWidth = widgetLength(
                    cellLength = cellWidth,
                    gap = gap,
                    cells = displayBounds.widthCells
                )
                val widgetHeight = widgetLength(
                    cellLength = cellHeight,
                    gap = gap,
                    cells = displayBounds.heightCells
                )
                StandByWidgetCard(
                    widget = widget,
                    grid = layout.grid,
                    state = state,
                    mode = mode,
                    isSelected = selectedWidgetId == widget.id,
                    cellStepX = cellStepX,
                    cellStepY = cellStepY,
                    resizeGestureExclusionPx = resizeGestureExclusionPx,
                    onWidgetSelected = onWidgetSelected,
                    onWidgetLongPress = onWidgetLongPress,
                    onWidgetDelete = onWidgetDelete,
                    onWidgetMove = onWidgetMove,
                    onWidgetResizePreview = { widgetId, widthCells, heightCells ->
                        resizePreviewBounds[widgetId] = StandByWidgetLayoutEngine.normalizeBounds(
                            bounds = widget.bounds.copy(
                                widthCells = widthCells,
                                heightCells = heightCells
                            ),
                            type = widget.type,
                            grid = layout.grid
                        )
                    },
                    onWidgetResizeCommit = { widgetId, widthCells, heightCells ->
                        resizePreviewBounds.remove(widgetId)
                        onWidgetResize(widgetId, widthCells, heightCells)
                    },
                    onWidgetResizeCancel = { widgetId ->
                        resizePreviewBounds.remove(widgetId)
                    },
                    onWidgetMoveAcrossEdge = onWidgetMoveAcrossEdge,
                    modifier = Modifier
                        .offset(
                            x = cellOffset(cellLength = cellWidth, gap = gap, index = displayBounds.x),
                            y = cellOffset(cellLength = cellHeight, gap = gap, index = displayBounds.y)
                        )
                        .size(width = widgetWidth, height = widgetHeight)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun StandByWidgetCard(
    widget: StandByWidgetInstance,
    grid: StandByWidgetGrid,
    state: StandByUiState,
    mode: StandByWidgetBoardMode,
    isSelected: Boolean,
    cellStepX: Float,
    cellStepY: Float,
    resizeGestureExclusionPx: Float,
    onWidgetSelected: (String) -> Unit,
    onWidgetLongPress: (String) -> Unit,
    onWidgetDelete: (String) -> Unit,
    onWidgetMove: (String, StandByWidgetBounds) -> Unit,
    onWidgetResizePreview: (String, Int, Int) -> Unit,
    onWidgetResizeCommit: (String, Int, Int) -> Unit,
    onWidgetResizeCancel: (String) -> Unit,
    onWidgetMoveAcrossEdge: (String, StandByWidgetPageEdge, StandByWidgetBounds) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEditing = mode == StandByWidgetBoardMode.Edit

    Box(modifier = modifier) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isEditing) {
                        Modifier.widgetBodyDrag(
                            widget = widget,
                            grid = grid,
                            cellStepX = cellStepX,
                            cellStepY = cellStepY,
                            resizeGestureExclusionPx = resizeGestureExclusionPx,
                            onWidgetSelected = onWidgetSelected,
                            onWidgetMove = onWidgetMove,
                            onWidgetMoveAcrossEdge = onWidgetMoveAcrossEdge
                        )
                    } else {
                        Modifier
                    }
                )
                .combinedClickable(
                    onClick = {
                        if (isEditing) {
                            onWidgetSelected(widget.id)
                        }
                    },
                    onLongClick = {
                        onWidgetLongPress(widget.id)
                    }
                ),
            shape = RoundedCornerShape(StandBySpacing.widgetCardRadius),
            colors = CardDefaults.cardColors(
                containerColor = when {
                    state.settings.nightModeVisual && isSelected -> StandByColors.NightGlass
                    state.settings.nightModeVisual -> StandByColors.NightCard
                    isSelected -> StandByColors.WidgetCardSelected
                    else -> StandByColors.WidgetCard
                }
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(StandBySpacing.widgetCardPadding)
            ) {
                when (widget.type) {
                    StandByWidgetType.Clock -> ClockWidgetContent(state = state)
                    StandByWidgetType.Battery -> BatteryWidgetContent(state = state)
                    StandByWidgetType.LiveActivityCards -> LiveActivityWidgetContent(state = state)
                    StandByWidgetType.Date -> DateWidgetContent(state = state)
                    StandByWidgetType.DeviceStatus -> DeviceStatusWidgetContent(state = state)
                }
            }
        }

        if (isEditing) {
            DeleteBadge(
                onClick = { onWidgetDelete(widget.id) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(StandBySpacing.widgetEditBadgePadding)
            )

            if (isSelected) {
                ResizeEdgeHandle(
                    anchor = StandByWidgetResizeAnchor.Right,
                    widget = widget,
                    cellStepX = cellStepX,
                    cellStepY = cellStepY,
                    onWidgetSelected = onWidgetSelected,
                    onWidgetResizePreview = onWidgetResizePreview,
                    onWidgetResizeCommit = onWidgetResizeCommit,
                    onWidgetResizeCancel = onWidgetResizeCancel,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
                ResizeEdgeHandle(
                    anchor = StandByWidgetResizeAnchor.Bottom,
                    widget = widget,
                    cellStepX = cellStepX,
                    cellStepY = cellStepY,
                    onWidgetSelected = onWidgetSelected,
                    onWidgetResizePreview = onWidgetResizePreview,
                    onWidgetResizeCommit = onWidgetResizeCommit,
                    onWidgetResizeCancel = onWidgetResizeCancel,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
                ResizeCornerHandle(
                    widget = widget,
                    cellStepX = cellStepX,
                    cellStepY = cellStepY,
                    onWidgetSelected = onWidgetSelected,
                    onWidgetResizePreview = onWidgetResizePreview,
                    onWidgetResizeCommit = onWidgetResizeCommit,
                    onWidgetResizeCancel = onWidgetResizeCancel,
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }
        }
    }
}

private fun Modifier.widgetBodyDrag(
    widget: StandByWidgetInstance,
    grid: StandByWidgetGrid,
    cellStepX: Float,
    cellStepY: Float,
    resizeGestureExclusionPx: Float,
    onWidgetSelected: (String) -> Unit,
    onWidgetMove: (String, StandByWidgetBounds) -> Unit,
    onWidgetMoveAcrossEdge: (String, StandByWidgetPageEdge, StandByWidgetBounds) -> Unit
): Modifier = pointerInput(widget.id, widget.bounds, grid, cellStepX, cellStepY, resizeGestureExclusionPx) {
    var dragX = 0f
    var dragY = 0f
    var shouldMoveWidget = false
    detectDragGestures(
        onDragStart = { startOffset ->
            dragX = 0f
            dragY = 0f
            shouldMoveWidget = startOffset.isBodyMoveStart(
                widthPx = size.width.toFloat(),
                heightPx = size.height.toFloat(),
                exclusionPx = resizeGestureExclusionPx
            )
            if (shouldMoveWidget) {
                onWidgetSelected(widget.id)
            }
        },
        onDrag = { change, dragAmount ->
            if (shouldMoveWidget) {
                dragX += dragAmount.x
                dragY += dragAmount.y
                change.consume()
            }
        },
        onDragCancel = {
            dragX = 0f
            dragY = 0f
            shouldMoveWidget = false
        },
        onDragEnd = {
            if (shouldMoveWidget) {
                val targetBounds = widget.bounds.copy(
                    x = widget.bounds.x + dragX.toCellDelta(cellStepX),
                    y = widget.bounds.y + dragY.toCellDelta(cellStepY)
                )
                when {
                    targetBounds.x < 0 -> onWidgetMoveAcrossEdge(
                        widget.id,
                        StandByWidgetPageEdge.Previous,
                        targetBounds
                    )
                    targetBounds.right > grid.columns -> onWidgetMoveAcrossEdge(
                        widget.id,
                        StandByWidgetPageEdge.Next,
                        targetBounds
                    )
                    else -> onWidgetMove(widget.id, targetBounds)
                }
            }
            dragX = 0f
            dragY = 0f
            shouldMoveWidget = false
        }
    )
}

@Composable
private fun ResizeEdgeHandle(
    anchor: StandByWidgetResizeAnchor,
    widget: StandByWidgetInstance,
    cellStepX: Float,
    cellStepY: Float,
    onWidgetSelected: (String) -> Unit,
    onWidgetResizePreview: (String, Int, Int) -> Unit,
    onWidgetResizeCommit: (String, Int, Int) -> Unit,
    onWidgetResizeCancel: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val touchModifier = when (anchor) {
        StandByWidgetResizeAnchor.Right -> modifier
            .fillMaxHeight()
            .width(StandBySpacing.widgetResizeTouchTarget)
        StandByWidgetResizeAnchor.Bottom -> modifier
            .fillMaxWidth()
            .height(StandBySpacing.widgetResizeTouchTarget)
        StandByWidgetResizeAnchor.BottomEnd -> modifier
    }
    val visibleHandleModifier = when (anchor) {
        StandByWidgetResizeAnchor.Right -> Modifier.size(
            width = StandBySpacing.widgetResizeEdgeThickness,
            height = StandBySpacing.widgetResizeEdgeLength
        )
        StandByWidgetResizeAnchor.Bottom -> Modifier.size(
            width = StandBySpacing.widgetResizeEdgeLength,
            height = StandBySpacing.widgetResizeEdgeThickness
        )
        StandByWidgetResizeAnchor.BottomEnd -> Modifier
    }

    Box(
        modifier = touchModifier.resizeDrag(
            anchor = anchor,
            widget = widget,
            cellStepX = cellStepX,
            cellStepY = cellStepY,
            onWidgetSelected = onWidgetSelected,
            onWidgetResizePreview = onWidgetResizePreview,
            onWidgetResizeCommit = onWidgetResizeCommit,
            onWidgetResizeCancel = onWidgetResizeCancel
        ),
        contentAlignment = when (anchor) {
            StandByWidgetResizeAnchor.Right -> Alignment.CenterEnd
            StandByWidgetResizeAnchor.Bottom -> Alignment.BottomCenter
            StandByWidgetResizeAnchor.BottomEnd -> Alignment.BottomEnd
        }
    ) {
        Box(
            modifier = visibleHandleModifier
                .clip(StandByPillShape)
                .background(StandByColors.WidgetResizeHandleBackground)
                .padding(StandBySpacing.extraSmall)
                .clip(StandByPillShape)
                .background(StandByColors.WidgetResizeHandle)
        )
    }
}

@Composable
private fun ResizeCornerHandle(
    widget: StandByWidgetInstance,
    cellStepX: Float,
    cellStepY: Float,
    onWidgetSelected: (String) -> Unit,
    onWidgetResizePreview: (String, Int, Int) -> Unit,
    onWidgetResizeCommit: (String, Int, Int) -> Unit,
    onWidgetResizeCancel: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(StandBySpacing.widgetResizeCornerTouchTarget)
            .resizeDrag(
                anchor = StandByWidgetResizeAnchor.BottomEnd,
                widget = widget,
                cellStepX = cellStepX,
                cellStepY = cellStepY,
                onWidgetSelected = onWidgetSelected,
                onWidgetResizePreview = onWidgetResizePreview,
                onWidgetResizeCommit = onWidgetResizeCommit,
                onWidgetResizeCancel = onWidgetResizeCancel
            ),
        contentAlignment = Alignment.BottomEnd
    ) {
        Box(
            modifier = Modifier
                .size(StandBySpacing.widgetResizeCornerSize)
                .clip(CircleShape)
                .background(StandByColors.WidgetResizeHandleBackground),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(StandBySpacing.small)
                    .clip(CircleShape)
                    .background(StandByColors.WidgetResizeHandle)
            )
        }
    }
}

private fun Modifier.resizeDrag(
    anchor: StandByWidgetResizeAnchor,
    widget: StandByWidgetInstance,
    cellStepX: Float,
    cellStepY: Float,
    onWidgetSelected: (String) -> Unit,
    onWidgetResizePreview: (String, Int, Int) -> Unit,
    onWidgetResizeCommit: (String, Int, Int) -> Unit,
    onWidgetResizeCancel: (String) -> Unit
): Modifier = pointerInput(anchor, widget.id, widget.bounds, cellStepX, cellStepY) {
    var dragX = 0f
    var dragY = 0f
    var lastWidth = widget.bounds.widthCells
    var lastHeight = widget.bounds.heightCells
    detectDragGestures(
        onDragStart = {
            dragX = 0f
            dragY = 0f
            lastWidth = widget.bounds.widthCells
            lastHeight = widget.bounds.heightCells
            onWidgetSelected(widget.id)
        },
        onDrag = { change, dragAmount ->
            dragX += dragAmount.x
            dragY += dragAmount.y
            val target = widget.resizeTarget(
                anchor = anchor,
                dragX = dragX,
                dragY = dragY,
                cellStepX = cellStepX,
                cellStepY = cellStepY
            )
            if (target.widthCells != lastWidth || target.heightCells != lastHeight) {
                lastWidth = target.widthCells
                lastHeight = target.heightCells
                onWidgetResizePreview(widget.id, target.widthCells, target.heightCells)
            }
            change.consume()
        },
        onDragCancel = {
            dragX = 0f
            dragY = 0f
            onWidgetResizeCancel(widget.id)
        },
        onDragEnd = {
            val target = widget.resizeTarget(
                anchor = anchor,
                dragX = dragX,
                dragY = dragY,
                cellStepX = cellStepX,
                cellStepY = cellStepY
            )
            onWidgetResizeCommit(widget.id, target.widthCells, target.heightCells)
            dragX = 0f
            dragY = 0f
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DeleteBadge(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .size(StandBySpacing.widgetEditBadgeSize)
            .combinedClickable(onClick = onClick),
        shape = CircleShape,
        color = StandByColors.WidgetDeleteBadge
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "−",
                color = StandByColors.WidgetDeleteText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ClockWidgetContent(state: StandByUiState) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isCompact = maxWidth < StandBySpacing.ambientHeroContentWidth
        val primary = if (state.settings.nightModeVisual) StandByColors.NightText else StandByColors.TextPrimary
        val secondary = if (state.settings.nightModeVisual) StandByColors.NightTextMuted else StandByColors.TextSecondary
        val timeStyle = if (isCompact) {
            MaterialTheme.typography.displayMedium
        } else {
            MaterialTheme.typography.displayLarge
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            WidgetLabel(text = "Clock", isNight = state.settings.nightModeVisual)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(StandBySpacing.extraSmall)
            ) {
                Text(
                    text = state.timeText,
                    color = primary,
                    style = timeStyle,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
                Text(
                    text = state.dateText,
                    color = secondary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = StandBySpacing.widgetClockDateTopPadding)
                )
            }
        }
    }
}

@Composable
private fun BatteryWidgetContent(state: StandByUiState) {
    val batteryState = state.batteryState
    val progress = batteryState.clampedPercentage / 100f
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        WidgetLabel(text = if (batteryState.isCharging) "Charging" else "Battery", isNight = state.settings.nightModeVisual)
        Text(
            text = "${batteryState.clampedPercentage}%",
            color = if (state.settings.nightModeVisual) StandByColors.NightText else StandByColors.TextPrimary,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Black,
            maxLines = 1
        )
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(StandBySpacing.widgetProgressHeight)
                .clip(StandByPillShape),
            color = if (state.settings.nightModeVisual) StandByColors.NightText else StandByColors.Accent,
            trackColor = if (state.settings.nightModeVisual) StandByColors.NightProgressTrack else StandByColors.ProgressTrack
        )
    }
}

@Composable
private fun LiveActivityWidgetContent(state: StandByUiState) {
    val firstCard = state.liveActivityCards.firstOrNull()
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            WidgetLabel(text = "Live Activities", isNight = state.settings.nightModeVisual)
            CountPill(count = state.liveActivityCards.size, isNight = state.settings.nightModeVisual)
        }

        if (firstCard == null) {
            Text(
                text = "No active cards",
                color = if (state.settings.nightModeVisual) StandByColors.NightTextMuted else StandByColors.TextMuted,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = "Shared runtime cards will appear here.",
                color = if (state.settings.nightModeVisual) StandByColors.NightTextMuted else StandByColors.TextSecondary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            LiveActivitySummary(card = firstCard, isNight = state.settings.nightModeVisual)
        }
    }
}

@Composable
private fun LiveActivitySummary(
    card: StandByLiveActivityCardUiState,
    isNight: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(StandBySpacing.small)) {
        Text(
            text = card.title,
            color = if (isNight) StandByColors.NightText else StandByColors.TextPrimary,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = card.subtitle.ifBlank { card.primaryText.ifBlank { "Active from shared runtime" } },
            color = if (isNight) StandByColors.NightTextMuted else StandByColors.TextSecondary,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        val progress = card.progress
        if (progress != null) {
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(StandBySpacing.widgetProgressHeight)
                    .clip(StandByPillShape),
                color = if (isNight) StandByColors.NightText else StandByColors.Accent,
                trackColor = if (isNight) StandByColors.NightProgressTrack else StandByColors.ProgressTrack
            )
        }
    }
}

@Composable
private fun DateWidgetContent(state: StandByUiState) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        WidgetLabel(text = "Today", isNight = state.settings.nightModeVisual)
        Text(
            text = state.dateText,
            color = if (state.settings.nightModeVisual) StandByColors.NightText else StandByColors.TextPrimary,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Black,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "Video-style widget surface",
            color = if (state.settings.nightModeVisual) StandByColors.NightTextMuted else StandByColors.TextMuted,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1
        )
    }
}

@Composable
private fun DeviceStatusWidgetContent(state: StandByUiState) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        WidgetLabel(text = "StandBy", isNight = state.settings.nightModeVisual)
        StatusText(
            label = "Mode",
            value = "Manual",
            isNight = state.settings.nightModeVisual
        )
        StatusText(
            label = "Cards",
            value = state.liveActivityCards.size.toString(),
            isNight = state.settings.nightModeVisual
        )
    }
}

@Composable
private fun WidgetLabel(
    text: String,
    isNight: Boolean = false
) {
    Text(
        text = text.uppercase(),
        color = if (isNight) StandByColors.NightTextMuted else StandByColors.TextMuted,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun CountPill(
    count: Int,
    isNight: Boolean = false
) {
    Surface(
        shape = StandByPillShape,
        color = if (isNight) StandByColors.NightGlass else StandByColors.WidgetChip
    ) {
        Text(
            text = count.toString(),
            modifier = Modifier.padding(
                horizontal = StandBySpacing.chipHorizontalPadding,
                vertical = StandBySpacing.chipVerticalPadding
            ),
            color = if (isNight) StandByColors.NightText else StandByColors.TextPrimary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            maxLines = 1
        )
    }
}

@Composable
private fun StatusText(
    label: String,
    value: String,
    isNight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = if (isNight) StandByColors.NightTextMuted else StandByColors.TextSecondary,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1
        )
        Text(
            text = value,
            color = if (isNight) StandByColors.NightText else StandByColors.TextPrimary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

private fun gridCellWidth(
    maxWidth: Dp,
    gap: Dp,
    columns: Int
): Dp {
    val totalGap = gap * (columns - 1).toFloat()
    return (maxWidth - totalGap) / columns.toFloat()
}

private fun gridCellHeight(
    maxHeight: Dp,
    gap: Dp,
    rows: Int
): Dp {
    val totalGap = gap * (rows - 1).toFloat()
    return (maxHeight - totalGap) / rows.toFloat()
}

private fun widgetLength(
    cellLength: Dp,
    gap: Dp,
    cells: Int
): Dp = (cellLength * cells.toFloat()) + (gap * (cells - 1).toFloat())

private fun cellOffset(
    cellLength: Dp,
    gap: Dp,
    index: Int
): Dp = (cellLength + gap) * index.toFloat()

private fun androidx.compose.ui.geometry.Offset.isBodyMoveStart(
    widthPx: Float,
    heightPx: Float,
    exclusionPx: Float
): Boolean {
    val safeExclusion = exclusionPx.coerceAtMost(widthPx / 2f).coerceAtMost(heightPx / 2f)
    val inRightResizeZone = x >= widthPx - safeExclusion
    val inBottomResizeZone = y >= heightPx - safeExclusion
    val inDeleteBadgeZone = x >= widthPx - safeExclusion && y <= safeExclusion
    return !inRightResizeZone && !inBottomResizeZone && !inDeleteBadgeZone
}

private fun StandByWidgetInstance.resizeTarget(
    anchor: StandByWidgetResizeAnchor,
    dragX: Float,
    dragY: Float,
    cellStepX: Float,
    cellStepY: Float
): StandByWidgetBounds {
    val widthDelta = when (anchor) {
        StandByWidgetResizeAnchor.Right,
        StandByWidgetResizeAnchor.BottomEnd -> dragX.toCellDelta(cellStepX)
        StandByWidgetResizeAnchor.Bottom -> 0
    }
    val heightDelta = when (anchor) {
        StandByWidgetResizeAnchor.Bottom,
        StandByWidgetResizeAnchor.BottomEnd -> dragY.toCellDelta(cellStepY)
        StandByWidgetResizeAnchor.Right -> 0
    }
    return bounds.copy(
        widthCells = bounds.widthCells + widthDelta,
        heightCells = bounds.heightCells + heightDelta
    )
}

private fun Float.toCellDelta(cellStep: Float): Int = when {
    cellStep <= 0f -> 0
    else -> (this / cellStep).roundToInt()
}
