package com.ngntd.standbydroid.presentation.standby.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Color
import com.ngntd.standbydroid.presentation.standby.StandByUiState
import com.ngntd.standbydroid.presentation.theme.StandByColors
import com.ngntd.standbydroid.presentation.theme.StandBySpacing

private enum class ClockFaceStyle(
    val title: String,
    val subtitle: String
) {
    Digital("Digital", "Large time and date"),
    Analog("Analog", "Classic face"),
    World("World", "Compact city clocks"),
    Minimal("Minimal", "Simple night face")
}

@Composable
fun StandByClockFacesSurface(
    state: StandByUiState,
    modifier: Modifier = Modifier
) {
    val isNight = state.settings.nightModeVisual
    var selectedFace by rememberSaveable { mutableStateOf(ClockFaceStyle.Digital.ordinal) }
    val currentFace = ClockFaceStyle.entries[selectedFace]
    val primary = if (isNight) StandByColors.NightText else StandByColors.TextPrimary
    val secondary = if (isNight) StandByColors.NightTextMuted else StandByColors.TextSecondary
    val panel = if (isNight) StandByColors.NightCard else StandByColors.WidgetCard

    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(StandBySpacing.screenPadding),
        horizontalArrangement = Arrangement.spacedBy(StandBySpacing.extraLarge),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier
                .weight(1.15f)
                .fillMaxHeight(),
            shape = RoundedCornerShape(StandBySpacing.clockFacePanelRadius),
            color = panel
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(StandBySpacing.clockFacePanelPadding)
            ) {
                when (currentFace) {
                    ClockFaceStyle.Digital -> DigitalHeroFace(state, primary, secondary)
                    ClockFaceStyle.Analog -> AnalogHeroFace(state, primary, secondary)
                    ClockFaceStyle.World -> WorldHeroFace(state, primary, secondary)
                    ClockFaceStyle.Minimal -> MinimalHeroFace(state, primary, secondary)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(0.85f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(StandBySpacing.medium),
            horizontalAlignment = Alignment.End
        ) {
            ClockFacePreviewCard(
                face = ClockFaceStyle.Digital,
                isSelected = currentFace == ClockFaceStyle.Digital,
                isNight = isNight,
                onClick = { selectedFace = ClockFaceStyle.Digital.ordinal }
            )
            ClockFacePreviewCard(
                face = ClockFaceStyle.Analog,
                isSelected = currentFace == ClockFaceStyle.Analog,
                isNight = isNight,
                onClick = { selectedFace = ClockFaceStyle.Analog.ordinal }
            )
            ClockFacePreviewCard(
                face = ClockFaceStyle.World,
                isSelected = currentFace == ClockFaceStyle.World,
                isNight = isNight,
                onClick = { selectedFace = ClockFaceStyle.World.ordinal }
            )
            ClockFacePreviewCard(
                face = ClockFaceStyle.Minimal,
                isSelected = currentFace == ClockFaceStyle.Minimal,
                isNight = isNight,
                onClick = { selectedFace = ClockFaceStyle.Minimal.ordinal }
            )
        }
    }
}

@Composable
private fun DigitalHeroFace(
    state: StandByUiState,
    primary: Color,
    secondary: Color
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "DIGITAL",
            color = secondary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            maxLines = 1
        )
        Text(
            text = state.timeText,
            color = primary,
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Start,
            maxLines = 1
        )
        Column(verticalArrangement = Arrangement.spacedBy(StandBySpacing.extraSmall)) {
            Text(
                text = state.dateText,
                color = secondary,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (state.batteryState.isCharging) "Charging • ${state.batteryState.clampedPercentage}%" else "Battery • ${state.batteryState.clampedPercentage}%",
                color = secondary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AnalogHeroFace(
    state: StandByUiState,
    primary: Color,
    secondary: Color
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "ANALOG",
            color = secondary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            maxLines = 1
        )
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(StandBySpacing.clockFaceAnalogSize)
                    .clip(CircleShape)
                    .background(StandByColors.ProgressTrack),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(StandBySpacing.hairline)
                        .height(StandBySpacing.clockFaceAnalogSize * 0.34f)
                        .clip(CircleShape)
                        .background(primary)
                        .align(Alignment.TopCenter)
                )
                Box(
                    modifier = Modifier
                        .width(StandBySpacing.hairline)
                        .height(StandBySpacing.clockFaceAnalogSize * 0.24f)
                        .clip(CircleShape)
                        .background(primary)
                        .align(Alignment.CenterEnd)
                )
                Box(
                    modifier = Modifier
                        .size(StandBySpacing.clockFaceDotSize)
                        .clip(CircleShape)
                        .background(primary)
                )
            }
        }
        Text(
            text = state.dateText,
            color = secondary,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WorldHeroFace(
    state: StandByUiState,
    primary: Color,
    secondary: Color
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "WORLD",
            color = secondary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            maxLines = 1
        )
        Column(verticalArrangement = Arrangement.spacedBy(StandBySpacing.medium)) {
            WorldClockRow(city = "Ho Chi Minh City", time = state.timeText, primary = primary, secondary = secondary)
            WorldClockRow(city = "London", time = "09:10", primary = primary, secondary = secondary)
            WorldClockRow(city = "Tokyo", time = "15:10", primary = primary, secondary = secondary)
        }
        Text(
            text = state.dateText,
            color = secondary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MinimalHeroFace(
    state: StandByUiState,
    primary: Color,
    secondary: Color
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "MINIMAL",
            color = secondary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            maxLines = 1
        )
        Text(
            text = state.timeText,
            color = primary,
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Black,
            maxLines = 1
        )
        Text(
            text = state.dateText,
            color = secondary,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ClockFacePreviewCard(
    face: ClockFaceStyle,
    isSelected: Boolean,
    isNight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = if (isNight) StandByColors.NightText else StandByColors.TextPrimary
    val secondary = if (isNight) StandByColors.NightTextMuted else StandByColors.TextSecondary
    val panel = if (isNight) StandByColors.NightCard else StandByColors.WidgetCard

    Surface(
        modifier = modifier
            .width(StandBySpacing.clockFacePreviewWidth)
            .height(StandBySpacing.clockFacePreviewHeight)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(StandBySpacing.clockFacePanelRadius),
        color = if (isSelected) {
            if (isNight) StandByColors.NightGlass else StandByColors.WidgetCardSelected
        } else {
            panel
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(StandBySpacing.clockFacePanelPadding),
            horizontalArrangement = Arrangement.spacedBy(StandBySpacing.large),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(StandBySpacing.clockFaceAnalogSize * 0.48f)
                    .clip(CircleShape)
                    .background(StandByColors.ProgressTrack),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(StandBySpacing.hairline)
                        .height(StandBySpacing.clockFaceAnalogSize * 0.16f)
                        .clip(CircleShape)
                        .background(primary)
                        .align(Alignment.TopCenter)
                )
                Box(
                    modifier = Modifier
                        .size(StandBySpacing.clockFaceDotSize)
                        .clip(CircleShape)
                        .background(primary)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(StandBySpacing.extraSmall)) {
                Text(
                    text = face.title,
                    color = primary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
                Text(
                    text = face.subtitle,
                    color = secondary,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun WorldClockRow(
    city: String,
    time: String,
    primary: Color,
    secondary: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = city,
            color = secondary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = time,
            color = primary,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            maxLines = 1
        )
    }
}
