package io.routeready.feature.onboarding.scaffold

import androidx.compose.ui.unit.Dp
import io.routeready.designsystem.theme.Spacing

/** How much air a screen keeps around its title and description. */
internal enum class ScreenDensity(
    val titleTop: Dp,
    val descriptionToContent: Dp,
) {
    REGULAR(Spacing.titleTop, Spacing.descriptionToContent),

    /** For the screens that show an information card. */
    COMPACT(Spacing.titleTop, Spacing.descriptionToContentCompact),

    /** For the summary, which has the most content to fit. */
    TIGHT(Spacing.titleTopCompact, Spacing.descriptionToContentCompact),
}
