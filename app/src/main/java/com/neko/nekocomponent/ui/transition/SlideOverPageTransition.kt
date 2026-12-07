package com.neko.nekocomponent.ui.transition

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import com.neko.nekocomponent.ui.designsystem.NekoDesign

private const val SlideDurationMillis = 600
private const val ScrimMaxAlpha = 0.35f

/** Slides a full-window detail over the root. A null [detail] shows the root. */
@Composable
internal fun <Page : Any> SlideOverPageTransition(
    detail: Page?,
    rootContent: @Composable () -> Unit,
    detailContent: @Composable (Page) -> Unit,
) {
    AnimatedContent(
        targetState = detail,
        modifier = Modifier.fillMaxSize().clipToBounds(),
        transitionSpec = {
            val opening = targetState != null
            val direction = if (opening) SlideDirection.Start else SlideDirection.End
            val slide = tween<IntOffset>(SlideDurationMillis)
            val enter = slideIntoContainer(direction, slide) { if (opening) it else it / 4 }
            val exit = slideOutOfContainer(direction, slide) { if (opening) it / 4 else it }
            (enter togetherWith exit).apply {
                targetContentZIndex = if (opening) 1f else 0f
            }
        },
        label = "SlideOverPage",
    ) { page ->
        if (page == null) {
            val scrimAlpha by transition.animateFloat(
                transitionSpec = { tween(SlideDurationMillis) },
                label = "RootScrim",
            ) { state ->
                if (state == EnterExitState.Visible) 0f else ScrimMaxAlpha
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        drawContent()
                        val alpha = scrimAlpha
                        if (alpha > 0f) drawRect(Color.Black, alpha = alpha)
                    },
            ) {
                rootContent()
            }
        } else {
            val corners = rememberDisplayCornerRadii()
            val detailTransition = transition
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clipSlidingPageToDisplayCorners(corners) {
                        detailTransition.isRunning ||
                            detailTransition.currentState != detailTransition.targetState
                    }
                    .background(NekoDesign.colors.background),
                propagateMinConstraints = true,
            ) {
                detailContent(page)
            }
        }
    }
}
