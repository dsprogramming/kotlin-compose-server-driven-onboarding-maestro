package io.routeready.domain

@ConsistentCopyVisibility
data class EquipmentConfiguration private constructor(
    private val requirements: Map<TransportMode, List<EquipmentItem>>,
) {
    fun itemsFor(transportMode: TransportMode): List<EquipmentItem> = requirements[transportMode].orEmpty()

    companion object {
        fun create(requirements: Map<TransportMode, List<EquipmentItem>>): EquipmentConfiguration? {
            if (requirements.keys != TransportMode.entries.toSet()) {
                return null
            }
            val valid =
                requirements.values.all { items ->
                    items.isNotEmpty() && items.toSet().size == items.size
                }
            return if (valid) EquipmentConfiguration(requirements) else null
        }
    }
}

@ConsistentCopyVisibility
data class EquipmentReadiness private constructor(
    val transportMode: TransportMode,
    val confirmedItems: Set<EquipmentItem>,
) {
    companion object {
        fun create(
            transportMode: TransportMode,
            confirmedItems: Set<EquipmentItem>,
            configuration: EquipmentConfiguration,
        ): EquipmentReadiness? {
            if (confirmedItems != configuration.itemsFor(transportMode).toSet()) {
                return null
            }
            return EquipmentReadiness(transportMode, confirmedItems)
        }
    }
}
