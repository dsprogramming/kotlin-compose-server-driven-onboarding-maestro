package io.routeready.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey

class NavigationScreen(
    private val content: @Composable () -> Unit,
) : NavKey {
    @Composable
    fun Content() {
        content()
    }
}

interface NavigationRouter {
    var onTopScreenChanged: ((Int) -> Unit)?

    fun setRoot(screen: NavigationScreen)

    fun push(screen: NavigationScreen)

    fun pop()

    fun popToRoot()
}
