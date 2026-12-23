package io.routeready.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.routeready.designsystem.artwork.Icon
import io.routeready.designsystem.theme.RouteReadyTheme
import io.routeready.designsystem.theme.Size
import androidx.compose.material3.Icon as MaterialIcon

/**
 * The visible Back control: the circle of the design inside the 48 dp touch area of Android.
 *
 * Over a scene the circle takes the color of the bubbles in the sky, because in dark the color of a card is almost the color of the sky.
 * [isOverScene] is read only while drawing, so a new plan of the screen does not recompose the control.
 */
@Composable
fun BackButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isOverScene: () -> Boolean = { false },
) {
    val colors = RouteReadyTheme.colors
    val interactions = remember { MutableInteractionSource() }
    Box(
        modifier =
            modifier
                .size(BackButtonTouchArea)
                .clickable(interactions, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(Size.minimumTouchTarget)
                    .clip(CircleShape)
                    .drawBehind { drawRect(if (isOverScene()) colors.sceneBubble else colors.card) }
                    .indication(interactions, ripple()),
            contentAlignment = Alignment.Center,
        ) {
            MaterialIcon(painterResource(Icon.BACK.drawable), contentDescription, tint = colors.textPrimary)
        }
    }
}

private val BackButtonTouchArea = 48.dp

/** Where a screen puts the control. The touch area reaches 2 beyond the circle, which is what the design measures. */
object BackButtonPlace {
    /** From the leading safe edge to the touch area; the circle starts at 16. */
    val start: Dp = 14.dp

    /** From the upper safe edge to the lower edge of the circle. */
    val bottom: Dp = Size.minimumTouchTarget + 2.dp
}

@ComponentPreviews
@Composable
private fun BackButtonPreview() = PreviewSurface { BackButton("Back", onClick = {}) }
