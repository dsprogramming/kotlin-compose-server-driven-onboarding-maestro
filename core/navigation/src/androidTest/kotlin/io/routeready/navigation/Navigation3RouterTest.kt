package io.routeready.navigation

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class Navigation3RouterTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `the Navigation 3 router pushes, reports the top index, and pops on system Back`() {
        val router = Navigation3Router()
        val reported = mutableListOf<Int>()
        router.onTopScreenChanged = { reported.add(it) }
        router.setRoot(
            NavigationScreen {
                Text("root")
            },
        )
        composeRule.setContent {
            router.Host()
        }
        composeRule.onNodeWithText("root").assertIsDisplayed()

        composeRule.runOnIdle {
            router.push(
                NavigationScreen {
                    Text("next")
                },
            )
        }
        composeRule.onNodeWithText("next").assertIsDisplayed()

        composeRule.runOnIdle {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }

        composeRule.onNodeWithText("root").assertIsDisplayed()
        assertEquals(listOf(0, 1, 0), reported)
    }
}
