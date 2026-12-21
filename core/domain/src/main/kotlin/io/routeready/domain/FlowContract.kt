package io.routeready.domain

data class OnboardingStepID(
    val rawValue: String,
)

sealed interface OnboardingStepKind {
    data object Welcome : OnboardingStepKind

    data class TransportMode(
        val options: List<io.routeready.domain.TransportMode>,
    ) : OnboardingStepKind

    data object EquipmentReadiness : OnboardingStepKind

    data class ServiceArea(
        val options: List<io.routeready.domain.ServiceArea>,
    ) : OnboardingStepKind

    data object WeeklyHours : OnboardingStepKind

    data object CapacitySummary : OnboardingStepKind
}

data class OnboardingStep(
    val id: OnboardingStepID,
    val kind: OnboardingStepKind,
)

enum class SessionKey {
    TRANSPORT_MODE,
    EQUIPMENT_READINESS,
    SERVICE_AREA,
    WEEKLY_HOURS,
}

val OnboardingStepKind.produces: Set<SessionKey>
    get() =
        when (this) {
            OnboardingStepKind.Welcome,
            OnboardingStepKind.CapacitySummary,
            -> emptySet()

            is OnboardingStepKind.TransportMode -> setOf(SessionKey.TRANSPORT_MODE)

            OnboardingStepKind.EquipmentReadiness -> setOf(SessionKey.EQUIPMENT_READINESS)

            is OnboardingStepKind.ServiceArea -> setOf(SessionKey.SERVICE_AREA)

            OnboardingStepKind.WeeklyHours -> setOf(SessionKey.WEEKLY_HOURS)
        }

val OnboardingStepKind.requires: Set<SessionKey>
    get() =
        when (this) {
            OnboardingStepKind.EquipmentReadiness -> setOf(SessionKey.TRANSPORT_MODE)
            OnboardingStepKind.CapacitySummary -> SessionKey.entries.toSet()
            else -> emptySet()
        }

sealed class FlowValidationError : Exception() {
    data object EmptyFlow : FlowValidationError()

    data class UnexpectedStepCount(
        val expected: Int,
        val actual: Int,
    ) : FlowValidationError()

    data class DuplicateStepID(
        val stepID: OnboardingStepID,
    ) : FlowValidationError()

    data class DuplicateStepKind(
        val stepID: OnboardingStepID,
    ) : FlowValidationError()

    data object WelcomeMustBeFirst : FlowValidationError()

    data object SummaryMustBeLast : FlowValidationError()

    data class UnsatisfiedRequirement(
        val stepID: OnboardingStepID,
        val missing: Set<SessionKey>,
    ) : FlowValidationError()
}

sealed interface FlowWarning {
    data class DroppedUnknownStep(
        val id: OnboardingStepID,
        val type: String,
    ) : FlowWarning
}

data class ValidatedFlow(
    val steps: List<OnboardingStep>,
    val warnings: List<FlowWarning> = emptyList(),
) {
    fun prependingWarnings(additional: List<FlowWarning>): ValidatedFlow = copy(warnings = additional + warnings)
}

class OnboardingFlowValidator {
    fun validate(steps: List<OnboardingStep>): ValidatedFlow {
        if (steps.isEmpty()) {
            throw FlowValidationError.EmptyFlow
        }
        if (steps.size != STEP_COUNT) {
            throw FlowValidationError.UnexpectedStepCount(expected = STEP_COUNT, actual = steps.size)
        }

        val ids = HashSet<OnboardingStepID>()
        val kinds = HashSet<OnboardingStepKind>()
        for (step in steps) {
            if (!ids.add(step.id)) {
                throw FlowValidationError.DuplicateStepID(step.id)
            }
            if (!kinds.add(step.kind)) {
                throw FlowValidationError.DuplicateStepKind(step.id)
            }
        }

        if (steps.first().kind != OnboardingStepKind.Welcome) {
            throw FlowValidationError.WelcomeMustBeFirst
        }
        if (steps.last().kind != OnboardingStepKind.CapacitySummary) {
            throw FlowValidationError.SummaryMustBeLast
        }

        val available = HashSet<SessionKey>()
        for (step in steps) {
            val missing = step.kind.requires - available
            if (missing.isNotEmpty()) {
                throw FlowValidationError.UnsatisfiedRequirement(step.id, missing)
            }
            available.addAll(step.kind.produces)
        }
        return ValidatedFlow(steps)
    }

    private companion object {
        const val STEP_COUNT = 6
    }
}
