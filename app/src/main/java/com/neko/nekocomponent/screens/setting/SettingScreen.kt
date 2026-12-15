package com.neko.nekocomponent.screens.setting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.navigation.SettingsDestination
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingLargeTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTitleLayout
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTopBarTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoListDivider
import com.neko.nekocomponent.ui.designsystem.components.NekoListToggle
import com.neko.nekocomponent.ui.designsystem.components.NekoNavigationLinkRow
import com.neko.nekocomponent.ui.designsystem.components.NekoProfileCard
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
internal fun SettingScreen(
    modifier: Modifier = Modifier,
    onNavigate: (SettingsDestination) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val spacing = NekoDesign.spacing
    val background = NekoDesign.colors.background
    val topInset = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
    val headerHeight = topInset + 64.dp

    val hazeState = remember { HazeState() }
    val backButtonBackdrop = rememberNekoGlassBackdrop()
    val listState = rememberLazyListState()
    val overscroll = rememberOverscroll(listState)

    var searchDiscovery by remember { mutableStateOf(false) }
    var listeningHistory by remember { mutableStateOf(false) }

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
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(spacing.large),
        ) {
            item(key = "setting_content") {
                Column(modifier = contentHeightModifier, verticalArrangement = Arrangement.spacedBy(spacing.large),) {
                    NekoCollapsingLargeTitle(
                        text = stringResource(R.string.nav_setting),
                        progress = titleProgress,
                    )

                    NekoSectionCard(title = stringResource(R.string.setting_section_account), contentPadding = PaddingValues(spacing.cardInset),) {
                        NekoProfileCard(
                            userName = "Misaki",
                            subTitleName = stringResource(R.string.setting_account_standard),
                            userImg = ""
                        )
                    }

                    NekoSectionCard(title = stringResource(R.string.setting_section_appearance)) {
                        NekoNavigationLinkRow(
                            title = stringResource(R.string.setting_lyrics),
                            onClick = { onNavigate(SettingsDestination.LYRICS) },
                        )
                        NekoListDivider()
                        NekoNavigationLinkRow(
                            title = stringResource(R.string.setting_interface),
                            onClick = { onNavigate(SettingsDestination.USER_INTERFACE) },
                        )
                    }

                    NekoSectionCard(title = stringResource(R.string.setting_section_playback)) {
                        NekoNavigationLinkRow(
                            title = stringResource(R.string.setting_audio_quality),
                            onClick = { onNavigate(SettingsDestination.AUDIO_QUALITY) },
                        )
                        NekoListDivider()
                        NekoListToggle(
                            title = stringResource(R.string.setting_listening_history),
                            checked = listeningHistory,
                            onCheckedChange = { listeningHistory = it },
                        )
                    }

                    NekoSectionCard(title = stringResource(R.string.setting_section_general)) {
                        NekoListToggle(
                            title = stringResource(R.string.setting_search_discovery),
                            checked = searchDiscovery,
                            onCheckedChange = { searchDiscovery = it },
                        )
                        NekoListDivider()
                        NekoNavigationLinkRow(
                            title = stringResource(R.string.setting_storage),
                            onClick = { onNavigate(SettingsDestination.DATASTORAGE)}
                        )
                        NekoListDivider()
                        NekoNavigationLinkRow(
                            title = stringResource(R.string.setting_about),
                            onClick = { onNavigate(SettingsDestination.ABOUT) },
                        )
                    }

                }
            }
        }

        NekoProgressiveHazeTopBar(
            hazeState = hazeState,
            isScrolled = false, // The optional solid background is disabled.
            height = headerHeight,
            showBackground = false,
            hazeStyle = HazeStyle(
                backgroundColor = background,
                tint = HazeTint(background.copy(alpha = 0.30f)),
                blurRadius = 24.dp,
            ),
        )

        NekoCollapsingTopBarTitle(
            text = stringResource(R.string.nav_setting),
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
private fun SettingScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            SettingScreen()
        }
    }
}
