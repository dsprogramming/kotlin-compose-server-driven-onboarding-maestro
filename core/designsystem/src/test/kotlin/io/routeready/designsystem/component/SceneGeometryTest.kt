package io.routeready.designsystem.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import io.routeready.designsystem.artwork.Illustration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SceneGeometryTest {
    private val reference = Size(390f, 314f)

    @Test
    fun `the smaller side decides the scale`() {
        assertEquals(1f, SceneGeometry.filling(reference).unit)
        assertEquals(2f, SceneGeometry.filling(Size(780f, 2000f)).unit)
        assertEquals(2f, SceneGeometry.filling(Size(3000f, 628f)).unit)
    }

    @Test
    fun `the subject stands whole on the road in the middle`() {
        val geometry = SceneGeometry.filling(reference)

        assertEquals(Rect(0f, 250f, 390f, 314f), geometry.road)
        assertEquals(Rect(58.5f, 96f, 331.5f, 250f), geometry.subject(Illustration.SCENE_CAR.size))
    }

    @Test
    fun `the town covers any width with a strip in the middle`() {
        for (width in listOf(100f, 390f, 391f, 800f, 2560f)) {
            for (isAlone in listOf(false, true)) {
                val strips = SceneGeometry.filling(Size(width, 314f)).town(isAlone)
                val case = "width $width, alone $isAlone"

                assertTrue(strips.first().left <= 0f && strips.last().right >= width, case)
                assertEquals(1, strips.size % 2, case)
                assertEquals(width / 2, strips[strips.size / 2].center.x, 0.01f, case)
            }
        }
    }

    @Test
    fun `a town without a subject is larger`() {
        val geometry = SceneGeometry.filling(reference)

        assertEquals(Size(390f, 116f), geometry.town(isAlone = false).first().size)
        assertEquals(526.5f, geometry.town(isAlone = true).first().width, 0.01f)
    }

    @Test
    fun `an area without height has no town`() {
        assertEquals(emptyList<Rect>(), SceneGeometry.filling(Size(390f, 0f)).town(isAlone = false))
    }

    @Test
    fun `one bubble stands above the middle of the subject`() {
        val center = SceneGeometry.filling(reference).bubbles(1, SUBJECT).single()

        assertEquals(0f, (center - Offset(200f, 38f)).getDistance(), 0.01f)
    }

    @Test
    fun `several bubbles spread evenly on both sides of the subject`() {
        val geometry = SceneGeometry.filling(reference)
        for (count in 2..5) {
            val centers = geometry.bubbles(count, SUBJECT)

            assertEquals(200f, centers.map { it.x }.average().toFloat(), 0.01f, "$count bubbles")
            assertEquals(centers.sortedBy { it.x }, centers, "$count bubbles")
            assertEquals(centers.first().y, centers.last().y, 0.01f, "$count bubbles")
            assertTrue(centers.all { it.y < SUBJECT.top }, "$count bubbles")
        }
    }

    @Test
    fun `a scene behind a title keeps its size and puts the subject at the end`() {
        for (area in listOf(Size(780f, 300f), Size(1200f, 700f))) {
            val geometry = SceneGeometry.behindTitle(area, density = 2f, isRightToLeft = false)
            val mirrored = SceneGeometry.behindTitle(area, density = 2f, isRightToLeft = true)
            val subject = geometry.subject(Illustration.SCENE_PARCEL.size)

            assertEquals(Size(208f, 152f), subject.size)
            assertEquals(20f, geometry.road.height)
            assertEquals(area.width - 166f, subject.center.x)
            assertEquals(166f, mirrored.subject(Illustration.SCENE_PARCEL.size).center.x)
        }
    }

    private companion object {
        val SUBJECT = Rect(100f, 100f, 300f, 250f)
    }
}
