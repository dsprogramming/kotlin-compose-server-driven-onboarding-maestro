package io.routeready.designsystem.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Every distance the design names, measured on a 390 x 844 screen; they do not scale with the window. */
object Spacing {
    /** Margin between the screen edge and its content. */
    val screenEdge: Dp = 24.dp

    /** Between the Back control and the title, and between a picture across the top and the title. */
    val titleTop: Dp = 24.dp

    /** The same distance on the summary, which has the most content to fit. */
    val titleTopCompact: Dp = 18.dp

    /** Between the completion illustration, which already ends with empty space, and the title. */
    val illustrationToTitle: Dp = 14.dp

    val titleToDescription: Dp = 8.dp

    val descriptionToContent: Dp = 24.dp

    /** The same distance on the screens that show an information card. */
    val descriptionToContentCompact: Dp = 16.dp

    /** Between two selection cards. */
    val betweenCards: Dp = 14.dp

    /** Between two information cards, and between a card and its note. */
    val betweenSections: Dp = 12.dp

    val betweenButtons: Dp = 12.dp

    /** Between the scrolling content and the fixed buttons. */
    val contentToButtons: Dp = 12.dp

    /** Between the content and the buttons that follow it beside a picture. */
    val contentToButtonsBesidePicture: Dp = 24.dp

    /** Between the buttons and the bottom safe area. */
    val buttonsToSafeArea: Dp = 16.dp

    /** The least distance on both sides of the line that divides a split screen, which is where a phone folds. */
    val besideFold: Dp = 36.dp

    /** Between an illustration and the buttons under it. */
    val illustrationToButtons: Dp = 24.dp

    /** The least free space that keeps an illustration from touching the content above it. */
    val illustrationClearance: Dp = 16.dp

    /** Between an icon circle and its label on a card. */
    val iconToLabel: Dp = 14.dp

    /** The same distance in a compact row. */
    val iconToLabelCompact: Dp = 12.dp

    /** Between a field label or a caption and what it describes. */
    val labelToField: Dp = 6.dp

    val cardLeading: Dp = 16.dp

    val cardTrailing: Dp = 18.dp

    /** Side padding of an information card. */
    val infoCard: Dp = 16.dp

    /** Side padding of the highlighted card. */
    val highlightCard: Dp = 20.dp

    /** Vertical padding that keeps rows clear of the rounded corners of a card. */
    val cardRowsVertical: Dp = 8.dp

    /** Extra inset of a note, which aligns it with the rounded card above. */
    val noteInset: Dp = 4.dp
}

/** Corner radii the design names. */
object Radius {
    val card: Dp = 28.dp

    val button: Dp = 30.dp
}

/** Control sizes. Heights are minimums, so a control grows when larger text needs more room. */
object Size {
    /** The side of the Back control as the design draws it; Android keeps its own larger touch area around it. */
    val minimumTouchTarget: Dp = 44.dp

    val button: Dp = 60.dp

    val selectionCard: Dp = 92.dp

    val highlightCard: Dp = 112.dp

    val featureRow: Dp = 60.dp

    val summaryRow: Dp = 50.dp

    val selectionMark: Dp = 26.dp

    val selectionBorder: Dp = 2.dp

    val divider: Dp = 1.dp
}

/** Durations the design names. Compose skips the animation while the system turns animations off. */
object Motion {
    const val SELECTION_MILLIS = 150
}
