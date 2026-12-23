package io.routeready.feature.onboarding.scaffold

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import io.routeready.designsystem.artwork.Illustration
import io.routeready.designsystem.layout.Arrangement
import io.routeready.designsystem.layout.SceneMetrics
import io.routeready.designsystem.layout.ScreenGeometry
import io.routeready.designsystem.layout.ScreenLayout
import io.routeready.designsystem.layout.TitleSize
import io.routeready.designsystem.theme.Spacing

/** The picture that shows, which is never more than one. */
@Immutable
internal sealed interface ShownPicture {
    data object None : ShownPicture

    /** The scene on the leading half, with the title over it. */
    data object BesideControls : ShownPicture

    /** The scene across the top, with the [height] measured from the very edge of the window. */
    data class SceneAcrossTop(
        val height: Dp,
    ) : ShownPicture

    /** An illustration across the top, measured in the same way. */
    data class AcrossTop(
        val illustration: Illustration,
        val height: Dp,
    ) : ShownPicture

    data class AboveTitle(
        val illustration: Illustration,
        val height: Dp,
    ) : ShownPicture

    data object BehindTitle : ShownPicture

    /** Over the free end of the content, at the distance [bottom] from its lower edge. */
    data class AboveButtons(
        val illustration: Illustration,
        val height: Dp,
        val bottom: Dp,
    ) : ShownPicture
}

/**
 * The natural heights of the two parts of a screen, without the space around them.
 *
 * [content] covers the title, the description, and the content of the step; beside a picture it covers the content alone.
 */
@Immutable
internal data class ScreenHeights(
    val content: Dp,
    val buttons: Dp,
)

/**
 * Where everything on a screen goes, decided in one place from the window and from the size of the content.
 *
 * A plan never depends on an earlier plan: the measured heights leave out every distance the plan itself adds.
 * The same window and the same content therefore always give the same screen, whatever was shown before.
 */
@Immutable
internal data class ScreenPlan(
    val layout: ScreenLayout,
    val geometry: ScreenGeometry,
    val picture: ShownPicture,
    /** Between the Back control, the top of the safe area, or the picture above, and the title. */
    val titleTop: Dp,
    val titleSize: TitleSize,
    /** The width the title leaves free for the subject of a scene behind it. */
    val titleEnd: Dp,
    /** Whether the buttons stay at the bottom while the content scrolls above them. */
    val pinsButtons: Boolean,
    /** Above the first thing in the scrolling content. Beside a picture the title is not part of it. */
    val contentTop: Dp,
) {
    val contentToButtons: Dp
        get() = if (pinsButtons) Spacing.contentToButtons else Spacing.contentToButtonsBesidePicture

    val buttonsToSafeArea: Dp
        get() = if (pinsButtons) layout.buttonsToSafeArea else Spacing.contentToButtonsBesidePicture

    companion object {
        /** The upper inset of [geometry] covers the Back control too, where a screen shows one. */
        fun of(
            layout: ScreenLayout,
            geometry: ScreenGeometry,
            picture: ScreenPicture,
            density: ScreenDensity,
            heights: ScreenHeights,
        ): ScreenPlan {
            val shown = FreeSpace(layout, geometry, heights, density).pictureFor(picture)
            val titleTop = titleTop(shown, density)
            val contentTop =
                if (shown == ShownPicture.BesideControls) Spacing.contentToButtonsBesidePicture else titleTop
            return ScreenPlan(
                layout = layout,
                geometry = geometry,
                picture = shown,
                titleTop = titleTop,
                titleSize = titleSize(layout, picture),
                titleEnd = titleEnd(layout, picture),
                pinsButtons =
                    layout.pinsButtons(contentTop + heights.content, heights.buttons, geometry.safeHeight),
                contentTop = contentTop,
            )
        }

        private fun titleTop(
            shown: ShownPicture,
            density: ScreenDensity,
        ): Dp =
            when (shown) {
                is ShownPicture.SceneAcrossTop, is ShownPicture.AcrossTop -> Spacing.titleTop

                is ShownPicture.AboveTitle -> Spacing.illustrationToTitle

                ShownPicture.None, ShownPicture.BesideControls, ShownPicture.BehindTitle, is ShownPicture.AboveButtons,
                -> density.titleTop
            }

        /** An illustration above the title of a short phone leaves less room for the words. */
        private fun titleSize(
            layout: ScreenLayout,
            picture: ScreenPicture,
        ): TitleSize {
            val isUnderIllustration = (picture.inColumn as? ColumnPicture.Drawn)?.placement == Placement.ABOVE_TITLE
            val isShortPhone =
                layout.arrangement == Arrangement.SHORT_COLUMN && layout.titleSize == TitleSize.REGULAR
            return if (isUnderIllustration && isShortPhone) TitleSize.SMALL else layout.titleSize
        }

        /** Does not depend on whether the scene fits, because the title would otherwise wrap differently and change the answer. */
        private fun titleEnd(
            layout: ScreenLayout,
            picture: ScreenPicture,
        ): Dp {
            val reservesScene = picture.inColumn == ColumnPicture.SceneBehindTitle && layout.reservesSceneBehindTitle
            return if (reservesScene) SceneMetrics.besideTitle else 0.dp
        }
    }
}

