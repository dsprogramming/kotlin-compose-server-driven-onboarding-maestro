package io.routeready.data

import io.routeready.domain.CapacityConfiguration
import io.routeready.domain.EquipmentConfiguration
import io.routeready.domain.EquipmentItem
import io.routeready.domain.OnboardingConfig
import io.routeready.domain.WeeklyHoursBounds

internal class ConfigMapper {
    fun map(dto: ConfigDTO): OnboardingConfig {
        if (dto.version != SUPPORTED_CONTRACT_VERSION) {
            throw DataValidationError.UnsupportedVersion(dto.version)
        }
        val bounds =
            WeeklyHoursBounds.create(dto.weeklyHours.minimum, dto.weeklyHours.maximum)
                ?: throw DataValidationError.InvalidHoursBounds
        val equipmentRequirements =
            dto.equipmentRequirements.mapWireKeys(
                key = ::transportMode,
                value = ::equipmentItems,
            )
        val equipment =
            EquipmentConfiguration.create(equipmentRequirements)
                ?: throw DataValidationError.InvalidEquipmentRequirements
        val transport = dto.capacity.transportMultipliers.mapWireKeys(key = ::transportMode)
        val areas = dto.capacity.areaMultipliers.mapWireKeys(key = ::serviceArea)
        val capacity =
            CapacityConfiguration.create(
                baseStopsPerHour = dto.capacity.baseStopsPerHour,
                transportMultipliers = transport,
                areaMultipliers = areas,
            ) ?: throw DataValidationError.InvalidCapacity
        return OnboardingConfig(bounds, equipment, capacity)
    }

    private fun equipmentItems(identifiers: List<String>): List<EquipmentItem> =
        identifiers.map { identifier ->
            equipmentItem(identifier) ?: throw DataValidationError.UnknownEquipmentItem(identifier)
        }
}
