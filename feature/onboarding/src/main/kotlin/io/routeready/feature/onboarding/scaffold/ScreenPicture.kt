package io.routeready.feature.onboarding.scaffold

import androidx.compose.runtime.Immutable
import io.routeready.designsystem.artwork.Illustration
import io.routeready.designsystem.component.SceneSubject

/**
 * The one picture of a step, which is decoration in every arrangement.
 *
 * A wide window always shows the scene. One column has less room, so each step says what it shows there.
 */
@Immutable
internal data class ScreenPicture(
    val scene: SceneSubject,
    val inColumn: ColumnPicture = ColumnPicture.None,
)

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
