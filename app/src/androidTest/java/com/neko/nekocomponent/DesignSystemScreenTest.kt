package com.neko.nekocomponent

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DesignSystemScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun detailsAreHiddenUntilExpandedAndDisappearAfterCollapse() {
        openHome()
        val details = composeRule.onNodeWithText(text(R.string.design_card_details))
        details.assertDoesNotExist()

        composeRule.onNodeWithText(text(R.string.design_show_details)).performClick()
        details.assertIsDisplayed()

        composeRule.onNodeWithText(text(R.string.design_hide_details)).performClick()
        details.assertDoesNotExist()
    }

    @Test
    fun designSystemScreenAppearsOnHome() {
        val cardTitle = composeRule.onNodeWithText(text(R.string.design_card_title))
        cardTitle.assertDoesNotExist()

        openHome()
        cardTitle.assertIsDisplayed()

        composeRule.onNodeWithText(text(R.string.nav_favorites)).performClick()
        cardTitle.assertDoesNotExist()

        openHome()
        cardTitle.assertIsDisplayed()
    }

    private fun openHome() {
        composeRule.onNodeWithText(text(R.string.nav_home)).performClick()
    }

    private fun text(id: Int): String = composeRule.activity.getString(id)
}
