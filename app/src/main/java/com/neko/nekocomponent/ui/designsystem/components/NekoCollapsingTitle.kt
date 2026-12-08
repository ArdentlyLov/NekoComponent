package com.neko.nekocomponent.ui.designsystem.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.neko.nekocomponent.ui.designsystem.LocalFloatingNavClearance
import com.neko.nekocomponent.ui.designsystem.NekoDesign
import com.neko.nekocomponent.ui.designsystem.NekoDesign.spacing
import com.neko.nekocomponent.ui.glass.GlassPanel
import com.neko.nekocomponent.ui.glass.NekoGlassStyle
import kotlin.math.ceil

private val DefaultTitleFadeDistance = 56.dp

/**
 * Reserves enough real scroll to collapse the title even when the content fits on screen.
 * Pass [PaddingValues] from the slot to the list and the height modifier to its single content column.
 */
@Composable
internal fun NekoCollapsingTitleLayout(
    listState: LazyListState,
    headerHeight: Dp,
    modifier: Modifier = Modifier,
    fadeDistance: Dp = DefaultTitleFadeDistance,
    bottomInset: Dp = 0.dp,
    content: @Composable BoxScope.(titleProgress: State<Float>, contentPadding: PaddingValues, contentHeightModifier: Modifier) -> Unit,
) {
    val spacing = NekoDesign.spacing
    val contentPadding = PaddingValues(
        start = spacing.pageInset,
        end = spacing.pageInset,
        top = headerHeight + spacing.small,
        bottom = spacing.large + maxOf(bottomInset, LocalFloatingNavClearance.current),
    )
    BoxWithConstraints(modifier = modifier) {
        val titleProgress =
            rememberNekoCollapsingTitleProgress(listState, fadeDistance = fadeDistance)
        val minContentHeight = with(LocalDensity.current) {
            val fadeDistancePx = ceil(fadeDistance.toPx()).toInt()
            val verticalPaddingPx = contentPadding.calculateTopPadding().roundToPx() +
                    contentPadding.calculateBottomPadding().roundToPx()
            (constraints.maxHeight - verticalPaddingPx + fadeDistancePx).coerceAtLeast(0).toDp()
        }

        content(titleProgress, contentPadding, Modifier.heightIn(min = minContentHeight))
    }
}

@Composable
private fun rememberNekoCollapsingTitleProgress(
    listState: LazyListState,
    fadeDistance: Dp,
): State<Float> {
    val fadeDistancePx = with(LocalDensity.current) { fadeDistance.toPx().coerceAtLeast(1f) }

    // Return the state itself so only the title layers observe the per-frame scroll offset.
    return remember(listState, fadeDistancePx) {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) {
                1f
            } else {
                (listState.firstVisibleItemScrollOffset / fadeDistancePx)
                    .coerceIn(0f, 1f)
            }
        }
    }
}

@Composable
fun NekoCollapsingTopBarTitle(
    text: String,
    progress: State<Float>,
    topInset: Dp,
    headerHeight: Dp,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    trailingIcon: ImageVector? = null,
    trailingContentDescription: String? = null,
    maxTitleBlurRadius: Dp = 0.dp,
    onTrailingClick: (() -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(headerHeight)
            .padding(top = topInset),
        contentAlignment = Alignment.Center,
    ) {

        if (onBackClick != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = spacing.pageInset)
                    .size(48.dp),
                contentAlignment = Alignment.Center,
            ) {
                // The page's top bar already provides the backdrop blur.
                GlassPanel(
                    modifier = Modifier.size(40.dp),
                    backdrop = {},
                    shape = CircleShape,
                    style = NekoGlassStyle.Liquid,
                    blurRadius = 0.dp,
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable(role = Role.Button, onClick = onBackClick),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "返回",
                            modifier = Modifier.size(24.dp),
                            tint = NekoDesign.colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Text(
            text = text,
            modifier = Modifier
                .semantics { heading() }
                .graphicsLayer {
                    val p = progress.value
                    alpha = p
                    translationY = (1f - p) * 16.dp.toPx()
                    val s = 0.92f + 0.08f * p
                    scaleX = s
                    scaleY = s

                    if (maxTitleBlurRadius > 0.dp && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        val radius = (1f - p) * maxTitleBlurRadius.toPx()
                        clip = p > 0f && radius > 0f
                        renderEffect = if (clip) BlurEffect(radius, radius, TileMode.Clamp) else null
                    }
                },
            style = NekoDesign.typography.titleLarge,
            color = NekoDesign.colors.onBackground,
        )

        if (trailingIcon != null && onTrailingClick != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = spacing.pageInset)
                    .size(48.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(NekoDesign.colors.surfaceVariant)
                        .clickable(onClick = onTrailingClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = trailingContentDescription,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun NekoCollapsingLargeTitle(
    text: String,
    progress: State<Float>,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier
            .semantics { heading() }
            .graphicsLayer {
                val p = progress.value
                alpha = 1f - p
                translationY = -p * 16.dp.toPx()
                val s = 1f - 0.08f * p
                scaleX = s
                scaleY = s
            },
        style = NekoDesign.typography.headlineSmall,
        color = NekoDesign.colors.onBackground,
    )
}
