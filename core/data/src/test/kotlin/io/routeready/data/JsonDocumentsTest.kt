package io.routeready.data

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class JsonDocumentsTest {
    @Test
    fun `number tokens are kept as exact decimals`() {
        val text =
            fixture("config-narrow-hours.json")
                .replace("\"baseStopsPerHour\": 2", "\"baseStopsPerHour\": 0.29")
        val dto = JsonDocuments.decodeConfig(text)

        assertEquals(BigDecimal("0.29"), dto.capacity.baseStopsPerHour)
    }

    @Test
    fun `the bundled config decodes configured bounds and integer coefficients`() {
        val dto = JsonDocuments.decodeConfig(fixture("config-narrow-hours.json"))

        assertEquals(0, BigDecimal("5").compareTo(dto.weeklyHours.minimum))
        assertEquals(0, BigDecimal("10").compareTo(dto.weeklyHours.maximum))
        assertEquals(0, BigDecimal("1").compareTo(dto.capacity.transportMultipliers.getValue("bicycle")))
        assertEquals(3, dto.equipmentRequirements.size)
    }

    @Test
    fun `a numeric-looking string is not accepted as a number`() {
        val text =
            fixture("config-narrow-hours.json")
                .replace("\"baseStopsPerHour\": 2", "\"baseStopsPerHour\": \"2\"")

        assertThrows(IllegalArgumentException::class.java) {
            JsonDocuments.decodeConfig(text)
        }
    }

    @Test
    fun `a missing required document field is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            JsonDocuments.decodeFlow("""{ "version": 1 }""")
        }
        assertThrows(IllegalArgumentException::class.java) {
            JsonDocuments.decodeConfig("""{ "version": 1 }""")
        }
    }
}
