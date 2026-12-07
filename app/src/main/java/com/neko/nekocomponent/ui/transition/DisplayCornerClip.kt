package com.neko.nekocomponent.ui.transition

import android.annotation.SuppressLint
import android.app.Activity
import android.content.res.Resources
import android.os.Build
import android.view.Display
import android.view.RoundedCorner
import android.view.Surface
import android.view.View
import androidx.activity.compose.LocalActivity
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection

internal data class DisplayCornerRadii(
    val topLeft: Float,
    val topRight: Float,
    val bottomRight: Float,
    val bottomLeft: Float,
) {
    val largest = maxOf(topLeft, topRight, bottomRight, bottomLeft)

    companion object {
        val None = DisplayCornerRadii(0f, 0f, 0f, 0f)
    }
}

@Composable
internal fun rememberDisplayCornerRadii(): DisplayCornerRadii {
    val view = LocalView.current
    val activity = LocalActivity.current
    val configuration = LocalConfiguration.current
    return remember(view, activity, configuration) {
        if (view.isInEditMode) DisplayCornerRadii.None else view.readCornerRadii(activity)
    }
}

private fun View.readCornerRadii(activity: Activity?): DisplayCornerRadii {
    val screen = display
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val windowCorners = rootWindowInsets?.let { readRoundedCorners(it::getRoundedCorner) }
        if (windowCorners != null && windowCorners.largest > 0f) return windowCorners

        // Whole-display data isn't a substitute for window insets in a partial window.
        if (activity == null || activity.isInMultiWindowMode) return DisplayCornerRadii.None
        val manager = activity.windowManager
        if (manager.currentWindowMetrics.bounds != manager.maximumWindowMetrics.bounds) {
            return DisplayCornerRadii.None
        }
        val displayCorners = screen?.let { readRoundedCorners(it::getRoundedCorner) }
        if (displayCorners != null && displayCorners.largest > 0f) return displayCorners
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && activity?.isInMultiWindowMode == true) {
        return DisplayCornerRadii.None
    }

    // Some OEMs expose only framework dimens. Don't reuse them for an external display.
    return if (screen?.displayId == Display.DEFAULT_DISPLAY) {
        resources.readConfiguredCornerRadii(screen.rotation)
    } else {
        DisplayCornerRadii.None
    }
}

@RequiresApi(Build.VERSION_CODES.S)
private fun readRoundedCorners(getCorner: (Int) -> RoundedCorner?): DisplayCornerRadii {
    fun radius(position: Int) = getCorner(position)?.radius?.coerceAtLeast(0)?.toFloat() ?: 0f

    return DisplayCornerRadii(
        topLeft = radius(RoundedCorner.POSITION_TOP_LEFT),
        topRight = radius(RoundedCorner.POSITION_TOP_RIGHT),
        bottomRight = radius(RoundedCorner.POSITION_BOTTOM_RIGHT),
        bottomLeft = radius(RoundedCorner.POSITION_BOTTOM_LEFT),
    )
}

@SuppressLint("DiscouragedApi")
private fun Resources.readConfiguredCornerRadii(rotation: Int): DisplayCornerRadii {
    fun radius(name: String): Float {
        val id = getIdentifier(name, "dimen", "android")
        return if (id != 0) getDimensionPixelSize(id).coerceAtLeast(0).toFloat() else 0f
    }

    val default = radius("rounded_corner_radius")
    val top = radius("rounded_corner_radius_top").takeIf { it > 0f } ?: default
    val bottom = radius("rounded_corner_radius_bottom").takeIf { it > 0f } ?: default
    return when (rotation) {
        Surface.ROTATION_90 -> DisplayCornerRadii(top, bottom, bottom, top)
        Surface.ROTATION_180 -> DisplayCornerRadii(bottom, bottom, top, top)
        Surface.ROTATION_270 -> DisplayCornerRadii(bottom, top, top, bottom)
        else -> DisplayCornerRadii(top, top, bottom, bottom)
    }
}

internal fun Modifier.clipSlidingPageToDisplayCorners(
    corners: DisplayCornerRadii,
    isSliding: () -> Boolean,
): Modifier {
    if (corners.largest <= 0f) return this
    return drawWithCache {
        // Only the leading edge of the incoming page meets the backdrop (left in LTR).
        val leftEdge = layoutDirection == LayoutDirection.Ltr
        val path = Path().apply {
            addMiuixSquircleRect(
                width = size.width,
                height = size.height,
                topLeft = if (leftEdge) corners.topLeft else 0f,
                topRight = if (leftEdge) 0f else corners.topRight,
                bottomRight = if (leftEdge) 0f else corners.bottomRight,
                bottomLeft = if (leftEdge) corners.bottomLeft else 0f,
            )
        }
        onDrawWithContent {
            if (isSliding()) {
                clipPath(path) { this@onDrawWithContent.drawContent() }
            } else {
                drawContent()
            }
        }
    }
}
