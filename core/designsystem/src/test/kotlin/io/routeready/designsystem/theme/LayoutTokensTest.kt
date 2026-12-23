package io.routeready.designsystem.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll

class LayoutTokensTest {
    private val spacing =
        mapOf(
            "screenEdge" to (24 to Spacing.screenEdge),
            "titleTop" to (24 to Spacing.titleTop),
            "titleTopCompact" to (18 to Spacing.titleTopCompact),
            "illustrationToTitle" to (14 to Spacing.illustrationToTitle),
            "titleToDescription" to (8 to Spacing.titleToDescription),
            "descriptionToContent" to (24 to Spacing.descriptionToContent),
            "descriptionToContentCompact" to (16 to Spacing.descriptionToContentCompact),
            "betweenCards" to (14 to Spacing.betweenCards),
            "betweenSections" to (12 to Spacing.betweenSections),
            "betweenButtons" to (12 to Spacing.betweenButtons),
            "contentToButtons" to (12 to Spacing.contentToButtons),
            "contentToButtonsBesidePicture" to (24 to Spacing.contentToButtonsBesidePicture),
            "buttonsToSafeArea" to (16 to Spacing.buttonsToSafeArea),
            "besideFold" to (36 to Spacing.besideFold),
            "illustrationToButtons" to (24 to Spacing.illustrationToButtons),
            "illustrationClearance" to (16 to Spacing.illustrationClearance),
            "iconToLabel" to (14 to Spacing.iconToLabel),
            "iconToLabelCompact" to (12 to Spacing.iconToLabelCompact),
            "labelToField" to (6 to Spacing.labelToField),
            "cardLeading" to (16 to Spacing.cardLeading),
            "cardTrailing" to (18 to Spacing.cardTrailing),
            "infoCard" to (16 to Spacing.infoCard),
            "highlightCard" to (20 to Spacing.highlightCard),
            "cardRowsVertical" to (8 to Spacing.cardRowsVertical),
            "noteInset" to (4 to Spacing.noteInset),
        )

    private val radii =
        mapOf(
            "card" to (28 to Radius.card),
            "button" to (30 to Radius.button),
        )

    private val sizes =
        mapOf(
            "minimumTouchTarget" to (44 to Size.minimumTouchTarget),
            "button" to (60 to Size.button),
            "selectionCard" to (92 to Size.selectionCard),
            "highlightCard" to (112 to Size.highlightCard),
            "featureRow" to (60 to Size.featureRow),
            "summaryRow" to (50 to Size.summaryRow),
            "selectionMark" to (26 to Size.selectionMark),
            "selectionBorder" to (2 to Size.selectionBorder),
            "divider" to (1 to Size.divider),
        )

    @Test
    fun `every distance, radius, and size matches the design`() {
        assertAll(
            (spacing.entries + radii.entries + sizes.entries).map { (name, values) ->
                { assertEquals(values.first.dp, values.second, name) }
            },
        )
    }

    @Test
    fun `the tokens and the design name the same distances, radii, and sizes`() {
        assertNames(spacing, Spacing::class.java)
        assertNames(radii, Radius::class.java)
        assertNames(sizes, Size::class.java)
    }

    @Test
    fun `a button is a full capsule at its default height`() {
        assertEquals(Size.button / 2, Radius.button)
    }

    private fun assertNames(
        specification: Map<String, Pair<Int, Dp>>,
        tokens: Class<*>,
    ) = assertEquals(specification.keys, tokenNames(tokens))
}
