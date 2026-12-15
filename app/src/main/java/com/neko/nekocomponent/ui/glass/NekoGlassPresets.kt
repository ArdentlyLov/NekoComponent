package com.neko.nekocomponent.ui.glass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Shared parameters for a capsule-shaped or circular [nekoGlass] surface. */
@Immutable
class NekoGlassPreset internal constructor(
    internal val blur: Dp,
    internal val bend: NekoGlassBevel? = null,
    internal val lightTint: Color,
    internal val darkTint: Color,
    internal val rimWidth: Dp,
    internal val shadowRadius: Dp,
    internal val shadowDrop: Dp,
)

@Immutable
internal data class NekoGlassBevel(val band: Dp, val travel: Dp)

object NekoGlassPresets {
    private val Pearl = Color(0xFFF7FBFF)
    private val Slate = Color(0xFF202937)

    internal fun controlInk(dark: Boolean): Color = if (dark) Color(0xFFF3F7FF) else Color(0xFF152234)

    internal fun tabTint(dark: Boolean): Color =
        if (dark) Pearl.copy(alpha = 0.17f) else Slate.copy(alpha = 0.13f)

    internal fun shadowColor(dark: Boolean): Color = Color.Black.copy(alpha = if (dark) 0.30f else 0.15f)

    internal fun rimStops(dark: Boolean): Array<Pair<Float, Color>> = arrayOf(
        0f to Color.White.copy(alpha = if (dark) 0.48f else 0.96f),
        0.36f to Color.White.copy(alpha = if (dark) 0.17f else 0.63f),
        0.66f to Color(0xFF62788D).copy(alpha = if (dark) 0.31f else 0.17f),
        1f to Color.White.copy(alpha = if (dark) 0.39f else 0.76f),
    )

    /** Low blur and a broad bevel for the floating bar or another wide capsule. */
    val NekoClear = NekoGlassPreset(
        blur = 2.25.dp,
        bend = NekoGlassBevel(band = 14.dp, travel = 16.dp),
        lightTint = Pearl.copy(alpha = 0.32f),
        darkTint = Slate.copy(alpha = 0.40f),
        rimWidth = 1.25.dp,
        shadowRadius = 12.dp,
        shadowDrop = 3.dp,
    )

    /** A narrower bevel keeps the center of a small control clear. */
    val NekoClearRoundButton = NekoGlassPreset(
        blur = 1.75.dp,
        bend = NekoGlassBevel(band = 7.dp, travel = 9.dp),
        lightTint = Pearl.copy(alpha = 0.38f),
        darkTint = Slate.copy(alpha = 0.46f),
        rimWidth = 1.dp,
        shadowRadius = 6.dp,
        shadowDrop = 2.dp,
    )

    /** Opt-in privacy/contrast treatment; not the fallback for clear glass. */
    val NekoFrosted = NekoGlassPreset(
        blur = 13.dp,
        lightTint = Pearl.copy(alpha = 0.76f),
        darkTint = Slate.copy(alpha = 0.68f),
        rimWidth = 1.dp,
        shadowRadius = 9.dp,
        shadowDrop = 2.dp,
    )

    /** No bevel: safe for rounded rectangles such as menus and floating panels. */
    val NekoFrostedPanel = NekoGlassPreset(
        blur = 10.dp,
        lightTint = Pearl.copy(alpha = 0.58f),
        darkTint = Slate.copy(alpha = 0.58f),
        rimWidth = 1.dp,
        shadowRadius = 14.dp,
        shadowDrop = 5.dp,
    )
}
