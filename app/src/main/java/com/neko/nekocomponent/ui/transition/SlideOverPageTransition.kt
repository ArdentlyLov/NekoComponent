package com.neko.nekocomponent.ui.transition

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.zIndex
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first

private const val RootParallax = 0.25f
private const val RootAlphaFalloff = 0.1f
private const val ScrimMaxAlpha = 0.5f
private const val PrepareOffset = 0.125f

/** Slides a detail over the root. A completed swipe asks the caller to clear [detail]. */
@Composable
internal fun <Page : Any> SlideOverPageTransition(
    detail: Page?,
    onSwipeBack: () -> Unit,
    preload: Page? = null,
    rootContent: @Composable () -> Unit,
    detailContent: @Composable (Page) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val motion = remember { SlideOverPageMotion(scope, initiallyOpen = detail != null) }
    var renderedDetail by remember { mutableStateOf(detail) }
    var laidOutDetail by remember { mutableStateOf<Page?>(null) }
    var preloadedDetail by remember(preload) { mutableStateOf<Page?>(null) }
    var canPreload by remember { mutableStateOf(detail == null) }
    var preparingFrame by remember { mutableStateOf(false) }
    val isSliding by remember(motion) { derivedStateOf { motion.offsetFraction > 0f } }
    val latestOnSwipeBack by rememberUpdatedState(onSwipeBack)
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1f else -1f
    val background = NekoDesign.colors.background
    val preloadIdleGate = remember(preload) { preload?.let { PagePreloadIdleGate() } }
    val preloadInputModifier =
        if (preloadIdleGate != null && canPreload && detail == null && preloadedDetail == null) {
            Modifier.observePagePreloadInput(preloadIdleGate)
        } else {
            Modifier
        }

    LaunchedEffect(preload, detail) {
        if (canPreload && detail == null && preload != null && preloadIdleGate != null) {
            withFrameNanos {}
            preloadIdleGate.awaitIdle()
            // A page parked offscreen is culled by HWUI. Draw it once behind the
            // opaque root so its first rendered frame isn't part of the push.
            preparingFrame = true
            try {
                preloadedDetail = preload
                snapshotFlow { laidOutDetail }.first { it == preload }
                withFrameNanos {}
            } finally {
                preparingFrame = false
            }
        }
    }

    LaunchedEffect(detail) {
        if (detail != null) {
            if ((renderedDetail ?: preloadedDetail) != detail) laidOutDetail = null
            renderedDetail = detail
            canPreload = false
            // Keep only the likely destination mounted after it closes.
            preloadedDetail = detail.takeIf { it == preload }
            // Only a page that wasn't already prepared needs to wait for layout.
            snapshotFlow { laidOutDetail }.first { it == detail }
            motion.animateTo(0f)
        } else if (renderedDetail != null) {
            // Keep the outgoing page until its exit is finished.
            motion.animateTo(1f) {
                renderedDetail = null
                if (preloadedDetail == null) laidOutDetail = null
            }
        }
    }

    val page = renderedDetail ?: preloadedDetail
    val isActive = renderedDetail != null
    val isPreparing = preparingFrame && detail == null && !isActive
    Box(Modifier.fillMaxSize().clipToBounds().background(background).then(preloadInputModifier)) {
        // Keep Settings and its layer mounted before, during, and after the slide.
        Box(
            Modifier
                .fillMaxSize()
                .zIndex(if (isPreparing) 1f else 0f)
                .placePageAtX { width ->
                    val cover = 1f - motion.offsetFraction
                    -direction * width * RootParallax * cover
                }
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .background(background)
                .hideInactivePageSemantics(isActive),
        ) {
            rootContent()
        }

        // Reuse both solid layers while sliding; don't record a new scrim on every frame.
        PageDimLayer(background, RootAlphaFalloff, motion, isPreparing)
        PageDimLayer(Color.Black, ScrimMaxAlpha, motion, isPreparing)

        if (page != null) {
            key(page) {
                val corners = rememberDisplayCornerRadii()
                // Place the page even during preload so Compose records its layer before the tap.
                // The page is placed outside the viewport while it is inactive.
                Box(
                    Modifier
                        .fillMaxSize()
                        .hideInactivePageSemantics(!isActive)
                        .onGloballyPositioned { laidOutDetail = page }
                        // The gesture area stays still while the detail inside it moves.
                        .swipeBack(motion, direction, enabled = page == detail && laidOutDetail == page) {
                            latestOnSwipeBack()
                        },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .placePageAtX { width ->
                                val offset = if (isPreparing) PrepareOffset else motion.offsetFraction
                                direction * width * offset
                            }
                            .graphicsLayer {
                                compositingStrategy = CompositingStrategy.Offscreen
                                clip = true
                            }
                            .clipSlidingPageToDisplayCorners(corners) { isSliding }
                            .background(background),
                        propagateMinConstraints = true,
                    ) {
                        detailContent(page)
                    }
                }
            }
        }
    }
}

@Composable
private fun PageDimLayer(color: Color, maxAlpha: Float, motion: SlideOverPageMotion, preparing: Boolean) {
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                val offset = if (preparing) PrepareOffset else motion.offsetFraction
                alpha = maxAlpha * (1f - offset)
                // One solid rectangle, so opacity can be applied without an offscreen buffer.
                compositingStrategy = CompositingStrategy.ModulateAlpha
            }
            .background(color),
    )
}

// Read the animated offset during placement, without remeasuring or applying a layer
// matrix that makes Compose recalculate the transformed bounds of the whole page.
private fun Modifier.placePageAtX(offset: (width: Int) -> Float): Modifier =
    layout { measurable, constraints ->
        val page = measurable.measure(constraints)
        layout(page.width, page.height) {
            // The caller already resolves the sign for RTL.
            page.place(offset(page.width).roundToInt(), 0)
        }
    }

private fun Modifier.hideInactivePageSemantics(hidden: Boolean): Modifier =
    if (hidden) clearAndSetSemantics {} else this
