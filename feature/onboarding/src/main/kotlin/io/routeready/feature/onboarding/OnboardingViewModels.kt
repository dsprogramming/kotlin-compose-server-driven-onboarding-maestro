package io.routeready.feature.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.routeready.domain.EquipmentConfiguration
import io.routeready.domain.EquipmentItem
import io.routeready.domain.EquipmentReadiness
import io.routeready.domain.TransportMode
import io.routeready.domain.WeeklyHours
import io.routeready.domain.WeeklyHoursBounds
import io.routeready.domain.WeeklyHoursError
import io.routeready.domain.WeeklyHoursParser

class ChoiceViewModel<T>(
    val options: List<T>,
    initialSelected: T?,
    private val onContinue: (T) -> Unit,
) {
    var selected: T? by mutableStateOf(initialSelected)
        private set

    fun select(option: T) {
        selected = option
    }

    fun continueTapped() {
        selected?.let(onContinue)
    }
}

class EquipmentReadinessViewModel(
    val transportMode: TransportMode,
    prefilled: EquipmentReadiness?,
    private val configuration: EquipmentConfiguration,
    private val onContinue: (EquipmentReadiness) -> Unit,
) {
    val requiredItems: List<EquipmentItem> = configuration.itemsFor(transportMode)
    var confirmedItems: Set<EquipmentItem> by mutableStateOf(
        prefilled?.takeIf { it.transportMode == transportMode }?.confirmedItems ?: emptySet(),
    )
        private set

    val isComplete: Boolean
        get() = confirmedItems == requiredItems.toSet()

    fun isConfirmed(item: EquipmentItem): Boolean = item in confirmedItems

    fun toggle(item: EquipmentItem) {
        confirmedItems =
            if (item in confirmedItems) {
                confirmedItems - item
            } else {
                confirmedItems + item
            }
    }

    fun continueTapped() {
        val readiness = EquipmentReadiness.create(transportMode, confirmedItems, configuration) ?: return
        onContinue(readiness)
    }
}

class WeeklyHoursViewModel(
    prefilled: WeeklyHours?,
    private val bounds: WeeklyHoursBounds,
    private val parser: WeeklyHoursParser,
    private val onContinue: (WeeklyHours) -> Unit,
) {
    var input: String by mutableStateOf(prefilled?.value?.plainText() ?: "")
        private set
    var error: WeeklyHoursError? by mutableStateOf(null)
        private set

    fun inputChanged(value: String) {
        input = value
        error = null
    }

    fun continueTapped() {
        try {
            onContinue(parser.parse(input, bounds))
        } catch (failure: WeeklyHoursError) {
            error = failure
        }
    }
}
