package io.routeready.feature.onboarding

import io.routeready.domain.CalculateDeliveryCapacityUseCase
import io.routeready.domain.CapacityInput
import io.routeready.domain.OnboardingConfig
import io.routeready.domain.OnboardingSession
import io.routeready.domain.OnboardingStep
import io.routeready.domain.OnboardingStepKind
import io.routeready.domain.StepOutput
import io.routeready.domain.WeeklyHoursParser
import io.routeready.navigation.NavigationScreen
import java.util.Locale

class OnboardingDependencies(
    locale: Locale = Locale.getDefault(),
) {
    val hoursParser: WeeklyHoursParser = WeeklyHoursParser(locale)
    val calculateCapacity: CalculateDeliveryCapacityUseCase = CalculateDeliveryCapacityUseCase()
}

class OnboardingStepFactory(
    private val dependencies: OnboardingDependencies,
) {
    fun makeLoadingScreen(): NavigationScreen = NavigationScreen { OnboardingLoadingScreen() }

    fun makeScreen(
        step: OnboardingStep,
        session: OnboardingSession,
        config: OnboardingConfig,
        onFinish: (StepOutput) -> Unit,
        onNavigate: (OnboardingNavigationRequest) -> Unit,
    ): NavigationScreen {
        val onBack = { onNavigate(OnboardingNavigationRequest.PREVIOUS_STEP) }
        return when (val kind = step.kind) {
            OnboardingStepKind.Welcome -> {
                NavigationScreen { WelcomeScreen { onFinish(StepOutput.Acknowledged) } }
            }

            is OnboardingStepKind.TransportMode -> {
                val model =
                    ChoiceViewModel(kind.options, session.transportMode) {
                        onFinish(StepOutput.TransportMode(it))
                    }
                NavigationScreen { TransportModeScreen(model, onBack) }
            }

            OnboardingStepKind.EquipmentReadiness -> {
                val transportMode = session.transportMode ?: return emptyScreen()
                val model =
                    EquipmentReadinessViewModel(
                        transportMode = transportMode,
                        prefilled = session.equipmentReadiness,
                        configuration = config.equipment,
                    ) { onFinish(StepOutput.EquipmentReadiness(it)) }
                NavigationScreen { EquipmentReadinessScreen(model, onBack = onBack, onChangeTransport = onBack) }
            }

            is OnboardingStepKind.ServiceArea -> {
                val model =
                    ChoiceViewModel(kind.options, session.serviceArea) {
                        onFinish(StepOutput.ServiceArea(it))
                    }
                NavigationScreen { ServiceAreaScreen(model, onBack) }
            }

            OnboardingStepKind.WeeklyHours -> {
                val model =
                    WeeklyHoursViewModel(
                        prefilled = session.weeklyHours,
                        bounds = config.weeklyHoursBounds,
                        parser = dependencies.hoursParser,
                    ) { onFinish(StepOutput.WeeklyHours(it)) }
                NavigationScreen { WeeklyHoursScreen(model, onBack) }
            }

            OnboardingStepKind.CapacitySummary -> {
                val input = CapacityInput.from(session) ?: return emptyScreen()
                val readiness = session.equipmentReadiness ?: return emptyScreen()
                val estimate = dependencies.calculateCapacity(input, config)
                NavigationScreen {
                    CapacitySummaryScreen(
                        input = input,
                        equipmentReadiness = readiness,
                        estimate = estimate,
                        onFinish = { onFinish(StepOutput.Acknowledged) },
                        onStartOver = { onNavigate(OnboardingNavigationRequest.FIRST_STEP) },
                        onBack = onBack,
                    )
                }
            }
        }
    }

    fun makeCompletionScreen(
        session: OnboardingSession,
        config: OnboardingConfig,
        onPlanAgain: () -> Unit,
    ): NavigationScreen {
        val input = CapacityInput.from(session) ?: return emptyScreen()
        val estimate = dependencies.calculateCapacity(input, config)
        return NavigationScreen {
            SetupCompleteScreen(input, estimate, onPlanAgain)
        }
    }

    private fun emptyScreen(): NavigationScreen = NavigationScreen {}
}
