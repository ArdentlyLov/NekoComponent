package com.neko.nekocomponent.ui.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable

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
