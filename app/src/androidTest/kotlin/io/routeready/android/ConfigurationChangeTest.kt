package io.routeready.android

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test

class ConfigurationChangeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun configurationChangeKeepsTheCurrentStepAndAnswers() {
        openServiceArea()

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

    @Test
    fun turningTheDeviceKeepsTheStepTheTextAndTheFocus() {
        openServiceArea()
        composeRule.onNodeWithTag("onboarding.option.0").performClick()
        composeRule.onNodeWithTag("onboarding.primaryAction").performClick()
        waitForTag("onboarding.screen.weeklyHours")
        composeRule.onNode(hasSetTextAction()).performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("24")
        composeRule.onNode(hasSetTextAction()).assertTextContains("24")
        val before = composeRule.activity

        composeRule.runOnUiThread { before.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
        composeRule.waitUntil(10_000) {
            composeRule.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        }

        composeRule
            .onNode(hasSetTextAction())
            .assertTextContains("24")
            .assertIsFocused()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding.screen.weeklyHours").assertExists()
        assertSame(before, composeRule.activity)
    }

    private fun openServiceArea() {
        waitForText("Plan your delivery week")
        composeRule.onNodeWithText("Build my plan").performClick()
        waitForText("Choose your transport")
        composeRule.onNodeWithTag("onboarding.option.0").performClick()
        composeRule.onNodeWithTag("onboarding.primaryAction").performClick()
        waitForTag("onboarding.screen.equipmentReadiness")
        // On a low screen the last item starts below the visible part.
        for (item in 0..3) {
            composeRule.onNodeWithTag("onboarding.option.$item").performScrollTo().performClick()
        }
        composeRule.onNodeWithTag("onboarding.primaryAction").performClick()
        waitForTag("onboarding.screen.serviceArea")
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
        composeRule.onNodeWithTag(tag).scrollToIfPossible().assertIsDisplayed()
    }

    /** A step keeps its scroll position, so on a low screen its title may be above the visible part; on a wide screen the title does not scroll. */
    private fun SemanticsNodeInteraction.scrollToIfPossible(): SemanticsNodeInteraction {
        val scrolls = generateSequence(fetchSemanticsNode().parent) { it.parent }.any { SemanticsActions.ScrollBy in it.config }
        return if (scrolls) performScrollTo() else this
    }
}
