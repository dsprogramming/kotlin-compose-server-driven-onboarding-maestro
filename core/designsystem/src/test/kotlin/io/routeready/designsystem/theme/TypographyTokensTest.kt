package io.routeready.designsystem.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll

class TypographyTokensTest {
    private class Specified(
        val name: String,
        val size: Int,
        val lineHeight: Int,
        val weight: FontWeight,
        val tracking: Double,
        val read: (TypographyTokens) -> TextStyle,
    )

    /** The typography table of `docs/design/DESIGN-SYSTEM.md` at the recorded iOS commit; Heavy is weight 800. */
    private val specification =
        listOf(
            Specified("screenTitle", 34, 40, FontWeight.ExtraBold, -0.4) { it.screenTitle },
            Specified("screenTitleSmall", 30, 36, FontWeight.ExtraBold, -0.4) { it.screenTitleSmall },
            Specified("screenTitleMedium", 36, 42, FontWeight.ExtraBold, -0.4) { it.screenTitleMedium },
            Specified("screenTitleLarge", 44, 52, FontWeight.ExtraBold, -0.4) { it.screenTitleLarge },
            Specified("screenTitleExtraLarge", 46, 54, FontWeight.ExtraBold, -0.4) { it.screenTitleExtraLarge },
            Specified("description", 18, 25, FontWeight.Normal, 0.0) { it.description },
            Specified("descriptionLarge", 20, 28, FontWeight.Normal, 0.0) { it.descriptionLarge },
            Specified("cardLabel", 20, 26, FontWeight.Bold, 0.0) { it.cardLabel },
            Specified("button", 19, 24, FontWeight.Bold, 0.0) { it.button },
            Specified("bigNumber", 38, 48, FontWeight.ExtraBold, -0.6) { it.bigNumber },
            Specified("inputValue", 28, 34, FontWeight.ExtraBold, 0.0) { it.inputValue },
            Specified("rowValue", 17, 22, FontWeight.Bold, 0.0) { it.rowValue },
            Specified("rowLabel", 17, 22, FontWeight.Normal, 0.0) { it.rowLabel },
            Specified("cardCaption", 15, 20, FontWeight.Normal, 0.0) { it.cardCaption },
            Specified("note", 14, 19, FontWeight.Normal, 0.0) { it.note },
            Specified("smallLabel", 14, 19, FontWeight.Bold, 0.0) { it.smallLabel },
        )

    @Test
    fun `every text style matches the design`() {
        assertAll(
            specification.map { expected ->
                {
                    val style = expected.read(RouteReadyTypographyTokens)
                    assertEquals(expected.size.sp, style.fontSize, expected.name)
                    assertEquals(expected.lineHeight.sp, style.lineHeight, expected.name)
                    assertEquals(expected.weight, style.fontWeight, expected.name)
                    assertEquals(expected.tracking.sp, style.letterSpacing, expected.name)
                    assertEquals(Nunito, style.fontFamily, expected.name)
                }
            },
        )
    }

    @Test
    fun `the tokens and the design name the same text styles`() {
        assertEquals(specification.map { it.name }.toSet(), tokenNames(TypographyTokens::class.java))
    }
}
