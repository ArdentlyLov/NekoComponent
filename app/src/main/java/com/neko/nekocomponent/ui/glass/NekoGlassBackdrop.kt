package com.neko.nekocomponent.ui.glass

import android.os.Build
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView

/** A record of one Compose background, shared by the glass placed over it. */
@Stable
class NekoGlassBackdrop internal constructor(
    internal val picture: GraphicsLayer,
    internal val view: View,
) {
    internal var origin: Offset? by mutableStateOf(null)
    internal var owner: Any? = null
}

@Composable
fun rememberNekoGlassBackdrop(): NekoGlassBackdrop? {
    if (LocalInspectionMode.current || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    val picture = rememberGraphicsLayer()
    val view = LocalView.current
    if (!view.isHardwareAccelerated) return null
    return remember(picture, view) { NekoGlassBackdrop(picture, view) }
}

/** Attach once per handle, before the background and content that should be sampled. */
fun Modifier.nekoGlassSource(backdrop: NekoGlassBackdrop?): Modifier =
    if (backdrop == null) this else then(GlassSourceElement(backdrop))

private data class GlassSourceElement(val backdrop: NekoGlassBackdrop) :
    ModifierNodeElement<GlassSourceNode>() {
    override fun create() = GlassSourceNode(backdrop)

    override fun update(node: GlassSourceNode) = node.setSource(backdrop)

    override fun InspectorInfo.inspectableProperties() {
        name = "nekoGlassSource"
    }
}

private class GlassSourceNode(private var backdrop: NekoGlassBackdrop) :
    Modifier.Node(), DrawModifierNode, GlobalPositionAwareModifierNode {
    private var coordinates: LayoutCoordinates? = null

    fun setSource(value: NekoGlassBackdrop) {
        if (backdrop === value) return
        stopPublishing()
        backdrop = value
        coordinates?.takeIf { it.isAttached }?.let(::onGloballyPositioned)
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        this.coordinates = coordinates
        backdrop.owner = this
        backdrop.origin = coordinates.positionInRoot()
    }

    override fun ContentDrawScope.draw() {
        if (backdrop.owner !== this@GlassSourceNode || !drawContext.canvas.nativeCanvas.isHardwareAccelerated) {
            drawContent()
            return
        }
        // Paint the page only once. Both the screen and each optical window use this recording.
        val picture = backdrop.picture
        picture.record { this@draw.drawContent() }
        drawLayer(picture)
    }

    override fun onDetach() = resetPlacement()

    override fun onReset() = resetPlacement()

    private fun resetPlacement() {
        stopPublishing()
        coordinates = null
    }

    private fun stopPublishing() {
        if (backdrop.owner === this) {
            backdrop.origin = null
            backdrop.owner = null
        }
    }
}
