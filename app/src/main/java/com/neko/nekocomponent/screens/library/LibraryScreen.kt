package com.neko.nekocomponent.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingLargeTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTitleLayout
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTopBarTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoListDivider
import com.neko.nekocomponent.ui.designsystem.components.NekoListLinkRow
import com.neko.nekocomponent.ui.designsystem.components.NekoProgressiveHazeTopBar
import com.neko.nekocomponent.ui.designsystem.components.NekoSectionCard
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
internal fun LibraryScreen(
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    hazeState: HazeState = remember { HazeState() },
    onBackClick: () -> Unit = {},
    onMyLikeClick: () -> Unit = {},
    onPrivateRadarClick: () -> Unit = {},
    onDailyRecomClick: () -> Unit = {},
    onRecentlyPlayedClick: () -> Unit = {},
    onFollowedArtistsClick: () -> Unit = {},
    onOnlinePlaylistClick: () -> Unit = {},
    onRoamingModeClick: () -> Unit = {},
){
    val spacing = NekoDesign.spacing
    val colors = NekoDesign.colors
    val safeDrawing = WindowInsets.safeDrawing.asPaddingValues()
    val topInset = safeDrawing.calculateTopPadding()
    val headerHeight = topInset + 64.dp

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
    ) { titleProgress, contentPadding, contentHeightModifier ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nekoGlassSource(backButtonBackdrop)
                .background(colors.background)
                .then(if (isScrolled) Modifier.hazeSource(hazeState) else Modifier)
                .graphicsLayer { translationY = overscroll.translationY },
            state = listState,
            overscrollEffect = null,
            contentPadding = contentPadding,
        ) {
            item(key = "about_content") {
                Column(modifier = contentHeightModifier, verticalArrangement = Arrangement.spacedBy(spacing.large),) {
                    NekoCollapsingLargeTitle(
                        text = stringResource(R.string.nav_library),
                        progress = titleProgress
                    )

                    NekoSectionCard(
                        title = stringResource(R.string.nav_library_user_title),
                    ) {
                        NekoListLinkRow(
                            iconLeft = Icons.Filled.Favorite,
                            title = stringResource(R.string.nav_library_user_my_like),
                            onClick = onMyLikeClick,
                        )
                        NekoListDivider()
                        NekoListLinkRow(
                            iconLeft = Icons.Filled.History,
                            title = stringResource(R.string.nav_library_recently_played),
                            onClick = onRecentlyPlayedClick,
                        )
                        NekoListDivider()
                        NekoListLinkRow(
                            iconLeft = Icons.Filled.Person,
                            title = stringResource(R.string.nav_library_followed_artists),
                            onClick = onFollowedArtistsClick,
                        )
                        NekoListDivider()
                        NekoListLinkRow(
                            iconLeft = Icons.Filled.QueueMusic,
                            title = stringResource(R.string.nav_library_online_playlists),
                            onClick = onOnlinePlaylistClick,
                        )
                        NekoListDivider()
                        NekoListLinkRow(
                            iconLeft = Icons.Filled.Today,
                            title = stringResource(R.string.nav_library_daily_recommendations),
                            onClick = onDailyRecomClick,
                        )
                        NekoListDivider()
                        NekoListLinkRow(
                            iconLeft = Icons.Filled.Radar,
                            title = stringResource(R.string.nav_library_private_radar),
                            onClick = onPrivateRadarClick,
                        )
                        NekoListDivider()
                        NekoListLinkRow(
                            iconLeft = Icons.Filled.TravelExplore,
                            title = stringResource(R.string.nav_library_roaming_mode),
                            onClick = onRoamingModeClick,
                        )
                    }
                }
            }
        }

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

        NekoCollapsingTopBarTitle(
            text = stringResource(R.string.nav_library),
            progress = titleProgress,
            topInset = topInset,
            headerHeight = headerHeight,
            onTrailingClick = onSettingsClick,
            backButtonBackdrop = backButtonBackdrop,
        )
    }
}

@PreviewLightDark
@Composable
private fun LibraryScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            LibraryScreen()
        }
    }
}