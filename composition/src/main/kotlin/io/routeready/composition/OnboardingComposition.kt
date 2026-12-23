package io.routeready.composition

import android.content.Context
import io.routeready.data.BundledOnboardingResourceLoader
import io.routeready.data.OnboardingDefinitionRepository
import io.routeready.domain.LoadOnboardingUseCase

class OnboardingComposition(
    context: Context,
    private val extras: Map<String, String> = emptyMap(),
) {
    private val context = context.applicationContext

    fun makeLoadOnboarding(): LoadOnboardingUseCase {
        val bundled = BundledOnboardingResourceLoader(context)
        val source = createPlatformResourceLoader(bundled, extras)
        return LoadOnboardingUseCase(OnboardingDefinitionRepository(source))
    }
}
