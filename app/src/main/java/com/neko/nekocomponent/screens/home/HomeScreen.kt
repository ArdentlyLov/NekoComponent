package com.neko.nekocomponent.screens.home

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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
fun HomeScreen(
    modifier: Modifier = Modifier,
    hazeState: HazeState = remember { HazeState() },
    onSettingsClick: () -> Unit = {},
    onUserProfileClick: () -> Unit = {},
    onPersonalRadioClick: (() -> Unit)? = null,
) {
    val spacing = NekoDesign.spacing
    val colors = NekoDesign.colors
    val safeDrawing = WindowInsets.safeDrawing.asPaddingValues()
    val topInset = safeDrawing.calculateTopPadding()
    val headerHeight = topInset + 64.dp
    val typography = NekoDesign.typography
    val listState = rememberLazyListState()
    val overscroll = rememberOverscroll(listState)

    val isScrolled by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }
    val backButtonBackdrop = rememberNekoGlassBackdrop()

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
            item(key = "home_content") {
                Column(modifier = contentHeightModifier, verticalArrangement = Arrangement.spacedBy(spacing.large),) {
                    NekoCollapsingLargeTitle(
                        text = stringResource(R.string.nav_home),
                        progress = titleProgress
                    )

                    Text(
                        text = stringResource(R.string.nav_home_note_one_section)
                    )

                    NekoSectionCard(
                        title = stringResource(R.string.nav_home_curated_for_you),
                        titleDescription = stringResource(R.string.nav_home_curated_for_you),
                        titleStyle = NekoDesign.typography.titleLarge,
                        titleEndArrowIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        iconSize = 42,
                    ) {
                        NekoListLinkRow(
                            title = stringResource(R.string.about_software_update),
                            onClick = { /* todo */ },
                        )
                        NekoListDivider()
                        NekoListLinkRow(
                            title = stringResource(R.string.about_software_update),
                            onClick = { /* todo */ },
                        )
                    }

                    NekoSectionCard(
                        title = stringResource(R.string.nav_home_personal_radio),
                        titleDescription = stringResource(R.string.nav_home_personal_radio),
                        titleStyle = NekoDesign.typography.titleLarge,
                        titleEndArrowIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        iconSize = 42,
                        onClick = onPersonalRadioClick,
                    ) {
                        NekoListLinkRow(
                            title = stringResource(R.string.about_software_update),
                            onClick = { /* todo */ },
                        )
                        NekoListDivider()
                        NekoListLinkRow(
                            title = stringResource(R.string.about_software_update),
                            onClick = { /* todo */ },
                        )
                    }

                    NekoSectionCard(
                        title = stringResource(R.string.nav_home_new_hidden_gems),
                        titleDescription = stringResource(R.string.nav_home_new_hidden_gems),
                        titleStyle = NekoDesign.typography.titleLarge,
                        titleEndArrowIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        iconSize = 42,
                    ) {
                        NekoListLinkRow(
                            title = stringResource(R.string.about_software_update),
                            onClick = { /* todo */ },
                        )
                        NekoListDivider()
                        NekoListLinkRow(
                            title = stringResource(R.string.about_software_update),
                            onClick = { /* todo */ },
                        )
                    }

                    NekoSectionCard(
                        title = stringResource(R.string.nav_home_music_memories),
                        titleDescription = stringResource(R.string.nav_home_music_memories),
                        titleStyle = NekoDesign.typography.titleLarge,
                        titleEndArrowIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        iconSize = 42,
                    ) {
                        NekoListLinkRow(
                            title = stringResource(R.string.about_software_update),
                            onClick = { /* todo */ },
                        )
                        NekoListDivider()
                        NekoListLinkRow(
                            title = stringResource(R.string.about_software_update),
                            onClick = { /* todo */ },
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
            text = stringResource(R.string.nav_home),
            progress = titleProgress,
            topInset = topInset,
            headerHeight = headerHeight,
            trailingIcon = Icons.Filled.MoreVert,
            onRightClick = onUserProfileClick,
            onRightIcon = Icons.Default.VerifiedUser,
            onTrailingClick = onSettingsClick,
            trailingContentDescription = "settings",
            backButtonBackdrop = backButtonBackdrop,
        )
    }
}

@PreviewLightDark
@Composable
private fun HomeScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            HomeScreen()
        }
    }
}
