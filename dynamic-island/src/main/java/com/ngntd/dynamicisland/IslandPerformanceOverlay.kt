package com.ngntd.dynamicisland

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun IslandPerformanceOverlay(
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return

    var fps by remember { mutableIntStateOf(0) }
    var displayedJankFrames by remember { mutableIntStateOf(0) }
    var frameCount by remember { mutableIntStateOf(0) }
    var jankFrames by remember { mutableIntStateOf(0) }
    var lastFrameNanos by remember { mutableLongStateOf(0L) }
    var windowStartNanos by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos > 0L) {
                    val frameMs = (frameNanos - lastFrameNanos) / 1_000_000L
                    if (frameMs > IslandAnimationTokens.FrameClockMs * 2) {
                        jankFrames += 1
                    }
                }

                if (windowStartNanos == 0L) {
                    windowStartNanos = frameNanos
                }

                frameCount += 1
                if (frameNanos - windowStartNanos >= 1_000_000_000L) {
                    fps = frameCount
                    displayedJankFrames = jankFrames
                    frameCount = 0
                    jankFrames = 0
                    windowStartNanos = frameNanos
                }

                lastFrameNanos = frameNanos
            }
        }
    }

    Row(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.72f), RoundedCornerShape(8.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("FPS $fps", color = Color(0xFF32D74B), fontSize = 9.sp)
        Text("Jank $displayedJankFrames", color = Color(0xFFFFD60A), fontSize = 9.sp)
    }
}
