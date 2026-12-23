package io.routeready.feature.onboarding

import io.routeready.domain.OnboardingStepID
import io.routeready.domain.StepOutput
import io.routeready.domain.TransportMode
import io.routeready.feature.onboarding.FakeRouter.Event
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingCoordinatorTest {
    @Test
    fun `a completed load replaces the loading screen with the first step`() =
        runTest {
            val context = CoordinatorContext(this)

            context.coordinator.start()
            assertEquals(listOf(Event.SET_ROOT), context.router.events)
            assertTrue(context.screens.built.isEmpty())
            completeLoading(context)

            assertEquals(listOf(Event.SET_ROOT, Event.SET_ROOT), context.router.events)
            assertEquals(listOf(OnboardingStepID("welcome")), context.screens.built.map { it.step.id })
            assertSame(
                context.screens.built
                    .last()
                    .screen,
                context.router.stack.last(),
            )
        }

    @Test
    fun `a load that a newer load superseded cannot install its screen`() =
        runTest {
            val context = CoordinatorContext(this)
            val superseded = makeDefinition(prefix = "stale-")
            val current = makeDefinition(prefix = "fresh-")

            context.coordinator.start()
            runCurrent()
            context.coordinator.start()
            runCurrent()
            context.provider.respond(superseded)
            context.provider.respond(current)
            runCurrent()

            assertEquals(listOf(Event.SET_ROOT, Event.SET_ROOT, Event.SET_ROOT), context.router.events)
            assertEquals(listOf(OnboardingStepID("fresh-welcome")), context.screens.built.map { it.step.id })
        }

    @Test
    fun `a screen that already finished cannot advance the flow a second time`() =
        runTest {
            val context = CoordinatorContext(this)
            context.coordinator.start()
            completeLoading(context)
            val welcome = context.screens.built.first()

            welcome.finish(StepOutput.Acknowledged)
            welcome.finish(StepOutput.Acknowledged)

            assertEquals(
                listOf(Event.SET_ROOT, Event.SET_ROOT, Event.PUSH),
                context.router.events,
            )
            assertEquals(
                listOf(OnboardingStepID("welcome"), OnboardingStepID("transport")),
                context.screens.built.map { it.step.id },
            )
        }

    @Test
    fun `a screen left behind by Back navigation cannot advance the flow`() =
        runTest {
            val context = CoordinatorContext(this)
            startAtEquipment(context)
            val equipment = context.screens.built.last()
            val readiness = context.readiness(TransportMode.BICYCLE)

            context.router.simulateSystemBack()
            equipment.finish(StepOutput.EquipmentReadiness(readiness))

            assertEquals(
                listOf(Event.SET_ROOT, Event.SET_ROOT, Event.PUSH, Event.PUSH, Event.POP),
                context.router.events,
            )
            assertEquals(3, context.screens.built.size)
        }

    @Test
    fun `a reported top-screen index rewinds the domain cursor to the visible screen`() =
        runTest {
            val context = CoordinatorContext(this)
            startAtEquipment(context)
            val transport = context.screens.built[1]

            context.router.simulateSystemBack()
            transport.finish(StepOutput.TransportMode(TransportMode.CAR))

            val rebuilt = context.screens.built.last()
            assertEquals(OnboardingStepID("equipment"), rebuilt.step.id)
            assertEquals(TransportMode.CAR, rebuilt.session.transportMode)
            assertEquals(
                listOf(Event.SET_ROOT, Event.SET_ROOT, Event.PUSH, Event.PUSH, Event.POP, Event.PUSH),
                context.router.events,
            )
        }

    @Test
    fun `a screen asking for the previous step pops and rewinds the cursor with it`() =
        runTest {
            val context = CoordinatorContext(this)
            startAtEquipment(context)
            val equipment = context.screens.built.last()

            equipment.navigate(OnboardingNavigationRequest.PREVIOUS_STEP)

            assertEquals(
                listOf(Event.SET_ROOT, Event.SET_ROOT, Event.PUSH, Event.PUSH, Event.POP),
                context.router.events,
            )
            val transport = context.screens.built[1]
            transport.finish(StepOutput.TransportMode(TransportMode.CAR))
            val rebuilt = context.screens.built.last()
            assertEquals(OnboardingStepID("equipment"), rebuilt.step.id)
            assertEquals(TransportMode.CAR, rebuilt.session.transportMode)
        }

    @Test
    fun `a screen asking for the first step returns to the root in one move`() =
        runTest {
            val context = CoordinatorContext(this)
            startAtEquipment(context)
            val equipment = context.screens.built.last()

            equipment.navigate(OnboardingNavigationRequest.FIRST_STEP)

            assertEquals(
                listOf(Event.SET_ROOT, Event.SET_ROOT, Event.PUSH, Event.PUSH, Event.POP_TO_ROOT),
                context.router.events,
            )
            assertEquals(1, context.router.stack.size)
            context.screens.built
                .first()
                .finish(StepOutput.Acknowledged)
            assertEquals(
                OnboardingStepID("transport"),
                context.screens.built
                    .last()
                    .step.id,
            )
        }

    @Test
    fun `a screen left behind by Back navigation cannot request navigation either`() =
        runTest {
            val context = CoordinatorContext(this)
            startAtEquipment(context)
            val equipment = context.screens.built.last()

            context.router.simulateSystemBack()
            equipment.navigate(OnboardingNavigationRequest.PREVIOUS_STEP)

            assertEquals(
                listOf(Event.SET_ROOT, Event.SET_ROOT, Event.PUSH, Event.PUSH, Event.POP),
                context.router.events,
            )
        }

    @Test
    fun `the first step has nothing to go back to`() =
        runTest {
            val context = CoordinatorContext(this)
            context.coordinator.start()
            completeLoading(context)

            context.screens.built
                .first()
                .navigate(OnboardingNavigationRequest.PREVIOUS_STEP)
            context.screens.built
                .first()
                .navigate(OnboardingNavigationRequest.FIRST_STEP)

            assertEquals(listOf(Event.SET_ROOT, Event.SET_ROOT), context.router.events)
        }

    @Test
    fun `stopping the coordinator keeps an in-flight load from installing a screen`() =
        runTest {
            val context = CoordinatorContext(this)
            context.coordinator.start()
            runCurrent()

            context.coordinator.stop()
            context.provider.respond(context.definition)
            runCurrent()

            assertEquals(listOf(Event.SET_ROOT), context.router.events)
            assertTrue(context.screens.built.isEmpty())
        }

    private fun TestScope.completeLoading(context: CoordinatorContext) {
        runCurrent()
        context.provider.respond(context.definition)
        runCurrent()
    }

    private fun TestScope.startAtEquipment(context: CoordinatorContext) {
        context.coordinator.start()
        completeLoading(context)
        context.screens.built[0].finish(StepOutput.Acknowledged)
        context.screens.built[1].finish(StepOutput.TransportMode(TransportMode.BICYCLE))
    }
}
