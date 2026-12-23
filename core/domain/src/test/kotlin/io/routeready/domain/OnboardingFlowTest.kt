package io.routeready.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class OnboardingFlowTest {
    private val validator = OnboardingFlowValidator()

    @Test
    fun `the configured middle steps can be reordered`() {
        val middle =
            listOf(
                step("hours", OnboardingStepKind.WeeklyHours),
                step("transport", OnboardingStepKind.TransportMode(TransportMode.entries)),
                step("equipment", OnboardingStepKind.EquipmentReadiness),
                step("area", OnboardingStepKind.ServiceArea(ServiceArea.entries)),
            )
        val steps = validSteps(middle = middle)

        val flow = validator.validate(steps)

        assertEquals(steps, flow.steps)
    }

    @Test
    fun `equipment readiness cannot appear before transport selection`() {
        val steps =
            validSteps(
                middle =
                    listOf(
                        step("equipment", OnboardingStepKind.EquipmentReadiness),
                        step("transport", OnboardingStepKind.TransportMode(TransportMode.entries)),
                        step("area", OnboardingStepKind.ServiceArea(ServiceArea.entries)),
                        step("hours", OnboardingStepKind.WeeklyHours),
                    ),
            )

        val error =
            assertThrows(FlowValidationError.UnsatisfiedRequirement::class.java) {
                validator.validate(steps)
            }

        assertEquals(
            FlowValidationError.UnsatisfiedRequirement(
                OnboardingStepID("equipment"),
                setOf(SessionKey.TRANSPORT_MODE),
            ),
            error,
        )
    }

    @Test
    fun `the summary cannot run before all planning answers exist`() {
        val steps =
            validSteps(
                middle =
                    listOf(
                        step("summary", OnboardingStepKind.CapacitySummary),
                        step("equipment", OnboardingStepKind.EquipmentReadiness),
                        step("area", OnboardingStepKind.ServiceArea(ServiceArea.entries)),
                        step("hours", OnboardingStepKind.WeeklyHours),
                    ),
                last = step("transport", OnboardingStepKind.TransportMode(TransportMode.entries)),
            )

        assertThrows(FlowValidationError.SummaryMustBeLast::class.java) {
            validator.validate(steps)
        }
    }

    @Test
    fun `an empty flow is rejected`() {
        assertThrows(FlowValidationError.EmptyFlow::class.java) {
            validator.validate(emptyList())
        }
    }

    @Test
    fun `a flow missing a supported step kind is rejected`() {
        val steps =
            validSteps(
                middle =
                    listOf(
                        step("transport", OnboardingStepKind.TransportMode(TransportMode.entries)),
                        step("equipment", OnboardingStepKind.EquipmentReadiness),
                        step("area", OnboardingStepKind.ServiceArea(ServiceArea.entries)),
                    ),
            )

        val error =
            assertThrows(FlowValidationError.UnexpectedStepCount::class.java) {
                validator.validate(steps)
            }

        assertEquals(FlowValidationError.UnexpectedStepCount(expected = 6, actual = 5), error)
    }

    @Test
    fun `a repeated step ID is rejected`() {
        val steps =
            validSteps(
                middle =
                    listOf(
                        step("transport", OnboardingStepKind.TransportMode(TransportMode.entries)),
                        step("equipment", OnboardingStepKind.EquipmentReadiness),
                        step("equipment", OnboardingStepKind.ServiceArea(ServiceArea.entries)),
                        step("hours", OnboardingStepKind.WeeklyHours),
                    ),
            )

        val error =
            assertThrows(FlowValidationError.DuplicateStepID::class.java) {
                validator.validate(steps)
            }

        assertEquals(FlowValidationError.DuplicateStepID(OnboardingStepID("equipment")), error)
    }

    @Test
    fun `a step kind appearing twice is rejected`() {
        val steps =
            validSteps(
                middle =
                    listOf(
                        step("transport", OnboardingStepKind.TransportMode(TransportMode.entries)),
                        step("equipment", OnboardingStepKind.EquipmentReadiness),
                        step("area", OnboardingStepKind.ServiceArea(ServiceArea.entries)),
                        step("second-area", OnboardingStepKind.ServiceArea(ServiceArea.entries)),
                    ),
            )

        val error =
            assertThrows(FlowValidationError.DuplicateStepKind::class.java) {
                validator.validate(steps)
            }

        assertEquals(FlowValidationError.DuplicateStepKind(OnboardingStepID("second-area")), error)
    }

    @Test
    fun `a flow that does not open with the welcome step is rejected`() {
        val steps =
            listOf(
                step("transport", OnboardingStepKind.TransportMode(TransportMode.entries)),
                step("welcome", OnboardingStepKind.Welcome),
                step("equipment", OnboardingStepKind.EquipmentReadiness),
                step("area", OnboardingStepKind.ServiceArea(ServiceArea.entries)),
                step("hours", OnboardingStepKind.WeeklyHours),
                step("summary", OnboardingStepKind.CapacitySummary),
            )

        assertThrows(FlowValidationError.WelcomeMustBeFirst::class.java) {
            validator.validate(steps)
        }
    }

    @Test
    fun `changing transport after going back clears incompatible equipment readiness`() {
        val flow = OnboardingFlow(validator.validate(validSteps()))
        flow.advance(StepOutput.Acknowledged)
        flow.advance(StepOutput.TransportMode(TransportMode.BICYCLE))
        val configuration = makeEquipmentConfiguration()
        val readiness =
            EquipmentReadiness.create(
                TransportMode.BICYCLE,
                configuration.itemsFor(TransportMode.BICYCLE).toSet(),
                configuration,
            )!!
        flow.advance(StepOutput.EquipmentReadiness(readiness))
        flow.rewind(1)
        flow.advance(StepOutput.TransportMode(TransportMode.CAR))

        assertEquals(TransportMode.CAR, flow.session.transportMode)
        assertNull(flow.session.equipmentReadiness)
        assertEquals(2, flow.cursor)
    }

    @Test
    fun `rewinding keeps every answer so an earlier step can be revisited`() {
        val flow = OnboardingFlow(validator.validate(validSteps()))
        flow.advance(StepOutput.Acknowledged)
        flow.advance(StepOutput.TransportMode(TransportMode.SCOOTER))

        flow.rewind(0)

        assertEquals(0, flow.cursor)
        assertEquals(TransportMode.SCOOTER, flow.session.transportMode)
    }

    @Test
    fun `restarting returns to the first step and discards every answer`() {
        val flow = OnboardingFlow(validator.validate(validSteps()))
        flow.advance(StepOutput.Acknowledged)
        flow.advance(StepOutput.TransportMode(TransportMode.SCOOTER))

        flow.restart()

        assertEquals(0, flow.cursor)
        assertEquals(OnboardingSession(), flow.session)
    }

    @Test
    fun `rewind clamps to the first and last steps`() {
        val flow = OnboardingFlow(validator.validate(validSteps()))

        flow.rewind(-10)
        assertEquals(0, flow.cursor)
        flow.rewind(100)
        assertEquals(5, flow.cursor)
    }

    @Test
    fun `advance applies the output and stops at the last step`() {
        val flow = OnboardingFlow(validator.validate(validSteps()))

        assertSame(flow.steps[1], flow.advance(StepOutput.Acknowledged))
        repeat(4) {
            flow.advance(StepOutput.Acknowledged)
        }

        assertEquals(5, flow.cursor)
        assertEquals(OnboardingStepKind.CapacitySummary, flow.currentStep.kind)
        assertNull(flow.advance(StepOutput.Acknowledged))
        assertEquals(5, flow.cursor)
    }

    @Test
    fun `choosing the same transport again keeps equipment readiness`() {
        val flow = OnboardingFlow(validator.validate(validSteps()))
        flow.advance(StepOutput.Acknowledged)
        flow.advance(StepOutput.TransportMode(TransportMode.BICYCLE))
        val configuration = makeEquipmentConfiguration()
        val readiness =
            EquipmentReadiness.create(
                TransportMode.BICYCLE,
                configuration.itemsFor(TransportMode.BICYCLE).toSet(),
                configuration,
            )!!
        flow.advance(StepOutput.EquipmentReadiness(readiness))
        flow.rewind(1)

        flow.advance(StepOutput.TransportMode(TransportMode.BICYCLE))

        assertEquals(readiness, flow.session.equipmentReadiness)
        assertEquals(2, flow.cursor)
    }

    @Test
    fun `capacity input is built only when all planning answers exist`() {
        val session =
            OnboardingSession(
                transportMode = TransportMode.SCOOTER,
                serviceArea = ServiceArea.MIXED,
                weeklyHours = WeeklyHours.create(BigDecimal("12.5"), WeeklyHoursBounds.STANDARD),
            )

        assertEquals(TransportMode.SCOOTER, CapacityInput.from(session)?.transportMode)
        assertNull(CapacityInput.from(OnboardingSession(transportMode = TransportMode.SCOOTER)))
    }
}
