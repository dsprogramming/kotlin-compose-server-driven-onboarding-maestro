package io.routeready.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import io.routeready.designsystem.artwork.Icon
import io.routeready.designsystem.theme.Motion
import io.routeready.designsystem.theme.RouteReadyTheme
import io.routeready.designsystem.theme.Size
import androidx.compose.material3.Icon as MaterialIcon

/** A selection changes its colors together and quickly, and at once while the system turns animations off. */
@Composable
internal fun animateSelection(color: Color): State<Color> =
    animateColorAsState(color, tween(Motion.SELECTION_MILLIS, easing = EaseOut), label = "selection")

/** The one mark for every choice; it is decoration, because the card itself reports its state. */
@Composable
internal fun SelectionMark(
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = RouteReadyTheme.colors
    val ring by animateSelection(if (isSelected) colors.accent else colors.radioBorder)
    val fill by animateSelection(if (isSelected) colors.accent else colors.accent.copy(alpha = 0f))
    Box(
        modifier =
            modifier
                .size(Size.selectionMark)
                .background(fill, CircleShape)
                .border(Size.selectionBorder, ring, CircleShape),
    ) {
        if (isSelected) {
            MaterialIcon(
                painter = painterResource(Icon.CHECK.drawable),
                contentDescription = null,
                modifier = Modifier.size(Size.selectionMark),
                tint = colors.buttonPrimaryText,
            )
        }
    }
}
