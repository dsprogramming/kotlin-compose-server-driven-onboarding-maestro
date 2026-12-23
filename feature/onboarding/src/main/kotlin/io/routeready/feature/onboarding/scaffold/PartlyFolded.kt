package io.routeready.feature.onboarding.scaffold

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map

/** The distance from the top of the window to a fold that runs across it, while the device is partly folded. */
@Composable
internal fun foldTop(): Dp? {
    val activity = LocalActivity.current
    val top by remember(activity) {
        activity
            ?.let { WindowInfoTracker.getOrCreate(it).windowLayoutInfo(it) }
            ?.map { info -> info.displayFeatures.firstNotNullOfOrNull { (it as? FoldingFeature)?.topWhenPartlyFolded() } }
            ?: emptyFlow()
    }.collectAsState(initial = null)
    return top?.let { with(LocalDensity.current) { it.toDp() } }
}

private fun FoldingFeature.topWhenPartlyFolded(): Int? =
    bounds.top.takeIf { state == FoldingFeature.State.HALF_OPENED && orientation == FoldingFeature.Orientation.HORIZONTAL }
