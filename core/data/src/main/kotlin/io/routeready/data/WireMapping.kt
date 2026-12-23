package io.routeready.data

import io.routeready.domain.EquipmentItem
import io.routeready.domain.ServiceArea
import io.routeready.domain.TransportMode

internal const val SUPPORTED_CONTRACT_VERSION = 1

internal fun transportMode(serverID: String): TransportMode? =
    when (serverID) {
        "bicycle" -> TransportMode.BICYCLE
        "scooter" -> TransportMode.SCOOTER
        "car" -> TransportMode.CAR
        else -> null
    }

internal fun serviceArea(serverID: String): ServiceArea? =
    when (serverID) {
        "city_center" -> ServiceArea.CITY_CENTER
        "residential" -> ServiceArea.RESIDENTIAL
        "mixed" -> ServiceArea.MIXED
        else -> null
    }

internal fun equipmentItem(serverID: String): EquipmentItem? =
    when (serverID) {
        "insulated_delivery_bag" -> EquipmentItem.INSULATED_DELIVERY_BAG
        "phone_mount" -> EquipmentItem.PHONE_MOUNT
        "protective_helmet" -> EquipmentItem.PROTECTIVE_HELMET
        "reflective_gear" -> EquipmentItem.REFLECTIVE_GEAR
        "vehicle_documents" -> EquipmentItem.VEHICLE_DOCUMENTS
        else -> null
    }

internal fun <DomainKey : Any, DomainValue : Any> Map<String, DomainValue>.mapWireKeys(
    key: (String) -> DomainKey?,
): Map<DomainKey, DomainValue> {
    val result = linkedMapOf<DomainKey, DomainValue>()
    for ((identifier, wireValue) in toSortedMap()) {
        val domainKey = key(identifier) ?: continue
        if (result.put(domainKey, wireValue) != null) {
            throw DataValidationError.AmbiguousIdentifier(identifier)
        }
    }
    return result
}

internal fun <DomainKey : Any, WireValue : Any, DomainValue : Any> Map<String, WireValue>.mapWireKeys(
    key: (String) -> DomainKey?,
    value: (WireValue) -> DomainValue,
): Map<DomainKey, DomainValue> {
    val result = linkedMapOf<DomainKey, DomainValue>()
    for ((identifier, wireValue) in toSortedMap()) {
        val domainKey = key(identifier) ?: continue
        if (result.put(domainKey, value(wireValue)) != null) {
            throw DataValidationError.AmbiguousIdentifier(identifier)
        }
    }
    return result
}
