package io.routeready.feature.onboarding

import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.then
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.routeready.domain.CalculateDeliveryCapacityUseCase
import io.routeready.domain.CapacityInput
import io.routeready.domain.EquipmentReadiness
import io.routeready.domain.OnboardingSession
import io.routeready.domain.ServiceArea
import io.routeready.domain.TransportMode
import io.routeready.domain.WeeklyHours
import io.routeready.domain.WeeklyHoursBounds
import io.routeready.testtags.OnboardingTestTags
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal

class AccessibilityResilienceTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun enableAccessibilityChecks() {
        composeRule.enableAccessibilityChecks()
    }

    @Test
    fun summaryKeepsBothActionsReachableAtTwoHundredPercentTextAndCompactWidth() {
        val session =
            OnboardingSession(
                transportMode = TransportMode.BICYCLE,
                equipmentReadiness =
                    EquipmentReadiness.create(
                        TransportMode.BICYCLE,
                        setOf(
                            io.routeready.domain.EquipmentItem.INSULATED_DELIVERY_BAG,
                            io.routeready.domain.EquipmentItem.PHONE_MOUNT,
                        ),
                        equipmentConfiguration(),
                    ),
                serviceArea = ServiceArea.CITY_CENTER,
                weeklyHours = WeeklyHours.create(BigDecimal("20"), WeeklyHoursBounds.STANDARD),
            )
        val input = CapacityInput.from(session)!!
        val estimate = CalculateDeliveryCapacityUseCase()(input, onboardingConfig())
        composeRule.setContent {
            DeviceConfigurationOverride(
                DeviceConfigurationOverride.FontScale(2f) then
                    DeviceConfigurationOverride.ForcedSize(DpSize(320.dp, 640.dp)),
            ) {
                CapacitySummaryScreen(
                    input,
                    session.equipmentReadiness!!,
                    estimate,
                    onFinish = {},
                    onStartOver = {},
                )
            }
        }

        composeRule.onNodeWithTag(OnboardingTestTags.SCREEN_CAPACITY_SUMMARY).assertIsDisplayed()
        composeRule.onNodeWithTag(OnboardingTestTags.PRIMARY_ACTION).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(OnboardingTestTags.SECONDARY_ACTION).performScrollTo().assertIsDisplayed()
    }
}
