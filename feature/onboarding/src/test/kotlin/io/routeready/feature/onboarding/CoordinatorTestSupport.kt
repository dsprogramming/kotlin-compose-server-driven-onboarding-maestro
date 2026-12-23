package io.routeready.feature.onboarding

import io.routeready.domain.CapacityConfiguration
import io.routeready.domain.EquipmentConfiguration
import io.routeready.domain.EquipmentItem
import io.routeready.domain.EquipmentReadiness
import io.routeready.domain.LoadOnboardingUseCase
import io.routeready.domain.OnboardingConfig
import io.routeready.domain.OnboardingDefinition
import io.routeready.domain.OnboardingDefinitionProviding
import io.routeready.domain.OnboardingFlowValidator
import io.routeready.domain.OnboardingSession
import io.routeready.domain.OnboardingStep
import io.routeready.domain.OnboardingStepID
import io.routeready.domain.OnboardingStepKind
import io.routeready.domain.ServiceArea
import io.routeready.domain.StepOutput
import io.routeready.domain.TransportMode
import io.routeready.domain.WeeklyHoursBounds
import io.routeready.navigation.NavigationRouter
import io.routeready.navigation.NavigationScreen
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import java.math.BigDecimal

internal class CoordinatorContext(
    scope: CoroutineScope,
) {
    val router = FakeRouter()
    val provider = GatedDefinitionProvider()
    val screens = ScreenFactory()
    val finished = mutableListOf<OnboardingSession>()
    val definition = makeDefinition()
    val config = definition.config
    val coordinator =
        OnboardingCoordinator(
            router = router,
            loadOnboarding = LoadOnboardingUseCase(provider),
            makeLoadingScreen = screens::makeLoadingScreen,
            makeScreen = screens::makeScreen,
            makeCompletionScreen = screens::makeCompletionScreen,
            onFinish = { finished.add(it) },
            scope = scope,
        )

    fun readiness(transportMode: TransportMode): EquipmentReadiness =
        EquipmentReadiness.create(
            transportMode,
            config.equipment.itemsFor(transportMode).toSet(),
            config.equipment,
        )!!
}

internal class FakeRouter : NavigationRouter {
    enum class Event {
        SET_ROOT,
        PUSH,
        POP,
        POP_TO_ROOT,
    }

    override var onTopScreenChanged: ((Int) -> Unit)? = null
    val stack = mutableListOf<NavigationScreen>()
    val events = mutableListOf<Event>()

    override fun setRoot(screen: NavigationScreen) {
        stack.clear()
        stack.add(screen)
        events.add(Event.SET_ROOT)
    }

    override fun push(screen: NavigationScreen) {
        stack.add(screen)
        events.add(Event.PUSH)
    }

    override fun pop() {
        if (stack.size <= 1) {
            return
        }
        stack.removeAt(stack.lastIndex)
        events.add(Event.POP)
        onTopScreenChanged?.invoke(stack.lastIndex)
    }

    override fun popToRoot() {
        if (stack.size <= 1) {
            return
        }
        stack.subList(1, stack.size).clear()
        events.add(Event.POP_TO_ROOT)
        onTopScreenChanged?.invoke(0)
    }

    fun simulateSystemBack() {
        pop()
    }

    fun simulateTopScreenReport(index: Int) {
        onTopScreenChanged?.invoke(index)
    }
}

internal class GatedDefinitionProvider : OnboardingDefinitionProviding {
    private val pending = ArrayDeque<CompletableDeferred<OnboardingDefinition>>()
    var requestCount: Int = 0
        private set

    override suspend fun definition(): OnboardingDefinition {
        requestCount += 1
        val gate = CompletableDeferred<OnboardingDefinition>()
        pending.addLast(gate)
        return gate.await()
    }

    fun respond(definition: OnboardingDefinition) {
        pending.removeFirst().complete(definition)
    }
}

internal class ScreenFactory {
    data class Built(
        val step: OnboardingStep,
        val session: OnboardingSession,
        val screen: NavigationScreen,
        val finish: (StepOutput) -> Unit,
        val navigate: (OnboardingNavigationRequest) -> Unit,
    )

    data class Completion(
        val session: OnboardingSession,
        val screen: NavigationScreen,
        val planAgain: () -> Unit,
    )

    val built = mutableListOf<Built>()
    val completions = mutableListOf<Completion>()

    fun makeLoadingScreen(): NavigationScreen = NavigationScreen {}

    fun makeScreen(
        step: OnboardingStep,
        session: OnboardingSession,
        config: OnboardingConfig,
        onFinish: (StepOutput) -> Unit,
        onNavigate: (OnboardingNavigationRequest) -> Unit,
    ): NavigationScreen {
        val screen = NavigationScreen {}
        built.add(Built(step, session, screen, onFinish, onNavigate))
        return screen
    }

    fun makeCompletionScreen(
        session: OnboardingSession,
        config: OnboardingConfig,
        onPlanAgain: () -> Unit,
    ): NavigationScreen {
        val screen = NavigationScreen {}
        completions.add(Completion(session, screen, onPlanAgain))
        return screen
    }
}

internal fun makeDefinition(prefix: String = ""): OnboardingDefinition {
    val steps =
        listOf(
            step(prefix + "welcome", OnboardingStepKind.Welcome),
            step(prefix + "transport", OnboardingStepKind.TransportMode(TransportMode.entries)),
            step(prefix + "equipment", OnboardingStepKind.EquipmentReadiness),
            step(prefix + "area", OnboardingStepKind.ServiceArea(ServiceArea.entries)),
            step(prefix + "hours", OnboardingStepKind.WeeklyHours),
            step(prefix + "summary", OnboardingStepKind.CapacitySummary),
        )
    return OnboardingDefinition(
        flow = OnboardingFlowValidator().validate(steps),
        config = makeConfig(),
    )
}

private fun step(
    id: String,
    kind: OnboardingStepKind,
): OnboardingStep = OnboardingStep(OnboardingStepID(id), kind)

private fun makeConfig(): OnboardingConfig {
    val equipment =
        EquipmentConfiguration.create(
            mapOf(
                TransportMode.BICYCLE to listOf(EquipmentItem.INSULATED_DELIVERY_BAG, EquipmentItem.PHONE_MOUNT),
                TransportMode.SCOOTER to listOf(EquipmentItem.INSULATED_DELIVERY_BAG, EquipmentItem.PROTECTIVE_HELMET),
                TransportMode.CAR to listOf(EquipmentItem.INSULATED_DELIVERY_BAG, EquipmentItem.VEHICLE_DOCUMENTS),
            ),
        )!!
    val capacity =
        CapacityConfiguration.create(
            baseStopsPerHour = BigDecimal("2"),
            transportMultipliers = TransportMode.entries.associateWith { BigDecimal.ONE },
            areaMultipliers = ServiceArea.entries.associateWith { BigDecimal.ONE },
        )!!
    return OnboardingConfig(
        weeklyHoursBounds = WeeklyHoursBounds.STANDARD,
        equipment = equipment,
        capacity = capacity,
    )
}
