package com.neko.nekocomponent.ui.transition

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path

// Silhouette calibration: 100 px of corner radius occupies 110 px of the edge.
private const val EDGE_REACH_PER_RADIUS = 1.1f

// Measured distance from the vertex to the diagonal crossing, divided by the corner's reach.
private const val COMPACT_DIAGONAL = 0.2588749975
private const val NEARLY_FULL_REACH = 0.875
private const val NEARLY_FULL_DIAGONAL = 0.2730784757
private const val FULL_DIAGONAL = 0.2928932086

private val Left = Offset(-1f, 0f)
private val Up = Offset(0f, -1f)
private val Right = Offset(1f, 0f)
private val Down = Offset(0f, 1f)

/** Appends the slide-over clip outline with independently sized corners, in pixels. */
internal fun Path.addNekoSquircleRect(
    width: Float,
    height: Float,
    topLeft: Float,
    topRight: Float,
    bottomRight: Float,
    bottomLeft: Float,
) {
    if (!(width > 0f && height > 0f)) return

    val reachLimit = minOf(width, height) / 2f
    fun reach(radius: Float): Float =
        if (radius > 0f) minOf(radius * EDGE_REACH_PER_RADIUS, reachLimit) else 0f

    val tl = reach(topLeft)
    val tr = reach(topRight)
    val br = reach(bottomRight)
    val bl = reach(bottomLeft)
    if (tl == 0f && tr == 0f && br == 0f && bl == 0f) {
        addRect(Rect(0f, 0f, width, height))
        return
    }

    moveTo(tl, 0f)
    lineToCorner(Offset(width, 0f), Left, Down, tr, reachLimit)
    lineToCorner(Offset(width, height), Up, Left, br, reachLimit)
    lineToCorner(Offset(0f, height), Right, Up, bl, reachLimit)
    lineToCorner(Offset.Zero, Down, Right, tl, reachLimit)
    close()
}

private fun Path.lineToCorner(
    vertex: Offset,
    towardEntry: Offset,
    towardExit: Offset,
    reach: Float,
    reachLimit: Float,
) {
    val entry = vertex + towardEntry * reach
    lineTo(entry.x, entry.y)
    if (reach == 0f) return

    // Fit the diagonal using the transition's measured silhouette: a flat compact profile
    // and a line through the two large-corner samples.
    val coverage = reach.toDouble() / reachLimit
    val progress = (coverage - NEARLY_FULL_REACH) / (1.0 - NEARLY_FULL_REACH)
    val largeDiagonal = NEARLY_FULL_DIAGONAL + progress * (FULL_DIAGONAL - NEARLY_FULL_DIAGONAL)
    val diagonal = maxOf(COMPACT_DIAGONAL, largeDiagonal)

    // A symmetric cubic tangent to both edges crosses the diagonal at t = 1/2.
    // In the corner's local axes that point is (reach + 3 * handle) / 8 from the vertex.
    val handle = (reach * (8.0 * diagonal - 1.0) / 3.0).toFloat()
    val firstControl = vertex + towardEntry * handle
    val secondControl = vertex + towardExit * handle
    val exit = vertex + towardExit * reach
    cubicTo(firstControl.x, firstControl.y, secondControl.x, secondControl.y, exit.x, exit.y)
}
