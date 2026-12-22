package io.routeready.feature.onboarding

import io.routeready.domain.LoadOnboardingUseCase
import io.routeready.domain.OnboardingConfig
import io.routeready.domain.OnboardingFlow
import io.routeready.domain.OnboardingSession
import io.routeready.domain.OnboardingStep
import io.routeready.domain.StepOutput
import io.routeready.navigation.NavigationRouter
import io.routeready.navigation.NavigationScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext

typealias OnboardingScreenBuilder = (
    OnboardingStep,
    OnboardingSession,
    OnboardingConfig,
    (StepOutput) -> Unit,
    (OnboardingNavigationRequest) -> Unit,
) -> NavigationScreen

typealias OnboardingLoadingScreenBuilder = () -> NavigationScreen

typealias OnboardingCompletionScreenBuilder = (
    OnboardingSession,
    OnboardingConfig,
    () -> Unit,
) -> NavigationScreen

class OnboardingCoordinator(
    private val router: NavigationRouter,
    private val loadOnboarding: LoadOnboardingUseCase,
    private val makeLoadingScreen: OnboardingLoadingScreenBuilder,
    private val makeScreen: OnboardingScreenBuilder,
    private val makeCompletionScreen: OnboardingCompletionScreenBuilder,
    private val onFinish: (OnboardingSession) -> Unit,
    private val scope: CoroutineScope,
) {
    private var flow: OnboardingFlow? = null
    private var config: OnboardingConfig? = null
    private var screenStack: List<Int> = emptyList()
    private var activeScreenID: Int? = null
    private var activeLoadID: Int? = null
    private var screensBuilt = 0
    private var loadsStarted = 0
    private var loadTask: Job? = null

    fun start() {
        router.onTopScreenChanged = ::topScreenChanged
        beginLoading()
    }

    fun stop() {
        loadTask?.cancel()
        loadTask = null
        activeLoadID = null
        activeScreenID = null
        router.onTopScreenChanged = null
    }

    private fun beginLoading() {
        loadTask?.cancel()
        loadsStarted += 1
        val loadID = loadsStarted
        activeLoadID = loadID
        activeScreenID = null
        flow = null
        config = null
        screenStack = emptyList()
        router.setRoot(makeLoadingScreen())
        loadTask =
            scope.launch {
                loadAndPresent(loadID)
            }
    }

    private suspend fun loadAndPresent(loadID: Int) {
        val definition = loadOnboarding()
        coroutineContext.ensureActive()
        if (activeLoadID != loadID) {
            return
        }
        flow = OnboardingFlow(definition.flow)
        config = definition.config
        activeLoadID = null
        val presentation = currentScreen() ?: return
        screenStack = listOf(presentation.id)
        activeScreenID = presentation.id
        router.setRoot(presentation.screen)
    }

    private fun stepFinished(
        output: StepOutput,
        from: Int,
    ) {
        if (activeScreenID != from) {
            return
        }
        val flow = flow ?: return
        activeScreenID = null
        val next = flow.advance(output)
        if (next == null) {
            presentCompletion()
            onFinish(flow.session)
            return
        }
        val presentation = currentScreen() ?: return
        screenStack = screenStack + presentation.id
        activeScreenID = presentation.id
        router.push(presentation.screen)
    }

    private fun presentCompletion() {
        val flow = flow ?: return
        val config = config ?: return
        val screenID = nextScreenID()
        screenStack = emptyList()
        activeScreenID = screenID
        router.setRoot(
            makeCompletionScreen(flow.session, config) {
                planAgain(screenID)
            },
        )
    }

    private fun planAgain(from: Int) {
        if (activeScreenID != from || flow == null) {
            return
        }
        flow?.restart()
        val presentation = currentScreen() ?: return
        screenStack = listOf(presentation.id)
        activeScreenID = presentation.id
        router.setRoot(presentation.screen)
    }

    private fun navigationRequested(
        request: OnboardingNavigationRequest,
        from: Int,
    ) {
        if (activeScreenID != from || screenStack.size <= 1) {
            return
        }
        when (request) {
            OnboardingNavigationRequest.PREVIOUS_STEP -> router.pop()
            OnboardingNavigationRequest.FIRST_STEP -> router.popToRoot()
        }
    }

    private fun topScreenChanged(index: Int) {
        val flow = flow ?: return
        if (index >= flow.cursor || index !in screenStack.indices) {
            return
        }
        flow.rewind(index)
        screenStack = screenStack.subList(0, index + 1).toList()
        activeScreenID = screenStack[index]
    }

    private fun currentScreen(): ScreenPresentation? {
        val flow = flow ?: return null
        val config = config ?: return null
        val screenID = nextScreenID()
        val screen =
            makeScreen(
                flow.currentStep,
                flow.session,
                config,
                { output -> stepFinished(output, screenID) },
                { request -> navigationRequested(request, screenID) },
            )
        return ScreenPresentation(screen, screenID)
    }

    private fun nextScreenID(): Int = screensBuilt++

    private data class ScreenPresentation(
        val screen: NavigationScreen,
        val id: Int,
    )
}
