package com.ngntd.dynamicisland

import android.os.SystemClock
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Airplay
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun MediaExpandedView(
    target: IslandState.MediaExpanded,
    isAnimationActive: Boolean,
    onEvent: (IslandEvent) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 13.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MediaArtwork(target, 52.dp, RoundedCornerShape(12.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    target.song,
                    color = Color.White,
                    fontFamily = IslandFontBold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    target.artist,
                    color = Color.White.copy(alpha = 0.56f),
                    fontFamily = IslandFontBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (target.isPlaying) {
                if (isAnimationActive) {
                    RealWaveform(Color(0xFFE53935))
                } else {
                    Spacer(Modifier.width(31.dp).height(18.dp))
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        MediaTimeline(
            song = target.song,
            artist = target.artist,
            positionMs = target.position,
            durationMs = target.duration,
            isPlaying = target.isPlaying,
            isAnimationActive = isAnimationActive,
            onSeek = { onEvent(IslandEvent.SeekTo(it)) }
        )

        Spacer(Modifier.height(8.dp))
        Box(modifier = Modifier.fillMaxWidth().height(40.dp)) {
            Row(
                modifier = Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(42.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppleMediaControl(Icons.Filled.FastRewind, "Previous", 30.dp) {
                    onEvent(IslandEvent.SkipPrev)
                }
                AppleMediaControl(
                    if (target.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    "Play or pause",
                    36.dp
                ) {
                    onEvent(IslandEvent.TogglePlayPause)
                }
                AppleMediaControl(Icons.Filled.FastForward, "Next", 30.dp) {
                    onEvent(IslandEvent.SkipNext)
                }
            }
            Icon(
                Icons.Filled.Airplay,
                contentDescription = "AirPlay",
                tint = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.align(Alignment.CenterEnd).size(23.dp)
            )
        }
    }
}

@Composable
private fun MediaTimeline(
    song: String,
    artist: String,
    positionMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    isAnimationActive: Boolean,
    onSeek: (Long) -> Unit
) {
    val initialRealtimeMs = SystemClock.elapsedRealtime()
    var anchorPositionMs by remember(song, artist, durationMs) {
        mutableLongStateOf(positionMs.coerceAtLeast(0L))
    }
    var anchorRealtimeMs by remember(song, artist, durationMs) {
        mutableLongStateOf(initialRealtimeMs)
    }
    var displayRealtimeMs by remember(song, artist, durationMs) {
        mutableLongStateOf(initialRealtimeMs)
    }

    LaunchedEffect(song, artist, durationMs, positionMs, isPlaying) {
        val nowMs = SystemClock.elapsedRealtime()
        anchorPositionMs = positionMs.coerceAtLeast(0L)
        anchorRealtimeMs = nowMs
        displayRealtimeMs = nowMs
    }

    LaunchedEffect(isPlaying, isAnimationActive, anchorPositionMs, anchorRealtimeMs, durationMs) {
        while (isPlaying && isAnimationActive) {
            displayRealtimeMs = SystemClock.elapsedRealtime()
            delay(IslandAnimationTokens.MediaProgressTickMs)
        }
        displayRealtimeMs = SystemClock.elapsedRealtime()
    }

    val currentPos = MediaProgressClock.displayPosition(
        anchorPositionMs = anchorPositionMs,
        anchorElapsedRealtimeMs = anchorRealtimeMs,
        nowElapsedRealtimeMs = displayRealtimeMs,
        isPlaying = isPlaying,
        durationMs = durationMs
    )

    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                formatTime(currentPos),
                color = Color.White.copy(alpha = 0.62f),
                fontSize = 11.sp,
                fontFamily = IslandFontBold
            )
            Spacer(Modifier.width(7.dp))
            AppleMediaScrubber(
                positionMs = currentPos.toFloat(),
                durationMs = durationMs.toFloat(),
                onScrub = { position, finished ->
                    val scrubbedPosition = position.toLong()
                        .coerceIn(0L, durationMs.takeIf { it > 0L } ?: Long.MAX_VALUE)
                    val nowMs = SystemClock.elapsedRealtime()
                    anchorPositionMs = scrubbedPosition
                    anchorRealtimeMs = nowMs
                    displayRealtimeMs = nowMs
                    if (finished) onSeek(scrubbedPosition)
                },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(7.dp))
            val remain = durationMs - currentPos
            Text(
                "-${formatTime(remain)}",
                color = Color.White.copy(alpha = 0.62f),
                fontSize = 11.sp,
                fontFamily = IslandFontBold
            )
    }
}

@Composable
fun MediaCompactView(target: IslandState.Media, badgeSize: Dp, isAnimationActive: Boolean) {
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MediaArtwork(target, badgeSize, CircleShape)
        Spacer(Modifier.weight(1f))
        if (target.isPlaying) {
            if (isAnimationActive) {
                RealWaveform(Color(0xFF32D74B))
            } else {
                Spacer(Modifier.width(31.dp).height(18.dp))
            }
        } else {
            Text(
                "\u23F8",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                fontFamily = IslandEmojiFont
            )
        }
    }
}

@Composable
private fun MediaArtwork(target: IslandState.MediaExpanded, size: Dp, shape: Shape) {
    if (target.artwork != null) {
        Image(
            bitmap = IslandArtworkCache.imageBitmapFor(target.artwork),
            contentDescription = null,
            modifier = Modifier.size(size).clip(shape),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            Modifier.size(size).background(Color.DarkGray, shape),
            contentAlignment = Alignment.Center
        ) {
            Text("\uD83C\uDFB5", fontSize = 22.sp)
        }
    }
}

@Composable
private fun MediaArtwork(target: IslandState.Media, size: Dp, shape: Shape) {
    if (target.artwork != null) {
        Image(
            bitmap = IslandArtworkCache.imageBitmapFor(target.artwork),
            contentDescription = null,
            modifier = Modifier
                .size(size)
                .clip(shape)
                .border(0.5.dp, Color.White.copy(0.2f), shape),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(Modifier.size(size).background(Color(0xFF1DB954), shape))
    }
}
