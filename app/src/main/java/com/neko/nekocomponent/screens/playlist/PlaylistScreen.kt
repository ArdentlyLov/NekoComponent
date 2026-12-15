package com.neko.nekocomponent.screens.playlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoActionButton
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTitleLayout
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTopBarTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoMediaHeader
import com.neko.nekocomponent.ui.designsystem.components.NekoPlaylistSummary
import com.neko.nekocomponent.ui.designsystem.components.NekoProgressiveHazeTopBar
import com.neko.nekocomponent.ui.designsystem.components.NekoTrackRow
import com.neko.nekocomponent.ui.designsystem.scroll.rememberOverscroll
import com.neko.nekocomponent.ui.designsystem.scroll.trackOverscrollTouch
import com.neko.nekocomponent.ui.glass.nekoGlassSource
import com.neko.nekocomponent.ui.glass.rememberNekoGlassBackdrop
import com.neko.nekocomponent.ui.theme.NekoComponentTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeSource

@Composable
internal fun PlaylistScreen(
    playlistName: String = "Userlike 喜欢的音乐",
    playlistDescription: String? = null,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onShuffleClick: () -> Unit = {},
    onPlayAll: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onTrackClick: (PlaylistTrack) -> Unit = {},
    onTrackMoreClick: (PlaylistTrack) -> Unit = {},
) {

    val coverColor = Color(0xFFB2A1D1)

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
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    NekoMediaHeader(
                        playlistName = playlistName,
                        coverColor = coverColor
                    )

                    NekoActionButton(
                        onPlayAll = onPlayAll,
                        onShuffleClick = onShuffleClick,
                        onAddClick = onAddClick
                    )

                    if (playlistDescription != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = NekoDesign.spacing.cardInset,
                                    vertical = NekoDesign.spacing.small
                                ),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = playlistDescription.toString(),
                                fontSize = 14.sp,
                                color = NekoDesign.colors.onSurfaceVariant.copy(alpha = 0.6f),
                            )
                        }
                    }
                }
            }

            itemsIndexed(
                items = mockTracks,
                key = { _, track -> track.id },
            ) { index, track ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    NekoTrackRow(
                        track = track,
                        onClick = { onTrackClick(track) },
                        onMoreClick = { onTrackMoreClick(track) },
                        backdrop = backButtonBackdrop,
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
                NekoPlaylistSummary()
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
            textStyle = NekoDesign.typography.titleLarge.copy(
                fontSize = 20.sp,
                lineHeight = 28.sp,
            ),
            progress = titleProgress,
            topInset = topInset,
            headerHeight = headerHeight,
            onBackClick = onBackClick,
            onTrailingClick = onShuffleClick,
            backButtonBackdrop = backButtonBackdrop,
        )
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