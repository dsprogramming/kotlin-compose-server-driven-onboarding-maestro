package io.routeready.domain

import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import java.util.Locale

@ConsistentCopyVisibility
data class WeeklyHoursBounds private constructor(
    val minimum: BigDecimal,
    val maximum: BigDecimal,
) {
    fun contains(value: BigDecimal): Boolean = value >= minimum && value <= maximum

    companion object {
        val STANDARD: WeeklyHoursBounds = create(BigDecimal("5"), BigDecimal("60"))!!

        fun create(
            minimum: BigDecimal,
            maximum: BigDecimal,
        ): WeeklyHoursBounds? {
            if (minimum <= BigDecimal.ZERO || minimum > maximum) {
                return null
            }
            return WeeklyHoursBounds(minimum, maximum)
        }
    }
}

@ConsistentCopyVisibility
data class WeeklyHours private constructor(
    val value: BigDecimal,
) {
    companion object {
        fun create(
            value: BigDecimal,
            bounds: WeeklyHoursBounds,
        ): WeeklyHours? = if (bounds.contains(value)) WeeklyHours(value) else null
    }
}

sealed class WeeklyHoursError : Exception() {
    data object Empty : WeeklyHoursError()

    data object NotANumber : WeeklyHoursError()

    data class OutOfBounds(
        val bounds: WeeklyHoursBounds,
    ) : WeeklyHoursError()
}

class WeeklyHoursParser(
    locale: Locale = Locale.getDefault(),
) {
    private val separators: Set<Char> =
        setOf(
            '.',
            ',',
            DecimalFormatSymbols.getInstance(locale).decimalSeparator,
        )

    fun parse(
        text: String,
        bounds: WeeklyHoursBounds,
    ): WeeklyHours {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            throw WeeklyHoursError.Empty
        }
        val value = decimal(trimmed) ?: throw WeeklyHoursError.NotANumber
        return WeeklyHours.create(value, bounds) ?: throw WeeklyHoursError.OutOfBounds(bounds)
    }

    private fun decimal(text: String): BigDecimal? {
        var digits = 0
        var separatorsFound = 0
        for (character in text) {
            when {
                character in '0'..'9' -> digits += 1
                character in separators -> separatorsFound += 1
                else -> return null
            }
        }
        if (digits == 0 || separatorsFound > 1) {
            return null
        }
        val normalized = text.map { if (it in separators) '.' else it }.joinToString("")
        return normalized.toBigDecimalOrNull()
    }
}
