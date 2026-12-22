package io.routeready.composition

import io.routeready.data.OnboardingDefinitionRepository
import io.routeready.data.OnboardingResource
import io.routeready.data.OnboardingResourceLoading
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File
import java.math.BigDecimal
import java.util.Base64

class IntentExtrasResourceLoaderTest {
    @Test
    fun `each section has its own extra key`() {
        assertEquals("routeready.flow", FLOW_OVERRIDE_EXTRA)
        assertEquals("routeready.config", CONFIG_OVERRIDE_EXTRA)
    }

    @Test
    fun `a section absent from the extras still comes from the bundle`() =
        runTest {
            val fallback = StaticLoader("bundled")
            val loader = IntentExtrasResourceLoader(fallback, emptyMap())

            assertEquals("bundled", loader.load(OnboardingResource.FLOW))
            assertEquals("bundled", loader.load(OnboardingResource.CONFIG))
        }

    @Test
    fun `a Base64 flow override is decoded and reaches the flow order`() =
        runTest {
            val flow = File("../core/data/src/test/resources/fixtures/flow-area-first.json").readText()
            val loader =
                IntentExtrasResourceLoader(
                    StaticLoader("not json"),
                    mapOf(FLOW_OVERRIDE_EXTRA to Base64.getEncoder().encodeToString(flow.toByteArray())),
                )

            val decoded = loader.load(OnboardingResource.FLOW)

            assertTrue(decoded.contains("\"id\": \"area\""))
        }

    @Test
    fun `invalid Base64 fails without bypassing the real pipeline`() =
        runTest {
            val loader = IntentExtrasResourceLoader(BundledFallback(), mapOf(FLOW_OVERRIDE_EXTRA to "%%%"))
            var failed = false

            try {
                loader.load(OnboardingResource.FLOW)
            } catch (_: IllegalArgumentException) {
                failed = true
            }

            assertTrue(failed)
        }

    @Test
    fun `a malformed override falls back through the real repository`() =
        runTest {
            val repository =
                OnboardingDefinitionRepository(
                    IntentExtrasResourceLoader(
                        BundledFallback(),
                        mapOf(FLOW_OVERRIDE_EXTRA to Base64.getEncoder().encodeToString("{}".toByteArray())),
                    ),
                )

            val definition = repository.definition()

            assertEquals(6, definition.flow.steps.size)
            assertEquals(
                "welcome",
                definition.flow.steps
                    .first()
                    .id.rawValue,
            )
        }

    @Test
    fun `narrow-hour config override changes bounds without changing another field`() =
        runTest {
            val config = File("../core/data/src/test/resources/fixtures/config-narrow-hours.json").readText()
            val repository =
                OnboardingDefinitionRepository(
                    IntentExtrasResourceLoader(
                        BundledFallback(),
                        mapOf(CONFIG_OVERRIDE_EXTRA to Base64.getEncoder().encodeToString(config.toByteArray())),
                    ),
                )

            val definition = repository.definition()

            assertEquals(0, BigDecimal("10").compareTo(definition.config.weeklyHoursBounds.maximum))
            assertEquals(
                1,
                definition.config.equipment
                    .itemsFor(io.routeready.domain.TransportMode.BICYCLE)
                    .size,
            )
        }

    private class StaticLoader(
        private val text: String,
    ) : OnboardingResourceLoading {
        override suspend fun load(resource: OnboardingResource): String = text
    }

    private class BundledFallback : OnboardingResourceLoading {
        override suspend fun load(resource: OnboardingResource): String =
            File("../core/data/src/main/assets/${resource.assetPath}").readText()
    }
}
