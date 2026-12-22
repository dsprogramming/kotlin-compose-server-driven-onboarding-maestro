package io.routeready.data

import io.routeready.domain.EquipmentItem
import io.routeready.domain.OnboardingStepKind
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class OnboardingDefinitionRepositoryTest {
    @Test
    fun `bundled resources produce the courier planning flow`() =
        runTest {
            val definition = OnboardingDefinitionRepository(BundledTestSource()).definition()

            assertEquals(6, definition.flow.steps.size)
            assertEquals(
                OnboardingStepKind.Welcome,
                definition.flow.steps
                    .first()
                    .kind,
            )
            assertEquals(
                OnboardingStepKind.CapacitySummary,
                definition.flow.steps
                    .last()
                    .kind,
            )
            assertTrue(definition.flow.warnings.isEmpty())
            assertTrue(
                EquipmentItem.PROTECTIVE_HELMET in
                    definition.config.equipment.itemsFor(io.routeready.domain.TransportMode.BICYCLE),
            )
        }

    @Test
    fun `the bundled definition equals the compiled fallback`() =
        runTest {
            val bundled = OnboardingDefinitionRepository(BundledTestSource()).definition()

            assertEquals(BuiltInDefinition.value, bundled)
        }

    @Test
    fun `unreadable configuration falls back atomically`() =
        runTest {
            val invalid = StaticResourceSource(flow = "not json", config = "not json")

            assertEquals(BuiltInDefinition.value, OnboardingDefinitionRepository(invalid).definition())
        }

    @Test
    fun `an overridden flow reaches the courier in its own order`() =
        runTest {
            val source = StaticResourceSource(flow = fixture("flow-area-first.json"))

            val definition = OnboardingDefinitionRepository(source).definition()

            assertEquals(
                listOf("welcome", "area", "transport", "equipment", "availability", "plan"),
                definition.flow.steps.map { it.id.rawValue },
            )
        }

    @Test
    fun `a malformed override falls back to the built-in definition`() =
        runTest {
            val source = StaticResourceSource(config = "{ \"version\": 1 }")

            assertEquals(BuiltInDefinition.value, OnboardingDefinitionRepository(source).definition())
        }

    @Test
    fun `configured weekly-hour bounds reach the loaded definition`() =
        runTest {
            val source = StaticResourceSource(config = fixture("config-narrow-hours.json"))

            val definition = OnboardingDefinitionRepository(source).definition()

            assertEquals(
                "10",
                definition.config.weeklyHoursBounds.maximum
                    .toPlainString(),
            )
            assertEquals(
                1,
                definition.config.equipment
                    .itemsFor(io.routeready.domain.TransportMode.BICYCLE)
                    .size,
            )
        }
}
