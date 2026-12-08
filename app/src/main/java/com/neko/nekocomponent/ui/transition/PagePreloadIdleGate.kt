package com.neko.nekocomponent.ui.transition

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first

private const val PreloadQuietMillis = 900L

/** Main-thread only. Observe input without consuming it or invalidating composition per scroll. */
internal class PagePreloadIdleGate : NestedScrollConnection {
    private val pointerDown = MutableStateFlow(false)
    private var inputVersion = 0

    suspend fun awaitIdle() {
        while (true) {
            pointerDown.first { !it }
            val version = inputVersion
            delay(PreloadQuietMillis)
            if (pointerDown.value || version != inputVersion) continue
            // Recheck at the frame boundary before scheduling an optional page mount.
            withFrameNanos {}
            if (!pointerDown.value && version == inputVersion) return
        }
    }

    fun setPointerDown(pressed: Boolean) {
        inputVersion++
        pointerDown.value = pressed
    }

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        // Includes fling and wheel input. Edge pulls are also covered by the touch observer.
        if (available != Offset.Zero) inputVersion++
        return Offset.Zero
    }
}

internal fun Modifier.observePagePreloadInput(gate: PagePreloadIdleGate): Modifier =
    nestedScroll(gate).pointerInput(gate) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            gate.setPointerDown(true)
            try {
                do {
                    val event = awaitPointerEvent(PointerEventPass.Final)
                } while (event.changes.any { it.pressed })
            } finally {
                gate.setPointerDown(false)
            }
        }
    }
