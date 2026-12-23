package io.routeready.designsystem.component

import androidx.compose.ui.unit.dp
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class IconCircleSizeTest {
    @Test
    fun `every circle and its icon have the size of the design`() {
        val sizes = IconCircleSize.entries.associateWith { it.diameter to it.icon }

        assertEquals(
            mapOf(
                IconCircleSize.LARGE to (60.dp to 34.dp),
                IconCircleSize.MEDIUM to (44.dp to 26.dp),
                IconCircleSize.SMALL to (34.dp to 21.dp),
            ),
            sizes,
        )
    }
}
