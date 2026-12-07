package com.neko.nekocomponent.ui.transition

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import kotlin.math.abs

/** Don't leave a full-window hit target over Settings when swipe back is disabled. */
internal fun Modifier.swipeBack(
    motion: SlideOverPageMotion,
    direction: Float,
    enabled: Boolean,
    onBack: () -> Unit,
): Modifier = if (!enabled) this else pointerInput(motion, direction) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val width = size.width.toFloat()
        if (down.type != PointerType.Touch || width <= 0f) return@awaitEachGesture

        val slop = viewConfiguration.touchSlop
        val velocity = VelocityTracker().apply { addPosition(down.uptimeMillis, down.position) }
        var previousMoveConsumed = false
        val dragOriginX: Float
        val pageAnchor: Float

        // Give child scrollables first refusal. A tap or vertical scroll never pauses the page.
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Final)
            val change = event.changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
            if (!change.pressed || event.changes.any { it.id != down.id && it.pressed }) {
                return@awaitEachGesture
            }

            velocity.addPosition(change.uptimeMillis, change.position)
            if (change.position == change.previousPosition) continue

            val delta = change.position - down.position
            val horizontal = abs(delta.x)
            val vertical = abs(delta.y)
            val towardBack = delta.x * direction
            if (vertical > slop && vertical > horizontal) return@awaitEachGesture
            // The reverse direction can also grab a page that is still exiting from a swipe.
            if (towardBack < -slop && !motion.isSettlingSwipeExit) return@awaitEachGesture
            if (change.isConsumed && previousMoveConsumed) return@awaitEachGesture
            previousMoveConsumed = change.isConsumed
            if (change.isConsumed || horizontal <= slop || horizontal < vertical) continue

            dragOriginX = down.position.x + if (delta.x > 0f) slop else -slop
            pageAnchor = motion.beginDrag()
            motion.followDrag(pageAnchor + (change.position.x - dragOriginX) * direction / width)
            change.consume()
            break
        }

        try {
            // Once claimed, consume before child scrollables and follow the finger 1:1.
            while (motion.isDragging) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (!motion.isDragging) break
                val change = event.changes.firstOrNull { it.id == down.id }
                if (change == null || event.changes.any { it.id != down.id && it.pressed }) {
                    event.changes.forEach { it.consume() }
                    break
                }

                velocity.addPosition(change.uptimeMillis, change.position)
                if (!change.pressed) {
                    val cancelled = change.isConsumed // Platform cancellation is a consumed up.
                    change.consume()
                    if (!cancelled) {
                        motion.releaseDrag(velocity.calculateVelocity().x * direction / width, onBack)
                    }
                    break
                }

                motion.followDrag(pageAnchor + (change.position.x - dragOriginX) * direction / width)
                change.consume()
            }
        } finally {
            motion.cancelDrag()
        }
    }
}
