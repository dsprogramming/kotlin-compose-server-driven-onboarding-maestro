package io.routeready.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalDensity

/** How the text size a person chose changes the components, with the limits the design sets for Android. */
object TextSize {
    private const val DEFAULT_SCALE = 1f

    /** Between the largest ordinary text size of iOS, 1.35 of the default, and its first accessibility size, 1.65. */
    private const val ACCESSIBILITY_SCALE = 1.5f

    val isAboveDefault: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalDensity.current.fontScale > DEFAULT_SCALE

    /** At these sizes icon circles give their room to the text, and short labels wrap instead of shrinking. */
    val isAccessibilitySize: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalDensity.current.fontScale >= ACCESSIBILITY_SCALE
}
