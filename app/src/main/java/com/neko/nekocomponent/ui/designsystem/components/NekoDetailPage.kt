package com.neko.nekocomponent.ui.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.scroll.rememberOverscroll
import com.neko.nekocomponent.ui.designsystem.scroll.trackOverscrollTouch
import com.neko.nekocomponent.ui.glass.nekoGlassSource
import com.neko.nekocomponent.ui.glass.rememberNekoGlassBackdrop
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeSource

@Composable
internal fun NekoDetailPage(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = NekoDesign.spacing
    val background = NekoDesign.colors.background
    val safeDrawing = WindowInsets.safeDrawing.asPaddingValues()
    val topInset = safeDrawing.calculateTopPadding()
    val headerHeight = topInset + 64.dp

    val hazeState = remember { HazeState() }
    // Record only the list, not the Haze overlay or the button that samples it.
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
                .background(background)
                .then(if (isScrolled) Modifier.hazeSource(hazeState) else Modifier)
                .graphicsLayer { translationY = overscroll.translationY },
            state = listState,
            overscrollEffect = null,
            contentPadding = contentPadding,
        ) {
            // A single content column keeps the title collapsible even on a short page.
            item {
                Column(
                    modifier = contentHeightModifier,
                    verticalArrangement = Arrangement.spacedBy(spacing.large),
                ) {
                    NekoCollapsingLargeTitle(text = title, progress = titleProgress)
                    content()
                }
            }
        }

        // Nothing passes under the top bar at rest, so only blur when scrolled.
        if (isScrolled) {
            NekoProgressiveHazeTopBar(
                hazeState = hazeState,
                isScrolled = true,
                height = headerHeight,
                showBackground = false,
                hazeStyle = HazeStyle(
                    backgroundColor = background,
                    tint = HazeTint(background.copy(alpha = 0.30f)),
                    blurRadius = 24.dp,
                ),
            )
        }

        NekoCollapsingTopBarTitle(
            text = title,
            progress = titleProgress,
            topInset = topInset,
            headerHeight = headerHeight,
            onBackClick = onBackClick,
            backButtonBackdrop = backButtonBackdrop,
        )
    }
}
