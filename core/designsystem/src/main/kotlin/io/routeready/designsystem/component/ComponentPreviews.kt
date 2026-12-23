package io.routeready.designsystem.component

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.routeready.designsystem.theme.RouteReadyTheme
import io.routeready.designsystem.theme.Spacing

/** Shows a component in light, dark, and large text, on the width of the reference frame. */
@Preview(name = "Light", widthDp = 390)
@Preview(name = "Dark", widthDp = 390, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Large text", widthDp = 390, fontScale = 2f)
internal annotation class ComponentPreviews

/** The screen background, side margins, and distance between cards, so a preview looks as it does on a screen. */
@Composable
internal fun PreviewSurface(content: @Composable ColumnScope.() -> Unit) =
    RouteReadyTheme {
        Column(
            modifier = Modifier.background(RouteReadyTheme.colors.background).padding(Spacing.screenEdge),
            verticalArrangement = Arrangement.spacedBy(Spacing.betweenCards),
            content = content,
        )
    }
