package io.routeready.data

import io.routeready.domain.CapacityConfiguration
import io.routeready.domain.EquipmentConfiguration
import io.routeready.domain.EquipmentItem
import io.routeready.domain.OnboardingConfig
import io.routeready.domain.OnboardingDefinition
import io.routeready.domain.OnboardingFlowValidator
import io.routeready.domain.OnboardingStep
import io.routeready.domain.OnboardingStepID
import io.routeready.domain.OnboardingStepKind
import io.routeready.domain.ServiceArea
import io.routeready.domain.TransportMode
import io.routeready.domain.WeeklyHoursBounds
import java.math.BigDecimal

object BuiltInDefinition {
    private val steps: List<OnboardingStep> =
        listOf(
            OnboardingStep(OnboardingStepID("welcome"), OnboardingStepKind.Welcome),
            OnboardingStep(
                OnboardingStepID("transport"),
                OnboardingStepKind.TransportMode(TransportMode.entries),
            ),
            OnboardingStep(OnboardingStepID("equipment"), OnboardingStepKind.EquipmentReadiness),
            OnboardingStep(
                OnboardingStepID("area"),
                OnboardingStepKind.ServiceArea(ServiceArea.entries),
            ),
            OnboardingStep(OnboardingStepID("availability"), OnboardingStepKind.WeeklyHours),
            OnboardingStep(OnboardingStepID("plan"), OnboardingStepKind.CapacitySummary),
        )

    val value: OnboardingDefinition by lazy {
        val equipment =
            requireNotNull(
                EquipmentConfiguration.create(
                    mapOf(
                        TransportMode.BICYCLE to
                            listOf(
                                EquipmentItem.INSULATED_DELIVERY_BAG,
                                EquipmentItem.PHONE_MOUNT,
                                EquipmentItem.PROTECTIVE_HELMET,
                                EquipmentItem.REFLECTIVE_GEAR,
                            ),
                        TransportMode.SCOOTER to
                            listOf(
                                EquipmentItem.INSULATED_DELIVERY_BAG,
                                EquipmentItem.PHONE_MOUNT,
                                EquipmentItem.PROTECTIVE_HELMET,
                            ),
                        TransportMode.CAR to
                            listOf(
                                EquipmentItem.INSULATED_DELIVERY_BAG,
                                EquipmentItem.PHONE_MOUNT,
                                EquipmentItem.VEHICLE_DOCUMENTS,
                            ),
                    ),
                ),
            )
        val capacity =
            requireNotNull(
                CapacityConfiguration.create(
                    baseStopsPerHour = BigDecimal("2.4"),
                    transportMultipliers =
                        mapOf(
                            TransportMode.BICYCLE to BigDecimal("0.85"),
                            TransportMode.SCOOTER to BigDecimal("1.05"),
                            TransportMode.CAR to BigDecimal("1.15"),
                        ),
                    areaMultipliers =
                        mapOf(
                            ServiceArea.CITY_CENTER to BigDecimal("1.2"),
                            ServiceArea.RESIDENTIAL to BigDecimal("0.9"),
                            ServiceArea.MIXED to BigDecimal("1.0"),
                        ),
                ),
            )
        OnboardingDefinition(
            flow = OnboardingFlowValidator().validate(steps),
            config =
                OnboardingConfig(
                    weeklyHoursBounds = WeeklyHoursBounds.STANDARD,
                    equipment = equipment,
                    capacity = capacity,
                ),
        )
    }
}
