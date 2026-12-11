package com.ngntd.dynamicisland

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun AppleMediaControl(
    icon: ImageVector,
    contentDescription: String,
    size: Dp,
    onClick: () -> Unit
) {
    Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = Color.White,
        modifier = Modifier
            .size(size)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    )
}

@Composable
fun AppleMediaScrubber(
    positionMs: Float,
    durationMs: Float,
    onScrub: (Float, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeDuration = durationMs.coerceAtLeast(1f)
    val progress = (positionMs / safeDuration).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .height(22.dp)
            .pointerInput(safeDuration) {
                var latestPosition = positionMs.coerceIn(0f, safeDuration)
                fun xToPosition(x: Float): Float {
                    val width = size.width.toFloat().coerceAtLeast(1f)
                    return (x / width).coerceIn(0f, 1f) * safeDuration
                }

                detectDragGestures(
                    onDragStart = { offset ->
                        latestPosition = xToPosition(offset.x)
                        onScrub(latestPosition, false)
                    },
                    onDragEnd = { onScrub(latestPosition, true) },
                    onDragCancel = { onScrub(latestPosition, true) },
                    onDrag = { change, _ ->
                        latestPosition = xToPosition(change.position.x)
                        change.consume()
                        onScrub(latestPosition, false)
                    }
                )
            }
            .pointerInput(safeDuration) {
                fun xToPosition(x: Float): Float {
                    val width = size.width.toFloat().coerceAtLeast(1f)
                    return (x / width).coerceIn(0f, 1f) * safeDuration
                }

                detectTapGestures { offset ->
                    onScrub(xToPosition(offset.x), true)
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(Color.White.copy(alpha = 0.18f), CircleShape)
        )
        Box(
            Modifier
                .fillMaxWidth(progress)
                .height(4.dp)
                .background(Color.White, CircleShape)
        )
    }
}
