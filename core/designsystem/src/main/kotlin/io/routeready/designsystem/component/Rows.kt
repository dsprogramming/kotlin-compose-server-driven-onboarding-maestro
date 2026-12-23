package io.routeready.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.routeready.designsystem.artwork.Icon
import io.routeready.designsystem.theme.RouteReadyTheme
import io.routeready.designsystem.theme.Size
import io.routeready.designsystem.theme.Spacing
import io.routeready.designsystem.theme.TextSize

/** Keeps rows apart when their text is higher than the lowest height of a row. The design does not name it, because its rows never grow. */
private val RowPadding = 4.dp

/** One statement with an icon, used inside an [InfoCard]. */
@Composable
fun FeatureRow(
    title: String,
    icon: Icon,
    modifier: Modifier = Modifier,
) = Row(
    modifier = modifier.fillMaxWidth().heightIn(min = Size.featureRow).padding(vertical = RowPadding),
    horizontalArrangement = Arrangement.spacedBy(Spacing.iconToLabel),
    verticalAlignment = Alignment.CenterVertically,
) {
    if (!TextSize.current.isAccessibilitySize) IconCircle(icon, IconCircleSize.MEDIUM)
    Text(
        text = title,
        modifier = Modifier.weight(1f),
        color = RouteReadyTheme.colors.textPrimary,
        style = RouteReadyTheme.typography.rowValue,
    )
}

/** A label and its value, used inside an [InfoCard]. Accessibility services read both as one item. */
@Composable
fun SummaryRow(
    label: String,
    value: String,
    icon: Icon,
    modifier: Modifier = Modifier,
    showsDivider: Boolean = true,
) {
    val colors = RouteReadyTheme.colors
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = Size.summaryRow)
                .drawBehind {
                    if (showsDivider) {
                        val thickness = Size.divider.toPx()
                        val y = size.height - thickness / 2
                        drawLine(colors.divider, Offset(0f, y), Offset(size.width, y), thickness)
                    }
                }.padding(vertical = RowPadding)
                .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Spacing.iconToLabelCompact),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!TextSize.current.isAccessibilitySize) IconCircle(icon, IconCircleSize.SMALL)
        LabelAndValue(Spacing.iconToLabelCompact, Modifier.weight(1f)) {
            Text(label, color = colors.textSecondary, style = RouteReadyTheme.typography.rowLabel)
            Text(value, color = colors.textPrimary, style = RouteReadyTheme.typography.rowValue)
        }
    }
}

/** An icon above a short label. A row of tiles shares its width equally. */
@Composable
fun IconTile(
    title: String,
    icon: Icon,
    modifier: Modifier = Modifier,
) = Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(Spacing.labelToField),
    horizontalAlignment = Alignment.CenterHorizontally,
) {
    IconCircle(icon, IconCircleSize.MEDIUM)
    ShrinkingText(
        text = title,
        style = RouteReadyTheme.typography.smallLabel,
        lines = 2,
        smallestScale = 0.8f,
        modifier = Modifier.padding(horizontal = Spacing.noteInset),
        color = RouteReadyTheme.colors.textPrimary,
    )
}

/** Places a label and its value at the two ends of one line, or one under the other when they do not fit. */
@Composable
private fun LabelAndValue(
    spacing: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) = Layout(content, modifier) { (label, value), constraints ->
    val width = constraints.maxWidth
    val fitsOnOneLine =
        width == Constraints.Infinity ||
            listOf(label, value).sumOf { it.maxIntrinsicWidth(Constraints.Infinity) } + spacing.roundToPx() <= width
    val loose = constraints.copy(minWidth = 0, minHeight = 0)
    val first = label.measure(loose)
    val second = value.measure(loose)
    val rowWidth = if (constraints.hasBoundedWidth) width else first.width + spacing.roundToPx() + second.width
    if (fitsOnOneLine) {
        val height = maxOf(first.height, second.height)
        layout(rowWidth, height) {
            first.placeRelative(0, (height - first.height) / 2)
            second.placeRelative(rowWidth - second.width, (height - second.height) / 2)
        }
    } else {
        layout(rowWidth, first.height + second.height) {
            first.placeRelative(0, 0)
            second.placeRelative(0, first.height)
        }
    }
}
