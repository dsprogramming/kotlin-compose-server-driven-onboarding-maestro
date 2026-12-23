package io.routeready.feature.onboarding.scaffold

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.routeready.designsystem.artwork.Illustration
import io.routeready.designsystem.component.SceneSubject
import io.routeready.designsystem.layout.EdgeInsets
import io.routeready.designsystem.layout.ScreenGeometry
import io.routeready.designsystem.layout.ScreenLayout
import io.routeready.designsystem.layout.TitleSize
import io.routeready.designsystem.theme.Spacing
import io.routeready.designsystem.theme.TextSize
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll

/** Which picture a screen shows, and where its title and buttons go. */
class ScreenPlanTest {
    /** An illustration on a phone 390 wide, with the least free height that keeps it and the height it gets there. */
    private class Case(
        val name: String,
        val illustration: Illustration,
        val placement: Placement,
        val titleTop: Dp,
        val needed: Int,
        val shown: Int,
    ) {
        val picture = ScreenPicture(SceneSubject.Town, ColumnPicture.Drawn(illustration, placement))
    }

    private val cases =
        listOf(
            // It may shrink to 60% of its 230.
            Case("completion", Illustration.READY, Placement.ABOVE_TITLE, 14.dp, needed = 138, shown = 138),
            // 150 without the 40 empty ones at its top, with 12 more above the buttons and 16 of clearance.
            Case("service area", Illustration.SERVICE_AREA, Placement.ABOVE_BUTTONS, 24.dp, needed = 138, shown = 150),
            // 190 and 16 of clearance on both sides.
            Case("weekly hours", Illustration.AVAILABILITY, Placement.IN_FREE_SPACE, 24.dp, needed = 222, shown = 190),
            Case("welcome", Illustration.WELCOME, Placement.UNDER_STATUS_BAR, 24.dp, needed = 300, shown = 300),
        )

    @Test
    fun `an illustration shows while it fits and goes one unit below that`() =
        assertAll(
            cases.map { case ->
                {
                    val fitting = phonePlan(case.picture, free = case.needed, titleTop = case.titleTop)
                    val crowded = phonePlan(case.picture, free = case.needed - 1, titleTop = case.titleTop)

                    assertEquals(case.shown.dp, illustrationHeight(fitting), case.name)
                    assertEquals(case.titleTop, fitting.titleTop, case.name)
                    assertEquals(null, illustrationHeight(crowded), case.name)
                }
            },
        )

    @Test
    fun `more free space never makes an illustration larger than its design`() =
        assertAll(
            cases.map { case ->
                {
                    val plan = phonePlan(case.picture, free = 900, titleTop = case.titleTop)
                    assertEquals(case.illustration.size.height, illustrationHeight(plan), case.name)
                }
            },
        )

    @Test
    fun `an illustration in the free space stands in its middle`() {
        val picture = cases.single { it.placement == Placement.IN_FREE_SPACE }.picture

        val plan = phonePlan(picture, free = 400, titleTop = 24.dp)

        assertEquals(ShownPicture.AboveButtons(Illustration.AVAILABILITY, 190.dp, bottom = 105.dp), plan.picture)
    }

    @Test
    fun `a lower scene replaces a top illustration that does not fit whole, down to its least height`() {
        val picture = cases.single { it.placement == Placement.UNDER_STATUS_BAR }.picture

        for ((free, height) in mapOf(299 to 188, 150 to 150, 140 to 140, 139 to null)) {
            val expected = height?.let { ShownPicture.SceneAcrossTop(it.dp) } ?: ShownPicture.None
            assertEquals(expected, phonePlan(picture, free, Spacing.titleTop).picture, "free $free")
        }
    }

    @Test
    fun `a picture at the very top also uses the space under the status bar`() {
        val picture = cases.single { it.placement == Placement.UNDER_STATUS_BAR }.picture
        val window = DpSize(390.dp, 844.dp)
        val geometry = ScreenGeometry(window, EdgeInsets(top = 40.dp))

        // 844 - 40 - 24 - 432 - 12 - 60 - 16 leaves 260, and the bar adds 40.
        val plan = plan(picture, geometry, ScreenHeights(content = 432.dp, buttons = 60.dp))

        assertEquals(ShownPicture.AcrossTop(Illustration.WELCOME, 300.dp), plan.picture)
    }

    @Test
    fun `a scene stands behind the title until the content has to scroll, and never moves it`() {
        val picture = ScreenPicture(SceneSubject.Car, ColumnPicture.SceneBehindTitle)

        val fitting = phonePlan(picture, free = 0, titleTop = 24.dp)
        val scrolling = phonePlan(picture, free = -1, titleTop = 24.dp)

        assertEquals(ShownPicture.BehindTitle, fitting.picture)
        assertEquals(ShownPicture.None, scrolling.picture)
        assertTrue(fitting.picture.isUnderBack)
        assertFalse(scrolling.picture.isUnderBack)
        assertEquals(fitting.contentTop, scrolling.contentTop)
        assertEquals(112.dp, picture.titleEnd(fitting.layout))
    }

