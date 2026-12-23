package io.routeready.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll

class ColorTokensTest {
    private class Specified(
        val name: String,
        val light: Long,
        val dark: Long,
        val read: (ColorTokens) -> Color,
    )

    /** The color table of `docs/design/DESIGN-SYSTEM.md` at the recorded iOS commit. */
    private val specification =
        listOf(
            Specified("background", 0xFFE9F5F3, 0xFF0D2422) { it.background },
            Specified("card", 0xFFFFFFFF, 0xFF17332F) { it.card },
            Specified("selectionBorder", 0xFF0B6E69, 0xFF7FDCCB) { it.selectionBorder },
            Specified("textPrimary", 0xFF12302E, 0xFFEAF7F4) { it.textPrimary },
            Specified("textSecondary", 0xFF456462, 0xFFA5C2BE) { it.textSecondary },
            Specified("placeholder", 0xFF5E7977, 0xFF8FAFAA) { it.placeholder },
            Specified("iconBackground", 0xFFFFE3D8, 0xFF4A2B21) { it.iconBackground },
            Specified("icon", 0xFFB23A14, 0xFFFFB59C) { it.icon },
            Specified("iconBackgroundSelected", 0xFFFF8A66, 0xFFFF8A66) { it.iconBackgroundSelected },
            Specified("iconSelected", 0xFF3A1206, 0xFF3A1206) { it.iconSelected },
            Specified("radioBorder", 0xFF7B9694, 0xFF7F9F9A) { it.radioBorder },
            Specified("accent", 0xFF0B6E69, 0xFF7FDCCB) { it.accent },
            Specified("buttonPrimary", 0xFF0B6E69, 0xFF7FDCCB) { it.buttonPrimary },
            Specified("buttonPrimaryText", 0xFFFFFFFF, 0xFF0D2422) { it.buttonPrimaryText },
            Specified("buttonDisabled", 0xFFCDDFDC, 0xFF1F3B37) { it.buttonDisabled },
            Specified("buttonDisabledText", 0xFF5F7C79, 0xFF7F9F9A) { it.buttonDisabledText },
            Specified("highlight", 0xFF0B6E69, 0xFF7FDCCB) { it.highlight },
            Specified("highlightText", 0xFFFFFFFF, 0xFF0D2422) { it.highlightText },
            Specified("highlightSecondary", 0xFFD5F0EB, 0xFF1F4A44) { it.highlightSecondary },
            Specified("divider", 0xFFE3EEEC, 0xFF26463F) { it.divider },
            Specified("sceneSky", 0xFFCFE9E4, 0xFF143431) { it.sceneSky },
            Specified("sceneRoad", 0xFF12302E, 0xFF06110F) { it.sceneRoad },
            Specified("sceneRoadMarking", 0xFFFFFFFF, 0xFF7FDCCB) { it.sceneRoadMarking },
            Specified("sceneBubble", 0xFFFFFFFF, 0xFF256059) { it.sceneBubble },
        )

    @Test
    fun `every token matches the design in light and dark`() {
        assertAll(
            specification.map { expected ->
                {
                    assertEquals(Color(expected.light), expected.read(LightColorTokens), "${expected.name}, light")
                    assertEquals(Color(expected.dark), expected.read(DarkColorTokens), "${expected.name}, dark")
                }
            },
        )
    }

    @Test
    fun `the tokens and the design name the same colors`() {
        assertEquals(specification.map { it.name }.toSet(), tokenNames(ColorTokens::class.java))
    }

    /** Disabled controls are left out, because WCAG 1.4.3 exempts them. */
    @Test
    fun `text keeps a contrast of four and a half to one in both appearances`() {
        assertContrast(4.5f) { colors ->
            mapOf(
                "textPrimary on background" to (colors.textPrimary to colors.background),
                "textPrimary on card" to (colors.textPrimary to colors.card),
                "textPrimary on sceneSky" to (colors.textPrimary to colors.sceneSky),
                "textPrimary on sceneBubble" to (colors.textPrimary to colors.sceneBubble),
                "textSecondary on background" to (colors.textSecondary to colors.background),
                "textSecondary on card" to (colors.textSecondary to colors.card),
                "textSecondary on sceneSky" to (colors.textSecondary to colors.sceneSky),
                "placeholder on card" to (colors.placeholder to colors.card),
                "error on background" to (colors.error to colors.background),
                "buttonPrimaryText on buttonPrimary" to (colors.buttonPrimaryText to colors.buttonPrimary),
                "highlightText on highlight" to (colors.highlightText to colors.highlight),
                "highlightSecondary on highlight" to (colors.highlightSecondary to colors.highlight),
            )
        }
    }

    @Test
    fun `graphics keep a contrast of three to one in both appearances`() {
        assertContrast(3f) { colors ->
            mapOf(
                "icon on iconBackground" to (colors.icon to colors.iconBackground),
                "icon on sceneBubble" to (colors.icon to colors.sceneBubble),
                "iconSelected on iconBackgroundSelected" to (colors.iconSelected to colors.iconBackgroundSelected),
                "radioBorder on card" to (colors.radioBorder to colors.card),
                "selectionBorder on card" to (colors.selectionBorder to colors.card),
                "selectionBorder on background" to (colors.selectionBorder to colors.background),
                "accent on card" to (colors.accent to colors.card),
            )
        }
    }

    @Test
    fun `Material components read the roles the design assigns`() {
        listOf(LightColorTokens to false, DarkColorTokens to true).forEach { (colors, isDark) ->
            val roles = colors.toMaterialRoles(isDark)

            assertEquals(colors.background, roles.background)
            assertEquals(colors.textPrimary, roles.onBackground)
            assertEquals(colors.card, roles.surface)
            assertEquals(colors.textPrimary, roles.onSurface)
            assertEquals(colors.textSecondary, roles.onSurfaceVariant)
            assertEquals(colors.buttonPrimary, roles.primary)
            assertEquals(colors.buttonPrimaryText, roles.onPrimary)
            assertEquals(colors.divider, roles.outlineVariant)
            assertEquals(colors.icon, roles.error)
        }
    }

    private fun assertContrast(
        minimum: Float,
        pairs: (ColorTokens) -> Map<String, Pair<Color, Color>>,
    ) {
        assertAll(
            listOf("light" to LightColorTokens, "dark" to DarkColorTokens).flatMap { (appearance, colors) ->
                pairs(colors).map { (name, pair) ->
                    {
                        val ratio = contrast(pair.first, pair.second)
                        assertTrue(ratio >= minimum, "$name, $appearance: $ratio is below $minimum")
                    }
                }
            },
        )
    }

    private fun contrast(
        first: Color,
        second: Color,
    ): Float {
        val lighter = maxOf(first.luminance(), second.luminance())
        val darker = minOf(first.luminance(), second.luminance())
        return (lighter + 0.05f) / (darker + 0.05f)
    }
}
