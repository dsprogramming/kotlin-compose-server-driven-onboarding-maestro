package io.routeready.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import io.routeready.designsystem.artwork.Icon
import io.routeready.designsystem.artwork.Illustration
import io.routeready.designsystem.artwork.IllustrationImage
import io.routeready.designsystem.theme.RouteReadyTheme
import io.routeready.designsystem.theme.Size
import io.routeready.designsystem.theme.Spacing
import io.routeready.designsystem.theme.TextSize

/**
 * The plain rounded surface that groups rows or tiles. It has no action of its own.
 *
 * [sidePadding] is smaller than the default only for content that is centered and needs the width.
 */
@Composable
fun InfoCard(
    modifier: Modifier = Modifier,
    sidePadding: Dp = Spacing.infoCard,
    content: @Composable ColumnScope.() -> Unit,
) = Column(
    modifier =
        modifier
            .fillMaxWidth()
            .background(RouteReadyTheme.colors.card, CardShape)
            .padding(horizontal = sidePadding, vertical = Spacing.cardRowsVertical),
    content = content,
)

/**
 * The one card that stands out: a caption, a large value, and an illustration in the corner when there is room for it.
 *
 * The value arrives as content, so its owner can put a test tag on the text itself.
 */
@Composable
fun HighlightCard(
    caption: String,
    illustration: Illustration,
    modifier: Modifier = Modifier,
    value: @Composable () -> Unit,
) {
    val colors = RouteReadyTheme.colors
    val showsIllustration = !TextSize.current.isAboveDefault
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = Size.highlightCard)
                .clip(CardShape)
                .background(colors.highlight),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (showsIllustration) {
            // The artwork stands on the lower edge of the card, so the empty strip under its wheels is cut off.
            IllustrationImage(
                illustration = illustration,
                modifier =
                    Modifier
                        .matchParentSize()
                        .wrapContentSize(Alignment.BottomEnd, unbounded = true)
                        .padding(end = Spacing.betweenCards)
                        .offset(y = illustration.size.height * EMPTY_STRIP),
            )
        }
        // On a narrow phone the caption wraps beside the artwork, which the lowest height of the card has room for.
        val end = if (showsIllustration) Spacing.betweenCards + illustration.size.width * (1 - EMPTY_SIDE) else Spacing.highlightCard
        Column(Modifier.padding(start = Spacing.highlightCard, end = end).padding(vertical = Spacing.cardRowsVertical)) {
            Text(caption, color = colors.highlightSecondary, style = RouteReadyTheme.typography.cardCaption)
            CompositionLocalProvider(LocalContentColor provides colors.highlightText) {
                ProvideTextStyle(RouteReadyTheme.typography.bigNumber, value)
            }
        }
    }
}

/** Share of the height of the parcel artwork that is empty below its wheels. */
private const val EMPTY_STRIP = 0.09f

/** Share of the width of the parcel artwork beside the parcel, less a little air between it and the words. */
private const val EMPTY_SIDE = 0.15f

/** Small print under a card. */
@Composable
fun NoteText(
    text: String,
    modifier: Modifier = Modifier,
) = Text(
    text = text,
    modifier = modifier.padding(horizontal = Spacing.noteInset),
    color = RouteReadyTheme.colors.textSecondary,
    style = RouteReadyTheme.typography.note,
)

@ComponentPreviews
@Composable
private fun CardsPreview() =
    PreviewSurface {
        HighlightCard("Estimated weekly capacity", Illustration.PARCEL) { Text("48 stops") }
        InfoCard {
            FeatureRow("No account or personal details required", Icon.PRIVACY)
            FeatureRow("A practical weekly capacity estimate", Icon.CLOCK)
        }
        InfoCard {
            SummaryRow("Transport", "Bicycle or e-bike", Icon.BICYCLE)
            SummaryRow("Equipment", "4 confirmed items that need a second line", Icon.CHECK, showsDivider = false)
        }
        InfoCard(sidePadding = Spacing.noteInset) {
            Row(horizontalArrangement = Arrangement.SpaceEvenly) {
                IconTile("Bicycle", Icon.BICYCLE, Modifier.weight(1f))
                IconTile("Residential area", Icon.HOUSE, Modifier.weight(1f))
                IconTile("20 hours / week", Icon.CLOCK, Modifier.weight(1f))
            }
        }
        NoteText("This planning estimate is not a guarantee. Actual capacity varies with demand and traffic.")
    }
