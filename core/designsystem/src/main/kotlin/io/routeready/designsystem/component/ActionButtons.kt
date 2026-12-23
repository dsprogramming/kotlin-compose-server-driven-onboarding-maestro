package io.routeready.designsystem.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.routeready.designsystem.theme.Radius
import io.routeready.designsystem.theme.RouteReadyTheme
import io.routeready.designsystem.theme.Size
import io.routeready.designsystem.theme.Spacing

/** The one action that moves forward. */
@Composable
fun PrimaryButton(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = ActionButton(
    title = title,
    onClick = onClick,
    container = RouteReadyTheme.colors.buttonPrimary,
    content = RouteReadyTheme.colors.buttonPrimaryText,
    enabled = enabled,
    modifier = modifier,
)

/** An action beside the primary one. */
@Composable
fun SecondaryButton(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = ActionButton(
    title = title,
    onClick = onClick,
    container = RouteReadyTheme.colors.card,
    content = RouteReadyTheme.colors.textPrimary,
    enabled = enabled,
    modifier = modifier,
)

/** Fills the width it is offered, so stacked actions stay equally wide whatever their titles say. */
@Composable
private fun ActionButton(
    title: String,
    onClick: () -> Unit,
    container: Color,
    content: Color,
    enabled: Boolean,
    modifier: Modifier,
) {
    val colors = RouteReadyTheme.colors
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = Size.button),
        enabled = enabled,
        shape = RoundedCornerShape(Radius.button),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = container,
                contentColor = content,
                disabledContainerColor = colors.buttonDisabled,
                disabledContentColor = colors.buttonDisabledText,
            ),
        contentPadding = PaddingValues(horizontal = Spacing.infoCard, vertical = Spacing.cardRowsVertical),
    ) {
        // Two buttons may share a line, and a long title there shrinks slightly instead of wrapping.
        ShrinkingText(title, RouteReadyTheme.typography.button, lines = 1, smallestScale = 0.75f)
    }
}

@ComponentPreviews
@Composable
private fun ActionButtonsPreview() =
    PreviewSurface {
        PrimaryButton("Continue", onClick = {})
        PrimaryButton("Continue", onClick = {}, enabled = false)
        SecondaryButton("Change transport", onClick = {})
        SecondaryButton("Change transport", onClick = {}, enabled = false)
    }
