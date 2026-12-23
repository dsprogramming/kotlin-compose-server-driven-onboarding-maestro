package io.routeready.feature.onboarding.scaffold

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.HorizontalAlignmentLine
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MultiContentMeasurePolicy
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import io.routeready.designsystem.layout.SceneMetrics
import io.routeready.designsystem.theme.Spacing

/** The lower edge of the title, which is where the road of a scene behind it ends. */
internal val TitleBottom = HorizontalAlignmentLine(::maxOf)

/**
 * The part of a screen that scrolls when it does not fit: the title, the description, and the content of the step.
 *
 * It takes the whole width of its space, so a drag beside the column scrolls too and nothing is cut at the margins.
 * Asked for its intrinsic height at the width of the column, it answers without the distances that the plan adds, as [ScreenHeights] requires.
 * [plan] is read during layout only; the parent sets it before it measures this part.
 */
@Composable
internal fun ScrollingContent(
    plan: () -> ScreenPlan,
    descriptionToContent: Dp,
    keepsEndVisible: Boolean,
    illustration: @Composable () -> Unit,
    header: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scroll = rememberScrollState()
    if (keepsEndVisible) {
        LaunchedEffect(scroll) { snapshotFlow { scroll.maxValue }.collect(scroll::scrollTo) }
    }
    Layout(
        contents = listOf(illustration, header, { Column(content = content) }),
        modifier = Modifier.verticalScroll(scroll),
        measurePolicy = remember(plan, descriptionToContent) { ScrollingContentPolicy(plan, descriptionToContent) },
    )
}

private class ScrollingContentPolicy(
    private val plan: () -> ScreenPlan,
    private val descriptionToContent: Dp,
) : MultiContentMeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<List<Measurable>>,
        constraints: Constraints,
    ): MeasureResult {
        val (illustrations, header, content) = measurables
        val plan = plan()
        val column = plan.layout.contentColumn(plan.geometry)
        val windowWidth =
            plan.geometry.window.width
                .roundToPx()
        val columnConstraints = Constraints.fixedWidth(column.width.roundToPx())

        val illustration =
            (plan.picture as? ShownPicture.AboveTitle)?.let { picture ->
                val size = picture.illustration.size
                val height = picture.height.roundToPx()
                illustrations.single().measure(Constraints.fixed((height * (size.width / size.height)).toInt(), height))
            }
        val texts = header.map { it.measure(columnConstraints) }
        val body = content.single().measure(columnConstraints)

        val top = (illustration?.height ?: 0) + plan.contentTop.roundToPx()
        val height = top + gaps(texts.size) + texts.sumOf { it.height } + body.height
        val titleHeight = texts.firstOrNull()?.height ?: 0
        // The road under the title takes its height from the space above, so the scene never moves the content.
        val titleShift = if (plan.picture == ShownPicture.BehindTitle) SceneMetrics.belowTitle.roundToPx() else 0
        // The space of this part ends at the end of the window, which on a split screen is not where it starts.
        val columnX = column.start.roundToPx() - (windowWidth - constraints.maxWidth)

        return layout(constraints.maxWidth, maxOf(height, constraints.minHeight), mapOf(TitleBottom to top + titleHeight)) {
            illustration?.placeRelative((constraints.maxWidth - illustration.width) / 2, 0)
            var y = top
            texts.forEachIndexed { index, text ->
                text.placeRelative(columnX, if (index == 0) y - titleShift else y)
                y += text.height + gapAfterText(index, texts.size)
            }
            body.placeRelative(columnX, y)
        }
    }

    override fun IntrinsicMeasureScope.minIntrinsicHeight(
        measurables: List<List<IntrinsicMeasurable>>,
        width: Int,
    ): Int {
        val (_, header, content) = measurables
        return gaps(header.size) + (header + content).sumOf { it.minIntrinsicHeight(width) }
    }

    private fun Density.gaps(texts: Int): Int = (0 until texts).sumOf { gapAfterText(it, texts) }

    private fun Density.gapAfterText(
        index: Int,
        texts: Int,
    ): Int = (if (index == texts - 1) descriptionToContent else Spacing.titleToDescription).roundToPx()
}
