package com.ngntd.standbydroid.presentation.main

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ngntd.standbydroid.presentation.theme.StandByColors
import com.ngntd.standbydroid.presentation.theme.StandBySpacing

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onOpenStandBy: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StandByColors.OledBlack)
            .padding(StandBySpacing.screenPadding),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(StandBySpacing.large),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "iShell StandBy",
                style = MaterialTheme.typography.displayMedium,
                color = StandByColors.TextPrimary,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "A clean OLED StandBy preview for Android.",
                style = MaterialTheme.typography.titleMedium,
                color = StandByColors.TextSecondary
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Enable StandBy",
                                style = MaterialTheme.typography.titleLarge,
                                color = StandByColors.TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(StandBySpacing.extraSmall))
                            Text(
                                text = "Manual MVP mode. No background auto-launch is enabled.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = StandByColors.TextSecondary
                            )
                        }
                        Switch(
                            checked = state.settings.standByEnabled,
                            onCheckedChange = viewModel::setStandByEnabled
                        )
                    }

                    StatusLine(label = "Battery", value = "${state.batteryState.clampedPercentage}%")
                    StatusLine(label = "Charging", value = if (state.batteryState.isCharging) "Yes" else "No")
                    StatusLine(label = "Orientation", value = state.orientationState.label)
                    StatusLine(label = "Ready", value = if (state.conditionsMet) "Charging + landscape" else "Manual preview available")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(StandBySpacing.medium)) {
                Button(
                    enabled = state.settings.standByEnabled,
                    onClick = onOpenStandBy,
                    colors = ButtonDefaults.buttonColors(containerColor = StandByColors.Accent)
                ) {
                    Text(text = "Open StandBy")
                }
                OutlinedButton(onClick = onOpenSettings) {
                    Text(text = "Settings")
                }
            }
        }
    }
}

@Composable
private fun StatusLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = StandByColors.TextSecondary)
        Spacer(modifier = Modifier.width(StandBySpacing.medium))
        Text(text = value, color = StandByColors.TextPrimary, fontWeight = FontWeight.SemiBold)
    }
}
