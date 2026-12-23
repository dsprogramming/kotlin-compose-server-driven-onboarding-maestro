package io.routeready.designsystem.component

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import io.routeready.designsystem.theme.TextSize

/**
 * A centered label that shrinks a little to stay within [lines] and to keep its words whole.
 *
 * A label that does not fit even at [smallestScale] wraps, so no word is ever cut off.
 * At accessibility text sizes it takes as many lines as it needs, and shrinks only for a word that would break.
 */
@Composable
internal fun ShrinkingText(
    text: String,
    style: TextStyle,
    lines: Int,
    smallestScale: Float,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
) = Text(
    text = text,
    modifier = modifier,
    color = color,
    textAlign = TextAlign.Center,
    style = style,
    autoSize =
        ShrinkToFit(
            fontSize = style.fontSize,
            smallestScale = smallestScale,
            lines = if (TextSize.current.isAccessibilitySize) Int.MAX_VALUE else lines,
        ),
)

/** The step-based size of Compose cannot replace it, because it accepts a word that breaks in the middle. */
private data class ShrinkToFit(
    private val fontSize: TextUnit,
    private val smallestScale: Float,
    private val lines: Int,
) : TextAutoSize {
    override fun TextAutoSizeLayoutScope.getFontSize(
        constraints: Constraints,
        text: AnnotatedString,
    ): TextUnit =
        generateSequence(1f) { it - STEP }
            .takeWhile { it > smallestScale }
            .map { fontSize * it }
            .firstOrNull { performLayout(constraints, text, it).fits() }
            ?: (fontSize * smallestScale)

    private fun TextLayoutResult.fits(): Boolean =
        lineCount <= lines && !didOverflowWidth && (0 until lineCount).none { breaksWordAfter(it) }

    private fun TextLayoutResult.breaksWordAfter(line: Int): Boolean {
        val end = getLineEnd(line)
        val text = layoutInput.text
        return end in 1..<text.length && text[end - 1].isLetterOrDigit() && text[end].isLetterOrDigit()
    }

    private companion object {
        const val STEP = 0.05f
    }
}
