package io.routeready.designsystem.layout

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.routeready.designsystem.theme.TextSize
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll

class ScreenLayoutTest {
    private class Window(
        val name: String,
        width: Int,
        height: Int,
        val arrangement: Arrangement,
        val titleSize: TitleSize,
    ) {
        val size = DpSize(width.dp, height.dp)
    }

    private val windows =
        listOf(
            Window("phone", 390, 844, Arrangement.COLUMN, TitleSize.REGULAR),
            Window("small phone", 375, 667, Arrangement.SHORT_COLUMN, TitleSize.REGULAR),
            Window("phone on its side", 914, 411, Arrangement.SHORT_COLUMN, TitleSize.REGULAR),
            Window("folded phone", 466, 678, Arrangement.SHORT_COLUMN, TitleSize.REGULAR),
            Window("unfolded phone", 951, 669, Arrangement.SPLIT, TitleSize.MEDIUM),
            Window("unfolded phone, upright", 669, 951, Arrangement.STACKED, TitleSize.MEDIUM),
            Window("tablet", 1210, 834, Arrangement.SPLIT, TitleSize.EXTRA_LARGE),
            Window("tablet, upright", 834, 1210, Arrangement.STACKED, TitleSize.LARGE),
            Window("just narrower than regular", 599, 900, Arrangement.COLUMN, TitleSize.REGULAR),
            Window("just regular", 600, 480, Arrangement.SPLIT, TitleSize.MEDIUM),
            Window("just lower than regular", 600, 479, Arrangement.SHORT_COLUMN, TitleSize.REGULAR),
            Window("just tall enough for a column", 390, 700, Arrangement.COLUMN, TitleSize.REGULAR),
        )

    private fun forEachWindow(
        textSize: TextSize = TextSize.DEFAULT,
        check: (Window, ScreenLayout) -> Unit,
    ) = assertAll(windows.map { window -> { check(window, ScreenLayout(window.size, textSize)) } })

    @Test
    fun `the window decides the arrangement and the title size`() =
        forEachWindow { window, layout ->
            assertEquals(window.arrangement, layout.arrangement, window.name)
            assertEquals(window.titleSize, layout.titleSize, window.name)
        }

    @Test
    fun `accessibility text sizes get one column and keep the title size of the window`() =
        forEachWindow(TextSize.ACCESSIBILITY) { window, layout ->
            assertTrue(layout.arrangement in listOf(Arrangement.COLUMN, Arrangement.SHORT_COLUMN), window.name)
            assertEquals(window.titleSize, layout.titleSize, window.name)
        }

    @Test
    fun `two buttons share a line only in a short window`() =
        forEachWindow { window, layout ->
            assertEquals(window.arrangement == Arrangement.SHORT_COLUMN, layout.putsButtonsSideBySide(isPartlyFolded = false), window.name)
        }

    @Test
    fun `two buttons share the line below a fold, where the content needs the height`() =
        forEachWindow(TextSize.LARGER) { window, layout ->
            assertEquals(window.arrangement == Arrangement.STACKED, layout.putsButtonsSideBySide(isPartlyFolded = true), window.name)
        }

    @Test
    fun `a scene stands behind the title of a tall phone only`() =
        forEachWindow { window, layout ->
            assertEquals(window.arrangement == Arrangement.COLUMN, layout.reservesSceneBehindTitle, window.name)
        }

    @Test
    fun `larger text takes the room of the scene and a whole line for each button`() =
        forEachWindow(TextSize.LARGER) { window, layout ->
            assertFalse(layout.reservesSceneBehindTitle, window.name)
            assertFalse(layout.putsButtonsSideBySide(isPartlyFolded = false), window.name)
            assertEquals(window.arrangement, layout.arrangement, window.name)
        }

