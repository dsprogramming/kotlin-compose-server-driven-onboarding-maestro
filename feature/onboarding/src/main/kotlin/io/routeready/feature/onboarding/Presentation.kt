package io.routeready.feature.onboarding

import io.routeready.domain.EquipmentItem
import io.routeready.domain.ServiceArea
import io.routeready.domain.TransportMode
import io.routeready.domain.WeeklyHoursError
import java.math.BigDecimal

val TransportMode.title: String
    get() =
        when (this) {
            TransportMode.BICYCLE -> "Bicycle"
            TransportMode.SCOOTER -> "Scooter"
            TransportMode.CAR -> "Car"
        }

val ServiceArea.title: String
    get() =
        when (this) {
            ServiceArea.CITY_CENTER -> "City center"
            ServiceArea.RESIDENTIAL -> "Residential neighborhoods"
            ServiceArea.MIXED -> "A mix of both"
        }

val EquipmentItem.title: String
    get() =
        when (this) {
            EquipmentItem.INSULATED_DELIVERY_BAG -> "Insulated delivery bag"
            EquipmentItem.PHONE_MOUNT -> "Secure phone mount"
            EquipmentItem.PROTECTIVE_HELMET -> "Protective helmet"
            EquipmentItem.REFLECTIVE_GEAR -> "Reflective gear"
            EquipmentItem.VEHICLE_DOCUMENTS -> "Vehicle documents"
        }

fun BigDecimal.plainText(): String = stripTrailingZeros().toPlainString()

fun Int.counted(
    singular: String,
    plural: String,
): String = "$this ${if (this == 1) singular else plural}"

val WeeklyHoursError.userMessage: String
    get() =
        when (this) {
            WeeklyHoursError.Empty -> {
                "Enter the number of hours you want to deliver each week."
            }

            WeeklyHoursError.NotANumber -> {
                "Use a number such as 20 or 12.5."
            }

            is WeeklyHoursError.OutOfBounds -> {
                "Choose between ${bounds.minimum.plainText()} and ${bounds.maximum.plainText()} hours per week."
            }
        }
