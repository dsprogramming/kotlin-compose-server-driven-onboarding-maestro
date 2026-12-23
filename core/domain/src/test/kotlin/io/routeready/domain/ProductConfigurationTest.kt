package io.routeready.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.math.BigDecimal

class ProductConfigurationTest {
    @Test
    fun `equipment requirements must cover every transport mode`() {
        val value =
            EquipmentConfiguration.create(
                mapOf(
                    TransportMode.BICYCLE to listOf(EquipmentItem.INSULATED_DELIVERY_BAG, EquipmentItem.PROTECTIVE_HELMET),
                    TransportMode.SCOOTER to listOf(EquipmentItem.INSULATED_DELIVERY_BAG, EquipmentItem.PROTECTIVE_HELMET),
                ),
            )

        assertNull(value)
    }

    @Test
    fun `a transport mode with no required equipment is rejected`() {
        val value =
            EquipmentConfiguration.create(
                mapOf(
                    TransportMode.BICYCLE to listOf(EquipmentItem.INSULATED_DELIVERY_BAG),
                    TransportMode.SCOOTER to listOf(EquipmentItem.INSULATED_DELIVERY_BAG),
                    TransportMode.CAR to emptyList(),
                ),
            )

        assertNull(value)
    }

    @Test
    fun `a repeated equipment item is rejected`() {
        val value =
            EquipmentConfiguration.create(
                mapOf(
                    TransportMode.BICYCLE to
                        listOf(
                            EquipmentItem.INSULATED_DELIVERY_BAG,
                            EquipmentItem.INSULATED_DELIVERY_BAG,
                        ),
                    TransportMode.SCOOTER to listOf(EquipmentItem.PROTECTIVE_HELMET),
                    TransportMode.CAR to listOf(EquipmentItem.VEHICLE_DOCUMENTS),
                ),
            )

        assertNull(value)
    }

    @Test
    fun `equipment readiness must match the requirement set exactly`() {
        val configuration = makeEquipmentConfiguration()

        assertNull(
            EquipmentReadiness.create(
                TransportMode.BICYCLE,
                setOf(EquipmentItem.INSULATED_DELIVERY_BAG),
                configuration,
            ),
        )
        assertEquals(
            setOf(EquipmentItem.INSULATED_DELIVERY_BAG, EquipmentItem.PHONE_MOUNT),
            EquipmentReadiness
                .create(
                    TransportMode.BICYCLE,
                    setOf(EquipmentItem.INSULATED_DELIVERY_BAG, EquipmentItem.PHONE_MOUNT),
                    configuration,
                )?.confirmedItems,
        )
    }

    @Test
    fun `capacity multipliers must cover every service area`() {
        val value =
            CapacityConfiguration.create(
                baseStopsPerHour = BigDecimal("2"),
                transportMultipliers = TransportMode.entries.associateWith { BigDecimal.ONE },
                areaMultipliers =
                    mapOf(
                        ServiceArea.CITY_CENTER to BigDecimal.ONE,
                        ServiceArea.RESIDENTIAL to BigDecimal.ONE,
                    ),
            )

        assertNull(value)
    }

    @ParameterizedTest
    @ValueSource(strings = ["0", "-5"])
    fun `weekly-hours bounds reject a non-positive minimum`(minimum: String) {
        assertNull(WeeklyHoursBounds.create(BigDecimal(minimum), BigDecimal("60")))
    }

    @Test
    fun `weekly-hours bounds reject an inverted range`() {
        assertNull(WeeklyHoursBounds.create(BigDecimal("60"), BigDecimal("5")))
    }

    @Test
    fun `weekly hours must be within the bounds to be created`() {
        assertNull(WeeklyHours.create(BigDecimal("4.99"), WeeklyHoursBounds.STANDARD))
        assertNull(WeeklyHours.create(BigDecimal("60.01"), WeeklyHoursBounds.STANDARD))
        assertEquals(
            BigDecimal("5"),
            WeeklyHours.create(BigDecimal("5"), WeeklyHoursBounds.STANDARD)?.value,
        )
    }
}
