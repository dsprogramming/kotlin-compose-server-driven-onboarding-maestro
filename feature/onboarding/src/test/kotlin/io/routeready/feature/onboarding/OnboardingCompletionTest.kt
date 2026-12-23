package io.routeready.feature.onboarding

import io.routeready.domain.OnboardingSession
import io.routeready.domain.OnboardingStepID
import io.routeready.domain.StepOutput
import io.routeready.domain.TransportMode
import io.routeready.domain.WeeklyHours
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
class OnboardingCompletionTest {
    private lateinit var context: CoordinatorContext

    @Test
    fun `finishing the summary replaces the whole stack with the completion screen and reports the session once`() =
        runTest {
            startAtSummary()
            val summary = context.screens.built.last()

            summary.finish(StepOutput.Acknowledged)

            val completion = context.screens.completions.first()
            assertEquals(Event.SET_ROOT, context.router.events.last())
            assertEquals(1, context.router.stack.size)
            assertSame(completion.screen, context.router.stack.last())
            assertEquals(summary.session, completion.session)
            assertEquals(listOf(summary.session), context.finished)
        }

    @Test
    fun `once the completion screen shows the replaced summary cannot finish or navigate`() =
        runTest {
            startAtSummary()
            val summary = context.screens.built.last()
            summary.finish(StepOutput.Acknowledged)
            val eventsAtCompletion = context.router.events.toList()

            summary.finish(StepOutput.Acknowledged)
            summary.navigate(OnboardingNavigationRequest.FIRST_STEP)
            summary.navigate(OnboardingNavigationRequest.PREVIOUS_STEP)

            assertEquals(eventsAtCompletion, context.router.events)
            assertEquals(1, context.screens.completions.size)
            assertEquals(1, context.finished.size)
        }

    @Test
    fun `planning again starts from the first step with every answer discarded`() =
        runTest {
            startAtSummary()
            context.screens.built
                .last()
                .finish(StepOutput.Acknowledged)
            val completion = context.screens.completions.first()
            val screensBeforeRestart = context.screens.built.size

            completion.planAgain()

            val welcome = context.screens.built.last()
            assertEquals(screensBeforeRestart + 1, context.screens.built.size)
            assertEquals(OnboardingStepID("welcome"), welcome.step.id)
            assertEquals(OnboardingSession(), welcome.session)
            assertEquals(listOf(Event.SET_ROOT, Event.SET_ROOT), context.router.events.takeLast(2))
            assertEquals(1, context.router.stack.size)
            welcome.finish(StepOutput.Acknowledged)
            val transport = context.screens.built.last()
            assertEquals(OnboardingStepID("transport"), transport.step.id)
            assertEquals(null, transport.session.transportMode)
        }

    @Test
    fun `a repeated Plan again starts only one new plan`() =
        runTest {
            startAtSummary()
            context.screens.built
                .last()
                .finish(StepOutput.Acknowledged)
            val completion = context.screens.completions.first()
            val screensBeforeRestart = context.screens.built.size
            val eventsBefore = context.router.events.size

            completion.planAgain()
            completion.planAgain()

            assertEquals(screensBeforeRestart + 1, context.screens.built.size)
            assertEquals(eventsBefore + 1, context.router.events.size)
        }

    @Test
    fun `the completion-root index report does not rewind the finished flow`() =
        runTest {
            startAtSummary()
            context.screens.built
                .last()
                .finish(StepOutput.Acknowledged)
            val completion = context.screens.completions.first()

            context.router.simulateTopScreenReport(0)
            completion.planAgain()

            assertEquals(
                OnboardingStepID("welcome"),
                context.screens.built
                    .last()
                    .step.id,
            )
            assertEquals(
                OnboardingSession(),
                context.screens.built
                    .last()
                    .session,
            )
        }

    @Test
    fun `a stopped coordinator ignores Plan again from the completion screen it left behind`() =
        runTest {
            startAtSummary()
            context.screens.built
                .last()
                .finish(StepOutput.Acknowledged)
            val completion = context.screens.completions.first()
            val eventsAtStop = context.router.events.toList()

            context.coordinator.stop()
            completion.planAgain()

            assertEquals(eventsAtStop, context.router.events)
            assertTrue(context.screens.completions.size == 1)
        }

    private fun TestScope.startAtSummary() {
        context = CoordinatorContext(this)
        context.coordinator.start()
        runCurrent()
        context.provider.respond(context.definition)
        runCurrent()
        context.screens.built[0].finish(StepOutput.Acknowledged)
        context.screens.built[1].finish(StepOutput.TransportMode(TransportMode.BICYCLE))
        context.screens.built[2].finish(
            StepOutput.EquipmentReadiness(context.readiness(TransportMode.BICYCLE)),
        )
        context.screens.built[3].finish(StepOutput.ServiceArea(io.routeready.domain.ServiceArea.MIXED))
        val hours =
            WeeklyHours.create(
                java.math.BigDecimal("20"),
                context.config.weeklyHoursBounds,
            )!!
        context.screens.built[4].finish(StepOutput.WeeklyHours(hours))
        assertEquals(
            OnboardingStepID("summary"),
            context.screens.built
                .last()
                .step.id,
        )
    }
}
