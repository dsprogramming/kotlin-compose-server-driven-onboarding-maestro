package io.routeready.feature.onboarding

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.performScrollTo

/** Scrolls to a node that is part of scrolling content, and leaves a node outside it, such as a fixed button, where it is. */
internal fun SemanticsNodeInteraction.scrollToIfPossible(): SemanticsNodeInteraction {
    val scrolls = generateSequence(fetchSemanticsNode().parent) { it.parent }.any { SemanticsActions.ScrollBy in it.config }
    return if (scrolls) performScrollTo() else this
}
