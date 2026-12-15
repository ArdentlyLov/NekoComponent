package com.neko.nekocomponent.ui.glass

import android.os.Build
import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance

/**
 * Paint a glass surface over a background recorded with [nekoGlassSource]. Place it after, not
 * inside, its source. The foreground is drawn separately and never enters the optical pass.
 * [shape] defaults to a circle/capsule; pass a rounded rectangle for panels and menus.
 */
@Composable
fun Modifier.nekoGlass(
    backdrop: NekoGlassBackdrop? = null,
    preset: NekoGlassPreset = NekoGlassPresets.NekoClear,
    darkTheme: Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f,
    shape: Shape = CircleShape,
): Modifier {
    val source = backdrop
    val view = LocalView.current
    val window = if (source != null) rememberGraphicsLayer() else null
    val origin = remember(source) { mutableStateOf<Offset?>(null) }
    val locate = if (source == null) Modifier else Modifier.onGloballyPositioned {
        origin.value = it.positionInRoot()
    }
    val tint = if (darkTheme) preset.darkTint else preset.lightTint
    return this
        .then(locate)
        .dropShadow(
            shape = shape,
            shadow = Shadow(
                radius = preset.shadowRadius,
                offset = DpOffset(0.dp, preset.shadowDrop),
                color = NekoGlassPresets.shadowColor(darkTheme),
            ),
        )
        .clip(shape)
        .nekoOpticalSurface(window, source, view, { origin.value }, preset, tint, darkTheme, shape)
}

/** Screen-space position of [view], so a surface in a popup can still sample another window. */
private fun viewOnScreen(view: View, location: IntArray): Offset {
    if (!view.isAttachedToWindow) return Offset.Zero
    view.getLocationOnScreen(location)
    return Offset(location[0].toFloat(), location[1].toFloat())
}

private fun Modifier.nekoOpticalSurface(
    window: GraphicsLayer?,
    source: NekoGlassBackdrop?,
    view: View,
    origin: () -> Offset?,
    preset: NekoGlassPreset,
    tint: Color,
    dark: Boolean,
    shape: Shape,
): Modifier = drawWithCache {
    val blur = preset.blur.toPx()
    val travel = preset.bend?.travel?.toPx() ?: 0f
    val band = preset.bend?.band?.toPx() ?: 0f
    // The window is larger than the visible shape so its blur and bevel have spare pixels.
    val gutter = ceil(travel + 3f * blur).toInt()
    val recordingSize = IntSize(
        size.width.roundToInt() + 2 * gutter,
        size.height.roundToInt() + 2 * gutter,
    )
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && window != null && !size.isEmpty()) {
        window.renderEffect =
            glassEffect(size.width, size.height, gutter.toFloat(), blur, band, travel)?.asComposeRenderEffect()
    }

    val edge = Brush.linearGradient(
        *NekoGlassPresets.rimStops(dark),
        start = Offset(size.width * 0.16f, 0f),
        end = Offset(size.width * 0.84f, size.height),
    )
    val border = Stroke(width = 2f * preset.rimWidth.toPx())
    val outline = shape.createOutline(size, layoutDirection, this)
    val sourceViewLocation = IntArray(2)
    val viewLocation = IntArray(2)

    onDrawWithContent {
        drawRect(tint.copy(alpha = 1f))
        val pageStart = source?.origin?.plus(viewOnScreen(source.view, sourceViewLocation))
        val glassStart = origin()?.plus(viewOnScreen(view, viewLocation))
        if (window != null && source != null && pageStart != null && glassStart != null &&
            source.picture.size != IntSize.Zero && !size.isEmpty() &&
            drawContext.canvas.nativeCanvas.isHardwareAccelerated
        ) {
            val shift = pageStart - glassStart + Offset(gutter.toFloat(), gutter.toFloat())
            window.record(size = recordingSize) {
                translate(shift.x, shift.y) { drawLayer(source.picture) }
            }
            translate(-gutter.toFloat(), -gutter.toFloat()) { drawLayer(window) }
            drawRect(tint)
        }
        drawOutline(outline, edge, style = border)
        drawContent()
    }
}

private val RoundButtonSize = 42.dp
private val RoundButtonPressedScale = 48.dp / RoundButtonSize
private val RoundButtonSpring = spring<Float>(dampingRatio = 0.5f, stiffness = 300f)

@Composable
fun NekoGlassRoundButton(
    backdrop: NekoGlassBackdrop?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = remember { Animatable(1f) }
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.filterIsInstance<PressInteraction>().collectLatest { interaction ->
            when (interaction) {
                is PressInteraction.Press -> pressScale.animateTo(RoundButtonPressedScale, RoundButtonSpring)
                is PressInteraction.Release -> {
                    // A tap can finish before the first press frame. Give it a visible pulse.
                    if (pressScale.value < RoundButtonPressedScale - 0.02f) {
                        pressScale.animateTo(RoundButtonPressedScale, tween(durationMillis = 80))
                    }
                    pressScale.animateTo(1f, RoundButtonSpring)
                }
                is PressInteraction.Cancel -> pressScale.animateTo(1f, RoundButtonSpring)
            }
        }
    }

    Box(
        modifier = modifier
            .size(RoundButtonSize)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            // Scale the drawing only. Keep backdrop coordinates and hit bounds unchanged.
            .drawWithContent {
                val zoom = pressScale.value
                if (zoom == 1f) drawContent()
                else scale(zoom, zoom) { this@drawWithContent.drawContent() }
            }
            .nekoGlass(backdrop, NekoGlassPresets.NekoClearRoundButton, darkTheme)
            .indication(interactionSource, LocalIndication.current),
        contentAlignment = Alignment.Center,
    ) {
        val ink = NekoGlassPresets.controlInk(darkTheme)
        CompositionLocalProvider(LocalContentColor provides ink) { content() }
    }
}
