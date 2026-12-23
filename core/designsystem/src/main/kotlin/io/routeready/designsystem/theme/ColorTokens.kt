package io.routeready.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Every color the design names.
 * A token keeps the name it has in the design, so every platform speaks the same vocabulary.
 */
@Immutable
data class ColorTokens(
    /** Screen background. */
    val background: Color,
    /** Cards, the input, the Back control, and the secondary button. */
    val card: Color,
    /** Border of a selected card and of the focused input. */
    val selectionBorder: Color,
    /** Titles, card labels, and values. */
    val textPrimary: Color,
    /** Descriptions, notes, and row labels. */
    val textSecondary: Color,
    /** Input placeholder. */
    val placeholder: Color,
    /** Icon circle. */
    val iconBackground: Color,
    /** The icon inside an icon circle. */
    val icon: Color,
    /** Icon circle on a selected card. */
    val iconBackgroundSelected: Color,
    /** The icon inside a selected icon circle. */
    val iconSelected: Color,
    /** Ring of an empty selection mark. */
    val radioBorder: Color,
    /** Fill of a selection mark, the text cursor, and the spinner. */
    val accent: Color,
    /** Primary button. */
    val buttonPrimary: Color,
    /** Primary button text and the check of a selection mark. */
    val buttonPrimaryText: Color,
    /** A button while its action is unavailable. */
    val buttonDisabled: Color,
    /** Text of a disabled button. */
    val buttonDisabledText: Color,
    /** Capacity card. */
    val highlight: Color,
    /** Number on the capacity card. */
    val highlightText: Color,
    /** Label on the capacity card. */
    val highlightSecondary: Color,
    /** Lines between rows. */
    val divider: Color,
    /** Sky of a scene, also behind a title. */
    val sceneSky: Color,
    /** Road of a scene. */
    val sceneRoad: Color,
    /** Dashes on the road. */
    val sceneRoadMarking: Color,
    /** The circle behind an icon that floats over the sky. */
    val sceneBubble: Color,
) {
    /**
     * Validation messages.
     * The design has no error color, so the message borrows the icon color, which passes the contrast check on the screen background.
     */
    val error: Color
        get() = icon
}

internal val LightColorTokens =
    ColorTokens(
        background = Color(0xFFE9F5F3),
        card = Color(0xFFFFFFFF),
        selectionBorder = Color(0xFF0B6E69),
        textPrimary = Color(0xFF12302E),
        textSecondary = Color(0xFF456462),
        placeholder = Color(0xFF5E7977),
        iconBackground = Color(0xFFFFE3D8),
        icon = Color(0xFFB23A14),
        iconBackgroundSelected = Color(0xFFFF8A66),
        iconSelected = Color(0xFF3A1206),
        radioBorder = Color(0xFF7B9694),
        accent = Color(0xFF0B6E69),
        buttonPrimary = Color(0xFF0B6E69),
        buttonPrimaryText = Color(0xFFFFFFFF),
        buttonDisabled = Color(0xFFCDDFDC),
        buttonDisabledText = Color(0xFF5F7C79),
        highlight = Color(0xFF0B6E69),
        highlightText = Color(0xFFFFFFFF),
        highlightSecondary = Color(0xFFD5F0EB),
        divider = Color(0xFFE3EEEC),
        sceneSky = Color(0xFFCFE9E4),
        sceneRoad = Color(0xFF12302E),
        sceneRoadMarking = Color(0xFFFFFFFF),
        sceneBubble = Color(0xFFFFFFFF),
    )

internal val DarkColorTokens =
    ColorTokens(
        background = Color(0xFF0D2422),
        card = Color(0xFF17332F),
        selectionBorder = Color(0xFF7FDCCB),
        textPrimary = Color(0xFFEAF7F4),
        textSecondary = Color(0xFFA5C2BE),
        placeholder = Color(0xFF8FAFAA),
        iconBackground = Color(0xFF4A2B21),
        icon = Color(0xFFFFB59C),
        iconBackgroundSelected = Color(0xFFFF8A66),
        iconSelected = Color(0xFF3A1206),
        radioBorder = Color(0xFF7F9F9A),
        accent = Color(0xFF7FDCCB),
        buttonPrimary = Color(0xFF7FDCCB),
        buttonPrimaryText = Color(0xFF0D2422),
        buttonDisabled = Color(0xFF1F3B37),
        buttonDisabledText = Color(0xFF7F9F9A),
        highlight = Color(0xFF7FDCCB),
        highlightText = Color(0xFF0D2422),
        highlightSecondary = Color(0xFF1F4A44),
        divider = Color(0xFF26463F),
        sceneSky = Color(0xFF143431),
        sceneRoad = Color(0xFF06110F),
        sceneRoadMarking = Color(0xFF7FDCCB),
        sceneBubble = Color(0xFF256059),
    )
