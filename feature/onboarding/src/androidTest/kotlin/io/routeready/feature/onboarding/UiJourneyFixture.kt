package io.routeready.feature.onboarding

import io.routeready.domain.CapacityConfiguration
import io.routeready.domain.EquipmentConfiguration
import io.routeready.domain.EquipmentItem
import io.routeready.domain.OnboardingConfig
import io.routeready.domain.OnboardingDefinition
import io.routeready.domain.OnboardingDefinitionProviding
import io.routeready.domain.OnboardingFlowValidator
import io.routeready.domain.OnboardingStep
import io.routeready.domain.OnboardingStepID
import io.routeready.domain.OnboardingStepKind
import io.routeready.domain.ServiceArea
import io.routeready.domain.TransportMode
import io.routeready.domain.WeeklyHoursBounds
import java.math.BigDecimal

internal fun equipmentConfiguration(): EquipmentConfiguration =
    EquipmentConfiguration.create(
        mapOf(
            TransportMode.BICYCLE to
                listOf(EquipmentItem.INSULATED_DELIVERY_BAG, EquipmentItem.PHONE_MOUNT),
            TransportMode.SCOOTER to listOf(EquipmentItem.INSULATED_DELIVERY_BAG),
            TransportMode.CAR to listOf(EquipmentItem.VEHICLE_DOCUMENTS),
        ),
    )!!

internal fun onboardingConfig(): OnboardingConfig =
    OnboardingConfig(
        weeklyHoursBounds = WeeklyHoursBounds.STANDARD,
        equipment = equipmentConfiguration(),
        capacity =
            CapacityConfiguration.create(
                baseStopsPerHour = BigDecimal("2"),
                transportMultipliers = TransportMode.entries.associateWith { BigDecimal.ONE },
                areaMultipliers = ServiceArea.entries.associateWith { BigDecimal.ONE },
            )!!,
    )

internal fun uiJourneyDefinition(): OnboardingDefinition =
    OnboardingDefinition(
        flow =
            OnboardingFlowValidator().validate(
                listOf(
                    step("welcome", OnboardingStepKind.Welcome),
                    step("transport", OnboardingStepKind.TransportMode(TransportMode.entries)),
                    step("equipment", OnboardingStepKind.EquipmentReadiness),
                    step("area", OnboardingStepKind.ServiceArea(ServiceArea.entries)),
                    step("hours", OnboardingStepKind.WeeklyHours),
                    step("summary", OnboardingStepKind.CapacitySummary),
                ),
            ),
        config = onboardingConfig(),
    )

internal fun uiReorderedDefinition(): OnboardingDefinition =
    OnboardingDefinition(
        flow =
            OnboardingFlowValidator().validate(
                listOf(
                    step("welcome", OnboardingStepKind.Welcome),
                    step("area", OnboardingStepKind.ServiceArea(ServiceArea.entries)),
                    step("transport", OnboardingStepKind.TransportMode(TransportMode.entries)),
                    step("equipment", OnboardingStepKind.EquipmentReadiness),
                    step("hours", OnboardingStepKind.WeeklyHours),
                    step("summary", OnboardingStepKind.CapacitySummary),
                ),
            ),
        config = onboardingConfig(),
    )

private fun step(
    id: String,
    kind: OnboardingStepKind,
): OnboardingStep = OnboardingStep(OnboardingStepID(id), kind)

internal class StaticDefinitionProvider(
    private val definition: OnboardingDefinition,
) : OnboardingDefinitionProviding {
    override suspend fun definition(): OnboardingDefinition = definition
}
