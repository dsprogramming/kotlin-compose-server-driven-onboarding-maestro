package io.routeready.feature.onboarding.scaffold

import androidx.compose.runtime.Composable
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.util.fastMap
import io.routeready.designsystem.theme.Spacing

/** The buttons of a step: side by side where the window is short, one under another everywhere else. */
@Composable
internal fun ScreenButtons(
    sideBySide: Boolean,
    buttons: @Composable () -> Unit,
) = Layout(buttons) { measurables, constraints ->
    val gap = Spacing.betweenButtons.roundToPx()
    val columns = if (sideBySide) measurables.size.coerceAtLeast(1) else 1
    val width = (constraints.maxWidth - gap * (columns - 1)) / columns
    val placeables = measurables.fastMap { it.measure(Constraints.fixedWidth(width.coerceAtLeast(0))) }
    val rows = placeables.chunked(columns)
    val height = rows.sumOf { row -> row.maxOf { it.height } } + gap * (rows.size - 1).coerceAtLeast(0)
    layout(constraints.maxWidth, height) {
        var y = 0
        for (row in rows) {
            row.forEachIndexed { index, button -> button.placeRelative(index * (width + gap), y) }
            y += row.maxOf { it.height } + gap
        }
    }
}
