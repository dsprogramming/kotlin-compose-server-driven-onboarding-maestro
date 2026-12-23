package io.routeready.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class AppLaunchSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appLaunchesToWelcomeScreen() {
        composeRule.waitUntil(5_000) {
            composeRule
                .onAllNodesWithText("Plan your delivery week")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithText("Plan your delivery week").assertIsDisplayed()
        assertNull("The platform action bar must not cover the screens", composeRule.activity.actionBar)
    }
}
