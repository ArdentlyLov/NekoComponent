package com.neko.nekocomponent.ui.glass

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.drawPlainBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.shapes.Capsule

internal val NekoGlassShape = Capsule() // Square bounds produce a circle.

/** An opaque handle to the page content sampled by Neko glass surfaces. */
@Stable
class NekoGlassBackdrop internal constructor(internal val layer: LayerBackdrop)

/** Remember once per group of glass surfaces that sample the same page content. */
@Composable
fun rememberNekoGlassBackdrop(): NekoGlassBackdrop? =
    if (LocalInspectionMode.current || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        null
    } else {
        val layer = rememberLayerBackdrop()
        remember(layer) { NekoGlassBackdrop(layer) }
    }

/** Record the page layer. Apply before its background, not to an ancestor of the glass. */
fun Modifier.nekoGlassSource(backdrop: NekoGlassBackdrop?): Modifier =
    if (backdrop == null) this else layerBackdrop(backdrop.layer)

/**
 * A capsule-shaped glass surface (a circle with equal width and height). Place it on a later
 * sibling of [nekoGlassSource], whose bounds must cover the glass and include the background.
 * The surface and its content are clipped to the capsule. With [NekoGlassPresets.SonifyClear],
 * API 33+ refracts, API 31–32 frosts, and Preview, API 30 and below or no source use a solid face.
 */
@Composable
fun Modifier.nekoGlass(
    backdrop: NekoGlassBackdrop? = null,
    preset: NekoGlassPreset = NekoGlassPresets.SonifyClear,
    darkTheme: Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f,
): Modifier = then(rememberNekoGlassMaterial(backdrop, preset, darkTheme).surface)

internal class NekoGlassMaterial(
    private val source: LayerBackdrop?,
    val refracts: Boolean,
    private val face: Color,
    private val preset: NekoGlassPreset,
    val surface: Modifier,
) {
    fun selectionPress(press: State<Float>): Modifier {
        if (!refracts || source == null) return Modifier
        return Modifier
            .graphicsLayer { alpha = press.value }
            .drawBackdrop(
                backdrop = source,
                shape = { NekoGlassShape },
                effects = {
                    vibrancy()
                    blur(preset.blurRadius.toPx())
                    applyGlassLens(NekoGlassPresets.SelectionPressLens, press.value)
                },
                shadow = null,
                innerShadow = {
                    InnerShadow(radius = NekoGlassPresets.SelectionPressInnerShadowRadius * press.value)
                },
                onDrawSurface = {
                    drawRect(face)
                    drawRect(NekoGlassPresets.SelectionPressShade)
                },
            )
    }
}

@Composable
internal fun rememberNekoGlassMaterial(
    backdrop: NekoGlassBackdrop?,
    preset: NekoGlassPreset,
    darkTheme: Boolean,
): NekoGlassMaterial {
    val canSample = !LocalInspectionMode.current && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val source = if (canSample) backdrop?.layer else null
    val directionalLighting = source != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val resolvedPreset = if (source != null && !directionalLighting) {
        preset.frostedFallback ?: preset
    } else preset

    return remember(source, directionalLighting, resolvedPreset, darkTheme) {
        val lens = resolvedPreset.lens.takeIf { directionalLighting }
        val tint = if (darkTheme) resolvedPreset.darkFace else resolvedPreset.lightFace
        val face = if (source == null) tint.copy(alpha = 1f) else tint
        val fill = if (source == null) {
            Modifier.background(face)
        } else {
            Modifier.drawPlainBackdrop(
                backdrop = source,
                shape = { NekoGlassShape },
                effects = {
                    if (lens != null) vibrancy()
                    blur(resolvedPreset.blurRadius.toPx())
                    if (lens != null) applyGlassLens(lens)
                },
                onDrawSurface = { drawRect(face) },
            )
        }
        val surface = Modifier
            .dropShadow(shape = NekoGlassShape, shadow = resolvedPreset.shadow)
            .clip(NekoGlassShape)
            .then(fill)
            .sonifyGlassEdge(darkTheme, directionalLighting)

        NekoGlassMaterial(source, lens != null, face, resolvedPreset, surface)
    }
}

private fun BackdropEffectScope.applyGlassLens(spec: NekoGlassLens, strength: Float = 1f) {
    if (size.isSpecified && !size.isEmpty()) {
        lens(
            spec.height.toPx() * strength,
            spec.amount.toPx() * strength,
            chromaticAberration = spec.chromaticAberration,
        )
    }
}

