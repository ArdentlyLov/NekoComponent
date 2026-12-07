package com.neko.nekocomponent

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsSubpagesTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun lyricsPreviewResetsAfterReturningToSettings() {
        openSettingsPage(R.string.setting_lyrics)
        composeRule.onNodeWithText(text(R.string.lyrics_preview_current)).assertIsDisplayed()

        val centered = composeRule.onNodeWithText(text(R.string.lyrics_align_center))
        centered.performScrollTo().assertIsSelected()
        composeRule.onNodeWithText(text(R.string.lyrics_align_start))
            .performScrollTo()
            .performClick()
            .assertIsSelected()
        centered.assertIsNotSelected()

        composeRule.onNodeWithContentDescription("返回").performClick()
        assertSettingsDisplayed(R.string.setting_lyrics, R.string.lyrics_preview)

        openSettingsPage(R.string.setting_lyrics)
        centered.assertIsSelected()
    }

    @Test
    fun interfaceShowsThemeChoicesAndSystemBackReturnsToSettings() {
        openSettingsPage(R.string.setting_interface)
        composeRule.onNodeWithText(text(R.string.user_interface_sample_song)).assertIsDisplayed()
        val followSystem = composeRule.onNodeWithText(text(R.string.user_interface_theme_system))
        followSystem.performScrollTo().assertIsSelected()
        composeRule.onNodeWithText(text(R.string.user_interface_theme_dark))
            .performScrollTo()
            .performClick()
            .assertIsSelected()
        followSystem.assertIsNotSelected()

        pressBack()
        assertSettingsDisplayed(R.string.setting_interface, R.string.user_interface_preview)
    }

    @Test
    fun playbackQualityChoicesAreIndependentAndSwipeReturnsToSettings() {
        openSettingsPage(R.string.setting_audio_quality)
        composeRule.onNodeWithText(text(R.string.audio_quality_wifi)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.audio_quality_mobile))
            .performScrollTo()
            .assertIsDisplayed()

        // The same options appear in Wi-Fi and mobile groups, in that order.
        val highQuality = composeRule.onAllNodesWithText(text(R.string.audio_quality_high))
        highQuality[0].assertIsSelected()
        highQuality[1].assertIsNotSelected()
        composeRule.onAllNodesWithText(text(R.string.audio_quality_lossless))[1]
            .performScrollTo()
            .performClick()
            .assertIsSelected()
        highQuality[0].assertIsSelected()

        composeRule.onRoot().performTouchInput {
            swipe(
                start = Offset(width * 0.16f, centerY),
                end = Offset(width * 0.83f, centerY),
                durationMillis = 300,
            )
        }
        assertSettingsDisplayed(R.string.setting_audio_quality, R.string.audio_quality_wifi)
    }

    private fun openSettingsPage(entry: Int) {
        composeRule.onNodeWithText(text(entry)).performScrollTo().performClick()
        composeRule.onNodeWithText(text(R.string.nav_home)).assertDoesNotExist()
    }

    private fun assertSettingsDisplayed(entry: Int, detail: Int) {
        composeRule.onNodeWithText(text(R.string.nav_home)).assertIsDisplayed()
        composeRule.onNodeWithText(text(entry)).assertIsDisplayed()
        composeRule.onNodeWithText(text(detail)).assertDoesNotExist()
    }

    private fun text(id: Int): String = composeRule.activity.getString(id)
}
