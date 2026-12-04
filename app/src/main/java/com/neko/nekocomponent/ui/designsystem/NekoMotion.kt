package com.neko.nekocomponent.ui.designsystem

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween

object NekoMotion {
    /** Entry for in-place content such as expandable details. */
    fun <T> contentEnter(): FiniteAnimationSpec<T> =
        tween(durationMillis = 280, easing = FastOutSlowInEasing)

    /** Exit for the same content; shorter than entry. */
    fun <T> contentExit(): FiniteAnimationSpec<T> =
        tween(durationMillis = 180, easing = FastOutLinearInEasing)
}
