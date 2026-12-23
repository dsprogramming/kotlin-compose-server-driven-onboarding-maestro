package io.routeready.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalDensity

/** How the text size a person chose changes the components and the layout, with the limits the design sets for Android. */
enum class TextSize {
    DEFAULT,
    LARGER,

    /** At these sizes icon circles and pictures give their room to the text. */
    ACCESSIBILITY,
    ;

    val isAboveDefault: Boolean get() = this != DEFAULT

    val isAccessibilitySize: Boolean get() = this == ACCESSIBILITY

    companion object {
        /** Between the largest ordinary text size of iOS, 1.35 of the default, and its first accessibility size, 1.65. */
        private const val ACCESSIBILITY_SCALE = 1.5f

        fun of(fontScale: Float): TextSize =
            when {
                fontScale >= ACCESSIBILITY_SCALE -> ACCESSIBILITY
                fontScale > 1f -> LARGER
                else -> DEFAULT
            }

        val current: TextSize
            @Composable @ReadOnlyComposable
            get() = of(LocalDensity.current.fontScale)
    }
}
