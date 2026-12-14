package com.neko.nekocomponent.ui.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.screens.playlist.PlaylistTrack
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.nekoRipple
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

@Composable
fun NekoTrackRow(
    track: PlaylistTrack,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(indication = nekoRipple(), interactionSource = null,onClick = onClick)
            .padding(horizontal = NekoDesign.spacing.pageInset, vertical = NekoDesign.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = if (track.isStarred) NekoDesign.colors.onSurfaceVariant.copy(alpha = 0.5f) else Color.Transparent,
            modifier = Modifier.size(16.dp),
        )

        Spacer(Modifier.width(16.dp))

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(track.coverColor),
        )

        Spacer(Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = NekoDesign.colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = track.artist,
                fontSize = 14.sp,
                color = NekoDesign.colors.onSurfaceVariant.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        IconButton(onClick = onMoreClick) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "更多",
                tint = NekoDesign.colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun NekoPlaylistSummary(){
    val playlistTrackCount by remember { mutableIntStateOf(15) }
    val playlistDurationMinutes by remember { mutableIntStateOf(90) }
    HorizontalDivider(
        modifier = Modifier.padding(start = 88.dp, end = 20.dp),
        color = NekoDesign.colors.onSurfaceVariant.copy(alpha = 0.08f),
    )
    Text(
        text = stringResource(R.string.nav_playlist_track_count,playlistTrackCount, playlistDurationMinutes),
        style = NekoDesign.typography.titleMedium,
        color = NekoDesign.colors.onSurface,
        modifier = Modifier.padding( horizontal = NekoDesign.spacing.pageInset + 32.dp, vertical = NekoDesign.spacing.small),
    )
    Spacer(Modifier.height(240.dp))
}

private val fakeTracks = listOf(
    PlaylistTrack(
        id = "1",
        title = "Neon Skyline",
        artist = "Neko Waves",
        coverColor = Color(0xFF6C5CE7),
        isStarred = true,
    ),
    PlaylistTrack(
        id = "2",
        title = "Midnight Tape",
        artist = "Luna Park",
        coverColor = Color(0xFF00B894),
        isStarred = true,
    ),
    PlaylistTrack(
        id = "3",
        title = "Rainy Window",
        artist = "Soft Beats",
        coverColor = Color(0xFFE17055),
        isStarred = true,
    ),
    PlaylistTrack(
        id = "4",
        title = "Sunset Drive",
        artist = "Chill Factory",
        coverColor = Color(0xFF0984E3),
        isStarred = false,
    ),
)

@PreviewLightDark
@Composable
private fun PlayListScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            // solo
//            NekoTrackRow(
//                track = fakeTracks.first(),
//                onClick = {},
//                onMoreClick = {},
//            )

            // foreach
            Column{
                fakeTracks.forEach { track ->
                    NekoTrackRow(
                        track = track,
                        onClick = {},
                        onMoreClick = {},
                    )
                }
                NekoPlaylistSummary()
            }
        }
    }
}