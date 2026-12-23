package io.routeready.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object Spacing {
    val tight: Dp = 4.dp
    val element: Dp = 12.dp
    val section: Dp = 24.dp
    val screenEdge: Dp = 20.dp
}

private val LightColors =
    lightColorScheme(
        primary = Color(0xFF005FAF),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD5E3FF),
        onPrimaryContainer = Color(0xFF001C39),
        background = Color(0xFFF5F5F7),
        onBackground = Color(0xFF1C1C1E),
        surface = Color.White,
        onSurface = Color(0xFF1C1C1E),
        surfaceVariant = Color(0xFFEDEDF0),
        onSurfaceVariant = Color(0xFF45464F),
        error = Color(0xFFBA1A1A),
    )

private val DarkColors =
    darkColorScheme(
        primary = Color(0xFFA6C8FF),
        onPrimary = Color(0xFF00315D),
        primaryContainer = Color(0xFF004787),
        onPrimaryContainer = Color(0xFFD5E3FF),
        background = Color(0xFF111214),
        onBackground = Color(0xFFE5E2E1),
        surface = Color(0xFF1A1B1E),
        onSurface = Color(0xFFE5E2E1),
        surfaceVariant = Color(0xFF44474E),
        onSurfaceVariant = Color(0xFFC4C6CF),
        error = Color(0xFFFFB4AB),
    )

/**
 * Screens paint their own background without a `Surface`, and `MaterialTheme` alone leaves the content color black.
 * The theme therefore provides it, so text without an explicit color stays readable in the dark theme.
 */
@Composable
fun RouteReadyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides MaterialTheme.colorScheme.onBackground,
            content = content,
        )
    }
}

@Composable
fun PrimaryAction(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
    ) {
        Text(title)
    }
}

@Composable
fun SecondaryAction(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        border = ButtonDefaults.outlinedButtonBorder(enabled),
    ) {
        Text(title)
    }
}

@Composable
fun SelectionMark(
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    Text(
        text = if (isSelected) "✓" else "○",
        modifier =
            modifier.semantics {
                stateDescription = if (isSelected) "Selected" else "Not selected"
            },
    )
}

@Composable
fun FormField(
    title: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    errorText: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(title) },
        placeholder = { Text(placeholder) },
        isError = errorText != null,
        supportingText = errorText?.let { text -> { Text(text) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(8.dp),
    )
}
