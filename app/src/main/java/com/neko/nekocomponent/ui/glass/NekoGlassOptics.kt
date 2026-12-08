package com.neko.nekocomponent.ui.glass

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi

@RequiresApi(Build.VERSION_CODES.S)
internal fun glassEffect(
    width: Float,
    height: Float,
    padding: Float,
    blur: Float,
    band: Float,
    travel: Float,
): RenderEffect? {
    val haze = if (blur > 0f) RenderEffect.createBlurEffect(blur, blur, Shader.TileMode.CLAMP) else null
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || band <= 0f || travel <= 0f) return haze
    val bevel = edgeRefraction(width, height, padding, band, travel)
    return haze?.let { RenderEffect.createChainEffect(bevel, it) } ?: bevel
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun edgeRefraction(
    width: Float,
    height: Float,
    padding: Float,
    band: Float,
    travel: Float,
): RenderEffect {
    val shader = RuntimeShader(CapsuleBevel).apply {
        setFloatUniform("halfSize", width * 0.5f, height * 0.5f)
        setFloatUniform("padding", padding)
        setFloatUniform("band", band)
        setFloatUniform("travel", travel)
    }
    return RenderEffect.createRuntimeShaderEffect(shader, "scene")
}

// The flat interior transmits as-is. Near the perimeter, sample progressively farther
// towards the capsule's spine, in the direction normal to the closest bit of rim.
private const val CapsuleBevel = """
    uniform shader scene;
    uniform float2 halfSize;
    uniform float padding;
    uniform float band;
    uniform float travel;

    half4 main(float2 pixel) {
        float2 p = pixel - float2(padding) - halfSize;
        float radius = min(halfSize.x, halfSize.y);
        float2 spineExtent = halfSize - float2(radius);
        float2 ray = p - clamp(p, -spineExtent, spineExtent);
        float len = length(ray);
        float depth = radius - len;
        float roll = 1.0 - smoothstep(0.0, max(0.001, min(radius, band)), depth);
        return scene.eval(pixel - ray * (travel * roll / max(len, 0.001)));
    }
"""
