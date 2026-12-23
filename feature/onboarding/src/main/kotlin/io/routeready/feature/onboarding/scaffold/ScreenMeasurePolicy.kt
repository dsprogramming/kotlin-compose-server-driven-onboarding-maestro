package io.routeready.feature.onboarding.scaffold

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MultiContentMeasurePolicy
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.routeready.designsystem.artwork.Illustration
import io.routeready.designsystem.layout.EdgeInsets
import io.routeready.designsystem.layout.ScreenGeometry
import io.routeready.designsystem.layout.ScreenLayout
import io.routeready.designsystem.theme.Size
import io.routeready.designsystem.theme.Spacing

/** What the bars, the cameras, and the keyboard cover, read during layout so a moving keyboard never recomposes a screen. */
internal class CoveredEdges(
    val now: WindowInsets,
    val withoutKeyboard: WindowInsets,
)

/**
 * Measures a screen, makes its plan, and places every part, all in one pass.
 *
 * The parts come in the order of [OnboardingScaffold]: the scene, the illustration, the title beside the controls, the scrolling content, the buttons, and Back.
 * A picture that the plan does not show is neither measured nor placed.
 */
internal class ScreenMeasurePolicy(
    private val layout: ScreenLayout,
    private val picture: ScreenPicture,
    private val screenDensity: ScreenDensity,
    private val covered: CoveredEdges,
    private val foldTop: Dp?,
    private val onPlan: (ScreenPlan) -> Unit,
) : MultiContentMeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<List<Measurable>>,
        constraints: Constraints,
    ): MeasureResult {
        val (scenes, illustrations, headers, contents, buttonRows) = measurables
        val back = measurables.last().firstOrNull()?.measure(Constraints())
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val geometry =
            ScreenGeometry(
                window = DpSize(width.toDp(), height.toDp()),
                insets = covered.now.edges(this, top = if (back == null) 0.dp else BACK_BOTTOM),
                foldTop = foldTop,
            )
        val column = layout.contentColumn(geometry)
        val columnWidth = column.width.roundToPx()
        val buttons = buttonRows.single().measure(Constraints.fixedWidth(columnWidth))
        val content = contents.single()
        val heights = ScreenHeights(content.minIntrinsicHeight(columnWidth).toDp(), buttons.height.toDp())
        val plan = ScreenPlan.of(layout, geometry, picture, screenDensity, heights)
        onPlan(plan)

        val rows = rows(plan, buttons.height)
        val contentWidth = if (plan.picture == ShownPicture.BesideControls) width - width / 2 else width
        val scrolling =
            content.measure(
                Constraints(
                    minWidth = contentWidth,
                    maxWidth = contentWidth,
                    // Under fixed buttons the whole space scrolls, not only the part the content fills.
                    minHeight = if (plan.pinsButtons) rows.contentLimit else 0,
                    maxHeight = rows.contentLimit,
                ),
            )
        val contentTop = rows.contentTop(scrolling.height)
        val drawing = drawPicture(plan, scenes, illustrations, contentTop, scrolling)
        val margins = layout.titleMargins(geometry.insets)
        val titleStart = (geometry.insets.start + margins.start).roundToPx()
        val header =
            headers.firstOrNull()?.measure(
                Constraints.fixedWidth((width / 2 - titleStart - margins.end.roundToPx()).coerceAtLeast(0)),
            )

        return layout(width, height) {
            drawing?.run { part.placeRelative(x, y) }
            header?.placeRelative(titleStart, (geometry.insets.top + plan.titleTop).roundToPx())
            scrolling.placeRelative(width - contentWidth, contentTop)
            buttons.placeRelative(column.start.roundToPx(), rows.buttonsTop(scrolling.height))
            back?.placeRelative((geometry.insets.start + BACK_START).roundToPx(), covered.now.getTop(this@measure))
        }
    }

    /** Where the scrolling content and the buttons stand, depending on how high the content turns out to be. */
    private class Rows(
        val contentLimit: Int,
        val contentTop: (Int) -> Int,
        val buttonsTop: (Int) -> Int,
    )

    private fun MeasureScope.rows(
        plan: ScreenPlan,
        buttonsHeight: Int,
    ): Rows {
        val geometry = plan.geometry
        val gap = plan.contentToButtons.roundToPx()
        val below = plan.buttonsToSafeArea.roundToPx()
        val top = maxOf(geometry.insets.top, plan.picture.heightAcrossTop).roundToPx()
        val bottom = geometry.window.height.roundToPx() - geometry.insets.bottom.roundToPx()
        val space = bottom - top - gap - buttonsHeight - below
        if (!plan.pinsButtons) {
            val free = { content: Int -> (space - content).coerceAtLeast(0) / 2 }
            return Rows(space.coerceAtLeast(0), { top + free(it) }, { top + free(it) + it + gap })
        }
        if (space >= SMALLEST_CONTENT.roundToPx()) return Rows(space, { top }, { bottom - below - buttonsHeight })
        // A keyboard in a low window leaves no room for both, so it covers the buttons and the field stays in sight.
        val resting = geometry.window.height.roundToPx() - covered.withoutKeyboard.getBottom(this)
        val buttonsTop = resting - below - buttonsHeight
        return Rows((minOf(bottom, buttonsTop - gap) - top).coerceAtLeast(0), { top }, { buttonsTop })
    }

    private class Drawing(
        val part: Placeable,
        val x: Int,
        val y: Int,
    )

    private fun MeasureScope.drawPicture(
        plan: ScreenPlan,
        scenes: List<Measurable>,
        illustrations: List<Measurable>,
        contentTop: Int,
        content: Placeable,
    ): Drawing? {
        val window = plan.geometry.window
        val width = window.width.roundToPx()

        fun across(
            part: Measurable,
            height: Int,
        ) = Drawing(part.measure(Constraints.fixed(width, height)), 0, 0)

        return when (val shown = plan.picture) {
            ShownPicture.None, is ShownPicture.AboveTitle -> {
                null
            }

            ShownPicture.BesideControls -> {
                Drawing(scenes.single().measure(Constraints.fixed(width / 2, window.height.roundToPx())), 0, 0)
            }

            is ShownPicture.SceneAcrossTop -> {
                across(scenes.single(), shown.height.roundToPx())
            }

            is ShownPicture.AcrossTop -> {
                across(illustrations.single(), shown.height.roundToPx())
            }

            ShownPicture.BehindTitle -> {
                across(scenes.single(), contentTop + content[TitleBottom])
            }

            is ShownPicture.AboveButtons -> {
                val size = Constraints.fixed(shown.illustration.widthIn(window.width).roundToPx(), shown.height.roundToPx())
                val part = illustrations.single().measure(size)
                val bottom = contentTop + content.height - shown.bottom.roundToPx()
                Drawing(part, (width - part.width) / 2, bottom - part.height)
            }
        }
    }

    private val ShownPicture.heightAcrossTop: Dp
        get() =
            when (this) {
                is ShownPicture.SceneAcrossTop -> height
                is ShownPicture.AcrossTop -> height
                else -> 0.dp
            }

    private fun Illustration.widthIn(window: Dp): Dp = if (isFullWidth) window else size.width

    private fun WindowInsets.edges(
        scope: MeasureScope,
        top: Dp,
    ): EdgeInsets =
        with(scope) {
            val left = getLeft(this, layoutDirection).toDp()
            val right = getRight(this, layoutDirection).toDp()
            val isLeftToRight = layoutDirection == LayoutDirection.Ltr
            EdgeInsets(
                start = if (isLeftToRight) left else right,
                top = getTop(this).toDp() + top,
                end = if (isLeftToRight) right else left,
                bottom = getBottom(this).toDp(),
            )
        }

    private companion object {
        /** The touch area of Back is 48, so its circle of 44 starts 2 further, at 16 from the edge. */
        val BACK_START = Spacing.cardLeading - 2.dp

        /** The lower edge of the circle, which is what the design measures the title from. */
        val BACK_BOTTOM = Size.minimumTouchTarget + 2.dp

        /** One field with its label and a message; with less than this the buttons give way to the keyboard. */
        val SMALLEST_CONTENT = 120.dp
    }
}
