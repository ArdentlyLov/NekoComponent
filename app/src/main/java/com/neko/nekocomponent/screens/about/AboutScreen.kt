package com.neko.nekocomponent.screens.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neko.nekocomponent.R
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.components.NekoCard
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingLargeTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoCollapsingTopBarTitle
import com.neko.nekocomponent.ui.designsystem.components.NekoListDivider
import com.neko.nekocomponent.ui.designsystem.components.NekoListLinkColumn
import com.neko.nekocomponent.ui.designsystem.components.NekoListLinkRow
import com.neko.nekocomponent.ui.designsystem.components.NekoListRow
import com.neko.nekocomponent.ui.designsystem.components.NekoListToggle
import com.neko.nekocomponent.ui.designsystem.components.NekoProfileCard
import com.neko.nekocomponent.ui.designsystem.components.NekoProgressiveHazeTopBar
import com.neko.nekocomponent.ui.designsystem.components.NekoSectionCard
import com.neko.nekocomponent.ui.designsystem.components.rememberNekoCollapsingTitleProgress
import com.neko.nekocomponent.ui.theme.NekoComponentTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeSource

@Composable
fun AboutScreen(
    modifier: Modifier = Modifier,
    hazeState: HazeState = remember { HazeState() },
) {
    val spacing = NekoDesign.spacing
    val colors = NekoDesign.colors
    val topInset = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
    val headerHeight = topInset + 64.dp
    val typography = NekoDesign.typography

    val listState = rememberLazyListState()
    val titleProgress = rememberNekoCollapsingTitleProgress(listState)

    val isScrolled by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }
    val showCenteredTitle by remember(listState) {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }
    var autoUpdateApp by remember { mutableStateOf(false) }


    Box(modifier = modifier.fillMaxSize())
    {
        // content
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
        ) {
            item(key = "about_title") {
                NekoCollapsingLargeTitle(
                    text = stringResource(R.string.nav_about),
                    progress = titleProgress
                )
            }

            item {
                NekoCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentPadding = PaddingValues(horizontal = spacing.pageInset),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.about_software_app_name),
                            style = typography.titleLarge,
                            color = colors.onSurface,
                        )
                    }
                }
            }

            item {
                NekoSectionCard(
                    title = stringResource(R.string.about_software_info),
                ) {
                    NekoListLinkColumn(
                        title = stringResource(R.string.about_software_app_name),
                        subTitle = stringResource(R.string.about_software_app_version),
                        onClick = { /* todo */ },
                        trailingContent = {}
                    )
                    NekoListDivider()
                    NekoListLinkRow(
                        title = stringResource(R.string.about_software_update),
                        onClick = { /* todo */ },
                    )
                    NekoListDivider()
                    NekoListToggle(
                        title = stringResource(R.string.about_software_auto_update_switch),
                        checked = autoUpdateApp,
                        onCheckedChange = { autoUpdateApp = it },
                    )
                }
            }

            items(3) {
                NekoSectionCard(
                    title = stringResource(R.string.about_software_developer),
                ) {
                    NekoCard() {
                        NekoProfileCard(
                            userName = "Misaki",
                            subTitleName = "Main Developer",
                            userImg = ""
                        )
                    }
                    NekoListDivider(alignEndToChevron = false)
                    NekoCard() {
                        NekoProfileCard(
                            userName = "You",
                            subTitleName = "and You",
                            userImg = ""
                        )
                    }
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

        NekoCollapsingTopBarTitle(
            text = stringResource(R.string.nav_about),
            progress = titleProgress,
            topInset = topInset,
            headerHeight = headerHeight,
        )
    }
}

@PreviewLightDark
@Composable
private fun AboutScreenPreview() {
    NekoComponentTheme(dynamicColor = false) {
        Surface(color = NekoDesign.colors.background) {
            AboutScreen()
        }
    }
}