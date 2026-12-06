package com.neko.nekocomponent.screens.setting

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCard
import com.neko.nekocomponent.ui.designsystem.components.NekoListDivider
import com.neko.nekocomponent.ui.designsystem.components.NekoListLinkRow
import com.neko.nekocomponent.ui.designsystem.components.NekoListToggle
import com.neko.nekocomponent.ui.designsystem.components.NekoProgressiveHazeTopBar
import com.neko.nekocomponent.ui.designsystem.components.NekoSectionCard
import com.neko.nekocomponent.ui.theme.NekoComponentTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeSource

@Composable
fun SettingScreen(
    modifier: Modifier = Modifier,
    hazeState: HazeState = remember { HazeState() },
) {
    val spacing = NekoDesign.spacing
    val colors = NekoDesign.colors
    val typography = NekoDesign.typography
    val topInset = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
    val headerHeight = topInset + 64.dp
    val listState = rememberLazyListState()
    val isScrolled by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }
    val showCenteredTitle by remember(listState) {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }
    var searchDiscovery by remember { mutableStateOf(false) }
    var listeningHistory by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().hazeSource(hazeState),
            state = listState,
            contentPadding = PaddingValues(
                start = spacing.pageInset,
                end = spacing.pageInset,
                top = headerHeight + spacing.small,
                bottom = spacing.large,
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.large),
        )
        {
            item(key = "settings_title") {
                Text(
                    text = stringResource(R.string.nav_setting),
                    modifier = Modifier.semantics { heading() },
                    style = typography.headlineSmall,
                    color = colors.onBackground,
                )
            }

            item {
                NekoSectionCard(
                    title = stringResource(R.string.setting_section_account),
                    contentPadding = PaddingValues(spacing.cardInset),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(colors.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "M",
                                style = typography.titleMedium,
                                color = colors.onPrimaryContainer,
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(spacing.small / 2),
                        ) {
                            Text(
                                text = "Misaki",
                                style = typography.titleMedium,
                                color = colors.onSurface,
                            )
                            Surface(
                                shape = CircleShape,
                                color = colors.secondaryContainer,
                                contentColor = colors.onSecondaryContainer,
                            ) {
                                Text(
                                    text = stringResource(R.string.setting_account_standard),
                                    modifier = Modifier.padding(horizontal = spacing.small, vertical = 2.dp),
                                    style = typography.labelMedium,
                                )
                            }
                        }
                    }
                }
            }

            item {
                NekoSectionCard(title = stringResource(R.string.setting_section_appearance)) {
                    NekoListLinkRow(
                        title = stringResource(R.string.setting_lyrics),
                        onClick = { /* todo */ },
                    )
                    NekoListDivider()
                    NekoListLinkRow(
                        title = stringResource(R.string.setting_interface),
                        onClick = { /* todo */ },
                    )
                }
            }

            item {
                NekoSectionCard(title = stringResource(R.string.setting_section_playback)) {
                    NekoListLinkRow(
                        title = stringResource(R.string.setting_audio_quality),
                        onClick = { /* todo */ },
                    )
                    NekoListDivider()
                    NekoListToggle(
                        title = stringResource(R.string.setting_listening_history),
                        checked = listeningHistory,
                        onCheckedChange = { listeningHistory = it },
                    )
                }
            }

            items(3) {
                NekoSectionCard(title = stringResource(R.string.setting_section_general)) {
                    NekoListToggle(
                        title = stringResource(R.string.setting_search_discovery),
                        checked = searchDiscovery,
                        onCheckedChange = { searchDiscovery = it },
                    )
                    NekoListDivider()
                    NekoListLinkRow(stringResource(R.string.setting_storage), onClick = { /* todo */ })
                    NekoListDivider()
                    NekoListLinkRow(
                        title = stringResource(R.string.setting_about),
                        onClick = { /* todo */ },
                    )
                }
            }
        }

        NekoProgressiveHazeTopBar(
            hazeState = hazeState,
            isScrolled = isScrolled,
            height = headerHeight,
            showBackground = false,
            hazeStyle = HazeStyle(
                backgroundColor = colors.background,
                tint = HazeTint(colors.background.copy(alpha = 0.30f)),
                blurRadius = 24.dp,
            ),
        )

        if (showCenteredTitle) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(headerHeight)
                    .padding(top = topInset),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.nav_setting),
                    modifier = Modifier.semantics { heading() },
                    style = typography.titleMedium,
                    color = colors.onBackground,
                )
            }
        }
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
