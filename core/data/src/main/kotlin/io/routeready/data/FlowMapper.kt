package io.routeready.data

import io.routeready.domain.FlowWarning
import io.routeready.domain.OnboardingStep
import io.routeready.domain.OnboardingStepID
import io.routeready.domain.OnboardingStepKind
import io.routeready.domain.ServiceArea
import io.routeready.domain.TransportMode

internal data class MappedFlow(
    val steps: List<OnboardingStep>,
    val warnings: List<FlowWarning>,
)

internal class FlowMapper {
    fun map(dto: FlowDTO): MappedFlow {
        if (dto.version != SUPPORTED_CONTRACT_VERSION) {
            throw DataValidationError.UnsupportedVersion(dto.version)
        }
        val steps = mutableListOf<OnboardingStep>()
        val warnings = mutableListOf<FlowWarning>()
        for (value in dto.steps) {
            val id = OnboardingStepID(value.id)
            val kind = kind(value)
            if (kind == null) {
                warnings.add(FlowWarning.DroppedUnknownStep(id, value.type))
            } else {
                steps.add(OnboardingStep(id, kind))
            }
        }
        return MappedFlow(steps, warnings)
    }

    private fun kind(dto: StepDTO): OnboardingStepKind? =
        when (dto.type) {
            "welcome" -> {
                OnboardingStepKind.Welcome
            }

            "equipment_readiness" -> {
                OnboardingStepKind.EquipmentReadiness
            }

            "weekly_hours" -> {
                OnboardingStepKind.WeeklyHours
            }

            "capacity_summary" -> {
                OnboardingStepKind.CapacitySummary
            }

            "transport_mode" -> {
                dto.options
                    .orEmpty()
                    .mapNotNull(::transportMode)
                    .distinct()
                    .takeIf { it.isNotEmpty() }
                    ?.let(OnboardingStepKind::TransportMode)
            }

            "service_area" -> {
                dto.options
                    .orEmpty()
                    .mapNotNull(::serviceArea)
                    .distinct()
                    .takeIf { it.isNotEmpty() }
                    ?.let(OnboardingStepKind::ServiceArea)
            }

            else -> {
                null
            }
        }
}