private fun Modifier.sonifyGlassEdge(darkTheme: Boolean, directionalLighting: Boolean) = drawWithCache {
    if (size.isEmpty()) return@drawWithCache onDrawWithContent { drawContent() }

    val halfMin = size.minDimension / 2f
    val rimWidth = 0.36.dp.toPx().coerceIn(minOf(1f, halfMin), halfMin)
    val innerDepth = minOf(10.dp.toPx(), size.height * 0.30f)
    val shade = Brush.verticalGradient(
        listOf(Color.Black.copy(alpha = 0.040f), Color.Black.copy(alpha = 0.015f)),
        endY = size.height,
    )

    // Use nested outlines of the real shape, including Kyant's continuous capsule corners,
    // rather than assuming the whole edge is made of circular arcs.
    fun band(start: Float, end: Float): Path = Path().apply {
        fillType = PathFillType.EvenOdd
        for (inset in listOf(start, end)) {
            if (inset < halfMin) {
                val insetSize = Size(size.width - 2f * inset, size.height - 2f * inset)
                val outline = NekoGlassShape.createOutline(insetSize, layoutDirection, this@drawWithCache)
                val part = Path().apply { addOutline(outline) }
                addPath(part, Offset(inset, inset))
            }
        }
    }

    val rim = band(0f, rimWidth)
    val bevel = listOf(
        band(rimWidth + 0.34.dp.toPx(), rimWidth + 0.58.dp.toPx()) to 0.30f,
        band(rimWidth + 0.16.dp.toPx(), rimWidth + 0.34.dp.toPx()) to 0.65f,
        band(rimWidth, rimWidth + 0.16.dp.toPx()) to 1f,
    )
    val precise = directionalLighting && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val bevelLight = if (precise) {
        capsuleLight(size, LightPass.Bevel)
    } else {
        Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.23f),
            0.5f to Color.Transparent,
            1f to Color.White.copy(alpha = 0.15f),
            endY = size.height,
        )
    }
    val rimBlack = if (precise) {
        capsuleLight(size, LightPass.Rim, gray = 0f, opacity = 0.18f)
    } else {
        Brush.verticalGradient(
            0f to Color.Black.copy(alpha = 0.072f),
            0.5f to Color.Black.copy(alpha = 0.27f),
            1f to Color.Black.copy(alpha = 0.072f),
            endY = size.height,
        )
    }
    val rimBurn = if (precise) capsuleLight(size, LightPass.Rim, gray = 0.70f, opacity = 0.95f) else null
    val innerLight = if (!darkTheme) {
        null
    } else if (precise) {
        capsuleLight(size, LightPass.Inner, innerDepth = innerDepth)
    } else {
        val depthFraction = innerDepth / size.height
        Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.035f),
            depthFraction to Color.Transparent,
            1f - depthFraction to Color.Transparent,
            1f to Color.White.copy(alpha = 0.035f),
            endY = size.height,
        )
    }

    onDrawWithContent {
        drawRect(shade)
        if (innerLight != null) drawRect(innerLight)
        drawContent()
        for ((path, weight) in bevel) {
            drawPath(path, bevelLight, alpha = weight, blendMode = if (precise) BlendMode.Plus else BlendMode.SrcOver)
        }
        drawPath(rim, rimBlack)
        if (rimBurn != null) drawPath(rim, rimBurn, blendMode = BlendMode.ColorBurn)
    }
}

private enum class LightPass { Bevel, Rim, Inner }

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun capsuleLight(
    size: Size,
    pass: LightPass,
    gray: Float = 1f,
    opacity: Float = 1f,
    innerDepth: Float = 1f,
): ShaderBrush = ShaderBrush(
    RuntimeShader(CapsuleLighting).apply {
        setFloatUniform("halfBounds", size.width / 2f, size.height / 2f)
        setFloatUniform("paint", gray, opacity)
        setFloatUniform("pass", pass.ordinal.toFloat())
        setFloatUniform("innerDepth", innerDepth)
    },
)

// Estimate the lighting normal from the nearest point on the capsule spine.
// The shader only sets intensity; Compose paths set the exact rim and bevel geometry.
private const val CapsuleLighting = """
    uniform float2 halfBounds;
    uniform float2 paint;
    uniform float pass;
    uniform float innerDepth;
    half4 main(float2 xy) {
        float2 p = xy - halfBounds;
        float r = min(halfBounds.x, halfBounds.y);
        float2 spine = halfBounds - float2(r);
        float2 radial = p - clamp(p, -spine, spine);
        float distance = length(radial);
        float2 normal = radial / max(distance, 0.001);
        float alpha;
        if (pass < 0.5) {
            float gain = mix(0.23, 0.15, smoothstep(-0.30, 0.30, normal.y));
            alpha = gain * smoothstep(0.42, 0.92, abs(normal.y));
        } else if (pass < 1.5) {
            alpha = mix(0.40, 1.0, smoothstep(0.55, 0.88, abs(normal.x)));
        } else {
            float falloff = 1.0 - smoothstep(0.0, max(innerDepth, 1.0), r - distance);
            float sides = mix(0.45, 1.0, smoothstep(0.0, 0.90, abs(p.x) / halfBounds.x));
            alpha = 0.055 * falloff * sides * smoothstep(0.25, 0.85, abs(normal.y));
        }
        alpha *= paint.y;
        return half4(half3(paint.x * alpha), alpha);
    }
"""
