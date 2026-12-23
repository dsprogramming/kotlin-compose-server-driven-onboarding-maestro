package io.routeready.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import org.junit.jupiter.params.provider.ValueSource
import java.math.BigDecimal
import java.util.Locale

class WeeklyHoursParserTest {
    @ParameterizedTest
    @MethodSource("commonFormats")
    fun `availability accepts either decimal separator whatever the locale uses`(
        locale: String,
        text: String,
        expected: String,
    ) {
        val value =
            WeeklyHoursParser(Locale.forLanguageTag(locale))
                .parse(text, WeeklyHoursBounds.STANDARD)

        assertEquals(BigDecimal(expected), value.value)
    }

    @Test
    fun `availability rejects partial numbers`() {
        assertThrows(WeeklyHoursError.NotANumber::class.java) {
            WeeklyHoursParser(Locale.US).parse("20hours", WeeklyHoursBounds.STANDARD)
        }
    }

    @ParameterizedTest
    @ValueSource(strings = ["1.2.5", "12,5.0", "12,,5"])
    fun `availability rejects input carrying more than one decimal separator`(text: String) {
        assertThrows(WeeklyHoursError.NotANumber::class.java) {
            WeeklyHoursParser(Locale.forLanguageTag("uk-UA")).parse(text, WeeklyHoursBounds.STANDARD)
        }
    }

    @ParameterizedTest
    @ValueSource(strings = ["", " ", "\t", "\n"])
    fun `availability rejects blank input`(text: String) {
        assertThrows(WeeklyHoursError.Empty::class.java) {
            WeeklyHoursParser(Locale.US).parse(text, WeeklyHoursBounds.STANDARD)
        }
    }

    @Test
    fun `availability trims outer whitespace and accepts a decimal point or comma`() {
        val parser = WeeklyHoursParser(Locale.US)

        assertEquals(
            BigDecimal("12.5"),
            parser.parse(" \t12,5\n", WeeklyHoursBounds.STANDARD).value,
        )
    }

    @Test
    fun `availability uses the configured bounds`() {
        val bounds = WeeklyHoursBounds.create(BigDecimal("5"), BigDecimal("10"))!!
        val parser = WeeklyHoursParser(Locale.US)

        assertEquals(BigDecimal("10"), parser.parse("10", bounds).value)
        val error =
            assertThrows(WeeklyHoursError.OutOfBounds::class.java) {
                parser.parse("10.1", bounds)
            }
        assertEquals(bounds, error.bounds)
    }

    companion object {
        @JvmStatic
        fun commonFormats(): List<Arguments> =
            listOf(
                Arguments.of("en-US", "12", "12"),
                Arguments.of("en-US", "12.5", "12.5"),
                Arguments.of("en-US", "12,5", "12.5"),
                Arguments.of("uk-UA", "12", "12"),
                Arguments.of("uk-UA", "12,5", "12.5"),
                Arguments.of("uk-UA", "12.5", "12.5"),
            )
    }
}
