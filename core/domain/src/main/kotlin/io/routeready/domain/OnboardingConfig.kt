package io.routeready.domain

data class OnboardingConfig(
    val weeklyHoursBounds: WeeklyHoursBounds,
    val equipment: EquipmentConfiguration,
    val capacity: CapacityConfiguration,
)

data class OnboardingDefinition(
    val flow: ValidatedFlow,
    val config: OnboardingConfig,
)
