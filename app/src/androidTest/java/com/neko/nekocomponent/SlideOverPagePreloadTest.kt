package com.neko.nekocomponent

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.down
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.up
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.neko.nekocomponent.ui.theme.NekoComponentTheme
import com.neko.nekocomponent.ui.transition.SlideOverPageTransition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SlideOverPagePreloadTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun aHeldTouchDefersPreloadUntilTheRootIsQuiet() = withManualClock {
        var mounted = false
        setPages { mounted = true }
        composeRule.mainClock.advanceTimeByFrame()
        val root = composeRule.onNodeWithTag("root")

        root.performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(2000)
        composeRule.runOnIdle { assertFalse(mounted) }

        root.performTouchInput { up() }
        composeRule.mainClock.advanceTimeBy(400)
        composeRule.runOnIdle { assertFalse(mounted) }

        composeRule.mainClock.advanceTimeBy(1200)
        composeRule.runOnIdle { assertTrue(mounted) }
        root.assertIsDisplayed()
        composeRule.onNodeWithTag("detail").assertDoesNotExist()
    }

    @Test
    fun scrollingWithoutAPressedPointerAlsoDefersPreload() = withManualClock {
        var mounted = false
        val dispatcher = NestedScrollDispatcher()
        val connection = object : NestedScrollConnection {}
        setPages(rootModifier = Modifier.nestedScroll(connection, dispatcher)) { mounted = true }
        repeat(4) {
            composeRule.mainClock.advanceTimeBy(400)
            composeRule.runOnIdle {
                val consumed = dispatcher.dispatchPreScroll(Offset(0f, 10f), NestedScrollSource.SideEffect)
                assertEquals(Offset.Zero, consumed)
                assertFalse(mounted)
            }
        }

        composeRule.mainClock.advanceTimeBy(1800)
        composeRule.runOnIdle { assertTrue(mounted) }
    }

    @Test
    fun openingBeforeTheIdleWindowDoesNotWaitForOptionalPreload() = withManualClock {
        var mounted = false
        setPages { mounted = true }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.runOnIdle { assertFalse(mounted) }

        composeRule.onNodeWithTag("open").performTouchInput { click() }
        composeRule.mainClock.advanceTimeBy(800)
        composeRule.onNodeWithTag("detail").assertIsDisplayed()
        composeRule.runOnIdle { assertTrue(mounted) }
    }

    private fun setPages(rootModifier: Modifier = Modifier, onDetailMounted: () -> Unit) {
        composeRule.setContent {
            var detail by remember { mutableStateOf<String?>(null) }
            NekoComponentTheme(dynamicColor = false) {
                SlideOverPageTransition(
                    detail = detail,
                    preload = "page",
                    onSwipeBack = { detail = null },
                    rootContent = {
                        Box(rootModifier.fillMaxSize().testTag("root")) {
                            Text("Open", Modifier.testTag("open").clickable { detail = "page" })
                        }
                    },
                ) {
                    SideEffect(onDetailMounted)
                    Box(Modifier.fillMaxSize().testTag("detail"))
                }
            }
        }
    }

    private fun withManualClock(test: () -> Unit) {
        composeRule.mainClock.autoAdvance = false
        try {
            test()
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
    }
}
