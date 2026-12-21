package io.routeready.domain

sealed interface StepOutput {
    data class TransportMode(
        val transportMode: io.routeready.domain.TransportMode,
    ) : StepOutput

    data class EquipmentReadiness(
        val equipmentReadiness: io.routeready.domain.EquipmentReadiness,
    ) : StepOutput

    data class ServiceArea(
        val serviceArea: io.routeready.domain.ServiceArea,
    ) : StepOutput

    data class WeeklyHours(
        val weeklyHours: io.routeready.domain.WeeklyHours,
    ) : StepOutput

    data object Acknowledged : StepOutput
}

data class OnboardingSession(
    var transportMode: TransportMode? = null,
    var equipmentReadiness: EquipmentReadiness? = null,
    var serviceArea: ServiceArea? = null,
    var weeklyHours: WeeklyHours? = null,
) {
    fun apply(output: StepOutput) {
        when (output) {
            is StepOutput.TransportMode -> {
                if (transportMode != output.transportMode) {
                    equipmentReadiness = null
                }
                transportMode = output.transportMode
            }

            is StepOutput.EquipmentReadiness -> {
                equipmentReadiness = output.equipmentReadiness
            }

            is StepOutput.ServiceArea -> {
                serviceArea = output.serviceArea
            }

            is StepOutput.WeeklyHours -> {
                weeklyHours = output.weeklyHours
            }

            StepOutput.Acknowledged -> {
                Unit
            }
        }
    }
}

class OnboardingFlow(
    flow: ValidatedFlow,
) {
    val steps: List<OnboardingStep> = flow.steps
    var cursor: Int = 0
        private set
    var session: OnboardingSession = OnboardingSession()
        private set

    val currentStep: OnboardingStep
        get() = steps[cursor]

    fun advance(output: StepOutput): OnboardingStep? {
        session.apply(output)
        if (cursor + 1 >= steps.size) {
            return null
        }
        cursor += 1
        return steps[cursor]
    }

    fun rewind(to: Int) {
        cursor = to.coerceIn(0, steps.lastIndex)
    }

    fun restart() {
        cursor = 0
        session = OnboardingSession()
    }
}
