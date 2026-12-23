package io.routeready.navigation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class NavigationRouterSeamTest {
    @Test
    fun `a stack can be driven through the router seam`() {
        val router = FakeRouter()
        val navigation: NavigationRouter = router

        navigation.setRoot(NavigationScreen {})
        navigation.push(NavigationScreen {})

        assertEquals(2, router.stack.size)

        navigation.pop()

        assertEquals(1, router.stack.size)
    }

    @Test
    fun `returning to the root discards every screen above it in one move`() {
        val router = FakeRouter()
        val navigation: NavigationRouter = router
        val reported = mutableListOf<Int>()
        router.onTopScreenChanged = { reported.add(it) }

        navigation.setRoot(NavigationScreen {})
        navigation.push(NavigationScreen {})
        navigation.push(NavigationScreen {})
        navigation.popToRoot()

        assertEquals(1, router.stack.size)
        assertEquals(listOf(0), reported)
    }

    @Test
    fun `system Back reports the top screen index rather than the pop event`() {
        val router = FakeRouter()
        val reported = mutableListOf<Int>()
        router.onTopScreenChanged = { reported.add(it) }

        router.setRoot(NavigationScreen {})
        router.push(NavigationScreen {})
        router.push(NavigationScreen {})
        router.simulateSystemBack()
        router.simulateSystemBack()

        assertEquals(listOf(1, 0), reported)
    }

    @Test
    fun `pop on the root does nothing`() {
        val router = FakeRouter()
        val reported = mutableListOf<Int>()
        router.onTopScreenChanged = { reported.add(it) }
        router.setRoot(NavigationScreen {})

        router.pop()
        router.popToRoot()

        assertEquals(1, router.stack.size)
        assertTrue(reported.isEmpty())
    }

    private class FakeRouter : NavigationRouter {
        override var onTopScreenChanged: ((Int) -> Unit)? = null

        val stack = mutableListOf<NavigationScreen>()

        override fun setRoot(screen: NavigationScreen) {
            stack.clear()
            stack.add(screen)
        }

        override fun push(screen: NavigationScreen) {
            stack.add(screen)
        }

        override fun pop() {
            if (stack.size > 1) {
                stack.removeAt(stack.lastIndex)
                onTopScreenChanged?.invoke(stack.lastIndex)
            }
        }

        override fun popToRoot() {
            if (stack.size > 1) {
                stack.subList(1, stack.size).clear()
                onTopScreenChanged?.invoke(0)
            }
        }

        fun simulateSystemBack() {
            pop()
        }
    }
}
