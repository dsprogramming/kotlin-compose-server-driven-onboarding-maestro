package io.routeready.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import io.routeready.designsystem.R

/** Every text style the design names, at the default text size. */
@Immutable
data class TypographyTokens(
    val screenTitle: TextStyle,
    /** The title on the completion screen of a short window. */
    val screenTitleSmall: TextStyle,
    /** The title beside or under a picture on an unfolded phone. */
    val screenTitleMedium: TextStyle,
    /** The title under a picture on a tablet. */
    val screenTitleLarge: TextStyle,
    /** The title beside a picture on a tablet. */
    val screenTitleExtraLarge: TextStyle,
    val description: TextStyle,
    /** The description on a tablet. */
    val descriptionLarge: TextStyle,
    val cardLabel: TextStyle,
    val button: TextStyle,
    val bigNumber: TextStyle,
    val inputValue: TextStyle,
    /** Field labels, feature rows, and row values. */
    val rowValue: TextStyle,
    val rowLabel: TextStyle,
    val cardCaption: TextStyle,
    val note: TextStyle,
    val smallLabel: TextStyle,
)

/** One variable font file holds the three weights of the design; its license is in `licenses/Nunito-OFL.txt`. */
internal val Nunito =
    FontFamily(
        nunito(FontWeight.Normal),
        nunito(FontWeight.Bold),
        nunito(FontWeight.ExtraBold),
    )

internal val RouteReadyTypographyTokens =
    TypographyTokens(
        screenTitle = title(size = 34, lineHeight = 40),
        screenTitleSmall = title(size = 30, lineHeight = 36),
        screenTitleMedium = title(size = 36, lineHeight = 42),
        screenTitleLarge = title(size = 44, lineHeight = 52),
        screenTitleExtraLarge = title(size = 46, lineHeight = 54),
        description = style(size = 18, lineHeight = 25, weight = FontWeight.Normal),
        descriptionLarge = style(size = 20, lineHeight = 28, weight = FontWeight.Normal),
        cardLabel = style(size = 20, lineHeight = 26, weight = FontWeight.Bold),
        button = style(size = 19, lineHeight = 24, weight = FontWeight.Bold),
        bigNumber = style(size = 38, lineHeight = 48, weight = FontWeight.ExtraBold, tracking = -0.6),
        inputValue = style(size = 28, lineHeight = 34, weight = FontWeight.ExtraBold),
        rowValue = style(size = 17, lineHeight = 22, weight = FontWeight.Bold),
        rowLabel = style(size = 17, lineHeight = 22, weight = FontWeight.Normal),
        cardCaption = style(size = 15, lineHeight = 20, weight = FontWeight.Normal),
        note = style(size = 14, lineHeight = 19, weight = FontWeight.Normal),
        smallLabel = style(size = 14, lineHeight = 19, weight = FontWeight.Bold),
    )

private fun nunito(weight: FontWeight): Font =
    Font(
        resId = R.font.nunito,
        weight = weight,
        variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
    )

private fun title(
    size: Int,
    lineHeight: Int,
): TextStyle = style(size, lineHeight, FontWeight.ExtraBold, tracking = -0.4)

/** The line is centered in its height and has no extra font padding, as the design measures it. */
private fun style(
    size: Int,
    lineHeight: Int,
    weight: FontWeight,
    tracking: Double = 0.0,
): TextStyle =
    TextStyle(
        fontFamily = Nunito,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = tracking.sp,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        lineHeightStyle =
            LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None,
            ),
    )
