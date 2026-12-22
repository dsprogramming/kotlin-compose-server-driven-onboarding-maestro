package io.routeready.feature.onboarding

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import io.routeready.domain.CalculateDeliveryCapacityUseCase
import io.routeready.domain.CapacityInput
import io.routeready.domain.EquipmentConfiguration
import io.routeready.domain.EquipmentItem
import io.routeready.domain.EquipmentReadiness
import io.routeready.domain.OnboardingSession
import io.routeready.domain.ServiceArea
import io.routeready.domain.TransportMode
import io.routeready.domain.WeeklyHours
import io.routeready.domain.WeeklyHoursBounds
import io.routeready.domain.WeeklyHoursParser
import io.routeready.testtags.OnboardingTestTags
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.util.Locale

class OnboardingScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun enableAccessibilityChecks() {
        composeRule.enableAccessibilityChecks()
    }

    @Test
    fun choiceScreensKeepContinueDisabledUntilAnOptionIsSelected() {
        val outputs = mutableListOf<TransportMode>()
        val model = ChoiceViewModel(TransportMode.entries, null) { outputs.add(it) }
        composeRule.setContent { TransportModeScreen(model) }

        composeRule.onNodeWithTag(OnboardingTestTags.SCREEN_TRANSPORT_MODE).assertIsDisplayed()
        composeRule.onNodeWithTag(OnboardingTestTags.PRIMARY_ACTION).assertIsNotEnabled()
        composeRule.onNodeWithTag(OnboardingTestTags.option(1)).performClick()
        composeRule
            .onNodeWithTag(OnboardingTestTags.PRIMARY_ACTION)
            .assertIsEnabled()
            .performScrollTo()
            .performClick()

        assertEquals(listOf(TransportMode.SCOOTER), outputs)
    }

    @Test
    fun equipmentContinueUnlocksOnlyAfterEveryRequirementIsConfirmed() {
        val configuration = equipmentConfiguration()
        val outputs = mutableListOf<EquipmentReadiness>()
        val model =
            EquipmentReadinessViewModel(
                transportMode = TransportMode.BICYCLE,
                prefilled = null,
                configuration = configuration,
            ) { outputs.add(it) }
        var changedTransport = false
        composeRule.setContent { EquipmentReadinessScreen(model) { changedTransport = true } }

        composeRule.onNodeWithTag(OnboardingTestTags.SCREEN_EQUIPMENT_READINESS).assertIsDisplayed()
        composeRule.onNodeWithTag(OnboardingTestTags.option(0)).performClick()
        composeRule.onNodeWithTag(OnboardingTestTags.PRIMARY_ACTION).assertIsNotEnabled()
        composeRule.onNodeWithTag(OnboardingTestTags.option(1)).performClick()
        composeRule
            .onNodeWithTag(OnboardingTestTags.PRIMARY_ACTION)
            .assertIsEnabled()
            .performScrollTo()
            .performClick()
        composeRule
            .onNodeWithTag(OnboardingTestTags.SECONDARY_ACTION)
            .performScrollTo()
            .performClick()

        assertEquals(1, outputs.size)
        assertTrue(changedTransport)
    }

    @Test
    fun invalidWeeklyHoursShowDomainCopyAndCanBeCorrected() {
        val outputs = mutableListOf<WeeklyHours>()
        val model =
            WeeklyHoursViewModel(
                prefilled = null,
                bounds = WeeklyHoursBounds.STANDARD,
                parser = WeeklyHoursParser(Locale.US),
            ) { outputs.add(it) }
        composeRule.setContent { WeeklyHoursScreen(model) }

        composeRule.onNodeWithTag(OnboardingTestTags.SCREEN_WEEKLY_HOURS).assertIsDisplayed()
        composeRule.onNode(hasSetTextAction()).performTextReplacement("2")
        composeRule.onNodeWithTag(OnboardingTestTags.PRIMARY_ACTION).performScrollTo().performClick()
        composeRule.onNodeWithText("Choose between 5 and 60 hours per week.").assertIsDisplayed()

        composeRule.onNode(hasSetTextAction()).performTextReplacement("20")
        composeRule.onNodeWithTag(OnboardingTestTags.PRIMARY_ACTION).performScrollTo().performClick()

        assertEquals(1, outputs.size)
        assertEquals("20", outputs.single().value.toPlainString())
    }

    @Test
    fun theSummaryShowsTheEstimateAndReachesBothActions() {
        val session =
            OnboardingSession(
                transportMode = TransportMode.BICYCLE,
                equipmentReadiness =
                    EquipmentReadiness.create(
                        TransportMode.BICYCLE,
                        setOf(EquipmentItem.INSULATED_DELIVERY_BAG, EquipmentItem.PHONE_MOUNT),
                        equipmentConfiguration(),
                    ),
                serviceArea = ServiceArea.CITY_CENTER,
                weeklyHours = WeeklyHours.create(BigDecimal("20"), WeeklyHoursBounds.STANDARD),
            )
        val input = CapacityInput.from(session)!!
        val estimate = CalculateDeliveryCapacityUseCase()(input, onboardingConfig())
        var finished = false
        var startedOver = false
        composeRule.setContent {
            CapacitySummaryScreen(
                input,
                session.equipmentReadiness!!,
                estimate,
                onFinish = { finished = true },
                onStartOver = { startedOver = true },
            )
        }

        composeRule.onNodeWithTag(OnboardingTestTags.SCREEN_CAPACITY_SUMMARY).assertIsDisplayed()
        composeRule.onNodeWithTag(OnboardingTestTags.CAPACITY_ESTIMATE).assertTextEquals("40 stops")
        composeRule.onNodeWithTag(OnboardingTestTags.PRIMARY_ACTION).performScrollTo().performClick()
        composeRule.onNodeWithTag(OnboardingTestTags.SECONDARY_ACTION).performScrollTo().performClick()

        assertTrue(finished)
        assertTrue(startedOver)
    }
}
