package io.routeready.domain

import java.math.BigDecimal

internal val standardBounds: WeeklyHoursBounds
    get() = WeeklyHoursBounds.STANDARD

internal fun makeEquipmentConfiguration(): EquipmentConfiguration =
    EquipmentConfiguration.create(
        mapOf(
            TransportMode.BICYCLE to listOf(EquipmentItem.INSULATED_DELIVERY_BAG, EquipmentItem.PHONE_MOUNT),
            TransportMode.SCOOTER to listOf(EquipmentItem.INSULATED_DELIVERY_BAG, EquipmentItem.PROTECTIVE_HELMET),
            TransportMode.CAR to listOf(EquipmentItem.INSULATED_DELIVERY_BAG, EquipmentItem.VEHICLE_DOCUMENTS),
        ),
    )!!

internal fun makeOnboardingConfig(
    bounds: WeeklyHoursBounds = standardBounds,
    capacity: CapacityConfiguration =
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
        )!!,
): OnboardingConfig =
    OnboardingConfig(
        weeklyHoursBounds = bounds,
        equipment = makeEquipmentConfiguration(),
        capacity = capacity,
    )

internal fun step(
    id: String,
    kind: OnboardingStepKind,
): OnboardingStep = OnboardingStep(OnboardingStepID(id), kind)

internal fun validSteps(
    middle: List<OnboardingStep> =
        listOf(
            step("transport", OnboardingStepKind.TransportMode(TransportMode.entries)),
            step("equipment", OnboardingStepKind.EquipmentReadiness),
            step("area", OnboardingStepKind.ServiceArea(ServiceArea.entries)),
            step("hours", OnboardingStepKind.WeeklyHours),
        ),
    last: OnboardingStep = step("summary", OnboardingStepKind.CapacitySummary),
): List<OnboardingStep> = listOf(step("welcome", OnboardingStepKind.Welcome)) + middle + last
