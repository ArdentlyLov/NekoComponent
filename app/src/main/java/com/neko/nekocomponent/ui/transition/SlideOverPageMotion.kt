package com.neko.nekocomponent.ui.transition

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sqrt

private const val SettleStiffness = 146f
private const val ReleaseVelocityThreshold = 1f // Window widths per second.
private const val ReleasePositionThreshold = 0.5f
private const val MaxDragOffset = 0.999f
private const val PushDurationMillis = 640
private const val PopDurationMillis = 580

private val SettleSpring = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = SettleStiffness,
    visibilityThreshold = 0.0025f,
)
// Taps have no finger velocity: build up speed and ease gently into the other end.
private val NavigationEasing = CubicBezierEasing(0.4f, 0f, 0.30f, 1f)
private val Push = tween<Float>(PushDurationMillis, easing = NavigationEasing)
private val Pop = tween<Float>(PopDurationMillis, easing = NavigationEasing)

/** All layers share one position: 0 is open and 1 is offscreen. */
internal class SlideOverPageMotion(
    private val scope: CoroutineScope,
    initiallyOpen: Boolean,
) {
    var offsetFraction by mutableFloatStateOf(if (initiallyOpen) 0f else 1f)
        private set
    var isDragging = false
        private set
    var isSettlingSwipeExit = false
        private set

    private var animation: Job? = null
    private var animationVelocity = 0f

    fun beginDrag(): Float {
        animation?.cancel()
        animation = null
        animationVelocity = 0f
        isSettlingSwipeExit = false
        isDragging = true
        return offsetFraction
    }

    fun followDrag(offset: Float) {
        if (isDragging) offsetFraction = offset.coerceIn(0f, MaxDragOffset)
    }

    fun releaseDrag(velocity: Float, onBack: () -> Unit) {
        if (!isDragging) return
        val dismiss = when {
            velocity >= ReleaseVelocityThreshold -> true
            velocity <= -ReleaseVelocityThreshold -> false
            else -> offsetFraction >= ReleasePositionThreshold
        }
        if (dismiss) {
            isSettlingSwipeExit = true
            // Keep the route until the page has left so another drag can still catch it.
            settle(1f, velocity) { onBack() }
        } else {
            // As in Eta, give the rebound momentum only when the finger was moving away from rest.
            settle(0f, velocity.coerceAtLeast(0f))
        }
    }

    fun cancelDrag() {
        if (isDragging) settle(0f, velocity = 0f)
    }

    fun animateTo(target: Float, onFinished: () -> Unit = {}) {
        isSettlingSwipeExit = false
        val velocity = animationVelocity
        if (velocity == 0f && abs(target - offsetFraction) >= MaxDragOffset) {
            startAnimation(target, if (target == 0f) Push else Pop, 0f, onFinished)
        } else {
            settle(target, velocity, onFinished)
        }
    }

    private fun settle(target: Float, velocity: Float, onFinished: () -> Unit = {}) {
        // Limit extreme flings so the critically damped spring cannot overshoot the window.
        val speed = sqrt(SettleStiffness)
        val initialVelocity = velocity.coerceIn(-speed * offsetFraction, speed * (1f - offsetFraction))
        startAnimation(target, SettleSpring, initialVelocity, onFinished)
    }

    private fun startAnimation(
        target: Float,
        spec: AnimationSpec<Float>,
        initialVelocity: Float,
        onFinished: () -> Unit,
    ) {
        animation?.cancel()
        animation = null
        isDragging = false
        val start = offsetFraction
        animationVelocity = initialVelocity
        if (start == target && initialVelocity == 0f) {
            isSettlingSwipeExit = false
            onFinished()
            return
        }
        animation = scope.launch {
            animate(start, target, initialVelocity, spec) { value, velocity ->
                offsetFraction = value.coerceIn(0f, 1f)
                animationVelocity = velocity
            }
            offsetFraction = target
            animationVelocity = 0f
            isSettlingSwipeExit = false
            animation = null
            onFinished()
        }
    }
}
