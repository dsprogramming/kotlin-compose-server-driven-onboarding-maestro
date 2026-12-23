package io.routeready.designsystem.layout

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import io.routeready.designsystem.theme.Spacing
import io.routeready.designsystem.theme.TextSize
import io.routeready.designsystem.theme.TypographyTokens

/** The four ways to arrange the same content. */
enum class Arrangement {
    /** One column with stacked buttons, on most phones. */
    COLUMN,

    /** One column with buttons side by side, for a window that is short. */
    SHORT_COLUMN,

    /** The picture and the title on the leading half, the controls on the trailing half. */
    SPLIT,

    /** The picture across the top and a centered column under it. */
    STACKED,
}

/** Where the text and the controls stand, measured from the leading edge of the window. */
@Immutable
data class ContentColumn(
    val start: Dp,
    val width: Dp,
)

/** The size of a title, as a name that a test can compare. */
enum class TitleSize {
    SMALL,
    REGULAR,
    MEDIUM,
    LARGE,
    EXTRA_LARGE,
    ;

    fun style(typography: TypographyTokens): TextStyle =
        when (this) {
            SMALL -> typography.screenTitleSmall
            REGULAR -> typography.screenTitle
            MEDIUM -> typography.screenTitleMedium
            LARGE -> typography.screenTitleLarge
            EXTRA_LARGE -> typography.screenTitleExtraLarge
        }
}

/**
 * How a screen arranges its picture, its text, and its controls in the window it has.
 *
 * The choice depends on the size of the window, never on a device model or an orientation, so a resized window, an unfolded phone, and a tablet all follow the same rules.
 */
@Immutable
data class ScreenLayout(
    private val window: DpSize,
    private val textSize: TextSize,
) {
    private val isRegularWidth = window.width >= REGULAR_WIDTH && window.height >= REGULAR_HEIGHT

    private val isWiderThanTall = window.width > window.height

    /** Whether the window is tablet-sized, which gives larger titles and wider margins. */
    private val isRoomy = min(window.width, window.height) >= ROOMY_SIDE

    /** At accessibility text sizes the words need the whole width, so the picture gives it up. */
    val arrangement: Arrangement =
        when {
            isRegularWidth && !textSize.isAccessibilitySize && isWiderThanTall -> Arrangement.SPLIT
            isRegularWidth && !textSize.isAccessibilitySize -> Arrangement.STACKED
            window.height < SHORT_WINDOW -> Arrangement.SHORT_COLUMN
            else -> Arrangement.COLUMN
        }

    /** Follows the window and not the arrangement, so a title never gets smaller when large text removes the picture. */
    val titleSize: TitleSize =
        when {
            !isRegularWidth -> TitleSize.REGULAR
            !isRoomy -> TitleSize.MEDIUM
            isWiderThanTall -> TitleSize.EXTRA_LARGE
            else -> TitleSize.LARGE
        }

    fun descriptionStyle(typography: TypographyTokens): TextStyle =
        if (isRoomy && isRegularWidth) typography.descriptionLarge else typography.description

    /** The widest the text and the controls become. */
    val contentWidth: Dp = if (arrangement == Arrangement.SPLIT) 440.dp else 520.dp

    /** Between the buttons and the lower safe edge. */
    val buttonsToSafeArea: Dp =
        if (arrangement == Arrangement.STACKED && isRoomy) 48.dp else Spacing.buttonsToSafeArea

    /**
     * Whether two buttons share a line. Half a line of a short column is too narrow for a title in larger text.
     *
     * While the device [isPartlyFolded] the controls have only the part below the fold, where two lines of buttons would hide the content.
     */
    fun putsButtonsSideBySide(isPartlyFolded: Boolean): Boolean =
        when (arrangement) {
            Arrangement.SHORT_COLUMN -> !textSize.isAboveDefault
            Arrangement.STACKED -> isPartlyFolded
            Arrangement.COLUMN, Arrangement.SPLIT -> false
        }

    /** Whether a title leaves room for a scene behind it. In larger text the words would run into its subject. */
    val reservesSceneBehindTitle: Boolean = arrangement == Arrangement.COLUMN && !textSize.isAboveDefault

    /**
     * What to add on both sides of the content.
     *
     * An inset on one side, such as a camera, already counts as the margin of that side.
     * Beside a picture the leading side is the middle of the window, which has no inset.
     */
    fun contentMargins(insets: EdgeInsets): EdgeInsets =
        if (arrangement == Arrangement.SPLIT) {
            EdgeInsets(start = Spacing.besideFold, end = Spacing.besideFold.beyond(insets.end))
        } else {
            EdgeInsets(start = Spacing.screenEdge.beyond(insets.start), end = Spacing.screenEdge.beyond(insets.end))
        }

    /** The column of the content and the buttons, centered in the window or in its trailing half. */
    fun contentColumn(geometry: ScreenGeometry): ContentColumn {
        val margins = contentMargins(geometry.insets)
        val start = margins.start + if (arrangement == Arrangement.SPLIT) window.width / 2 else geometry.insets.start
        val available = (window.width - geometry.insets.end - margins.end - start).coerceAtLeast(0.dp)
        val width = min(contentWidth, available)
        return ContentColumn(start + (available - width) / 2, width)
    }

    /** What to add on both sides of the title on the leading half. */
    fun titleMargins(insets: EdgeInsets): EdgeInsets =
        EdgeInsets(start = (if (isRoomy) 56.dp else 40.dp).beyond(insets.start), end = Spacing.besideFold)

    /**
     * Whether the buttons stay at the bottom while the content scrolls above them.
     *
     * Beside a picture they follow the content instead, until a long list would push them off the screen.
     */
    fun pinsButtons(
        contentHeight: Dp,
        buttonsHeight: Dp,
        safeHeight: Dp,
    ): Boolean =
        arrangement != Arrangement.SPLIT ||
            contentHeight + buttonsHeight + Spacing.contentToButtonsBesidePicture * 2 > safeHeight

    /**
     * The height of the picture across the top of a stacked screen, measured from the top of the window.
     *
     * The picture takes what the controls leave, between a small and a large share of the window.
     * While the device is partly folded, it ends at the fold instead, so nothing crosses it.
     * [controlsHeight] is what the text, the controls, and the buttons need below the picture.
     */
    fun pictureHeight(
        geometry: ScreenGeometry,
        controlsHeight: Dp,
    ): Dp {
        val free = geometry.insets.top + geometry.safeHeight - controlsHeight
        val height = geometry.window.height
        return geometry.foldTop ?: free.coerceIn(height * SMALLEST_PICTURE, height * LARGEST_PICTURE)
    }

    private fun Dp.beyond(inset: Dp): Dp = (this - inset).coerceAtLeast(0.dp)

    companion object {
        /** One field with its label and a message; with less than this the buttons give way to the keyboard. */
        val smallestContentHeight: Dp = 120.dp

        private val REGULAR_WIDTH = 600.dp
        private val REGULAR_HEIGHT = 480.dp
        private val SHORT_WINDOW = 700.dp
        private val ROOMY_SIDE = 700.dp
        private const val SMALLEST_PICTURE = 0.22f
        private const val LARGEST_PICTURE = 0.39f
    }
}

/** Sizes of a scene in a one-column screen. */
object SceneMetrics {
    val shortHeight: Dp = 188.dp

    val smallestHeight: Dp = 140.dp

    /** The width a title leaves free for the subject beside it. It is less than the subject takes, so a title keeps two lines on a narrow phone. */
    val besideTitle: Dp = 112.dp

    /** From the last line of the title to the lower edge of the road under it. */
    val belowTitle: Dp = 14.dp
}
