package com.ngntd.standbydroid.presentation.standby.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.ngntd.standbydroid.core.battery.BatteryState
import com.ngntd.standbydroid.presentation.theme.StandByColors
import com.ngntd.standbydroid.presentation.theme.StandByPillShape
import com.ngntd.standbydroid.presentation.theme.StandBySpacing

@Composable
fun StandByClock(
    timeText: String,
    secondsText: String,
    dateText: String,
    batteryState: BatteryState,
    onExit: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = StandBySpacing.screenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "iShell StandBy",
                color = StandByColors.TextMuted,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(StandBySpacing.small))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = timeText,
                    color = StandByColors.ClockBlue,
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
                Spacer(modifier = Modifier.width(StandBySpacing.clockSecondsGap))
                Text(
                    text = secondsText,
                    color = StandByColors.TextMuted,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = StandBySpacing.clockSecondsBaselinePadding)
                )
            }
            Text(
                text = dateText,
                color = StandByColors.TextSecondary,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                letterSpacing = MaterialTheme.typography.titleLarge.letterSpacing,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(StandBySpacing.large),
            shape = StandByPillShape,
            color = StandByColors.Glass
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = StandBySpacing.chipHorizontalPadding,
                    vertical = StandBySpacing.chipVerticalPadding
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (batteryState.isCharging) "Charging" else "Battery",
                    color = StandByColors.TextSecondary,
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(StandBySpacing.small))
                Text(
                    text = "${batteryState.clampedPercentage}%",
                    color = StandByColors.TextPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            text = "Exit",
            color = StandByColors.TextMuted,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(StandBySpacing.large)
                .clickable(onClick = onExit)
        )

        Text(
            text = "Settings",
            color = StandByColors.TextMuted,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(StandBySpacing.large)
                .clickable(onClick = onOpenSettings)
        )
    }
}
