package io.routeready.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.routeready.designsystem.artwork.Icon
import io.routeready.designsystem.artwork.Illustration
import io.routeready.designsystem.component.FormField
import io.routeready.designsystem.component.PrimaryButton
import io.routeready.designsystem.component.SceneSubject
import io.routeready.designsystem.component.SecondaryButton
import io.routeready.designsystem.component.SelectionCard
import io.routeready.designsystem.theme.Spacing
import io.routeready.feature.onboarding.scaffold.ColumnPicture
import io.routeready.feature.onboarding.scaffold.OnboardingScaffold
import io.routeready.feature.onboarding.scaffold.Placement
import io.routeready.feature.onboarding.scaffold.ScreenPicture
import kotlinx.coroutines.awaitCancellation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OnboardingScaffoldTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val phone = DpSize(390.dp, 844.dp)

    /** One window for each arrangement, and back to the first. */
    private val windows =
        listOf(DpSize(375.dp, 667.dp), DpSize(951.dp, 669.dp), DpSize(834.dp, 1210.dp), phone)

    @Test
    fun resizingKeepsTheTextAndItsFocus() {
        var size by mutableStateOf(phone)
        composeRule.setContent {
            WithoutKeyboard(DeviceConfigurationOverride.ForcedSize(size)) {
                // Kept in the composition alone, so it is lost if a new arrangement builds the content again.
                OnboardingScaffold(
                    screenTag = "title",
                    title = "Set your weekly availability",
                    subtitle = "Use the time you expect to be active.",
                    picture =
                        ScreenPicture(
                            SceneSubject.Clock,
                            ColumnPicture.Drawn(Illustration.AVAILABILITY, Placement.IN_FREE_SPACE),
                        ),
                    onBack = {},
                    buttons = { PrimaryButton("Continue", onClick = {}, Modifier.testTag("primary")) },
                ) {
                    var hours by remember { mutableStateOf("") }
                    FormField("Hours per week", Icon.CLOCK, "For example, 20", hours, { hours = it })
                }
            }
        }
        composeRule.onNode(hasSetTextAction()).performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("24")

        for (window in windows) {
            composeRule.runOnIdle { size = window }

            composeRule.onNode(hasSetTextAction()).assertTextContains("24").assertIsFocused()
            composeRule.onNodeWithTag("title").assertIsDisplayed()
        }
    }

    /**
     * Keeps the on-screen keyboard away, while the field still takes focus and text.
     *
     * The keyboard comes at its own time, on a slow machine between two lines of a test, and then the screen scrolls the title away to keep the field visible.
     * Waiting for Compose to be idle does not wait for the keyboard.
     */
    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    private fun WithoutKeyboard(
        window: DeviceConfigurationOverride,
        content: @Composable () -> Unit,
    ) = InterceptPlatformTextInput(interceptor = { _, _ -> awaitCancellation() }) {
        DeviceConfigurationOverride(window, content)
    }

    @Test
    fun aLongListScrollsUnderButtonsThatStayInPlace() {
        composeRule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(phone)) { ListScreen(options = 12) }
        }
        val before = composeRule.onNodeWithTag("primary").getUnclippedBoundsInRoot()

        composeRule.onNodeWithText("Option 12").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("primary").assertIsDisplayed()
        assertEquals(before, composeRule.onNodeWithTag("primary").getUnclippedBoundsInRoot())
    }

    @Test
    fun everyWindowPlacesItsPartsOnceWithoutAJump() {
        for (window in windows) assertPlacedOnce(window)
    }

    private var size by mutableStateOf(phone)
    private var isContentSet = false

    private fun assertPlacedOnce(window: DpSize) {
        size = window
        positions.clear()
        if (!isContentSet) {
            isContentSet = true
            composeRule.setContent {
                DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(size)) { ListScreen(options = 3) }
            }
        }
        composeRule.waitForIdle()

        assertTrue("$window placed nothing", positions.isNotEmpty())
        positions.forEach { (part, places) -> assertEquals("$part in $window moved: $places", 1, places.size) }
    }

    private val positions = mutableMapOf<String, MutableSet<Any>>()

    private fun Modifier.recordPlace(part: String) =
        testTag(part).onGloballyPositioned { positions.getOrPut(part) { mutableSetOf() }.add(it.positionInRoot()) }

    @Composable
    private fun ListScreen(options: Int) =
        OnboardingScaffold(
            screenTag = "title",
            title = "Check your equipment",
            subtitle = "Confirm the essentials.",
            picture = ScreenPicture(SceneSubject.Parcel(listOf(Icon.BAG)), ColumnPicture.SceneBehindTitle),
            onBack = {},
            buttons = {
                PrimaryButton("Continue", onClick = {}, Modifier.recordPlace("primary"))
                SecondaryButton("Change transport", onClick = {}, Modifier.recordPlace("secondary"))
            },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.betweenCards)) {
                repeat(options) { index ->
                    SelectionCard("Option ${index + 1}", Icon.BAG, selected = false, onClick = {}, Modifier.recordPlace("option $index"))
                }
            }
        }
}
