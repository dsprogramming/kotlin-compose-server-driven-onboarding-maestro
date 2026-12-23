package io.routeready.designsystem.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.DpSize
import io.routeready.designsystem.artwork.Illustration
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sin

/**
 * Where the parts of a scene stand in an area measured in pixels.
 *
 * [unit] is the length of one unit of the design in pixels, and [roadUnit] is the same for the line on the road.
 */
internal class SceneGeometry private constructor(
    private val area: Size,
    val unit: Float,
    val roadUnit: Float,
    roadHeight: Float,
    private val subjectCenter: Float,
) {
    val road = Rect(0f, area.height - roadHeight, area.width, area.height)

    /** The subject stands on the road and keeps its shape. */
    fun subject(size: DpSize): Rect {
        val scaled = Size(size.width.value * unit, size.height.value * unit)
        return Rect(Offset(subjectCenter - scaled.width / 2, road.top - scaled.height), scaled)
    }

    /** One strip repeated from the middle outwards. The count stays odd, so a strip is always centered. */
    fun town(isAlone: Boolean): List<Rect> {
        val stripUnit = if (isAlone) unit * TOWN_ALONE_SCALE else unit
        val strip =
            with(Illustration.SCENE_SKYLINE.size) { Size(width.value * stripUnit, height.value * stripUnit) }
        if (strip.isEmpty()) return emptyList()
        val onEachSide = floor(area.width / strip.width / 2 + 0.5f).toInt()
        val middle = (area.width - strip.width) / 2
        return (-onEachSide..onEachSide).map { Rect(Offset(middle + it * strip.width, road.top - strip.height), strip) }
    }

    /** The centers of the bubbles on an arc around the middle of the upper edge of the subject. */
    fun bubbles(
        count: Int,
        subject: Rect,
    ): List<Offset> =
        (0 until count).map { index ->
            val angle = if (count == 1) PI / 2 else ARC_EDGE + index * (PI - 2 * ARC_EDGE) / (count - 1)
            subject.topCenter -
                Offset(cos(angle).toFloat() * ARC_WIDTH * unit, sin(angle).toFloat() * ARC_HEIGHT * unit)
        }

    companion object {
        private val REFERENCE = Size(390f, 314f)
        private const val ROAD_HEIGHT = 64f
        private const val TOWN_ALONE_SCALE = 1.35f
        private const val ARC_WIDTH = 118f
        private const val ARC_HEIGHT = 62f

        /** The first and the last bubble stand 10 degrees above the edge of the subject. */
        private const val ARC_EDGE = PI / 18

        private const val BEHIND_TITLE_SCALE = 0.5f
        private const val BEHIND_TITLE_ROAD = 10f
        private const val BEHIND_TITLE_STRIP = 150f
        private const val BEHIND_TITLE_END = 8f

        /** A scene that fills [area]; a larger area enlarges everything. */
        fun filling(area: Size): SceneGeometry {
            val unit = min(area.width / REFERENCE.width, area.height / REFERENCE.height)
            return SceneGeometry(
                area = area,
                unit = unit,
                roadUnit = unit,
                roadHeight = ROAD_HEIGHT * unit,
                subjectCenter = area.width / 2,
            )
        }

        /** A low scene of a fixed size, with the subject at the end, beside the words of a title. */
        fun behindTitle(
            area: Size,
            density: Float,
            isRightToLeft: Boolean,
        ): SceneGeometry {
            val fromEnd = (BEHIND_TITLE_END + BEHIND_TITLE_STRIP / 2) * density
            val unit = BEHIND_TITLE_SCALE * density
            return SceneGeometry(
                area = area,
                unit = unit,
                roadUnit = unit / 2,
                roadHeight = BEHIND_TITLE_ROAD * density,
                subjectCenter = if (isRightToLeft) fromEnd else area.width - fromEnd,
            )
        }
    }
}
