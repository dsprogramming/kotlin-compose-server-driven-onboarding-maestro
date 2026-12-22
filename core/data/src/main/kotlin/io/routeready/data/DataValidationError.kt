package io.routeready.data

sealed class DataValidationError : Exception() {
    data class UnsupportedVersion(
        val version: Int,
    ) : DataValidationError()

    data object InvalidHoursBounds : DataValidationError()

    data object InvalidEquipmentRequirements : DataValidationError()

    data object InvalidCapacity : DataValidationError()

    data class AmbiguousIdentifier(
        val identifier: String,
    ) : DataValidationError()

    data class UnknownEquipmentItem(
        val identifier: String,
    ) : DataValidationError()
}
