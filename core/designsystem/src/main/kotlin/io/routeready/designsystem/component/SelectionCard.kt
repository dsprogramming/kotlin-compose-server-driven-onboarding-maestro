package io.routeready.designsystem.component

import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import io.routeready.designsystem.artwork.Icon
import io.routeready.designsystem.theme.RouteReadyTheme

/** One option of a group from which a person picks a single one. Accessibility services announce a radio button. */
@Composable
fun SelectionCard(
    title: String,
    icon: Icon,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) = SelectionCard(
    title = title,
    icon = icon,
    isSelected = selected,
    interaction = Modifier.selectable(selected, role = Role.RadioButton, onClick = onClick),
    modifier = modifier,
)

/** One item that a person confirms on its own. Accessibility services announce a checkbox. */
@Composable
fun SelectionCard(
    title: String,
    icon: Icon,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) = SelectionCard(
    title = title,
    icon = icon,
    isSelected = checked,
    interaction = Modifier.toggleable(checked, role = Role.Checkbox, onValueChange = onCheckedChange),
    modifier = modifier,
)

@Composable
private fun SelectionCard(
    title: String,
    icon: Icon,
    isSelected: Boolean,
    modifier: Modifier,
    interaction: Modifier,
) = OutlinedCard(icon, isHighlighted = isSelected, modifier, interaction) {
    Text(
        text = title,
        modifier = Modifier.weight(1f),
        color = RouteReadyTheme.colors.textPrimary,
        style = RouteReadyTheme.typography.cardLabel,
    )
    SelectionMark(isSelected)
}

@ComponentPreviews
@Composable
private fun SelectionCardPreview() =
    PreviewSurface {
        SelectionCard("Bicycle or e-bike", Icon.BICYCLE, selected = false, onClick = {})
        SelectionCard("Bicycle or e-bike", Icon.BICYCLE, selected = true, onClick = {})
        SelectionCard("Insulated delivery bag that needs two lines", Icon.BAG, checked = true, onCheckedChange = {})
    }