    @Test
    fun `larger text leaves the whole line to the title, without a scene behind it`() {
        val picture = ScreenPicture(SceneSubject.Car, ColumnPicture.SceneBehindTitle)

        val plan = phonePlan(picture, free = 300, titleTop = 24.dp, textSize = TextSize.LARGER)

        assertEquals(ShownPicture.None, plan.picture)
        assertEquals(0.dp, picture.titleEnd(plan.layout))
    }

    @Test
    fun `a wide window shows the scene whatever one column would show`() {
        val columnPictures = listOf(ColumnPicture.None, ColumnPicture.SceneBehindTitle, cases.first().picture.inColumn)
        for (inColumn in columnPictures) {
            val picture = ScreenPicture(SceneSubject.Ready, inColumn)

            val wide = plan(picture, ScreenGeometry(DpSize(1210.dp, 834.dp)))
            val tall = plan(picture, ScreenGeometry(DpSize(834.dp, 1210.dp)))

            assertEquals(ShownPicture.BesideControls, wide.picture)
            assertTrue(wide.picture.isUnderBack && tall.picture.isUnderBack)
            assertTrue(tall.picture is ShownPicture.SceneAcrossTop, "$inColumn shows ${tall.picture}")
        }
    }

    @Test
    fun `accessibility text in a wide window gets one column without a scene beside it`() {
        val picture = ScreenPicture(SceneSubject.Town)

        val plan = plan(picture, ScreenGeometry(DpSize(1210.dp, 834.dp)), textSize = TextSize.ACCESSIBILITY)

        assertEquals(ShownPicture.None, plan.picture)
        assertTrue(plan.pinsButtons)
    }

    @Test
    fun `beside a picture the buttons follow a short list and stay at the bottom under a long one`() {
        val geometry = ScreenGeometry(DpSize(951.dp, 600.dp))
        val picture = ScreenPicture(SceneSubject.Town)

        // 24 above the content, 396 of it, 132 of buttons, and 24 on both sides of them.
        val short = plan(picture, geometry, ScreenHeights(content = 396.dp, buttons = 132.dp))
        val long = plan(picture, geometry, ScreenHeights(content = 397.dp, buttons = 132.dp))

        assertFalse(short.pinsButtons)
        assertEquals(24.dp to 24.dp, short.contentToButtons to short.buttonsToSafeArea)
        assertTrue(long.pinsButtons)
        assertEquals(12.dp to 16.dp, long.contentToButtons to long.buttonsToSafeArea)
    }

    @Test
    fun `only a short phone gives a smaller title to a screen with an illustration above it`() {
        val picture = cases.first().picture

        val shortPhone = ScreenLayout(DpSize(375.dp, 667.dp), TextSize.DEFAULT)
        val phone = ScreenLayout(DpSize(390.dp, 844.dp), TextSize.DEFAULT)

        assertEquals(TitleSize.SMALL, picture.titleSize(shortPhone))
        assertEquals(TitleSize.REGULAR, picture.titleSize(phone))
        assertEquals(TitleSize.REGULAR, ScreenPicture(SceneSubject.Town).titleSize(shortPhone))
    }

    @Test
    fun `the summary keeps less space above its title`() {
        val picture = ScreenPicture(SceneSubject.Parcel(emptyList()))
        val geometry = ScreenGeometry(DpSize(390.dp, 844.dp))

        assertEquals(18.dp, plan(picture, geometry, density = ScreenDensity.TIGHT).titleTop)
        assertEquals(24.dp, plan(picture, geometry, density = ScreenDensity.COMPACT).titleTop)
    }

    /** A tall phone with exactly this much height left after the title, the content, the buttons, and the space around them. */
    private fun phonePlan(
        picture: ScreenPicture,
        free: Int,
        titleTop: Dp,
        textSize: TextSize = TextSize.DEFAULT,
    ): ScreenPlan {
        val window = DpSize(390.dp, 1200.dp)
        val buttons = 60.dp
        val around = titleTop + Spacing.contentToButtons + Spacing.buttonsToSafeArea
        val heights = ScreenHeights(content = window.height - free.dp - buttons - around, buttons = buttons)
        return plan(picture, ScreenGeometry(window), heights, textSize = textSize)
    }

    private fun plan(
        picture: ScreenPicture,
        geometry: ScreenGeometry,
        heights: ScreenHeights = ScreenHeights(content = 300.dp, buttons = 60.dp),
        density: ScreenDensity = ScreenDensity.REGULAR,
        textSize: TextSize = TextSize.DEFAULT,
    ) = ScreenPlan.of(ScreenLayout(geometry.window, textSize), geometry, picture, density, heights)

    private fun illustrationHeight(plan: ScreenPlan): Dp? =
        when (val picture = plan.picture) {
            is ShownPicture.AcrossTop -> {
                picture.height
            }

            is ShownPicture.AboveTitle -> {
                picture.height
            }

            is ShownPicture.AboveButtons -> {
                picture.height
            }

            ShownPicture.None, ShownPicture.BesideControls, ShownPicture.BehindTitle, is ShownPicture.SceneAcrossTop -> {
                null
            }
        }
}
