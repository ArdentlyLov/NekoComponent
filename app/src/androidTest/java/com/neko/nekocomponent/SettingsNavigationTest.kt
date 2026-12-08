package com.neko.nekocomponent

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.down
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.moveTo
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.up
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun aboutKeepsFloatingNavigationAndToolbarBackReturnsToSettings() {
        openAbout()

        composeRule.onNodeWithContentDescription("返回").performClick()

        assertSettingsDisplayed()
    }

    @Test
    fun tappingFloatingHomeFromAboutSwitchesTabs() {
        val home = homeTab()
        val viewport = composeRule.onNode(hasScrollAction()).fetchSemanticsNode().boundsInRoot
        val homeBounds = home.fetchSemanticsNode().boundsInRoot
        assertTrue("The settings list extends behind the floating bar", viewport.bottom > homeBounds.bottom)

        val tap = scrollAboutAboveFloatingNav()
        composeRule.onRoot().performTouchInput { click(tap) }
        assertAboutDisplayed()
        assertEquals(homeBounds, home.fetchSemanticsNode().boundsInRoot)

        home.performTouchInput { click() }.assertIsSelected()
        composeRule.onNodeWithText(text(R.string.design_card_title)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.about_software_info)).assertDoesNotExist()
    }

    @Test
    fun switchingTabsKeepsTheFloatingBarInPlaceAndRestoresAbout() {
        openAbout()
        val home = homeTab()
        val homeBounds = home.fetchSemanticsNode().boundsInRoot
        for (label in listOf(R.string.nav_favorites, R.string.nav_profile)) {
            tab(label).performTouchInput { click() }.assertIsSelected()
            val placeholder = composeRule.activity.getString(R.string.placeholder_page, text(label))
            composeRule.onNodeWithText(placeholder).assertIsDisplayed()
            assertEquals(homeBounds, home.fetchSemanticsNode().boundsInRoot)
        }

        tab(R.string.nav_setting).performTouchInput { click() }.assertIsSelected()
        assertAboutDisplayed()
        assertEquals(homeBounds, home.fetchSemanticsNode().boundsInRoot)

        pressBack()
        assertSettingsDisplayed()
    }

    @Test
    fun activityRecreationRestoresAboutAndSystemBackReturnsToSettings() {
        openAbout()

        composeRule.activityRule.scenario.recreate()
        assertAboutDisplayed()

        pressBack()

        assertSettingsDisplayed()
    }

    @Test
    fun tappingIntoAndOutOfAboutStartsGentlyAndFinishesTheSlide() {
        val about = composeRule.onNodeWithText(text(R.string.setting_about))
        about.performScrollTo()
        val width = composeRule.onRoot().fetchSemanticsNode().size.width
        val home = homeTab()
        val homeBounds = home.fetchSemanticsNode().boundsInRoot
        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.mainClock.advanceTimeBy(400)
            // A preloaded page must not be visible or take over Settings semantics.
            assertSettingsDisplayed()

            about.performClick()
            composeRule.mainClock.advanceTimeBy(144)
            val earlyOpening = aboutBackButtonX()
            composeRule.mainClock.advanceTimeBy(192)
            val midOpening = aboutBackButtonX()
            home.assertIsDisplayed()
            assertEquals(homeBounds, home.fetchSemanticsNode().boundsInRoot)
            composeRule.mainClock.advanceTimeBy(192)
            val lateOpening = aboutBackButtonX()
            composeRule.mainClock.advanceTimeBy(192)
            val open = aboutBackButtonX()
            assertTrue(earlyOpening - open in width * 0.70f..<width.toFloat())
            assertTrue(earlyOpening > midOpening && midOpening > lateOpening)
            assertTrue(lateOpening > open + 1f)
            assertAboutDisplayed()

            composeRule.onNodeWithContentDescription("返回").performClick()
            composeRule.mainClock.advanceTimeBy(144)
            val earlyClosing = aboutBackButtonX() - open
            assertTrue(earlyClosing in 1f..(width * 0.40f))
            composeRule.mainClock.advanceTimeBy(336)
            val lateClosing = aboutBackButtonX() - open
            assertTrue(lateClosing in (width * 0.85f)..<width.toFloat())
            composeRule.mainClock.advanceTimeBy(176)
            assertSettingsDisplayed()
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
    }

    @Test
    fun touchingAboutNearTheEndOfToolbarReturnReopensIt() {
        val tap = scrollAboutAboveFloatingNav()
        val window = composeRule.onRoot()
        val width = window.fetchSemanticsNode().size.width
        openAbout()
        val open = aboutBackButtonX()

        composeRule.mainClock.autoAdvance = false
        try {
            composeRule.onNodeWithContentDescription("返回").performClick()
            composeRule.mainClock.advanceTimeBy(528)
            val exitDistance = aboutBackButtonX() - open
            assertTrue(
                "Nearly all of Settings should be visible: $exitDistance of $width px",
                exitDistance >= width * 0.95f,
            )

            // Use a real pointer event on the revealed row, not its semantics click action.
            window.performTouchInput { click(tap) }
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
        assertAboutDisplayed()
    }

    @Test
    fun touchingAboutImmediatelyAfterSwipeReturnReopensIt() {
        val tap = scrollAboutAboveFloatingNav()
        val settingsRows = composeRule.onAllNodes(
            hasText(text(R.string.setting_about)) and hasClickAction(),
        )
        val window = composeRule.onRoot()
        openAbout()

        val clock = composeRule.mainClock
        clock.autoAdvance = false
        try {
            window.performTouchInput {
                swipe(
                    start = Offset(width * 0.12f, centerY),
                    end = Offset(width * 0.75f, centerY),
                    durationMillis = 240,
                )
            }
            val deadline = clock.currentTime + 1_000
            while (settingsRows.fetchSemanticsNodes().isEmpty() && clock.currentTime < deadline) {
                clock.advanceTimeByFrame()
            }
            assertSettingsDisplayed()
            // Tap on the first Settings frame, with no idle advance after the return.
            window.performTouchInput { click(tap) }
        } finally {
            clock.autoAdvance = true
        }
        assertAboutDisplayed()
    }

    @Test
    fun systemBackCanCancelAboutBeforeItSlidesIn() {
        val about = composeRule.onNodeWithText(text(R.string.setting_about))
        about.performScrollTo()

        composeRule.mainClock.autoAdvance = false
        try {
            about.performClick()
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.runOnUiThread {
                composeRule.activity.onBackPressedDispatcher.onBackPressed()
            }
            composeRule.mainClock.advanceTimeBy(96)
            assertSettingsDisplayed()
        } finally {
            composeRule.mainClock.autoAdvance = true
        }

        openAbout()
    }

    @Test
    fun longDragMovesAboutBeforeReleaseThenReturnsToSettings() {
        openAbout()
        val start = aboutBackButtonX()
        val window = composeRule.onRoot()
        window.performTouchInput {
            down(Offset(width * 0.12f, centerY))
            moveTo(Offset(width * 0.70f, centerY), delayMillis = 180)
        }
        assertTrue(aboutBackButtonX() > start)

        window.performTouchInput {
            advanceEventTime(120)
            up()
        }
        assertSettingsDisplayed()
    }

    @Test
    fun slowSwipeBelowHalfTheWidthKeepsAboutOpen() {
        openAbout()

        composeRule.onRoot().performTouchInput {
            down(Offset(width * 0.12f, centerY))
            moveTo(Offset(width * 0.57f, centerY), delayMillis = 400)
            advanceEventTime(120)
            up()
        }

        assertAboutDisplayed()
    }

    @Test
    fun draggingBackToTheLeftAndReleasingBelowThresholdKeepsAboutOpen() {
        openAbout()
        val start = aboutBackButtonX()
        val window = composeRule.onRoot()
        window.performTouchInput {
            down(Offset(width * 0.12f, centerY))
            moveTo(Offset(width * 0.57f, centerY), delayMillis = 180)
        }
        val afterRightDrag = aboutBackButtonX()

        window.performTouchInput {
            moveTo(Offset(width * 0.37f, centerY), delayMillis = 180)
        }
        val afterLeftDrag = aboutBackButtonX()
        assertTrue(afterLeftDrag > start)
        // Once past touch slop, the page travels the same distance as the finger.
        assertEquals(
            window.fetchSemanticsNode().size.width * 0.20f,
            afterRightDrag - afterLeftDrag,
            2f,
        )

        window.performTouchInput {
            advanceEventTime(120)
            up()
        }
        assertAboutDisplayed()
        assertEquals(start, aboutBackButtonX(), 1f)
    }

    @Test
    fun aQuickReverseFlickCancelsEvenWhenMoreThanHalfwayOpen() {
        openAbout()
        val start = aboutBackButtonX()
        val window = composeRule.onRoot()
        window.performTouchInput {
            down(Offset(width * 0.12f, centerY))
            moveTo(Offset(width * 0.90f, centerY), delayMillis = 300)
            for (step in 1..6) {
                val x = width * (0.90f - 0.17f * step / 6f)
                moveTo(Offset(x, centerY), delayMillis = 12)
            }
        }
        assertTrue(aboutBackButtonX() - start > window.fetchSemanticsNode().size.width * 0.5f)

        window.performTouchInput { up() }

        assertAboutDisplayed()
    }

    @Test
    fun aFasterSwipeCarriesMoreMomentumIntoTheExit() {
        val slow = aboutExitDistanceAfterRelease(moveIntervalMillis = 24)
        val fast = aboutExitDistanceAfterRelease(moveIntervalMillis = 4)

        assertTrue("Fast swipe moved ${fast}px vs slow swipe ${slow}px", fast > slow + 1f)
    }

    @Test
    fun horizontalDragDuringReboundGrabsAboutButTouchingAloneDoesNot() {
        openAbout()
        val start = aboutBackButtonX()
        val window = composeRule.onRoot()
        composeRule.mainClock.autoAdvance = false
        try {
            window.performTouchInput {
                down(Offset(width * 0.12f, centerY))
                moveTo(Offset(width * 0.41f, centerY), delayMillis = 180)
            }
            val dragged = aboutBackButtonX()
            window.performTouchInput {
                advanceEventTime(120)
                up()
            }
            composeRule.mainClock.advanceTimeBy(64)
            val midRebound = aboutBackButtonX()
            assertTrue(midRebound > start && midRebound < dragged)

            window.performTouchInput { down(Offset(width * 0.40f, centerY)) }
            composeRule.mainClock.advanceTimeBy(64)
            val afterTouch = aboutBackButtonX()
            assertTrue(afterTouch < midRebound)

            window.performTouchInput { moveTo(Offset(width * 0.49f, centerY)) }
            val afterGrab = aboutBackButtonX()
            assertTrue(afterGrab > afterTouch)
            composeRule.mainClock.advanceTimeBy(700)
            assertEquals(afterGrab, aboutBackButtonX(), 1f)

            window.performTouchInput {
                moveTo(Offset(width * 0.97f, centerY), delayMillis = 180)
                advanceEventTime(120)
                up()
            }
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
        assertSettingsDisplayed()
    }

    @Test
    fun catchingAboutDuringSwipeExitCanCancelTheReturn() {
        openAbout()
        val start = aboutBackButtonX()
        val window = composeRule.onRoot()
        composeRule.mainClock.autoAdvance = false
        try {
            window.performTouchInput {
                down(Offset(width * 0.12f, centerY))
                moveTo(Offset(width * 0.73f, centerY), delayMillis = 180)
            }
            val dragged = aboutBackButtonX()
            window.performTouchInput {
                advanceEventTime(120)
                up()
            }
            composeRule.mainClock.advanceTimeBy(80)
            val midExit = aboutBackButtonX()
            assertTrue(midExit > dragged)

            window.performTouchInput {
                down(Offset(width * 0.82f, centerY))
                moveTo(Offset(width * 0.74f, centerY))
            }
            val afterGrab = aboutBackButtonX()
            assertTrue(afterGrab < midExit)
            composeRule.mainClock.advanceTimeBy(700)
            assertEquals(afterGrab, aboutBackButtonX(), 1f)

            window.performTouchInput {
                moveTo(Offset(width * 0.22f, centerY), delayMillis = 180)
                advanceEventTime(120)
                up()
            }
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
        assertAboutDisplayed()
        assertEquals(start, aboutBackButtonX(), 1f)
    }

    @Test
    fun verticalScrollDoesNotSlideAboutToTheRight() {
        openAbout()
        val start = aboutBackButtonX()

        composeRule.onRoot().performTouchInput { swipeUp() }

        composeRule.onNodeWithContentDescription("返回").assertIsDisplayed()
        assertEquals(start, aboutBackButtonX(), 1f)
    }

    @Test
    fun openingAboutCanBeInterruptedFromTheExposedSide() {
        val about = composeRule.onNodeWithText(text(R.string.setting_about))
        about.performScrollTo()
        val window = composeRule.onRoot()
        composeRule.mainClock.autoAdvance = false
        try {
            about.performClick()
            composeRule.mainClock.advanceTimeBy(272)
            val midOpening = aboutBackButtonX()
            val windowWidth = window.fetchSemanticsNode().size.width
            val touchX = windowWidth * 0.24f
            assertTrue("Touch at ${touchX}px should start left of About at ${midOpening}px", midOpening > touchX)

            // The exposed area is wide here; stay away from Android's system Back gesture.
            window.performTouchInput {
                down(Offset(touchX, centerY))
                moveTo(Offset(width * 0.30f, centerY))
                moveTo(Offset(width * 0.34f, centerY))
            }
            // Injecting moves also advances the test clock, so compare positions only after claim.
            val afterGrab = aboutBackButtonX()
            assertTrue("Allow room for the next 11% drag", afterGrab < windowWidth * 0.89f)
            composeRule.mainClock.advanceTimeBy(700)
            assertEquals(afterGrab, aboutBackButtonX(), 1f)

            window.performTouchInput { moveTo(Offset(width * 0.45f, centerY)) }
            assertEquals(windowWidth * 0.11f, aboutBackButtonX() - afterGrab, 2f)

            window.performTouchInput {
                moveTo(Offset(width * 0.88f, centerY), delayMillis = 180)
                advanceEventTime(120)
                up()
            }
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
        assertSettingsDisplayed()
    }

    @Test
    fun aQuickShortSwipeAlsoReturnsFromDataStorage() {
        composeRule.onNodeWithText(text(R.string.setting_storage))
            .performScrollTo()
            .performClick()
        val usage = composeRule.onNodeWithText(text(R.string.data_storage_usage_example))
        usage.assertIsDisplayed()

        composeRule.onRoot().performTouchInput {
            swipe(
                start = Offset(width * 0.16f, centerY),
                end = Offset(width * 0.41f, centerY),
                durationMillis = 200,
            )
        }
        usage.assertDoesNotExist()
        composeRule.onNodeWithText(text(R.string.nav_home)).assertIsDisplayed()
    }

    private fun aboutExitDistanceAfterRelease(moveIntervalMillis: Long): Float {
        openAbout()
        val window = composeRule.onRoot()
        composeRule.mainClock.autoAdvance = false
        val distance = try {
            window.performTouchInput {
                down(Offset(width * 0.12f, centerY))
                for (step in 1..16) {
                    val x = width * (0.12f + 0.58f * step / 16f)
                    moveTo(Offset(x, centerY), delayMillis = moveIntervalMillis)
                }
            }
            val beforeRelease = aboutBackButtonX()
            window.performTouchInput { up() }
            composeRule.mainClock.advanceTimeBy(64)
            aboutBackButtonX() - beforeRelease
        } finally {
            composeRule.mainClock.autoAdvance = true
        }
        assertSettingsDisplayed()
        return distance
    }

    private fun aboutBackButtonX(): Float =
        composeRule.onNodeWithContentDescription("返回").fetchSemanticsNode().positionInRoot.x

    private fun openAbout() {
        composeRule.onNodeWithText(text(R.string.setting_about))
            .performScrollTo()
            .performClick()
        assertAboutDisplayed()
    }

    private fun scrollAboutAboveFloatingNav(): Offset {
        val about = composeRule.onNodeWithText(text(R.string.setting_about)).performScrollTo()
        val navTop = homeTab().fetchSemanticsNode().boundsInRoot.top
        val overlap = about.fetchSemanticsNode().boundsInRoot.bottom - navTop
        if (overlap >= 0f) {
            composeRule.onNode(hasScrollAction())
                .performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, overlap + 1f) }
        }
        val bounds = about.fetchSemanticsNode().boundsInRoot
        assertTrue("The last Settings row can scroll above the floating bar", bounds.bottom < navTop)
        return bounds.center
    }

    private fun homeTab() = tab(R.string.nav_home)

    private fun tab(label: Int) =
        composeRule.onNode(hasText(text(label)) and hasClickAction())

    private fun assertAboutDisplayed() {
        composeRule.onNodeWithText(text(R.string.about_software_info)).assertIsDisplayed()
        homeTab().assertIsDisplayed()
    }

    private fun assertSettingsDisplayed() {
        composeRule.onNodeWithText(text(R.string.nav_home)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.setting_about)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.about_software_info)).assertDoesNotExist()
    }

    private fun text(id: Int): String = composeRule.activity.getString(id)
}
