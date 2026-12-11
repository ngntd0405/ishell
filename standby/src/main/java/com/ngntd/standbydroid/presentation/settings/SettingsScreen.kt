package com.ngntd.standbydroid.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ngntd.standbydroid.presentation.theme.StandByColors
import com.ngntd.standbydroid.presentation.theme.StandBySpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = StandByColors.OledBlack,
        topBar = {
            TopAppBar(
                title = { Text("iShell StandBy settings", color = StandByColors.TextPrimary) },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
                        Text("Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = StandByColors.OledBlack)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(StandBySpacing.screenPadding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(StandBySpacing.medium)
        ) {
            SettingSwitch(
                title = "StandBy enabled",
                subtitle = "Enable the manual StandBy preview entry point. No background auto-launch is used.",
                checked = state.settings.standByEnabled,
                onCheckedChange = viewModel::setStandByEnabled
            )
            SettingInfo(
                title = "OLED dark visuals",
                subtitle = "Fixed for this MVP. iShell StandBy always uses a dark AMOLED-friendly surface."
            )
            SettingSwitch(
                title = "Dim visual layer",
                subtitle = "Apply a subtle dim overlay in StandBy mode.",
                checked = state.settings.dimVisual,
                onCheckedChange = viewModel::setDimVisual
            )
            SettingSwitch(
                title = "Night mode visual",
                subtitle = "Use a low-intensity red tint for night viewing.",
                checked = state.settings.nightModeVisual,
                onCheckedChange = viewModel::setNightModeVisual
            )
            SettingSwitch(
                title = "Keep screen awake",
                subtitle = "Keep the display awake while the StandBy screen is active.",
                checked = state.settings.keepScreenAwake,
                onCheckedChange = viewModel::setKeepScreenAwake
            )

            Card(
                shape = RoundedCornerShape(StandBySpacing.cardRadius),
                colors = CardDefaults.cardColors(containerColor = StandByColors.Card)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(StandBySpacing.large),
                    verticalArrangement = Arrangement.spacedBy(StandBySpacing.small)
                ) {
                    Text(
                        text = "MVP boundary",
                        style = MaterialTheme.typography.titleMedium,
                        color = StandByColors.TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "No overlay permission, notification listener, accessibility service, or background auto-launch is used in this version.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StandByColors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingInfo(
    title: String,
    subtitle: String
) {
    Card(
        shape = RoundedCornerShape(StandBySpacing.cardRadius),
        colors = CardDefaults.cardColors(containerColor = StandByColors.Card)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(StandBySpacing.large),
            verticalArrangement = Arrangement.spacedBy(StandBySpacing.extraSmall)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = StandByColors.TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = StandByColors.TextSecondary
            )
        }
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(StandBySpacing.cardRadius),
        colors = CardDefaults.cardColors(containerColor = StandByColors.Card)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(StandBySpacing.large),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(StandBySpacing.extraSmall)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = StandByColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StandByColors.TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(StandBySpacing.medium))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}
