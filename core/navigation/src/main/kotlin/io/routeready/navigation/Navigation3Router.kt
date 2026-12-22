package io.routeready.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay

class Navigation3Router : NavigationRouter {
    private val backStack = mutableStateListOf<NavigationScreen>()

    override var onTopScreenChanged: ((Int) -> Unit)? = null

    override fun setRoot(screen: NavigationScreen) {
        backStack.clear()
        backStack.add(screen)
        reportTop()
    }

    override fun push(screen: NavigationScreen) {
        backStack.add(screen)
        reportTop()
    }

    override fun pop() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
            reportTop()
        }
    }

    override fun popToRoot() {
        if (backStack.size > 1) {
            backStack.subList(1, backStack.size).clear()
            reportTop()
        }
    }

    @Composable
    fun Host(modifier: Modifier = Modifier) {
        if (backStack.isNotEmpty()) {
            NavDisplay(
                backStack = backStack,
                modifier = modifier,
                onBack = ::pop,
                entryProvider = { screen -> NavEntry(screen) { screen.Content() } },
            )
        }
    }

    private fun reportTop() {
        if (backStack.isNotEmpty()) {
            onTopScreenChanged?.invoke(backStack.lastIndex)
        }
    }
}
