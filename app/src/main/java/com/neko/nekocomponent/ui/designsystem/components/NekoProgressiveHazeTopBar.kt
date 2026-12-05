package com.neko.nekocomponent.ui.designsystem.components

import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun NekoProgressiveHazeTopBar(
    hazeState: HazeState,
    isScrolled: Boolean,
    title: String = "",
    height: Dp = 120.dp,
    showBackground: Boolean = true,
    modifier: Modifier = Modifier,
    hazeStyle: HazeStyle = HazeMaterials.regular().copy(blurRadius = 12.dp),
) {
    val inPreview = LocalInspectionMode.current
    val animatedAlpha by animateFloatAsState(
        targetValue = if (isScrolled && showBackground) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "topbar_alpha"
    )
    val hazeModifier = if (inPreview) {
        Modifier
    } else {
        Modifier.hazeEffect(
            state = hazeState,
            style = hazeStyle
        ) {
            progressive = HazeProgressive.verticalGradient(
                startIntensity = 1f,
                endIntensity = 0f,
                easing = EaseOut
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                MaterialTheme.colorScheme.surfaceContainerHigh
                    .copy(alpha = animatedAlpha * 0.9f)
            )
            .then(hazeModifier)
    ) {
        if (title.isNotEmpty()) {
            androidx.compose.material3.Text(
                text = title,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 24.dp, top = 16.dp),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}