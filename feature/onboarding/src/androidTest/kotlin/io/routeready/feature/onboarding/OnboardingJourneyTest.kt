package io.routeready.feature.onboarding

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DarkMode
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import io.routeready.domain.LoadOnboardingUseCase
import io.routeready.domain.OnboardingSession
import io.routeready.navigation.Navigation3Router
import io.routeready.testtags.OnboardingTestTags
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Locale

class OnboardingJourneyTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun enableAccessibilityChecks() {
        composeRule.enableAccessibilityChecks()
    }

    @Test
    fun theBundledFlowReachesCompletionAndPlanAnotherWeekStartsOver() {
        val router = Navigation3Router()
        val factory = OnboardingStepFactory(OnboardingDependencies(Locale.US))
        val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())
        var finished: OnboardingSession? = null
        val coordinator =
            OnboardingCoordinator(
                router = router,
                loadOnboarding = LoadOnboardingUseCase(StaticDefinitionProvider(uiJourneyDefinition())),
                makeLoadingScreen = factory::makeLoadingScreen,
                makeScreen = factory::makeScreen,
                makeCompletionScreen = factory::makeCompletionScreen,
                onFinish = { finished = it },
                scope = scope,
            )
        composeRule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.DarkMode(true)) {
                router.Host(Modifier.fillMaxSize())
            }
        }

        composeRule.runOnIdle { coordinator.start() }
        waitForScreen(OnboardingTestTags.SCREEN_WELCOME)
        clickPrimary()

        waitForScreen(OnboardingTestTags.SCREEN_TRANSPORT_MODE)
        composeRule.onNodeWithTag(OnboardingTestTags.option(0)).performClick()
        clickPrimary()

        waitForScreen(OnboardingTestTags.SCREEN_EQUIPMENT_READINESS)
        composeRule.onNodeWithTag(OnboardingTestTags.option(0)).performClick()
        composeRule.onNodeWithTag(OnboardingTestTags.option(1)).performClick()
        clickPrimary()

        waitForScreen(OnboardingTestTags.SCREEN_SERVICE_AREA)
        composeRule.onNodeWithTag(OnboardingTestTags.option(0)).performClick()
        clickPrimary()

        waitForScreen(OnboardingTestTags.SCREEN_WEEKLY_HOURS)
        composeRule.onNode(hasSetTextAction()).performTextReplacement("20")
        clickPrimary()

        waitForScreen(OnboardingTestTags.SCREEN_CAPACITY_SUMMARY)
        composeRule.onNodeWithTag(OnboardingTestTags.CAPACITY_ESTIMATE).assertTextEquals("40 stops")
        clickPrimary()

        waitForScreen(OnboardingTestTags.SCREEN_SETUP_COMPLETE)
        composeRule.onNodeWithTag(OnboardingTestTags.CAPACITY_ESTIMATE).assertTextEquals("40 stops")
        assertEquals(20, finished?.weeklyHours?.value?.toInt())
        clickPrimary()

        waitForScreen(OnboardingTestTags.SCREEN_WELCOME)
        coordinator.stop()
    }

    @Test
    fun aConfiguredFlowCanReorderTheMiddleSteps() {
        val router = Navigation3Router()
        val factory = OnboardingStepFactory(OnboardingDependencies(Locale.US))
        val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())
        val coordinator =
            OnboardingCoordinator(
                router = router,
                loadOnboarding = LoadOnboardingUseCase(StaticDefinitionProvider(uiReorderedDefinition())),
                makeLoadingScreen = factory::makeLoadingScreen,
                makeScreen = factory::makeScreen,
                makeCompletionScreen = factory::makeCompletionScreen,
                onFinish = {},
                scope = scope,
            )
        composeRule.setContent { router.Host(Modifier.fillMaxSize()) }
        composeRule.runOnIdle { coordinator.start() }

        waitForScreen(OnboardingTestTags.SCREEN_WELCOME)
        clickPrimary()
        waitForScreen(OnboardingTestTags.SCREEN_SERVICE_AREA)
        composeRule.onNodeWithTag(OnboardingTestTags.option(0)).performClick()
        clickPrimary()
        waitForScreen(OnboardingTestTags.SCREEN_TRANSPORT_MODE)
        composeRule.onNodeWithTag(OnboardingTestTags.option(0)).performClick()
        clickPrimary()
        waitForScreen(OnboardingTestTags.SCREEN_EQUIPMENT_READINESS)
        composeRule.onNodeWithTag(OnboardingTestTags.option(0)).performClick()
        composeRule.onNodeWithTag(OnboardingTestTags.option(1)).performClick()
        clickPrimary()
        waitForScreen(OnboardingTestTags.SCREEN_WEEKLY_HOURS)
        composeRule.onNode(hasSetTextAction()).performTextReplacement("20")
        clickPrimary()
        waitForScreen(OnboardingTestTags.SCREEN_CAPACITY_SUMMARY)
        composeRule.onNodeWithTag(OnboardingTestTags.CAPACITY_ESTIMATE).assertTextEquals("40 stops")
        coordinator.stop()
    }

    @Test
    fun theBackControlReturnsToTheStepAndKeepsItsAnswer() {
        val router = Navigation3Router()
        val factory = OnboardingStepFactory(OnboardingDependencies(Locale.US))
        val coordinator =
            OnboardingCoordinator(
                router = router,
                loadOnboarding = LoadOnboardingUseCase(StaticDefinitionProvider(uiJourneyDefinition())),
                makeLoadingScreen = factory::makeLoadingScreen,
                makeScreen = factory::makeScreen,
                makeCompletionScreen = factory::makeCompletionScreen,
                onFinish = {},
                scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob()),
            )
        composeRule.setContent { router.Host(Modifier.fillMaxSize()) }
        composeRule.runOnIdle { coordinator.start() }

        waitForScreen(OnboardingTestTags.SCREEN_WELCOME)
        composeRule.onNodeWithContentDescription("Back").assertDoesNotExist()
        clickPrimary()
        waitForScreen(OnboardingTestTags.SCREEN_TRANSPORT_MODE)
        composeRule.onNodeWithTag(OnboardingTestTags.option(1)).performClick()
        clickPrimary()
        waitForScreen(OnboardingTestTags.SCREEN_EQUIPMENT_READINESS)

        // A screen reader reads Back before the title, although the scrolling part starts at the same height.
        composeRule
            .onNodeWithContentDescription("Back")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.TraversalIndex, -1f))
            .performClick()

        waitForScreen(OnboardingTestTags.SCREEN_TRANSPORT_MODE)
        composeRule.onNodeWithTag(OnboardingTestTags.option(1)).assertIsSelected()
        coordinator.stop()
    }

    private fun waitForScreen(tag: String) {
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(tag).assertIsDisplayed()
    }

    private fun clickPrimary() {
        composeRule
            .onNodeWithTag(OnboardingTestTags.PRIMARY_ACTION)
            .scrollToIfPossible()
            .performClick()
    }
}
