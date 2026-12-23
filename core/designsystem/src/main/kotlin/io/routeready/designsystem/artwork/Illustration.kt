package io.routeready.designsystem.artwork

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.routeready.designsystem.R

/**
 * Every illustration the design supplies; the night resources hold the dark artwork where it differs.
 *
 * [size] is the size on the reference frame, which is 390 wide.
 * [isFullWidth] marks artwork that spans the screen from edge to edge and so scales with its width.
 */
enum class Illustration(
    @param:DrawableRes internal val drawable: Int,
    val size: DpSize,
    val isFullWidth: Boolean = false,
) {
    WELCOME(R.drawable.illustration_welcome, DpSize(390.dp, 300.dp), isFullWidth = true),
    SERVICE_AREA(R.drawable.illustration_service_area, DpSize(390.dp, 150.dp), isFullWidth = true),
    AVAILABILITY(R.drawable.illustration_availability, DpSize(200.dp, 190.dp)),
    PARCEL(R.drawable.illustration_parcel, DpSize(124.dp, 124.dp)),
    READY(R.drawable.illustration_ready, DpSize(390.dp, 230.dp), isFullWidth = true),

    // Parts that a scene puts together into a picture of any size.
    SCENE_PARCEL(R.drawable.illustration_scene_parcel, DpSize(208.dp, 152.dp)),
    SCENE_PARCEL_MOVING(R.drawable.illustration_scene_parcel_moving, DpSize(224.dp, 152.dp)),
    SCENE_CAR(R.drawable.illustration_scene_car, DpSize(273.dp, 154.dp)),
    SCENE_READY(R.drawable.illustration_scene_ready, DpSize(390.dp, 204.dp)),
    SCENE_SKYLINE(R.drawable.illustration_scene_skyline, DpSize(390.dp, 116.dp)),
    SCENE_SKY(R.drawable.illustration_scene_sky, DpSize(180.dp, 80.dp)),
    ;

    /** The height the artwork takes on a screen of the given width. */
    fun heightFor(width: Dp): Dp = if (isFullWidth) size.height * (width / size.width) else size.height

    /** The empty strip at the top of the artwork, which content above it may use. */
    fun emptyTopFor(width: Dp): Dp = if (this == SERVICE_AREA) 40.dp * (width / size.width) else 0.dp
}

/** An illustration is decoration, so it has no description and accessibility services skip it. */
@Composable
fun IllustrationImage(
    illustration: Illustration,
    modifier: Modifier = Modifier,
) {
    val width =
        if (illustration.isFullWidth) Modifier.fillMaxWidth() else Modifier.widthIn(max = illustration.size.width)
    Image(
        painter = painterResource(illustration.drawable),
        contentDescription = null,
        modifier = modifier.then(width).aspectRatio(illustration.size.width / illustration.size.height),
    )
}
