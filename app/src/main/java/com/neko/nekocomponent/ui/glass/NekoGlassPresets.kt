package com.neko.nekocomponent.ui.glass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/** A named material from [NekoGlassPresets], rendered by [nekoGlass]. */
@Immutable
class NekoGlassPreset internal constructor(
    internal val blurRadius: Dp,
    internal val lightFace: Color,
    internal val darkFace: Color,
    internal val shadow: Shadow,
    internal val lens: NekoGlassLens? = null,
    internal val frostedFallback: NekoGlassPreset? = null,
)

internal data class NekoGlassLens(
    val height: Dp,
    val amount: Dp,
    val chromaticAberration: Boolean = false,
)

/** Tune materials here, not at the navigation bar, toolbar or screen call sites. */
object NekoGlassPresets {
    private val LightFace = Color.White
    private val DarkFace = Color(0xFF1C1C1E)
    private val SonifyShadow = Shadow(
        radius = 24.dp,
        offset = DpOffset(0.dp, 4.dp),
        color = Color.Black.copy(alpha = 0.10f),
    )

    /** Frosted alternative and the fallback on Android 12 / 12L. */
    val SonifyFrosted = NekoGlassPreset(
        blurRadius = 12.dp,
        lightFace = LightFace.copy(alpha = 0.85f),
        darkFace = DarkFace.copy(alpha = 0.55f),
        shadow = SonifyShadow,
    )

    /** Sonify's clear capsule, shared by the floating bar and circular back button. */
    val SonifyClear = NekoGlassPreset(
        blurRadius = 4.dp,
        lightFace = LightFace.copy(alpha = 0.50f),
        darkFace = DarkFace.copy(alpha = 0.50f),
        shadow = SonifyShadow,
        lens = NekoGlassLens(height = 16.dp, amount = 32.dp),
        frostedFallback = SonifyFrosted,
    )

    // The pressed tab is a second, smaller optical surface, not the main capsule.
    internal val SelectionPressLens = NekoGlassLens(
        height = 10.dp,
        amount = 14.dp,
        chromaticAberration = true,
    )
    internal val SelectionPressInnerShadowRadius = 8.dp
    internal val SelectionPressShade = Color.Black.copy(alpha = 0.03f)
}
