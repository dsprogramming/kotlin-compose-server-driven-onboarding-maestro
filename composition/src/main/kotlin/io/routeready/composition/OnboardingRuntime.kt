package io.routeready.composition

import android.app.Application
import io.routeready.feature.onboarding.OnboardingCoordinator
import io.routeready.feature.onboarding.OnboardingDependencies
import io.routeready.feature.onboarding.OnboardingStepFactory
import io.routeready.navigation.Navigation3Router
import kotlinx.coroutines.CoroutineScope

class OnboardingRuntime(
    application: Application,
    extras: Map<String, String>,
    scope: CoroutineScope,
) {
    val router = Navigation3Router()
    private val factory = OnboardingStepFactory(OnboardingDependencies())
    private val coordinator =
        OnboardingCoordinator(
            router = router,
            loadOnboarding = OnboardingComposition(application, extras).makeLoadOnboarding(),
            makeLoadingScreen = factory::makeLoadingScreen,
            makeScreen = factory::makeScreen,
            makeCompletionScreen = factory::makeCompletionScreen,
            onFinish = {},
            scope = scope,
        )

    init {
        coordinator.start()
    }

    fun stop() {
        coordinator.stop()
    }
}