/** What a screen has left after its text, its content, and its buttons, and which picture fits there. */
private class FreeSpace(
    private val layout: ScreenLayout,
    private val geometry: ScreenGeometry,
    private val heights: ScreenHeights,
    private val density: ScreenDensity,
) {
    fun pictureFor(picture: ScreenPicture): ShownPicture =
        when (layout.arrangement) {
            Arrangement.SPLIT -> {
                ShownPicture.BesideControls
            }

            Arrangement.STACKED -> {
                ShownPicture.SceneAcrossTop(layout.pictureHeight(geometry, needed(Spacing.titleTop)))
            }

            Arrangement.COLUMN, Arrangement.SHORT_COLUMN -> {
                when (val inColumn = picture.inColumn) {
                    ColumnPicture.None -> ShownPicture.None
                    ColumnPicture.SceneBehindTitle -> behindTitle()
                    is ColumnPicture.Drawn -> drawn(inColumn.illustration, inColumn.placement)
                }
            }
        }

    private fun drawn(
        illustration: Illustration,
        placement: Placement,
    ): ShownPicture {
        val height = illustration.heightFor(geometry.window.width)
        return when (placement) {
            Placement.UNDER_STATUS_BAR -> acrossTop(illustration, height)
            Placement.ABOVE_TITLE -> aboveTitle(illustration, height)
            Placement.ABOVE_BUTTONS -> aboveButtons(illustration, height)
            Placement.IN_FREE_SPACE -> inFreeSpace(illustration, height)
        }
    }

    private fun behindTitle(): ShownPicture =
        if (layout.reservesSceneBehindTitle && free(density.titleTop) >= 0.dp) {
            ShownPicture.BehindTitle
        } else {
            ShownPicture.None
        }

    private fun acrossTop(
        illustration: Illustration,
        height: Dp,
    ): ShownPicture {
        val available = free(Spacing.titleTop) + geometry.insets.top
        return when {
            available >= height -> ShownPicture.AcrossTop(illustration, height)
            available >= SceneMetrics.smallestHeight -> ShownPicture.SceneAcrossTop(min(available, SceneMetrics.shortHeight))
            else -> ShownPicture.None
        }
    }

    private fun aboveTitle(
        illustration: Illustration,
        height: Dp,
    ): ShownPicture {
        val available = free(Spacing.illustrationToTitle)
        return if (available >= height * SMALLEST_SCALE) {
            ShownPicture.AboveTitle(illustration, min(height, available))
        } else {
            ShownPicture.None
        }
    }

    private fun aboveButtons(
        illustration: Illustration,
        height: Dp,
    ): ShownPicture {
        // The free space already ends some distance above the buttons, so only the rest is added here.
        val bottom = Spacing.illustrationToButtons - Spacing.contentToButtons
        val drawn = height - illustration.emptyTopFor(geometry.window.width)
        return if (free(density.titleTop) >= drawn + bottom + Spacing.illustrationClearance) {
            ShownPicture.AboveButtons(illustration, height, bottom)
        } else {
            ShownPicture.None
        }
    }

    private fun inFreeSpace(
        illustration: Illustration,
        height: Dp,
    ): ShownPicture {
        val available = free(density.titleTop)
        return if (available >= height + Spacing.illustrationClearance * 2) {
            ShownPicture.AboveButtons(illustration, height, bottom = (available - height) / 2)
        } else {
            ShownPicture.None
        }
    }

    /** What the text, the content, and the buttons need when nothing scrolls. */
    private fun needed(titleTop: Dp): Dp =
        titleTop + heights.content + Spacing.contentToButtons + heights.buttons + layout.buttonsToSafeArea

    /** Negative when the content has to scroll. */
    private fun free(titleTop: Dp): Dp = geometry.safeHeight - needed(titleTop)

    private companion object {
        /** The share of its height an illustration above the title keeps at least. It may shrink, because it does not have to reach the edges. */
        const val SMALLEST_SCALE = 0.6f
    }
}
