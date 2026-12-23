package io.routeready.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalColorTokens = staticCompositionLocalOf<ColorTokens> { missing() }

private val LocalTypographyTokens = staticCompositionLocalOf<TypographyTokens> { missing() }

/** The design tokens of the current appearance. */
object RouteReadyTheme {
    val colors: ColorTokens
        @Composable @ReadOnlyComposable
        get() = LocalColorTokens.current

    val typography: TypographyTokens
        @Composable @ReadOnlyComposable
        get() = LocalTypographyTokens.current
}

/**
 * Provides the design tokens, and maps them to the Material roles that Material components read.
 *
 * The appearance always follows the system configuration, because the night illustrations do too.
 * A preview or a test overrides the configuration, so colors and pictures cannot disagree.
 */
@Composable
fun RouteReadyTheme(content: @Composable () -> Unit) {
    val isDark = isSystemInDarkTheme()
    val colors = if (isDark) DarkColorTokens else LightColorTokens
    val typography = RouteReadyTypographyTokens
    CompositionLocalProvider(
        LocalColorTokens provides colors,
        LocalTypographyTokens provides typography,
    ) {
        MaterialTheme(
            colorScheme = colors.toMaterialRoles(isDark),
            typography = Typography(bodyLarge = typography.description, labelLarge = typography.button),
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.textPrimary, content = content)
        }
    }
}

/** Dynamic color stays off: the design owns every color. */
internal fun ColorTokens.toMaterialRoles(isDark: Boolean): ColorScheme =
    (if (isDark) darkColorScheme() else lightColorScheme()).copy(
        background = background,
        onBackground = textPrimary,
        surface = card,
        onSurface = textPrimary,
        onSurfaceVariant = textSecondary,
        primary = buttonPrimary,
        onPrimary = buttonPrimaryText,
        outlineVariant = divider,
        error = icon,
    )

private fun missing(): Nothing = error("Wrap the content in RouteReadyTheme to read the design tokens.")
