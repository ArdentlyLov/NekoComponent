package com.neko.nekocomponent.screens.playlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTitleLayout
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTopBarTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoProgressiveHazeTopBar
import com.neko.nekocomponent.ui.designsystem.scroll.rememberOverscroll
import com.neko.nekocomponent.ui.designsystem.scroll.trackOverscrollTouch
import com.neko.nekocomponent.ui.glass.nekoGlassSource
import com.neko.nekocomponent.ui.glass.rememberNekoGlassBackdrop
import com.neko.nekocomponent.ui.theme.NekoComponentTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeSource

data class PlaylistTrack(
    val id: String,
    val title: String,
    val artist: String,
    val coverColor: Color = Color.Gray,
    val isStarred: Boolean = true,
)

@Composable
internal fun PlaylistScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onShuffleClick: () -> Unit = {},
    onPlayAll: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onTrackClick: (PlaylistTrack) -> Unit = {},
    onTrackMoreClick: (PlaylistTrack) -> Unit = {},
) {

    val playlistName = "AdazakuraLov 喜欢的音乐"
    val coverColor = Color(0xFFB2A1D1)

    val mockTracks = listOf(
        PlaylistTrack("1", "I Love U (lofi remix)", "The Chainsmokers", Color(0xFFCBA1D1)),
        PlaylistTrack("2", "ta", "R7CKY", Color(0xFF1D1F2C)),
        PlaylistTrack("3", "Chrome Heart", "JANn44", Color(0xFF425C7A)),
        PlaylistTrack("4", "\"Toronto\" - Drake Type Beat", "TheWorld", Color(0xFF1F92B2)),
        PlaylistTrack("5", "Graf", "Haruka Nakamura", Color(0xFFE3DAC9)),
        PlaylistTrack("6", "1000 winters", "Haruka Nakamura", Color(0xFFE3DAC9)),
        PlaylistTrack("7", "arctic dream", "Haruka Nakamura", Color(0xFFE3DAC9)),
        PlaylistTrack("8", "arctic dream", "Haruka Nakamura", Color(0xFFE3DAC9)),
        PlaylistTrack("9", "arctic dream", "Haruka Nakamura", Color(0xFFE3DAC9)),
        PlaylistTrack("10", "arctic dream", "Haruka Nakamura", Color(0xFFE3DAC9)),
        PlaylistTrack("11", "arctic dream", "Haruka Nakamura", Color(0xFFE3DAC9)),
        PlaylistTrack("12", "arctic dream", "Haruka Nakamura", Color(0xFFE3DAC9)),
    )
    val spacing = NekoDesign.spacing
    val background = NekoDesign.colors.background
    val topInset = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
    val headerHeight = topInset + 64.dp

    val hazeState = remember { HazeState() }
    val backButtonBackdrop = rememberNekoGlassBackdrop()
    val listState = rememberLazyListState()
    val overscroll = rememberOverscroll(listState)

    NekoCollapsingTitleLayout(
        listState = listState,
        headerHeight = headerHeight,
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .trackOverscrollTouch(overscroll)
            .nestedScroll(overscroll),
    ) { titleProgress, contentPadding, contentHeightModifier ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nekoGlassSource(backButtonBackdrop)
                .hazeSource(hazeState)
                .graphicsLayer { translationY = overscroll.translationY },
            state = listState,
            overscrollEffect = null,
        ) {
            item(key = "playlist_header") {
                Column(
                    modifier = modifier
                        .fillMaxWidth()
                        .padding(top = topInset + 68.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(300.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(coverColor),
                    ) {
                        // first cover img
                    }

                    Spacer(Modifier.height(24.dp))

                    Text(
                        text = playlistName,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = NekoDesign.colors.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp),
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "1013 首 · PLAYLIST",
                        fontSize = 14.sp,
                        color = NekoDesign.colors.onSurfaceVariant.copy(alpha = 0.6f),
                    )

                    Spacer(Modifier.height(32.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(NekoDesign.colors.onSurface.copy(alpha = 0.08f))
                                .clickable { onShuffleClick() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "随机播放",
                                tint = NekoDesign.colors.onSurface,
                            )
                        }

                        Spacer(Modifier.width(16.dp))

                        Button(
                            onClick = onPlayAll,
                            modifier = Modifier
                                .height(56.dp)
                                .width(160.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NekoDesign.colors.onSurface,
                                contentColor = NekoDesign.colors.surface,
                            ),
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(text = "播放", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        }

                        Spacer(Modifier.width(16.dp))

                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(NekoDesign.colors.onSurface.copy(alpha = 0.08f))
                                .clickable { onAddClick() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "添加",
                                tint = NekoDesign.colors.onSurface,
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                }
            }

            itemsIndexed(
                items = mockTracks,
                key = { _, track -> track.id },
            ) { index, track ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    TrackRow(
                        track = track,
                        onClick = { onTrackClick(track) },
                        onMoreClick = { onTrackMoreClick(track) },
                    )
                    if (index != mockTracks.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 88.dp, end = 20.dp),
                            color = NekoDesign.colors.onSurfaceVariant.copy(alpha = 0.08f),
                        )
                    }
                }
            }

            item {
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
        }

        NekoProgressiveHazeTopBar(
            hazeState = hazeState,
            isScrolled = false,
            height = headerHeight,
            showBackground = false,
            hazeStyle = HazeStyle(
                backgroundColor = background,
                tint = HazeTint(background.copy(alpha = 0.30f)),
                blurRadius = 24.dp,
            ),
        )

        NekoCollapsingTopBarTitle(
            text = playlistName,
            textStyle = NekoDesign.typography.titleLarge.copy(fontSize = 20.sp,
                lineHeight = 28.sp,),
            progress = titleProgress,
            topInset = topInset,
            headerHeight = headerHeight,
            onBackClick = onBackClick,
            backButtonBackdrop = backButtonBackdrop,
        )
    }
}

@Composable
private fun TrackRow(
    track: PlaylistTrack,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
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

@PreviewLightDark
@Composable
private fun PlayListScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            PlaylistScreen()
        }
    }
}