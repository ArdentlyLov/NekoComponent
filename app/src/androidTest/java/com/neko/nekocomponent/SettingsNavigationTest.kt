package com.neko.nekocomponent

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun aboutHidesMainScaffoldAndToolbarBackReturnsToSettings() {
        openAbout()

        composeRule.onNodeWithContentDescription("返回").performClick()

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

    private fun openAbout() {
        composeRule.onNodeWithText(text(R.string.setting_about))
            .performScrollTo()
            .performClick()
        assertAboutDisplayed()
    }

    private fun assertAboutDisplayed() {
        composeRule.onNodeWithText(text(R.string.about_software_info)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.nav_home)).assertDoesNotExist()
    }

    private fun assertSettingsDisplayed() {
        composeRule.onNodeWithText(text(R.string.nav_home)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.setting_about)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.about_software_info)).assertDoesNotExist()
    }

    private fun text(id: Int): String = composeRule.activity.getString(id)
}
