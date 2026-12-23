package io.routeready.data

import io.routeready.domain.FlowWarning
import io.routeready.domain.OnboardingFlowValidator
import io.routeready.domain.OnboardingStepID
import io.routeready.domain.OnboardingStepKind
import io.routeready.domain.ServiceArea
import io.routeready.domain.TransportMode
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FlowMapperTest {
    private val mapper = FlowMapper()

    @Test
    fun `an unrecognized step type is dropped and reported as a warning`() {
        val mapped =
            mapper.map(
                flow(
                    """{ "id": "welcome", "type": "welcome" }""",
                    """{ "id": "survey", "type": "background_check" }""",
                ),
            )

        assertEquals(listOf(OnboardingStepID("welcome")), mapped.steps.map { it.id })
        assertEquals(
            listOf(FlowWarning.DroppedUnknownStep(OnboardingStepID("survey"), "background_check")),
            mapped.warnings,
        )
    }

    @Test
    fun `a selection step whose options are all unrecognized is dropped and reported`() {
        val mapped =
            mapper.map(
                flow(
                    """{ "id": "transport", "type": "transport_mode", "options": ["hovercraft", "tram"] }""",
                ),
            )

        assertTrue(mapped.steps.isEmpty())
        assertEquals(
            listOf(FlowWarning.DroppedUnknownStep(OnboardingStepID("transport"), "transport_mode")),
            mapped.warnings,
        )
    }

    @Test
    fun `a selection step keeps its recognized options and stays silent about the rest`() {
        val mapped =
            mapper.map(
                flow(
                    """{ "id": "transport", "type": "transport_mode", "options": ["bicycle", "hovercraft", "car"] }""",
                ),
            )

        assertEquals(
            listOf(OnboardingStepKind.TransportMode(listOf(TransportMode.BICYCLE, TransportMode.CAR))),
            mapped.steps.map { it.kind },
        )
        assertTrue(mapped.warnings.isEmpty())
    }

    @Test
    fun `recognized option identifiers are deduplicated in order`() {
        val mapped =
            mapper.map(
                flow(
                    """{ "id": "transport", "type": "transport_mode", "options": ["scooter", "bicycle", "scooter"] }""",
                ),
            )

        assertEquals(
            listOf(OnboardingStepKind.TransportMode(listOf(TransportMode.SCOOTER, TransportMode.BICYCLE))),
            mapped.steps.map { it.kind },
        )
    }

    @Test
    fun `a flow declaring an unsupported contract version is rejected`() {
        val dto = flowDto("""[{ "id": "welcome", "type": "welcome" }]""", version = 2)

        val error =
            assertThrows(DataValidationError.UnsupportedVersion::class.java) {
                mapper.map(dto)
            }

        assertEquals(DataValidationError.UnsupportedVersion(2), error)
    }

    @Test
    fun `a mapped warning survives validation`() {
        val mapped =
            mapper.map(
                flow(
                    """{ "id": "welcome", "type": "welcome" }""",
                    """{ "id": "transport", "type": "transport_mode", "options": ["bicycle", "scooter", "car"] }""",
                    """{ "id": "equipment", "type": "equipment_readiness" }""",
                    """{ "id": "area", "type": "service_area", "options": ["city_center", "residential", "mixed"] }""",
                    """{ "id": "availability", "type": "weekly_hours" }""",
                    """{ "id": "plan", "type": "capacity_summary" }""",
                    """{ "id": "survey", "type": "unknown" }""",
                ),
            )

        val validated =
            OnboardingFlowValidator()
                .validate(mapped.steps)
                .prependingWarnings(mapped.warnings)

        assertEquals(1, validated.warnings.size)
    }

    @Test
    fun `an unsupported flow version replaces the configuration section too`() =
        runTest {
            val definition =
                OnboardingDefinitionRepository(
                    StaticResourceSource(flow = fixture("flow-unsupported-version.json")),
                ).definition()

            assertEquals(BuiltInDefinition.value, definition)
        }

    private fun flow(vararg steps: String): FlowDTO = flowDto(steps.joinToString(prefix = "[", postfix = "]"))

    private fun flowDto(
        steps: String,
        version: Int = 1,
    ): FlowDTO = JsonDocuments.decodeFlow("""{ "version": $version, "steps": $steps }""")
}
