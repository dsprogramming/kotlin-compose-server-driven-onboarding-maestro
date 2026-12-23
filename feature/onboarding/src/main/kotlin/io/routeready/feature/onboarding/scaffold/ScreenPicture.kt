package io.routeready.feature.onboarding.scaffold

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.routeready.designsystem.artwork.Illustration
import io.routeready.designsystem.component.SceneSubject
import io.routeready.designsystem.layout.Arrangement
import io.routeready.designsystem.layout.SceneMetrics
import io.routeready.designsystem.layout.ScreenLayout
import io.routeready.designsystem.layout.TitleSize

/**
 * The one picture of a step, which is decoration in every arrangement.
 *
 * A wide window always shows the scene. One column has less room, so each step says what it shows there.
 */
@Immutable
internal data class ScreenPicture(
    val scene: SceneSubject,
    val inColumn: ColumnPicture = ColumnPicture.None,
) {
    /** An illustration above the title of a short phone leaves less room for the words. */
    fun titleSize(layout: ScreenLayout): TitleSize {
        val isUnderIllustration = (inColumn as? ColumnPicture.Drawn)?.placement == Placement.ABOVE_TITLE
        val isShortPhone = layout.arrangement == Arrangement.SHORT_COLUMN && layout.titleSize == TitleSize.REGULAR
        return if (isUnderIllustration && isShortPhone) TitleSize.SMALL else layout.titleSize
    }

    /**
     * The width a title leaves free for the subject of a scene behind it.
     *
     * It does not depend on whether the scene fits, because the title would otherwise wrap differently and change the answer.
     */
    fun titleEnd(layout: ScreenLayout): Dp = if (standsBehindTitle(layout)) SceneMetrics.besideTitle else 0.dp

    /** Whether the scene shows behind the title when the content leaves room for it. */
    fun standsBehindTitle(layout: ScreenLayout): Boolean = inColumn == ColumnPicture.SceneBehindTitle && layout.reservesSceneBehindTitle
}

@Immutable
internal sealed interface ColumnPicture {
    data object None : ColumnPicture

    /** The scene, low, behind the title. For a step that has no illustration of its own. */
    data object SceneBehindTitle : ColumnPicture

    data class Drawn(
        val illustration: Illustration,
        val placement: Placement,
    ) : ColumnPicture
}

internal enum class Placement {
    /** Edge to edge at the very top. A lower scene replaces an illustration that does not fit whole. */
    UNDER_STATUS_BAR,

    /** At the top of the content, below the status bar. It may shrink a little. */
    ABOVE_TITLE,

    /** Standing directly above the buttons. */
    ABOVE_BUTTONS,

    /** In the middle of the space the content leaves free. */
    IN_FREE_SPACE,
}
