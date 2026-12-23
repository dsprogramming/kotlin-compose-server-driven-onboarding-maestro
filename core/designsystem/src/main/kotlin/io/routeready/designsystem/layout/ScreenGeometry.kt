package io.routeready.designsystem.layout

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp

/** A distance for each edge, in the reading direction. */
@Immutable
data class EdgeInsets(
    val start: Dp = 0.dp,
    val top: Dp = 0.dp,
    val end: Dp = 0.dp,
    val bottom: Dp = 0.dp,
)

/**
 * The space a screen has right now: its window, the insets of each edge, and the fold when it divides the display.
 *
 * Every edge keeps its own inset, because a bar or a camera may stand on one side of the screen alone.
 * The keyboard makes the lower inset larger and leaves the [window] as it was.
 * [foldTop] is the distance from the top of the window to a fold that runs across it, while the device is partly folded.
 */
@Immutable
data class ScreenGeometry(
    val window: DpSize,
    val insets: EdgeInsets = EdgeInsets(),
    val foldTop: Dp? = null,
) {
    /** The height that no bar, camera, or keyboard covers. */
    val safeHeight: Dp get() = (window.height - insets.top - insets.bottom).coerceAtLeast(0.dp)
}
