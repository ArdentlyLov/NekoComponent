// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0
//
// Adapted from miuix-squircle v0.9.5-rc01 (see third_party/miuix).
// Only the default squircle path is retained; the curve parameters are unchanged.

package com.neko.nekocomponent.ui.transition

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import kotlin.math.max
import kotlin.math.min

private const val SQUIRCLE_EXTENSION = 1.1f

private const val SQUIRCLE_CONTROL = 0.643f

private const val BLEND_THRESHOLD_RATIO = 0.7853982f

private const val CIRCLE_CONTROL = 0.5522848f

internal fun Path.addMiuixSquircleRect(
    width: Float,
    height: Float,
    topLeft: Float,
    topRight: Float,
    bottomRight: Float,
    bottomLeft: Float,
) {
    if (!(width > 0f && height > 0f)) return
    val halfMin = min(width, height) * 0.5f
    val tl = sanitizeCornerPx(topLeft * SQUIRCLE_EXTENSION, halfMin)
    val tr = sanitizeCornerPx(topRight * SQUIRCLE_EXTENSION, halfMin)
    val br = sanitizeCornerPx(bottomRight * SQUIRCLE_EXTENSION, halfMin)
    val bl = sanitizeCornerPx(bottomLeft * SQUIRCLE_EXTENSION, halfMin)
    addSquircleTilesRect(width, height, tl, tr, br, bl)
}

private fun sanitizeCornerPx(px: Float, limit: Float): Float = if (px > 0f) px.coerceAtMost(limit) else 0f

private fun cornerHandleOffset(tile: Float, threshold: Float, invRange: Float): Float {
    val baseControl = 1f - SQUIRCLE_CONTROL
    if (tile <= threshold) return tile * baseControl
    val weight = if (invRange <= 0f) 1f else ((tile - threshold) * invRange).coerceIn(0f, 1f)
    return tile * (baseControl + weight * (SQUIRCLE_CONTROL - CIRCLE_CONTROL))
}

private fun Path.addSquircleTilesRect(
    width: Float,
    height: Float,
    tl: Float,
    tr: Float,
    br: Float,
    bl: Float,
) {
    if (max(max(tl, tr), max(br, bl)) <= 0f) {
        addRect(Rect(0f, 0f, width, height))
        return
    }
    val halfMin = min(width, height) * 0.5f
    val threshold = halfMin * BLEND_THRESHOLD_RATIO
    val range = halfMin - threshold
    val invRange = if (range > 0f) 1f / range else 0f
    moveTo(tl, 0f)
    lineTo(width - tr, 0f)
    if (tr > 0f) {
        val hTr = cornerHandleOffset(tr, threshold, invRange)
        cubicTo(width - hTr, 0f, width, hTr, width, tr)
    }
    lineTo(width, height - br)
    if (br > 0f) {
        val hBr = cornerHandleOffset(br, threshold, invRange)
        cubicTo(width, height - hBr, width - hBr, height, width - br, height)
    }
    lineTo(bl, height)
    if (bl > 0f) {
        val hBl = cornerHandleOffset(bl, threshold, invRange)
        cubicTo(hBl, height, 0f, height - hBl, 0f, height - bl)
    }
    lineTo(0f, tl)
    if (tl > 0f) {
        val hTl = cornerHandleOffset(tl, threshold, invRange)
        cubicTo(0f, hTl, hTl, 0f, tl, 0f)
    }
    close()
}
