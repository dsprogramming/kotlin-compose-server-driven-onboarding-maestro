package io.routeready.data

import io.routeready.domain.TransportMode
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class WireMappingTest {
    @Test
    fun `two wire identifiers that collapse onto one domain key are rejected`() {
        val entries =
            mapOf(
                "bicycle" to BigDecimal("0.85"),
                "bike" to BigDecimal("1.15"),
            )

        val error =
            assertThrows(DataValidationError.AmbiguousIdentifier::class.java) {
                entries.mapWireKeys(
                    key = { TransportMode.BICYCLE },
                    value = { it },
                )
            }

        assertEquals(DataValidationError.AmbiguousIdentifier("bike"), error)
    }

    @Test
    fun `an unrecognized map key is dropped so completeness stays a domain decision`() {
        val entries =
            mapOf(
                "bicycle" to BigDecimal("0.85"),
                "hovercraft" to BigDecimal("3"),
            )

        val mapped = entries.mapWireKeys(key = ::transportMode)

        assertEquals(mapOf(TransportMode.BICYCLE to BigDecimal("0.85")), mapped)
    }

    @Test
    fun `a configuration that a mapper rejects falls back to the built-in definition`() =
        runTest {
            val definition =
                OnboardingDefinitionRepository(
                    StaticResourceSource(config = configMissingCarEquipment),
                ).definition()

            assertEquals(BuiltInDefinition.value, definition)
        }

    @Test
    fun `a misspelled equipment identifier fails mapping`() {
        val dto = JsonDocuments.decodeConfig(configWithMisspelledHelmet)

        val error =
            assertThrows(DataValidationError.UnknownEquipmentItem::class.java) {
                ConfigMapper().map(dto)
            }

        assertEquals(DataValidationError.UnknownEquipmentItem("protectiv_helmet"), error)
    }

    @Test
    fun `a misspelled equipment identifier falls back to the built-in definition`() =
        runTest {
            val definition =
                OnboardingDefinitionRepository(
                    StaticResourceSource(config = configWithMisspelledHelmet),
                ).definition()

            assertEquals(BuiltInDefinition.value, definition)
        }

    @Test
    fun `config mapping rejects unsupported versions and invalid bounds`() {
        val valid = JsonDocuments.decodeConfig(configWithMisspelledHelmet)

        assertThrows(DataValidationError.UnsupportedVersion::class.java) {
            ConfigMapper().map(valid.copy(version = 2))
        }
        assertThrows(DataValidationError.InvalidHoursBounds::class.java) {
            ConfigMapper().map(valid.copy(weeklyHours = BoundsDTO(BigDecimal.ZERO, BigDecimal("60"))))
        }
    }

    private val configWithMisspelledHelmet =
        """
        {
          "version": 1,
          "weeklyHours": { "minimum": 5, "maximum": 60 },
          "equipmentRequirements": {
            "bicycle": ["insulated_delivery_bag", "protectiv_helmet"],
            "scooter": ["insulated_delivery_bag", "protective_helmet"],
            "car": ["insulated_delivery_bag", "vehicle_documents"]
          },
          "capacity": {
            "baseStopsPerHour": 2.4,
            "transportMultipliers": { "bicycle": 0.85, "scooter": 1.05, "car": 1.15 },
            "areaMultipliers": { "city_center": 1.2, "residential": 0.9, "mixed": 1.0 }
          }
        }
        """.trimIndent()

    private val configMissingCarEquipment =
        """
        {
          "version": 1,
          "weeklyHours": { "minimum": 5, "maximum": 60 },
          "equipmentRequirements": {
            "bicycle": ["insulated_delivery_bag", "protective_helmet"],
            "scooter": ["insulated_delivery_bag", "protective_helmet"]
          },
          "capacity": {
            "baseStopsPerHour": 2.4,
            "transportMultipliers": { "bicycle": 0.85, "scooter": 1.05, "car": 1.15 },
            "areaMultipliers": { "city_center": 1.2, "residential": 0.9, "mixed": 1.0 }
          }
        }
        """.trimIndent()
}
