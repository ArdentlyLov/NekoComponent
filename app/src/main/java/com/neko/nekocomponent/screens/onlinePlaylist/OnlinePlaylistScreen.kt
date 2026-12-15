package com.neko.nekocomponent.screens.onlinePlaylist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.screens.playlist.PlaylistTrack
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingLargeTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTitleLayout
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTopBarTitle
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

internal data class OnlinePlaylistItem(
    val id: String,
    val title: String,
    val creator: String,
    val coverColor: Color,
)

private val mockOnlinePlaylists = listOf(
    OnlinePlaylistItem("1", "Late Night Drive", "Neko Radio", Color(0xFF5B6CFF)),
    OnlinePlaylistItem("2", "Lo-fi for Focus", "Soft Beats", Color(0xFF00B894)),
    OnlinePlaylistItem("3", "City Pop Essentials", "Tokyo Tape", Color(0xFFF2994A)),
    OnlinePlaylistItem("4", "Rainy Day Jazz", "Blue Note Cafe", Color(0xFF1E3C72)),
    OnlinePlaylistItem("5", "Indie Discoveries", "Echo Room", Color(0xFFE17055)),
    OnlinePlaylistItem("6", "Morning Acoustic", "Sunrise Sessions", Color(0xFFF6D365)),
    OnlinePlaylistItem("7", "Synthwave Nights", "Neon Pulse", Color(0xFF8E2DE2)),
    OnlinePlaylistItem("8", "K-Pop Rising", "Seoul Beat", Color(0xFFE84393)),
    OnlinePlaylistItem("9", "Ambient Drift", "Haruka Nakamura", Color(0xFF7C8CFF)),
    OnlinePlaylistItem("10", "Chillhop Sunday", "Chill Factory", Color(0xFF00CEC9)),
)

private fun OnlinePlaylistItem.toTrack() = PlaylistTrack(
    id = id,
    title = title,
    artist = creator,
    coverColor = coverColor,
)

@Composable
internal fun OnlinePlaylistScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onPlaylistClick: (OnlinePlaylistItem) -> Unit = {},
) {
    val spacing = NekoDesign.spacing
    val colors = NekoDesign.colors
    val safeDrawing = WindowInsets.safeDrawing.asPaddingValues()
    val topInset = safeDrawing.calculateTopPadding()
    val headerHeight = topInset + 64.dp

    val hazeState = remember { HazeState() }
    val backButtonBackdrop = rememberNekoGlassBackdrop()
    val listState = rememberLazyListState()
    val overscroll = rememberOverscroll(listState)
    val isScrolled by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }

    NekoCollapsingTitleLayout(
        listState = listState,
        headerHeight = headerHeight,
        bottomInset = safeDrawing.calculateBottomPadding(),
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .trackOverscrollTouch(overscroll)
            .nestedScroll(overscroll),
    ) { titleProgress, contentPadding, _ ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nekoGlassSource(backButtonBackdrop)
                .background(colors.background)
                .then(if (isScrolled) Modifier.hazeSource(hazeState) else Modifier)
                .graphicsLayer { translationY = overscroll.translationY },
            state = listState,
            overscrollEffect = null,
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding(),
                bottom = contentPadding.calculateBottomPadding(),
            ),
        ) {
            item(key = "online_playlist_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.pageInset),
                    verticalArrangement = Arrangement.spacedBy(spacing.large),
                ) {
                    NekoCollapsingLargeTitle(
                        text = stringResource(R.string.nav_library_online_playlists),
                        progress = titleProgress,
                    )
                    Text(
                        text = stringResource(
                            R.string.online_playlist_count,
                            mockOnlinePlaylists.size,
                        ),
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .semantics { heading() },
                        style = NekoDesign.typography.titleSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            itemsIndexed(
                items = mockOnlinePlaylists,
                key = { _, playlist -> playlist.id },
            ) { index, playlist ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    NekoTrackRow(
                        track = playlist.toTrack(),
                        onClick = { onPlaylistClick(playlist) },
                        onMoreClick = {},
                        backdrop = backButtonBackdrop,
                    )
                    if (index != mockOnlinePlaylists.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 88.dp, end = 20.dp),
                            color = colors.onSurfaceVariant.copy(alpha = 0.08f),
                        )
                    }
                }
            }
        }

        if (isScrolled) {
            NekoProgressiveHazeTopBar(
                hazeState = hazeState,
                isScrolled = true,
                height = headerHeight,
                showBackground = false,
                hazeStyle = HazeStyle(
                    backgroundColor = colors.background,
                    tint = HazeTint(colors.background.copy(alpha = 0.30f)),
                    blurRadius = 24.dp,
                ),
            )
        }

        NekoCollapsingTopBarTitle(
            text = stringResource(R.string.nav_library_online_playlists),
            progress = titleProgress,
            topInset = topInset,
            headerHeight = headerHeight,
            onBackClick = onBackClick,
            backButtonBackdrop = backButtonBackdrop,
        )
    }
}

@PreviewLightDark
@Composable
private fun OnlinePlaylistPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            OnlinePlaylistScreen()
        }
    }
}
