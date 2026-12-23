package io.routeready.testtags

object OnboardingTestTags {
    const val SCREEN_WELCOME = "onboarding.screen.welcome"
    const val SCREEN_TRANSPORT_MODE = "onboarding.screen.transportMode"
    const val SCREEN_EQUIPMENT_READINESS = "onboarding.screen.equipmentReadiness"
    const val SCREEN_SERVICE_AREA = "onboarding.screen.serviceArea"
    const val SCREEN_WEEKLY_HOURS = "onboarding.screen.weeklyHours"
    const val SCREEN_CAPACITY_SUMMARY = "onboarding.screen.capacitySummary"
    const val SCREEN_SETUP_COMPLETE = "onboarding.screen.setupComplete"
    const val PRIMARY_ACTION = "onboarding.primaryAction"
    const val SECONDARY_ACTION = "onboarding.secondaryAction"
    const val CAPACITY_ESTIMATE = "onboarding.capacityEstimate"
    const val OPTION_PREFIX = "onboarding.option."

    fun option(index: Int): String = "$OPTION_PREFIX$index"
}
