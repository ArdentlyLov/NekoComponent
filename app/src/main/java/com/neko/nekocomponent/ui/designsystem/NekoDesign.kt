package com.neko.nekocomponent.ui.designsystem

import androidx.compose.foundation.Indication
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.dp

/** Shared styling for app screens and components. */
object NekoDesign {
    val colors
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme

    val typography
        @Composable @ReadOnlyComposable get() = MaterialTheme.typography

    val shapes
        @Composable @ReadOnlyComposable get() = MaterialTheme.shapes

    val spacing = NekoSpacing
    val motion = NekoMotion
}

/** Bottom clearance for scroll content padding. It must not reduce the page viewport. */
internal val LocalFloatingNavClearance = compositionLocalOf { 0.dp }

@Composable
fun nekoRipple(): Indication = ripple(color = NekoDesign.colors.onSurface)
