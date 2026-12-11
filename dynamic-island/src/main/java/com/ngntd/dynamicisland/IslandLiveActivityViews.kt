package com.ngntd.dynamicisland

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ngntd.liveactivity.model.LiveActivityType
import com.ngntd.liveactivity.surface.island.IslandCompactState
import com.ngntd.liveactivity.surface.island.IslandExpandedState

private fun liveActivityAccent(type: LiveActivityType): Color = when (type) {
    LiveActivityType.Music -> Color(0xFFE53935)
    LiveActivityType.Download -> Color(0xFF64D2FF)
    LiveActivityType.Timer -> Color(0xFFFFD60A)
    LiveActivityType.Charging -> Color(0xFF32D74B)
}

@Composable
private fun LiveActivityBadge(type: LiveActivityType, iconKey: String?, size: Dp, accent: Color) {
    Box(
        modifier = Modifier
            .size(size)
            .background(accent.copy(alpha = 0.22f), RoundedCornerShape(size / 4)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = iconKey?.firstOrNull()?.uppercase() ?: type.name.first().toString(),
            color = accent,
            fontFamily = IslandFontBold,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.34f).sp
        )
    }
}

@Composable
private fun LiveActivityProgressBar(
    fraction: Float,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(4.dp)
            .background(Color.White.copy(alpha = 0.16f), CircleShape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .background(accent, CircleShape)
        )
    }
}

@Composable
fun LiveActivityCompactView(activity: IslandCompactState, isAnimationActive: Boolean) {
    val accent = liveActivityAccent(activity.type)
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LiveActivityBadge(type = activity.type, iconKey = activity.iconKey, size = 28.dp, accent = accent)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(
                text = activity.title,
                color = Color.White,
                fontFamily = IslandFontBold,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (activity.subtitle.isNotBlank()) {
                Text(
                    text = activity.subtitle,
                    color = Color.White.copy(alpha = 0.58f),
                    fontFamily = IslandFontBold,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        if (activity.type == LiveActivityType.Music) {
            if (isAnimationActive) {
                RealWaveform(accent)
            } else {
                Spacer(Modifier.width(31.dp).height(18.dp))
            }
        } else {
            LiveActivityProgressBar(
                fraction = activity.progressFraction,
                accent = accent,
                modifier = Modifier.width(48.dp)
            )
        }
    }
}

@Composable
fun LiveActivityExpandedView(
    activity: IslandExpandedState,
    isAnimationActive: Boolean,
    onEvent: (IslandEvent) -> Unit
) {
    val accent = liveActivityAccent(activity.type)

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 13.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LiveActivityBadge(type = activity.type, iconKey = activity.iconKey, size = 52.dp, accent = accent)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = activity.title,
                    color = Color.White,
                    fontFamily = IslandFontBold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = activity.subtitle,
                    color = Color.White.copy(alpha = 0.56f),
                    fontFamily = IslandFontBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (activity.type == LiveActivityType.Music) {
                if (isAnimationActive) {
                    RealWaveform(accent)
                } else {
                    Spacer(Modifier.width(31.dp).height(18.dp))
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        LiveActivityProgressBar(
            fraction = activity.progressFraction,
            accent = accent,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${(activity.progressFraction.coerceIn(0f, 1f) * 100).toInt()}%",
                color = Color.White.copy(alpha = 0.62f),
                fontSize = 11.sp,
                fontFamily = IslandFontBold
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = activity.secondaryText,
                color = Color.White.copy(alpha = 0.62f),
                fontSize = 11.sp,
                fontFamily = IslandFontBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.weight(1f))
        if (activity.type == LiveActivityType.Music) {
            Box(modifier = Modifier.fillMaxWidth().height(40.dp)) {
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(42.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppleMediaControl(Icons.Filled.FastRewind, "Previous", 30.dp) {
                        onEvent(IslandEvent.OnLiveActivityAction(LiveActivityAction.SKIP_PREVIOUS, activity.id.value))
                    }
                    AppleMediaControl(
                        Icons.Filled.Pause,
                        "Play or pause",
                        36.dp
                    ) {
                        onEvent(IslandEvent.OnLiveActivityAction(LiveActivityAction.PLAY_PAUSE, activity.id.value))
                    }
                    AppleMediaControl(Icons.Filled.FastForward, "Next", 30.dp) {
                        onEvent(IslandEvent.OnLiveActivityAction(LiveActivityAction.SKIP_NEXT, activity.id.value))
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
}
