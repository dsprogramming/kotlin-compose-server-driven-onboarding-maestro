package io.routeready.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.routeready.designsystem.artwork.Icon
import io.routeready.designsystem.theme.RouteReadyTheme
import io.routeready.designsystem.theme.Spacing
import androidx.compose.material3.Icon as MaterialIcon

/** The three sizes of an icon circle. */
enum class IconCircleSize(
    internal val diameter: Dp,
    internal val icon: Dp,
) {
    /** Selection cards and the input. */
    LARGE(60.dp, 34.dp),

    /** Feature rows and tiles. */
    MEDIUM(44.dp, 26.dp),

    /** Summary rows. */
    SMALL(34.dp, 21.dp),
}

/** A tinted icon on a round background. It repeats what the text beside it says, so it has no description. */
@Composable
fun IconCircle(
    icon: Icon,
    size: IconCircleSize,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
) {
    val colors = RouteReadyTheme.colors
    val background by animateSelection(if (isSelected) colors.iconBackgroundSelected else colors.iconBackground)
    val tint by animateSelection(if (isSelected) colors.iconSelected else colors.icon)
    Box(
        modifier = modifier.size(size.diameter).background(background, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        MaterialIcon(painterResource(icon.drawable), contentDescription = null, Modifier.size(size.icon), tint)
    }
}

@ComponentPreviews
@Composable
private fun IconCirclePreview() =
    PreviewSurface {
        listOf(false, true).forEach { isSelected ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.betweenCards)) {
                IconCircleSize.entries.forEach { IconCircle(Icon.BICYCLE, it, isSelected = isSelected) }
            }
        }
    }
