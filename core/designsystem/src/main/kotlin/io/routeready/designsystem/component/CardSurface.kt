package io.routeready.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import io.routeready.designsystem.artwork.Icon
import io.routeready.designsystem.theme.Radius
import io.routeready.designsystem.theme.RouteReadyTheme
import io.routeready.designsystem.theme.Size
import io.routeready.designsystem.theme.Spacing
import io.routeready.designsystem.theme.TextSize

internal val CardShape = RoundedCornerShape(Radius.card)

/**
 * The surface shared by a selection card and the input: a large icon, the content, and a border that marks a selected or focused one.
 *
 * The border keeps its space while it is invisible, so selecting a card never moves its content.
 * [interaction] is applied inside the rounded shape, so a ripple stays within the card.
 */
@Composable
internal fun OutlinedCard(
    icon: Icon,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier,
    interaction: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = RouteReadyTheme.colors
    val border by animateSelection(
        if (isHighlighted) colors.selectionBorder else colors.selectionBorder.copy(alpha = 0f),
    )
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = Size.selectionCard)
                .clip(CardShape)
                .background(colors.card)
                .then(interaction)
                .border(Size.selectionBorder, border, CardShape)
                .padding(Size.selectionBorder)
                .padding(
                    start = Spacing.cardLeading,
                    top = Spacing.cardRowsVertical,
                    end = Spacing.cardTrailing,
                    bottom = Spacing.cardRowsVertical,
                ),
        horizontalArrangement = Arrangement.spacedBy(Spacing.iconToLabel),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The icon repeats the label, so at accessibility sizes the words get its room.
        if (!TextSize.current.isAccessibilitySize) {
            IconCircle(icon, IconCircleSize.LARGE, isSelected = isHighlighted)
        }
        content()
    }
}
