package com.ngntd.standbydroid.presentation.standby.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import com.ngntd.standbydroid.core.battery.BatteryState
import com.ngntd.standbydroid.presentation.theme.StandByColors
import com.ngntd.standbydroid.presentation.theme.StandByPillShape
import com.ngntd.standbydroid.presentation.theme.StandBySpacing

@Composable
fun StandByBatteryCard(
    batteryState: BatteryState,
    modifier: Modifier = Modifier
) {
    val progress = batteryState.clampedPercentage / 100f

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(StandBySpacing.cardRadius),
        colors = CardDefaults.cardColors(containerColor = StandByColors.Card)
    ) {
        Column(
            modifier = Modifier.padding(StandBySpacing.large),
            verticalArrangement = Arrangement.spacedBy(StandBySpacing.medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (batteryState.isCharging) "Charging" else "Battery",
                    color = StandByColors.TextSecondary,
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = "${batteryState.clampedPercentage}%",
                    color = StandByColors.TextPrimary,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(StandBySpacing.progressHeight)
                    .clip(StandByPillShape),
                color = StandByColors.Accent,
                trackColor = StandByColors.Glass
            )
            Spacer(modifier = Modifier.height(StandBySpacing.hairline))
        }
    }
}
