package com.ngntd.standbydroid.presentation.standby.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.ngntd.standbydroid.presentation.theme.StandByColors
import com.ngntd.standbydroid.presentation.theme.StandBySpacing

@Composable
fun StandByInfoCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(StandBySpacing.cardRadius),
        colors = CardDefaults.cardColors(containerColor = StandByColors.Card)
    ) {
        Column(
            modifier = Modifier.padding(StandBySpacing.large),
            verticalArrangement = Arrangement.spacedBy(StandBySpacing.small)
        ) {
            Text(
                text = title,
                color = StandByColors.TextSecondary,
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = value,
                color = StandByColors.TextPrimary,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black
            )
            Text(
                text = subtitle,
                color = StandByColors.TextMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
