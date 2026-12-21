package io.routeready.domain

fun interface OnboardingDefinitionProviding {
    suspend fun definition(): OnboardingDefinition
}

class LoadOnboardingUseCase(
    private val provider: OnboardingDefinitionProviding,
) {
    suspend operator fun invoke(): OnboardingDefinition = provider.definition()
}
