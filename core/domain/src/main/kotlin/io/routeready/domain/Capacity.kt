package io.routeready.domain

import java.math.BigDecimal
import java.math.RoundingMode

@ConsistentCopyVisibility
data class CapacityConfiguration private constructor(
    val baseStopsPerHour: BigDecimal,
    val transportMultipliers: Map<TransportMode, BigDecimal>,
    val areaMultipliers: Map<ServiceArea, BigDecimal>,
) {
    companion object {
        fun create(
            baseStopsPerHour: BigDecimal,
            transportMultipliers: Map<TransportMode, BigDecimal>,
            areaMultipliers: Map<ServiceArea, BigDecimal>,
        ): CapacityConfiguration? {
            if (baseStopsPerHour <= BigDecimal.ZERO) {
                return null
            }
            if (transportMultipliers.keys != TransportMode.entries.toSet()) {
                return null
            }
            if (areaMultipliers.keys != ServiceArea.entries.toSet()) {
                return null
            }
            if (transportMultipliers.values.any { it <= BigDecimal.ZERO }) {
                return null
            }
            if (areaMultipliers.values.any { it <= BigDecimal.ZERO }) {
                return null
            }
            return CapacityConfiguration(baseStopsPerHour, transportMultipliers, areaMultipliers)
        }
    }
}

data class CapacityInput(
    val transportMode: TransportMode,
    val serviceArea: ServiceArea,
    val weeklyHours: WeeklyHours,
) {
    companion object {
        fun from(session: OnboardingSession): CapacityInput? {
            val transportMode = session.transportMode ?: return null
            val serviceArea = session.serviceArea ?: return null
            val weeklyHours = session.weeklyHours ?: return null
            return CapacityInput(transportMode, serviceArea, weeklyHours)
        }
    }
}

data class DeliveryCapacity(
    val estimatedStops: Int,
) {
    init {
        require(estimatedStops >= 0)
    }
}

class CalculateDeliveryCapacityUseCase {
    operator fun invoke(
        input: CapacityInput,
        config: OnboardingConfig,
    ): DeliveryCapacity {
        val transport = config.capacity.transportMultipliers.getValue(input.transportMode)
        val area = config.capacity.areaMultipliers.getValue(input.serviceArea)
        val estimate =
            input.weeklyHours.value *
                config.capacity.baseStopsPerHour *
                transport *
                area
        val rounded = estimate.setScale(0, RoundingMode.DOWN).toInt()
        return DeliveryCapacity(rounded.coerceAtLeast(0))
    }
}
