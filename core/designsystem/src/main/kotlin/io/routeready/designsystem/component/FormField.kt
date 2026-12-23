package io.routeready.designsystem.component

import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import io.routeready.designsystem.artwork.Icon
import io.routeready.designsystem.theme.RouteReadyTheme
import io.routeready.designsystem.theme.Spacing

/**
 * A labelled input on the same surface as a selection card.
 *
 * The label, the placeholder, and the message are part of the field, so a tap on any of them focuses it and accessibility services read them together.
 */
@Composable
fun FormField(
    title: String,
    icon: Icon,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    errorText: String? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val colors = RouteReadyTheme.colors
    val typography = RouteReadyTheme.typography
    val isFocused by interactionSource.collectIsFocusedAsState()
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth().semantics { if (errorText != null) error(errorText) },
        textStyle = typography.inputValue.copy(color = colors.textPrimary),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(colors.accent),
    ) { input ->
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.labelToField)) {
            Text(title, color = colors.textPrimary, style = typography.rowValue)
            OutlinedCard(icon, isHighlighted = isFocused) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(placeholder, color = colors.placeholder, style = typography.description)
                    }
                    input()
                }
            }
            if (errorText != null) {
                Text(
                    text = errorText,
                    modifier = Modifier.padding(horizontal = Spacing.noteInset),
                    color = colors.error,
                    style = typography.cardCaption,
                )
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun FormFieldPreview() =
    PreviewSurface {
        FormFieldSample(value = "")
        FormFieldSample(value = "", isFocused = true)
        FormFieldSample(value = "20")
        FormFieldSample(value = "2", errorText = "Choose between 5 and 60 hours per week.")
    }

@Composable
private fun FormFieldSample(
    value: String,
    isFocused: Boolean = false,
    errorText: String? = null,
) {
    val interactions = remember { MutableInteractionSource() }
    if (isFocused) {
        LaunchedEffect(interactions) { interactions.emit(FocusInteraction.Focus()) }
    }
    FormField(
        title = "Hours per week",
        icon = Icon.CLOCK,
        placeholder = "For example, 20",
        value = value,
        onValueChange = {},
        errorText = errorText,
        interactionSource = interactions,
    )
}