    @Test
    fun `the picture takes the free height within its limits`() {
        val window = DpSize(800.dp, 1000.dp)
        val geometry = ScreenGeometry(window, EdgeInsets(top = 60.dp))
        val layout = ScreenLayout(window, TextSize.DEFAULT)

        for ((controls, expected) in mapOf(100 to 390f, 700 to 300f, 950 to 220f)) {
            assertEquals(expected, layout.pictureHeight(geometry, controls.dp).value, 0.01f, "controls $controls")
        }
    }

    @Test
    fun `the picture ends at the fold`() {
        val window = DpSize(669.dp, 951.dp)
        val geometry = ScreenGeometry(window, foldTop = 460.dp)

        assertEquals(460.dp, ScreenLayout(window, TextSize.DEFAULT).pictureHeight(geometry, 800.dp))
    }

    /** 420 of content, 132 of buttons, and 24 on both sides of the buttons fill 600 exactly. */
    @Test
    fun `beside a picture the buttons follow the content until the two no longer fit`() {
        val layout = ScreenLayout(DpSize(951.dp, 669.dp), TextSize.DEFAULT)

        for ((content, isPinned) in mapOf(200 to false, 420 to false, 421 to true, 900 to true)) {
            assertEquals(isPinned, layout.pinsButtons(content.dp, 132.dp, safeHeight = 600.dp), "content $content")
        }
    }

    @Test
    fun `in every other arrangement the buttons stay at the bottom`() =
        forEachWindow { window, layout ->
            val pins = layout.pinsButtons(100.dp, 132.dp, safeHeight = 600.dp)
            assertEquals(window.arrangement != Arrangement.SPLIT, pins, window.name)
        }

    @Test
    fun `the keyboard shrinks the safe height and leaves the arrangement as it was`() {
        val window = DpSize(390.dp, 844.dp)
        val open = ScreenGeometry(window, EdgeInsets(top = 47.dp, bottom = 34.dp))
        val typing = open.copy(insets = EdgeInsets(top = 47.dp, bottom = 336.dp))

        assertEquals(763.dp, open.safeHeight)
        assertEquals(461.dp, typing.safeHeight)
        assertEquals(open.window, typing.window)
        assertEquals(0.dp, open.copy(insets = EdgeInsets(bottom = 900.dp)).safeHeight)
    }

    @Test
    fun `the content column stands in the middle of its space`() {
        fun column(
            width: Int,
            height: Int,
            insets: EdgeInsets = EdgeInsets(),
        ) = DpSize(width.dp, height.dp).let { ScreenLayout(it, TextSize.DEFAULT).contentColumn(ScreenGeometry(it, insets)) }

        assertEquals(ContentColumn(start = 24.dp, width = 342.dp), column(390, 844))
        assertEquals(ContentColumn(start = 157.dp, width = 520.dp), column(834, 1210))
        // The trailing half is 605 wide, and 533 of it are left between the margins.
        assertEquals(ContentColumn(start = 687.5.dp, width = 440.dp), column(1210, 834))
        assertEquals(ContentColumn(start = 24.dp, width = 358.dp), column(466, 678, EdgeInsets(end = 84.dp)))
        assertEquals(0.dp, column(40, 844).width)
    }

    @Test
    fun `a bar on one side replaces the margin of that side alone`() {
        val insets = EdgeInsets(end = 84.dp)
        val column = ScreenLayout(DpSize(466.dp, 678.dp), TextSize.DEFAULT)
        val split = ScreenLayout(DpSize(951.dp, 669.dp), TextSize.DEFAULT)

        assertEquals(EdgeInsets(start = 24.dp), column.contentMargins(insets))
        assertEquals(EdgeInsets(start = 36.dp), split.contentMargins(insets))
        assertEquals(EdgeInsets(start = 36.dp, end = 26.dp), split.contentMargins(EdgeInsets(start = 50.dp, end = 10.dp)))
        assertEquals(EdgeInsets(start = 30.dp, end = 36.dp), split.titleMargins(EdgeInsets(start = 10.dp)))
    }
}
