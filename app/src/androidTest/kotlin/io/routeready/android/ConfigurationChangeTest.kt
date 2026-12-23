package io.routeready.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class ConfigurationChangeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun configurationChangeKeepsTheCurrentStepAndAnswers() {
        waitForText("Plan your delivery week")
        composeRule.onNodeWithText("Build my plan").performClick()
        waitForText("Choose your transport")
        composeRule.onNodeWithTag("onboarding.option.0").performClick()
        composeRule.onNodeWithTag("onboarding.primaryAction").performClick()
        waitForTag("onboarding.screen.equipmentReadiness")
        composeRule.onNodeWithTag("onboarding.option.0").performClick()
        composeRule.onNodeWithTag("onboarding.option.1").performClick()
        composeRule.onNodeWithTag("onboarding.option.2").performClick()
        composeRule.onNodeWithTag("onboarding.option.3").performClick()
        composeRule.onNodeWithTag("onboarding.primaryAction").performClick()
        waitForTag("onboarding.screen.serviceArea")

        composeRule.activityRule.scenario.recreate()

        waitForTag("onboarding.screen.serviceArea")
        composeRule.activityRule.scenario.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }
        waitForTag("onboarding.screen.equipmentReadiness")
        composeRule.onNodeWithTag("onboarding.option.0").assertIsOn()
        composeRule.activityRule.scenario.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }
        waitForTag("onboarding.screen.transportMode")
        composeRule.onNodeWithTag("onboarding.option.0").assertIsSelected()
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(text).assertIsDisplayed()
    }

    private fun waitForTag(tag: String) {
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag(tag).assertIsDisplayed()
    }
}
