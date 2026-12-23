package io.routeready.feature.onboarding.scaffold

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.DpSize
import io.routeready.designsystem.artwork.IllustrationImage
import io.routeready.designsystem.component.BackButton
import io.routeready.designsystem.component.SceneBehindTitle
import io.routeready.designsystem.component.SceneView
import io.routeready.designsystem.layout.Arrangement
import io.routeready.designsystem.layout.ScreenLayout
import io.routeready.designsystem.theme.RouteReadyTheme
import io.routeready.designsystem.theme.Spacing
import io.routeready.designsystem.theme.TextSize
import androidx.compose.foundation.layout.Arrangement as Spaced

/**
 * The layout every step shares: a title, scrolling content, buttons, and a picture where there is room for one.
 *
 * [ScreenMeasurePolicy] measures the content, and [ScreenPlan] decides where everything goes.
 * The content keeps its place in the composition in every arrangement, so a window that changes size keeps the scroll position, the text input, and its focus.
 *
 * [onBack] is null on a screen without a Back control.
 * [keepsContentEndVisible] scrolls to the end of the content while it is set, so a message under a focused field is not left behind the keyboard.
 */
@Composable
internal fun OnboardingScaffold(
    screenTag: String,
    title: String,
    subtitle: String,
    picture: ScreenPicture,
    buttons: @Composable () -> Unit,
    density: ScreenDensity = ScreenDensity.REGULAR,
    onBack: (() -> Unit)? = null,
    keepsContentEndVisible: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) = RouteReadyTheme {
    BoxWithConstraints(Modifier.fillMaxSize().background(RouteReadyTheme.colors.background)) {
        val layout = ScreenLayout(DpSize(maxWidth, maxHeight), TextSize.current)
        val isSplit = layout.arrangement == Arrangement.SPLIT
        val covered = rememberCoveredEdges()
        val fold = foldTop()
        // Written while the screen is measured and read by its scrolling part, which is measured right after.
        var plan by remember { mutableStateOf<ScreenPlan?>(null) }
        val header = @Composable { ScreenHeader(screenTag, title, subtitle, picture, layout) }

        Layout(
            contents =
                listOf(
                    { ScenePart(picture, layout) },
                    { IllustrationPart(picture, layout) { it != Placement.ABOVE_TITLE } },
                    { if (isSplit) Column(verticalArrangement = Spaced.spacedBy(Spacing.titleToDescription)) { header() } },
                    {
                        ScrollingContent(
                            plan = remember { { checkNotNull(plan) } },
                            descriptionToContent = density.descriptionToContent,
                            keepsEndVisible = keepsContentEndVisible,
                            illustration = { IllustrationPart(picture, layout) { it == Placement.ABOVE_TITLE } },
                            header = { if (!isSplit) header() },
                            content = content,
                        )
                    },
                    { ScreenButtons(layout.putsButtonsSideBySide(isPartlyFolded = fold != null), buttons) },
                    {
                        onBack?.let {
                            // The scrolling part starts beside Back, so without an index a screen reader would come to Back after the content.
                            BackButton(
                                contentDescription = "Back",
                                onClick = it,
                                modifier = Modifier.semantics { traversalIndex = -1f },
                                isOverScene = { plan?.picture?.isUnderBack == true },
                            )
                        }
                    },
                ),
            measurePolicy =
                remember(layout, picture, density, covered, fold) {
                    ScreenMeasurePolicy(layout, picture, density, covered, fold) { plan = it }
                },
        )
    }
}

/** The title and the description, which the caller places one under the other. */
@Composable
private fun ScreenHeader(
    screenTag: String,
    title: String,
    subtitle: String,
    picture: ScreenPicture,
    layout: ScreenLayout,
) {
    val typography = RouteReadyTheme.typography
    Text(
        text = title,
        modifier = Modifier.padding(end = picture.titleEnd(layout)).testTag(screenTag).semantics { heading() },
        color = RouteReadyTheme.colors.textPrimary,
        style = picture.titleSize(layout).style(typography),
    )
    Text(
        text = subtitle,
        color = RouteReadyTheme.colors.textSecondary,
        style = layout.descriptionStyle(typography),
    )
}

/** The scene that this arrangement may show; the plan decides whether it does. */
@Composable
private fun ScenePart(
    picture: ScreenPicture,
    layout: ScreenLayout,
) {
    val replacesIllustration = (picture.inColumn as? ColumnPicture.Drawn)?.placement == Placement.UNDER_STATUS_BAR
    when {
        layout.arrangement == Arrangement.SPLIT -> {
            SceneView(picture.scene, showsSun = false)
        }

        layout.arrangement == Arrangement.STACKED || replacesIllustration -> {
            SceneView(picture.scene, showsSun = true, insets = WindowInsets.safeDrawing.asPaddingValues())
        }

        picture.standsBehindTitle(layout) -> {
            SceneBehindTitle(picture.scene)
        }
    }
}

@Composable
private fun IllustrationPart(
    picture: ScreenPicture,
    layout: ScreenLayout,
    belongsHere: (Placement) -> Boolean,
) {
    val isColumn = layout.arrangement == Arrangement.COLUMN || layout.arrangement == Arrangement.SHORT_COLUMN
    val drawn = picture.inColumn as? ColumnPicture.Drawn
    if (isColumn && drawn != null && belongsHere(drawn.placement)) IllustrationImage(drawn.illustration)
}

@Composable
private fun rememberCoveredEdges(): CoveredEdges {
    val now = WindowInsets.safeDrawing
    val withoutKeyboard = WindowInsets.systemBars.union(WindowInsets.displayCutout)
    return remember(now, withoutKeyboard) { CoveredEdges(now, withoutKeyboard) }
}
