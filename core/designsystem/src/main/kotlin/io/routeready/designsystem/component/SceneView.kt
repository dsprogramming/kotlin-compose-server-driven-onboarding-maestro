package io.routeready.designsystem.component

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.routeready.designsystem.artwork.Icon
import io.routeready.designsystem.artwork.Illustration
import io.routeready.designsystem.theme.ColorTokens
import io.routeready.designsystem.theme.RouteReadyTheme

/** What stands on the road in a scene. */
@Immutable
sealed class SceneSubject(
    internal val illustration: Illustration?,
) {
    /** The parcel, with an icon in a bubble for each thing it brings along. */
    data class Parcel(
        val items: List<Icon>,
    ) : SceneSubject(Illustration.SCENE_PARCEL)

    data object MovingParcel : SceneSubject(Illustration.SCENE_PARCEL_MOVING)

    data object Car : SceneSubject(Illustration.SCENE_CAR)

    data object Clock : SceneSubject(Illustration.AVAILABILITY)

    data object Ready : SceneSubject(Illustration.SCENE_READY)

    /** The town alone. */
    data object Town : SceneSubject(null)
}

/**
 * A picture that fills any area: sky, town, and road stretch to its size, and the subject stays whole in the middle.
 *
 * It is decoration, so accessibility services find nothing in it.
 * [showsSun] is off where a title is drawn over the sky, and the sun stays clear of what the bars cover, which is [insets].
 */
@Composable
fun SceneView(
    subject: SceneSubject,
    showsSun: Boolean,
    modifier: Modifier = Modifier,
    insets: PaddingValues = PaddingValues(),
) {
    val sun = if (showsSun) painterResource(Illustration.SCENE_SKY.drawable) else null
    Scene(subject, townOpacity = 1f, modifier) {
        SceneGeometry.filling(size).also { geometry -> sun?.let { drawSun(it, geometry, insets) } }
    }
}

/** A low scene to put behind the title of a one-column screen, with the subject at the end, beside the words. */
@Composable
fun SceneBehindTitle(
    subject: SceneSubject,
    modifier: Modifier = Modifier,
) = Scene(subject, townOpacity = TOWN_OPACITY_BEHIND_TITLE, modifier) {
    SceneGeometry.behindTitle(size, density, isRightToLeft = layoutDirection == LayoutDirection.Rtl)
}

/** Draws the scene in the order of the design; [drawSky] adds what floats in the sky and tells where the rest stands. */
@Composable
private fun Scene(
    subject: SceneSubject,
    townOpacity: Float,
    modifier: Modifier,
    drawSky: DrawScope.() -> SceneGeometry,
) {
    val colors = RouteReadyTheme.colors
    val skyline = painterResource(Illustration.SCENE_SKYLINE.drawable)
    val figure = subject.illustration?.let { it.size to painterResource(it.drawable) }
    val items = (subject as? SceneSubject.Parcel)?.items.orEmpty().map { painterResource(it.drawable) }
    Canvas(modifier.clipToBounds()) {
        if (size.isEmpty()) return@Canvas
        drawRect(colors.sceneSky)
        val geometry = drawSky()
        geometry.town(isAlone = figure == null).forEach { drawPainter(skyline, it, alpha = townOpacity) }
        figure?.let { (figureSize, painter) ->
            val place = geometry.subject(figureSize)
            drawBubbles(items, geometry.bubbles(items.size, place), geometry.unit, colors)
            drawPainter(painter, place)
        }
        drawRoad(geometry, colors)
    }
}

private fun DrawScope.drawSun(
    painter: Painter,
    geometry: SceneGeometry,
    insets: PaddingValues,
) {
    val margin = SUN_MARGIN * geometry.unit
    val sun = with(Illustration.SCENE_SKY.size) { Size(width.value * geometry.unit, height.value * geometry.unit) }
    val fromEnd = maxOf(margin, insets.calculateEndPadding(layoutDirection).toPx())
    val left = if (layoutDirection == LayoutDirection.Rtl) fromEnd else size.width - fromEnd - sun.width
    drawPainter(painter, Rect(Offset(left, maxOf(margin, insets.calculateTopPadding().toPx())), sun))
}

private fun DrawScope.drawBubbles(
    icons: List<Painter>,
    centers: List<Offset>,
    unit: Float,
    colors: ColorTokens,
) = icons.zip(centers).forEach { (icon, center) ->
    drawCircle(colors.sceneBubble, radius = BUBBLE * unit / 2, center = center)
    drawPainter(icon, Rect(center, radius = BUBBLE_ICON * unit / 2), ColorFilter.tint(colors.icon))
}

private fun DrawScope.drawRoad(
    geometry: SceneGeometry,
    colors: ColorTokens,
) {
    val road = geometry.road
    val dash = ROAD_DASH * geometry.roadUnit
    drawRect(colors.sceneRoad, road.topLeft, road.size)
    drawLine(
        color = colors.sceneRoadMarking,
        start = road.centerLeft,
        end = road.centerRight,
        strokeWidth = ROAD_LINE * geometry.roadUnit,
        cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)),
    )
}

private fun DrawScope.drawPainter(
    painter: Painter,
    place: Rect,
    colorFilter: ColorFilter? = null,
    alpha: Float = 1f,
) = translate(place.left, place.top) {
    with(painter) { draw(place.size, alpha, colorFilter) }
}

/** Faint, so the words over the town stay easy to read. */
private const val TOWN_OPACITY_BEHIND_TITLE = 0.45f
private const val SUN_MARGIN = 36f
private const val BUBBLE = 64f
private const val BUBBLE_ICON = 36f
private const val ROAD_LINE = 4f

/** Length of a dash and of the gap after it. */
private const val ROAD_DASH = 36f

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
private annotation class ScenePreviews

private val sampleSubjects =
    listOf(
        SceneSubject.Parcel(listOf(Icon.PHONE, Icon.HELMET, Icon.VEST, Icon.BAG)),
        SceneSubject.MovingParcel,
        SceneSubject.Car,
        SceneSubject.Clock,
        SceneSubject.Ready,
        SceneSubject.Town,
    )

@ScenePreviews
@Composable
private fun WideScenePreview() =
    RouteReadyTheme {
        Column { sampleSubjects.forEach { SceneView(it, showsSun = true, Modifier.size(480.dp, 300.dp)) } }
    }

@ScenePreviews
@Composable
private fun TallScenePreview() = RouteReadyTheme { SceneView(sampleSubjects.first(), showsSun = false, Modifier.size(420.dp, 720.dp)) }

@ScenePreviews
@Composable
private fun LowScenePreview() =
    RouteReadyTheme {
        Column { sampleSubjects.take(3).forEach { SceneBehindTitle(it, Modifier.size(390.dp, 170.dp)) } }
    }
