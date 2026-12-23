package io.routeready.designsystem.theme

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TextSizeTest {
    @Test
    fun `the font scale decides the text size`() {
        val expected =
            mapOf(
                0.85f to TextSize.DEFAULT,
                1f to TextSize.DEFAULT,
                1.01f to TextSize.LARGER,
                1.49f to TextSize.LARGER,
                1.5f to TextSize.ACCESSIBILITY,
                2f to TextSize.ACCESSIBILITY,
            )

        assertEquals(expected, expected.keys.associateWith { TextSize.of(it) })
    }
}
