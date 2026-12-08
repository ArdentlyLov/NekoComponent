package com.neko.nekocomponent.ui.glass

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class NekoGlassStyle { Frosted, Liquid }

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    backdrop: @Composable BoxScope.() -> Unit,
    shape: Shape = RoundedCornerShape(24.dp),
    style: NekoGlassStyle = NekoGlassStyle.Frosted,
    blurRadius: Dp = 20.dp,
    tint: Color = Color.White.copy(alpha = 0.25f),
    content: @Composable BoxScope.() -> Unit = {},
) {
    val layer = rememberGraphicsLayer()
    Box(modifier.clip(shape)) {
        // ① 背景层：录制自己的绘制结果，同时照常上屏
        Box(
            Modifier.matchParentSize().drawWithContent {
                val self = this
                layer.record { self.drawContent() }
                drawContent()
            },
            content = backdrop,
        )
        // ② 玻璃层：模糊绘制录制的背景 + 表面材质 + 前景内容
        Box(
            Modifier.matchParentSize().glassOverlay(layer, shape, style, blurRadius, tint),
            content = content,
        )
    }
}

private fun Modifier.glassOverlay(
    layer: GraphicsLayer,
    shape: Shape,
    style: NekoGlassStyle,
    blurRadius: Dp,
    tint: Color,
): Modifier = drawWithCache {
    val outline = shape.createOutline(size, layoutDirection, this)
    val path = outline.toPath()
    val blur = if (Build.VERSION.SDK_INT >= 31 && blurRadius > 0.dp) {
        val r = blurRadius.toPx()
        AndroidRenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP).asComposeRenderEffect()
    } else null

    val liquid = style == NekoGlassStyle.Liquid
    val baseAlpha = if (liquid) tint.alpha * 0.85f else tint.alpha
    // 表面主色调：顶部略亮、底部略暗
    val surface = Brush.verticalGradient(
        0f to tint.copy(alpha = (baseAlpha * 1.20f).coerceAtMost(1f)),
        0.55f to tint.copy(alpha = baseAlpha),
        1f to tint.copy(alpha = (baseAlpha * 0.90f).coerceAtMost(1f)),
    )
    // 顶部反光，模拟玻璃的镜面高光
    val sheen = Brush.verticalGradient(
        0f to Color.White.copy(alpha = if (liquid) 0.30f else 0.22f),
        0.18f to Color.White.copy(alpha = 0.04f),
        0.5f to Color.Transparent,
    )
    // 液态模式底部内阴影，制造「厚度」
    val innerShadow = if (liquid) {
        Brush.verticalGradient(
            0f to Color.Transparent,
            0.75f to Color.Transparent,
            1f to Color.Black.copy(alpha = 0.10f),
        )
    } else null
    val borderWidth = 1.dp.toPx()
    val borderColor = Color.White.copy(alpha = if (liquid) 0.45f else 0.30f)

    onDrawWithContent {
        val hardware = drawContext.canvas.nativeCanvas.isHardwareAccelerated
        if (hardware) layer.renderEffect = blur

        clipPath(path) {
            if (hardware) {
                drawLayer(layer)                       // 模糊后的背景
            } else {
                // 软件画布降级：没有采样，直接铺一层更实的色块
                drawRect(tint.copy(alpha = (tint.alpha * 1.6f).coerceAtMost(1f)))
            }
            drawRect(surface)                          // 色调
            drawRect(sheen)                            // 高光
            innerShadow?.let { drawRect(it) }          // 液态内阴影
        }

        drawContent()                                  // 前景（文字/按钮，不模糊）
        drawPath(path, borderColor, style = Stroke(borderWidth)) // 细边框
    }
}

private fun Outline.toPath(): Path = Path().apply {
    when (this@toPath) {
        is Outline.Rounded -> addRoundRect(this@toPath.roundRect)
        is Outline.Generic -> addPath(this@toPath.path)
        is Outline.Rectangle -> addRect(this@toPath.rect)
    }
}