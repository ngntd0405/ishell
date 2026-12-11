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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.ngntd.standbydroid.presentation.standby.StandByUiState
import com.ngntd.standbydroid.presentation.theme.StandByColors
import com.ngntd.standbydroid.presentation.theme.StandBySpacing

private enum class AmbientAlbum(
    val title: String,
    val subtitle: String,
    val accentLabel: String,
    val normalGradient: List<Color>,
    val nightGradient: List<Color>
) {
    Nature(
        title = "Nature",
        subtitle = "Soft landscapes for StandBy.",
        accentLabel = "Ambient album",
        normalGradient = listOf(
            StandByColors.AmbientGreenStart,
            StandByColors.AmbientGreenMid,
            StandByColors.AmbientGreenEnd
        ),
        nightGradient = listOf(
            StandByColors.NightBackgroundStart,
            StandByColors.NightBackgroundMid,
            StandByColors.NightBackgroundEnd
        )
    ),
    Cities(
        title = "Cities",
        subtitle = "Night skylines and neon streets.",
        accentLabel = "Urban collection",
        normalGradient = listOf(
            StandByColors.AmbientBlueStart,
            StandByColors.AmbientBlueMid,
            StandByColors.AmbientBlueEnd
        ),
        nightGradient = listOf(
            StandByColors.NightBackgroundStart,
            StandByColors.NightBackgroundMid,
            StandByColors.NightBackgroundEnd
        )
    ),
    Favorites(
        title = "Favorites",
        subtitle = "Pinned memories and calm colors.",
        accentLabel = "Personal picks",
        normalGradient = listOf(
            StandByColors.AmbientPurpleStart,
            StandByColors.AmbientPurpleMid,
            StandByColors.AmbientPurpleEnd
        ),
        nightGradient = listOf(
            StandByColors.NightBackgroundStart,
            StandByColors.NightBackgroundMid,
            StandByColors.NightBackgroundEnd
        )
    )
}

@Composable
fun StandByAmbientPhotoSurface(
    state: StandByUiState,
    modifier: Modifier = Modifier
) {
    val isNight = state.settings.nightModeVisual
    var selectedAlbum by rememberSaveable { mutableStateOf(AmbientAlbum.Nature.ordinal) }
    val album = AmbientAlbum.entries[selectedAlbum]
    val accent = if (isNight) StandByColors.NightText else StandByColors.TextPrimary
    val muted = if (isNight) StandByColors.NightTextMuted else StandByColors.TextSecondary
    val chip = if (isNight) StandByColors.NightCard else StandByColors.Glass

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.linearGradient(colors = if (isNight) album.nightGradient else album.normalGradient))
            .padding(StandBySpacing.screenPadding),
        horizontalArrangement = Arrangement.spacedBy(StandBySpacing.extraLarge),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1.15f),
            verticalArrangement = Arrangement.spacedBy(StandBySpacing.ambientSurfaceContentGap)
        ) {
            Text(
                text = state.timeText,
                color = accent,
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )

            Surface(
                shape = RoundedCornerShape(StandBySpacing.ambientHeroChipRadius),
                color = chip
            ) {
                Column(
                    modifier = Modifier
                        .width(StandBySpacing.ambientHeroContentWidth)
                        .padding(
                            horizontal = StandBySpacing.photoAlbumChipHorizontalPadding,
                            vertical = StandBySpacing.photoAlbumChipVerticalPadding
                        ),
                    verticalArrangement = Arrangement.spacedBy(StandBySpacing.small)
                ) {
                    Text(
                        text = album.accentLabel,
                        color = muted,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                    Text(
                        text = album.title,
                        color = accent,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = album.subtitle,
                        color = muted,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(StandBySpacing.small)) {
                AmbientPill(
                    text = "Memories",
                    color = chip,
                    contentColor = muted
                )
                AmbientPill(
                    text = state.dateText,
                    color = chip,
                    contentColor = muted
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(0.85f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(StandBySpacing.medium),
            horizontalAlignment = Alignment.End
        ) {
            AmbientPreviewCard(
                album = AmbientAlbum.Nature,
                isSelected = selectedAlbum == AmbientAlbum.Nature.ordinal,
                isNight = isNight,
                onClick = { selectedAlbum = AmbientAlbum.Nature.ordinal }
            )
            AmbientPreviewCard(
                album = AmbientAlbum.Cities,
                isSelected = selectedAlbum == AmbientAlbum.Cities.ordinal,
                isNight = isNight,
                onClick = { selectedAlbum = AmbientAlbum.Cities.ordinal }
            )
            AmbientPreviewCard(
                album = AmbientAlbum.Favorites,
                isSelected = selectedAlbum == AmbientAlbum.Favorites.ordinal,
                isNight = isNight,
                onClick = { selectedAlbum = AmbientAlbum.Favorites.ordinal }
            )
        }
    }
}

@Composable
private fun AmbientPreviewCard(
    album: AmbientAlbum,
    isSelected: Boolean,
    isNight: Boolean,
    onClick: () -> Unit
) {
    val primary = if (isNight) StandByColors.NightText else StandByColors.TextPrimary
    val secondary = if (isNight) StandByColors.NightTextMuted else StandByColors.TextSecondary
    Surface(
        modifier = Modifier
            .width(StandBySpacing.ambientPreviewCardWidth)
            .height(StandBySpacing.ambientPreviewCardHeight)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(StandBySpacing.ambientPreviewCardRadius),
        color = if (isSelected) {
            if (isNight) StandByColors.NightGlass else StandByColors.WidgetCardSelected
        } else {
            if (isNight) StandByColors.NightCard else StandByColors.Glass
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(colors = if (isNight) album.nightGradient else album.normalGradient))
                .padding(StandBySpacing.ambientPreviewCardPadding)
        ) {
            Column(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalArrangement = Arrangement.spacedBy(StandBySpacing.extraSmall)
            ) {
                Text(
                    text = album.title,
                    color = primary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
                Text(
                    text = album.subtitle,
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
private fun AmbientPill(
    text: String,
    color: Color,
    contentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(StandBySpacing.photoAlbumChipRadius),
        color = color
    ) {
        Text(
            text = text,
            color = contentColor,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(
                horizontal = StandBySpacing.medium,
                vertical = StandBySpacing.small
            ),
            maxLines = 1
        )
    }
}
