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
import kotlin.math.sign

/** Fraction of a fling's velocity that becomes the stretch, so fast flings are caught softly. */
private const val FlingCatchGain = 0.30f

/** Fraction of a flick's velocity carried into an already pulled edge on release. */
private const val ReleaseFollowThrough = 0.15f

/** Leftover fling velocity below this is not worth catching. */
private const val FlingCatchThreshold = 80f

@Composable
internal fun rememberOverscroll(listState: LazyListState): Overscroll {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val maxOffset = with(density) { 130.dp.toPx() }
    // Pull distance at which the rubber band reaches [maxOffset]; the first few dp stay 1:1.
    val dragScale = with(density) { 260.dp.toPx() }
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

    /** Undamped pull distance; [translationY] is its rubber-banded projection. */
    private var pull = 0f
    private var touchDown = false
    private var flingActive = false
    private var returnJob: Job? = null

    fun onTouchDown() {
        touchDown = true
        flingActive = false
        returnJob?.cancel()
        // A cancelled return leaves a stale pull; resync so the next drag stays continuous.
        pull = pullFor(translationY)
    }

    fun onTouchUp() {
        touchDown = false
        // A fling normally starts first and already scheduled the spring; only cover cancellation.
        if (returnJob?.isActive == true) return
        settle()
    }

    /** 1:1 while the pull is short, easing towards [maxOffset] as it grows. */
    private fun offsetFor(pull: Float): Float {
        val magnitude = abs(pull)
        val eased = magnitude / (1f + magnitude / dragScale)
        return sign(pull) * minOf(eased, maxOffset)
    }

    private fun pullFor(offset: Float): Float {
        // Inverse of [offsetFor]; capped below [dragScale] where the inverse blows up.
        val magnitude = abs(offset).coerceAtMost(minOf(maxOffset, dragScale * 0.99f))
        return sign(offset) * magnitude * dragScale / (dragScale - magnitude)
    }

    private fun settle(initialVelocity: Float = 0f, fromFling: Boolean = false) {
        if (translationY == 0f && initialVelocity == 0f) {
            pull = 0f
            return
        }
        returnJob?.cancel()
        val spec = if (fromFling) {
            spring<Float>(dampingRatio = 0.85f, stiffness = 320f, visibilityThreshold = 0.5f)
        } else {
            spring<Float>(dampingRatio = 0.75f, stiffness = 240f, visibilityThreshold = 0.5f)
        }
        returnJob = scope.launch {
            animate(
                initialValue = translationY,
                targetValue = 0f,
                initialVelocity = initialVelocity,
                animationSpec = spec,
            ) { value, _ -> translationY = value.coerceIn(-maxOffset, maxOffset) }
            translationY = 0f
            pull = 0f
        }
    }

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (!touchDown || source != NestedScrollSource.UserInput) return Offset.Zero
        val current = translationY
        if (current == 0f || available.y * current >= 0f) return Offset.Zero

        // Release the visible pull first; any remaining movement goes back to the list.
        val release = sign(available.y) * minOf(abs(available.y), abs(current))
        translationY = current + release
        pull = pullFor(translationY)
        return Offset(0f, release)
    }

    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource,
    ): Offset {
        // Only touch drags pull; flings are caught in onPostFling so the list stops at the edge.
        if (!touchDown || source != NestedScrollSource.UserInput) return Offset.Zero
        val dy = available.y
        if (dy == 0f) return Offset.Zero
        val atEdge = when {
            dy > 0f -> !listState.canScrollBackward
            else -> !listState.canScrollForward
        }
        if (!atEdge) return Offset.Zero

        pull += dy
        translationY = offsetFor(pull)
        return Offset(0f, dy)
    }

    override suspend fun onPreFling(available: Velocity): Velocity {
        val current = translationY
        if (current != 0f) {
            flingActive = false
            if (available.y * current > 0f) {
                // Release while pulled: carry the flick into the spring, don't fling the list.
                settle(initialVelocity = available.y * ReleaseFollowThrough)
                return Velocity(0f, available.y)
            }
            settle()
            return Velocity.Zero
        }
        flingActive = true
        return Velocity.Zero
    }

    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
        if (!flingActive) return Velocity.Zero
        flingActive = false

        // The list stopped because it reached the edge: turn the leftover momentum into stretch.
        val velocity = available.y
        if (abs(velocity) < FlingCatchThreshold) return Velocity.Zero
        val atEdge = if (velocity > 0f) !listState.canScrollBackward else !listState.canScrollForward
        if (!atEdge) return Velocity.Zero

        settle(initialVelocity = velocity * FlingCatchGain, fromFling = true)
        return Velocity(0f, velocity)
    }
}
