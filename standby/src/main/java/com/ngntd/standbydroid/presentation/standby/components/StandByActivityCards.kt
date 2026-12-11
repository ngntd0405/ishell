package com.ngntd.standbydroid.presentation.standby.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.ngntd.standbydroid.presentation.liveactivity.StandByLiveActivityCardPriority
import com.ngntd.standbydroid.presentation.liveactivity.StandByLiveActivityCardStatus
import com.ngntd.standbydroid.presentation.liveactivity.StandByLiveActivityCardType
import com.ngntd.standbydroid.presentation.liveactivity.StandByLiveActivityCardUiState
import com.ngntd.standbydroid.presentation.theme.StandByColors
import com.ngntd.standbydroid.presentation.theme.StandByPillShape
import com.ngntd.standbydroid.presentation.theme.StandBySpacing

@Composable
fun StandByActivityCards(
    cards: List<StandByLiveActivityCardUiState>
) {
    if (cards.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(StandBySpacing.screenPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "No live activities",
                    color = StandByColors.TextPrimary,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(StandBySpacing.small))
                Text(
                    text = "StandBy will show shared iShell cards here when they are active.",
                    color = StandByColors.TextSecondary,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = StandBySpacing.screenPadding),
            contentPadding = PaddingValues(vertical = StandBySpacing.screenPadding),
            verticalArrangement = Arrangement.spacedBy(StandBySpacing.medium, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(
                items = cards,
                key = { card -> card.id }
            ) { card ->
                ActivityCard(card = card)
            }
        }
    }
}

@Composable
private fun ActivityCard(card: StandByLiveActivityCardUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(StandBySpacing.activityCardWidthFraction),
        shape = RoundedCornerShape(StandBySpacing.cardRadius),
        colors = CardDefaults.cardColors(containerColor = StandByColors.CardElevated)
    ) {
        Column(
            modifier = Modifier.padding(StandBySpacing.activityCardPadding),
            verticalArrangement = Arrangement.spacedBy(StandBySpacing.medium)
        ) {
            ActivityCardHeader(card = card)
            ActivityCardBody(card = card)
            ActivityProgress(card = card)
        }
    }
}

@Composable
private fun ActivityCardHeader(card: StandByLiveActivityCardUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ActivityTypeChip(card = card)
        ActivityStatusChip(
            status = card.status,
            priority = card.priority
        )
    }
}

@Composable
private fun ActivityTypeChip(card: StandByLiveActivityCardUiState) {
    val label = card.iconKey.ifBlank { card.type.label }
    Surface(
        shape = StandByPillShape,
        color = StandByColors.Glass
    ) {
        Text(
            text = label.uppercase(),
            modifier = Modifier.padding(
                horizontal = StandBySpacing.chipHorizontalPadding,
                vertical = StandBySpacing.chipVerticalPadding
            ),
            color = StandByColors.TextSecondary,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ActivityStatusChip(
    status: StandByLiveActivityCardStatus,
    priority: StandByLiveActivityCardPriority
) {
    val label = statusLabel(status = status, priority = priority)
    val color = statusColor(status = status, priority = priority)

    Surface(
        shape = StandByPillShape,
        color = color.copy(alpha = StandByColors.StatusChipBackgroundAlpha)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(
                horizontal = StandBySpacing.chipHorizontalPadding,
                vertical = StandBySpacing.chipVerticalPadding
            ),
            color = color,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun ActivityCardBody(card: StandByLiveActivityCardUiState) {
    Column(
        verticalArrangement = Arrangement.spacedBy(StandBySpacing.small)
    ) {
        Text(
            text = card.title,
            color = StandByColors.TextPrimary,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (card.subtitle.isNotBlank()) {
            Text(
                text = card.subtitle,
                color = StandByColors.TextSecondary,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (card.primaryText.isNotBlank() || card.secondaryText.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = StandBySpacing.small),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = card.primaryText.ifBlank { card.title },
                    color = StandByColors.TextPrimary,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (card.secondaryText.isNotBlank()) {
                    Spacer(modifier = Modifier.width(StandBySpacing.large))
                    Text(
                        text = card.secondaryText,
                        color = StandByColors.TextMuted,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ActivityProgress(card: StandByLiveActivityCardUiState) {
    val progress = card.progress?.coerceIn(0f, 1f) ?: return
    val percent = (progress * 100).toInt().coerceIn(0, 100)

    Column(
        verticalArrangement = Arrangement.spacedBy(StandBySpacing.small)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Progress",
                color = StandByColors.TextMuted,
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = "$percent%",
                color = StandByColors.TextSecondary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(StandBySpacing.progressHeight)
                .clip(StandByPillShape),
            color = StandByColors.Accent,
            trackColor = StandByColors.ProgressTrack
        )
    }
}

private val StandByLiveActivityCardType.label: String
    get() = when (this) {
        StandByLiveActivityCardType.Timer -> "Timer"
        StandByLiveActivityCardType.Music -> "Music"
        StandByLiveActivityCardType.Charging -> "Charge"
        StandByLiveActivityCardType.Download -> "Download"
        StandByLiveActivityCardType.Navigation -> "Route"
        StandByLiveActivityCardType.Delivery -> "Delivery"
        StandByLiveActivityCardType.Workout -> "Workout"
        StandByLiveActivityCardType.Generic -> "Activity"
    }

private fun statusLabel(
    status: StandByLiveActivityCardStatus,
    priority: StandByLiveActivityCardPriority
): String = when {
    priority == StandByLiveActivityCardPriority.Critical -> "Critical"
    priority == StandByLiveActivityCardPriority.High -> "High"
    status == StandByLiveActivityCardStatus.Created -> "Created"
    status == StandByLiveActivityCardStatus.Paused -> "Paused"
    status == StandByLiveActivityCardStatus.Completed -> "Done"
    status == StandByLiveActivityCardStatus.Cancelled -> "Cancelled"
    status == StandByLiveActivityCardStatus.Expired -> "Expired"
    status == StandByLiveActivityCardStatus.Failed -> "Failed"
    status == StandByLiveActivityCardStatus.Unknown -> "Unknown"
    else -> "Live"
}

private fun statusColor(
    status: StandByLiveActivityCardStatus,
    priority: StandByLiveActivityCardPriority
): Color = when {
    priority == StandByLiveActivityCardPriority.Critical -> StandByColors.StatusCritical
    priority == StandByLiveActivityCardPriority.High -> StandByColors.StatusHigh
    status == StandByLiveActivityCardStatus.Completed -> StandByColors.StatusDone
    status == StandByLiveActivityCardStatus.Cancelled -> StandByColors.StatusMuted
    status == StandByLiveActivityCardStatus.Expired -> StandByColors.StatusMuted
    status == StandByLiveActivityCardStatus.Failed -> StandByColors.StatusCritical
    status == StandByLiveActivityCardStatus.Paused -> StandByColors.StatusPaused
    else -> StandByColors.Accent
}
