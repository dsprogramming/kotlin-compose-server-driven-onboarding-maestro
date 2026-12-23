package io.routeready.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.math.BigDecimal

class DeliveryCapacityTest {
    @Test
    fun `capacity combines weekly availability with transport and area profiles`() {
        val bounds = WeeklyHoursBounds.STANDARD
        val hours = WeeklyHours.create(BigDecimal("20"), bounds)!!
        val capacity =
            CapacityConfiguration.create(
                baseStopsPerHour = BigDecimal("2.5"),
                transportMultipliers =
                    mapOf(
                        TransportMode.BICYCLE to BigDecimal("0.8"),
                        TransportMode.SCOOTER to BigDecimal("1"),
                        TransportMode.CAR to BigDecimal("1.2"),
                    ),
                areaMultipliers =
                    mapOf(
                        ServiceArea.CITY_CENTER to BigDecimal("1.1"),
                        ServiceArea.RESIDENTIAL to BigDecimal("0.9"),
                        ServiceArea.MIXED to BigDecimal("1"),
                    ),
            )!!
        val config = makeOnboardingConfig(bounds = bounds, capacity = capacity)
        val input = CapacityInput(TransportMode.CAR, ServiceArea.CITY_CENTER, hours)

        val result = CalculateDeliveryCapacityUseCase()(input, config)

        assertEquals(66, result.estimatedStops)
    }

    @ParameterizedTest
    @CsvSource(
        "20, 2.4, 1.2, 0.85, 48",
        "10, 2.5, 0.85, 1, 21",
        "10, 2.35, 2, 1, 47",
    )
    fun `fractional estimate is truncated downward exactly once`(
        weeklyHours: String,
        baseStopsPerHour: String,
        transportMultiplier: String,
        areaMultiplier: String,
        expectedStops: Int,
    ) {
        val bounds = WeeklyHoursBounds.STANDARD
        val hours = WeeklyHours.create(BigDecimal(weeklyHours), bounds)!!
        val capacity =
            CapacityConfiguration.create(
                baseStopsPerHour = BigDecimal(baseStopsPerHour),
                transportMultipliers =
                    mapOf(
                        TransportMode.BICYCLE to BigDecimal.ONE,
                        TransportMode.SCOOTER to BigDecimal.ONE,
                        TransportMode.CAR to BigDecimal(transportMultiplier),
                    ),
                areaMultipliers =
                    mapOf(
                        ServiceArea.CITY_CENTER to BigDecimal(areaMultiplier),
                        ServiceArea.RESIDENTIAL to BigDecimal.ONE,
                        ServiceArea.MIXED to BigDecimal.ONE,
                    ),
            )!!
        val config = makeOnboardingConfig(bounds = bounds, capacity = capacity)
        val input = CapacityInput(TransportMode.CAR, ServiceArea.CITY_CENTER, hours)

        val result = CalculateDeliveryCapacityUseCase()(input, config)

        assertEquals(expectedStops, result.estimatedStops)
    }

    @Test
    fun `binary floating point would floor 0_29 times 100 below 29`() {
        val bounds = WeeklyHoursBounds.create(BigDecimal("1"), BigDecimal("100"))!!
        val hours = WeeklyHours.create(BigDecimal("100"), bounds)!!
        val capacity =
            CapacityConfiguration.create(
                baseStopsPerHour = BigDecimal("0.29"),
                transportMultipliers = TransportMode.entries.associateWith { BigDecimal.ONE },
                areaMultipliers = ServiceArea.entries.associateWith { BigDecimal.ONE },
            )!!
        val config = makeOnboardingConfig(bounds = bounds, capacity = capacity)
        val input = CapacityInput(TransportMode.BICYCLE, ServiceArea.MIXED, hours)

        val result = CalculateDeliveryCapacityUseCase()(input, config)

        assertEquals(29, result.estimatedStops)
        assertEquals(28, (0.29 * 100).toInt())
    }

    @Test
    fun `capacity configuration must cover every selectable option`() {
        val value =
            CapacityConfiguration.create(
                baseStopsPerHour = BigDecimal("2"),
                transportMultipliers = mapOf(TransportMode.BICYCLE to BigDecimal("1")),
                areaMultipliers =
                    mapOf(
                        ServiceArea.CITY_CENTER to BigDecimal("1"),
                        ServiceArea.RESIDENTIAL to BigDecimal("1"),
                        ServiceArea.MIXED to BigDecimal("1"),
                    ),
            )

        assertNull(value)
    }

    @Test
    fun `capacity configuration rejects non-positive coefficients`() {
        assertNull(
            CapacityConfiguration.create(
                baseStopsPerHour = BigDecimal.ZERO,
                transportMultipliers = TransportMode.entries.associateWith { BigDecimal.ONE },
                areaMultipliers = ServiceArea.entries.associateWith { BigDecimal.ONE },
            ),
        )
        assertNull(
            CapacityConfiguration.create(
                baseStopsPerHour = BigDecimal.ONE,
                transportMultipliers = TransportMode.entries.associateWith { BigDecimal("-0.1") },
                areaMultipliers = ServiceArea.entries.associateWith { BigDecimal.ONE },
            ),
        )
    }
}
