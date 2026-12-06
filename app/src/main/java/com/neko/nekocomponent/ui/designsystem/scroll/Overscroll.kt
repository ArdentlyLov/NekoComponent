package com.neko.nekocomponent.ui.designsystem.scroll

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.expm1
import kotlin.math.sign

@Composable
internal fun rememberOverscroll(listState: LazyListState): Overscroll {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val maxOffset = with(density) { 130.dp.toPx() }
    val dragScale = with(density) { 240.dp.toPx() }
    return remember(listState, scope, maxOffset, dragScale) {
        Overscroll(listState, scope, maxOffset, dragScale)
    }
}

/** Observe touch without consuming it; wheel and programmatic scrolling do not pull the edge. */
internal fun Modifier.trackOverscrollTouch(overscroll: Overscroll): Modifier =
    pointerInput(overscroll) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            if (down.type != PointerType.Touch) return@awaitEachGesture
            overscroll.onTouchDown()
            try {
                do {
                    val event = awaitPointerEvent(PointerEventPass.Final)
                } while (event.changes.any { it.pressed })
            } finally {
                overscroll.onTouchUp()
            }
        }
    }

internal class Overscroll(
    private val listState: LazyListState,
    private val scope: CoroutineScope,
    private val maxOffset: Float,
    private val dragScale: Float,
) : NestedScrollConnection
{
    var translationY by mutableFloatStateOf(0f)
        private set

    private var touchDown = false
    private var returnJob: Job? = null

    fun onTouchDown() {
        touchDown = true
        returnJob?.cancel()
    }

    fun onTouchUp() {
        touchDown = false
        if (translationY == 0f) return
        returnJob = scope.launch {
            animate(
                initialValue = translationY,
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.70f,
                    stiffness = 120f,
                    visibilityThreshold = 0.5f,
                ),
            ) { value, _ -> translationY = value }
        }
    }

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (!touchDown || source != NestedScrollSource.UserInput) return Offset.Zero
        val current = translationY
        if (available.y * current >= 0f) return Offset.Zero

        // Release the visible pull first; any remaining movement goes back to the list.
        val release = sign(available.y) * minOf(abs(available.y), abs(current))
        translationY = current + release
        return Offset(0f, release)
    }

    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource,
    ): Offset {
        if (!touchDown || source != NestedScrollSource.UserInput) return Offset.Zero
        val dy = available.y
        val atEdge = when {
            dy > 0f -> !listState.canScrollBackward
            dy < 0f -> !listState.canScrollForward
            else -> false
        }
        if (!atEdge) return Offset.Zero

        // 1 - exp(-distance / scale) closes a fraction of the remaining travel per drag.
        val remaining = (maxOffset - abs(translationY)).coerceAtLeast(0f)
        val response = -expm1(-abs(dy) / dragScale)
        translationY = (translationY + sign(dy) * remaining * response)
            .coerceIn(-maxOffset, maxOffset)
        return Offset(0f, dy)
    }

    override suspend fun onPreFling(available: Velocity): Velocity =
        // A released edge pull is animated by the spring, not by the list's normal fling.
        if (translationY != 0f) Velocity(0f, available.y) else Velocity.Zero
}
