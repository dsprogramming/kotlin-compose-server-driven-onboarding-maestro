package io.routeready.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DarkMode
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performScrollTo
import io.routeready.domain.CalculateDeliveryCapacityUseCase
import io.routeready.domain.CapacityInput
import io.routeready.domain.EquipmentItem
import io.routeready.domain.EquipmentReadiness
import io.routeready.domain.OnboardingSession
import io.routeready.domain.ServiceArea
import io.routeready.domain.TransportMode
import io.routeready.domain.WeeklyHours
import io.routeready.domain.WeeklyHoursBounds
import io.routeready.domain.WeeklyHoursParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.util.Locale

/**
 * Measures the drawn pixels of every text on every screen.
 * The Accessibility Test Framework checks pass even when dark-theme text is black on near-black, so they cannot replace this test.
 */
class TextContrastTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun everyTextIsReadableInTheDarkTheme() = assertEveryTextIsReadable(isDark = true)

    @Test
    fun everyTextIsReadableInTheLightTheme() = assertEveryTextIsReadable(isDark = false)

    private fun assertEveryTextIsReadable(isDark: Boolean) {
        val screens = screens()
        var index by mutableIntStateOf(0)
        composeRule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.DarkMode(isDark)) {
                key(index) { screens[index].second() }
            }
        }

        val unreadable = mutableListOf<String>()
        screens.forEachIndexed { position, (name, _) ->
            composeRule.runOnIdle { index = position }
            composeRule.waitForIdle()
            val texts = composeRule.onAllNodes(hasDrawnText, useUnmergedTree = true)
            val count = texts.fetchSemanticsNodes().size
            assertTrue("$name shows no text", count > 0)
            repeat(count) { node ->
                val text = texts[node]
                if (name != LOADING) text.performScrollTo()
                val image = text.captureToImage()
                val ratio = contrastOf(image)
                if (ratio < MINIMUM_CONTRAST) {
                    val label = text.fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)
                    unreadable += "$name: $label has contrast ${"%.2f".format(Locale.US, ratio)}"
                }
            }
        }

        assertEquals("Texts below $MINIMUM_CONTRAST:1", emptyList<String>(), unreadable)
    }

    /** Every option is chosen and every button is enabled, because a disabled control has no contrast requirement. */
    private fun screens(): List<Pair<String, @Composable () -> Unit>> {
        val configuration = equipmentConfiguration()
        val equipment =
            EquipmentReadiness.create(
                TransportMode.BICYCLE,
                setOf(EquipmentItem.INSULATED_DELIVERY_BAG, EquipmentItem.PHONE_MOUNT),
                configuration,
            )!!
        val session =
            OnboardingSession(
                transportMode = TransportMode.BICYCLE,
                equipmentReadiness = equipment,
                serviceArea = ServiceArea.CITY_CENTER,
                weeklyHours = WeeklyHours.create(BigDecimal("20"), WeeklyHoursBounds.STANDARD),
            )
        val input = CapacityInput.from(session)!!
        val estimate = CalculateDeliveryCapacityUseCase()(input, onboardingConfig())
        val transport = ChoiceViewModel(TransportMode.entries, TransportMode.BICYCLE) {}
        val area = ChoiceViewModel(ServiceArea.entries, ServiceArea.CITY_CENTER) {}
        val readiness = EquipmentReadinessViewModel(TransportMode.BICYCLE, equipment, configuration) {}
        val hours = weeklyHours("20")
        val rejectedHours = weeklyHours("2").apply { continueTapped() }

        return listOf(
            LOADING to { OnboardingLoadingScreen() },
            "Welcome" to { WelcomeScreen {} },
            "Transport" to { TransportModeScreen(transport) },
            "Equipment" to { EquipmentReadinessScreen(readiness) {} },
            "Service area" to { ServiceAreaScreen(area) },
            "Weekly hours" to { WeeklyHoursScreen(hours) },
            "Weekly hours with an error" to { WeeklyHoursScreen(rejectedHours) },
            "Summary" to { CapacitySummaryScreen(input, equipment, estimate, {}, {}) },
            "Completion" to { SetupCompleteScreen(input, estimate) {} },
        )
    }

    private fun weeklyHours(value: String): WeeklyHoursViewModel =
        WeeklyHoursViewModel(null, WeeklyHoursBounds.STANDARD, WeeklyHoursParser(Locale.US)) {}
            .apply { inputChanged(value) }

    /** The most common color is the background, and the color that differs from it most is the text. */
    private fun contrastOf(image: ImageBitmap): Float {
        val pixels = image.toPixelMap()
        val colors = mutableMapOf<Color, Int>()
        for (y in 0 until pixels.height) {
            for (x in 0 until pixels.width) {
                colors.merge(pixels[x, y], 1, Int::plus)
            }
        }
        val background = colors.maxBy { it.value }.key
        return colors.keys.maxOf { contrast(it, background) }
    }

    private fun contrast(
        first: Color,
        second: Color,
    ): Float {
        val lighter = maxOf(first.luminance(), second.luminance())
        val darker = minOf(first.luminance(), second.luminance())
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    private companion object {
        /** WCAG 2.1 AA for normal text. */
        const val MINIMUM_CONTRAST = 4.5f
        const val LOADING = "Loading"

        val hasDrawnText =
            SemanticsMatcher("has drawn text") { node ->
                node.config.getOrNull(SemanticsProperties.Text)?.any { it.isNotEmpty() } == true ||
                    node.config.getOrNull(SemanticsProperties.EditableText)?.isNotEmpty() == true
            }
    }
}
