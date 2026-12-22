package io.routeready.feature.onboarding

import io.routeready.domain.EquipmentConfiguration
import io.routeready.domain.EquipmentItem
import io.routeready.domain.EquipmentReadiness
import io.routeready.domain.TransportMode
import io.routeready.domain.WeeklyHoursBounds
import io.routeready.domain.WeeklyHoursError
import io.routeready.domain.WeeklyHoursParser
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.Locale

class OnboardingViewModelTest {
    @Test
    fun `a choice must be selected before continuing`() {
        val outputs = mutableListOf<TransportMode>()
        val model =
            ChoiceViewModel(options = TransportMode.entries, initialSelected = null) {
                outputs.add(it)
            }

        model.continueTapped()
        model.select(TransportMode.SCOOTER)
        model.continueTapped()

        assertEquals(listOf(TransportMode.SCOOTER), outputs)
    }

    @Test
    fun `invalid weekly hours stay on the screen as typed domain feedback`() {
        val model =
            WeeklyHoursViewModel(
                prefilled = null,
                bounds = WeeklyHoursBounds.STANDARD,
                parser = WeeklyHoursParser(Locale.US),
                onContinue = {},
            )

        model.inputChanged("2")
        model.continueTapped()

        assertEquals(WeeklyHoursError.OutOfBounds(WeeklyHoursBounds.STANDARD), model.error)
    }

    @Test
    fun `editing clears the previous weekly-hours error`() {
        val model =
            WeeklyHoursViewModel(
                prefilled = null,
                bounds = WeeklyHoursBounds.STANDARD,
                parser = WeeklyHoursParser(Locale.US),
                onContinue = {},
            )
        model.inputChanged("2")
        model.continueTapped()

        model.inputChanged("20")

        assertNull(model.error)
    }

    @Test
    fun `equipment readiness completes only after every requirement is confirmed`() {
        val configuration =
            EquipmentConfiguration.create(
                mapOf(
                    TransportMode.BICYCLE to
                        listOf(EquipmentItem.INSULATED_DELIVERY_BAG, EquipmentItem.PHONE_MOUNT),
                    TransportMode.SCOOTER to listOf(EquipmentItem.INSULATED_DELIVERY_BAG),
                    TransportMode.CAR to listOf(EquipmentItem.VEHICLE_DOCUMENTS),
                ),
            )!!
        val outputs = mutableListOf<EquipmentReadiness>()
        val model =
            EquipmentReadinessViewModel(
                transportMode = TransportMode.BICYCLE,
                prefilled = null,
                configuration = configuration,
            ) { outputs.add(it) }

        model.toggle(EquipmentItem.INSULATED_DELIVERY_BAG)
        model.continueTapped()
        model.toggle(EquipmentItem.PHONE_MOUNT)
        model.continueTapped()

        assertEquals(1, outputs.size)
        assertEquals(TransportMode.BICYCLE, outputs.single().transportMode)
        assertEquals(
            setOf(EquipmentItem.INSULATED_DELIVERY_BAG, EquipmentItem.PHONE_MOUNT),
            outputs.single().confirmedItems,
        )
    }

    @Test
    fun `equipment prefills only when it belongs to the current transport`() {
        val configuration =
            EquipmentConfiguration.create(
                mapOf(
                    TransportMode.BICYCLE to listOf(EquipmentItem.PHONE_MOUNT),
                    TransportMode.SCOOTER to listOf(EquipmentItem.PHONE_MOUNT),
                    TransportMode.CAR to listOf(EquipmentItem.VEHICLE_DOCUMENTS),
                ),
            )!!
        val bicycle =
            EquipmentReadiness.create(
                TransportMode.BICYCLE,
                setOf(EquipmentItem.PHONE_MOUNT),
                configuration,
            )!!

        val matching = EquipmentReadinessViewModel(TransportMode.BICYCLE, bicycle, configuration) {}
        val different = EquipmentReadinessViewModel(TransportMode.CAR, bicycle, configuration) {}

        assertTrue(matching.isComplete)
        assertTrue(different.confirmedItems.isEmpty())
    }

    @Test
    fun `a counted noun is singular only for one`() {
        assertEquals("0 stops", 0.counted("stop", "stops"))
        assertEquals("1 stop", 1.counted("stop", "stops"))
        assertEquals("2 stops", 2.counted("stop", "stops"))
        assertEquals("48 stops", 48.counted("stop", "stops"))
    }

    @Test
    fun `weekly-hours errors carry the exact user copy`() {
        assertEquals(
            "Choose between 5 and 60 hours per week.",
            WeeklyHoursError.OutOfBounds(WeeklyHoursBounds.STANDARD).userMessage,
        )
        assertEquals(
            "Enter the number of hours you want to deliver each week.",
            WeeklyHoursError.Empty.userMessage,
        )
        assertEquals("Use a number such as 20 or 12.5.", WeeklyHoursError.NotANumber.userMessage)
    }
}
