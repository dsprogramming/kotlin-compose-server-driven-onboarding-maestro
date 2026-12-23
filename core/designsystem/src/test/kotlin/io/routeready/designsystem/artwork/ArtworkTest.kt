package io.routeready.designsystem.artwork

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.routeready.designsystem.R
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Reads the vector files from the source tree, because a JVM test cannot draw a drawable. */
class ArtworkTest {
    private val light = File("src/main/res/drawable")
    private val dark = File("src/main/res/drawable-night")

    @Test
    fun `every icon has a file, and every file has an icon`() {
        assertEquals(Icon.entries.map { it.fileName }.toSet(), light.names("ic_"))
        assertEquals(emptySet<String>(), dark.names("ic_"), "an icon is tinted, so it has no dark file")
    }

    @Test
    fun `every illustration has a file in light and dark, and every file has an illustration`() {
        val names = Illustration.entries.map { it.fileName }.toSet()

        assertEquals(names, light.names("illustration_"))
        assertEquals(names - Illustration.PARCEL.fileName, dark.names("illustration_"), "the parcel has one version")
    }

    @Test
    fun `every name leads to its own file`() {
        assertAll(
            Icon.entries.map { { assertEquals(resourceId(it.fileName), it.drawable, it.name) } } +
                Illustration.entries.map { { assertEquals(resourceId(it.fileName), it.drawable, it.name) } },
        )
    }

    @Test
    fun `every icon is drawn on the grid of 24`() {
        assertAll(
            Icon.entries.map {
                { assertEquals(DpSize(24.dp, 24.dp), light.resolve("${it.fileName}.xml").vectorSize(), it.name) }
            },
        )
    }

    @Test
    fun `every illustration has the size of the design in light and dark`() {
        assertAll(
            Illustration.entries.flatMap { illustration ->
                listOf(light, dark)
                    .map { it.resolve("${illustration.fileName}.xml") }
                    .filter { it.exists() }
                    .map { file -> { assertEquals(illustration.size, file.vectorSize(), file.path) } }
            },
        )
    }

    @Test
    fun `only edge-to-edge artwork grows with the screen`() {
        assertEquals(300.dp, Illustration.WELCOME.heightFor(390.dp))
        assertEquals(600.dp, Illustration.WELCOME.heightFor(780.dp))
        assertEquals(190.dp, Illustration.AVAILABILITY.heightFor(780.dp))
        assertEquals(80.dp, Illustration.SERVICE_AREA.emptyTopFor(780.dp))
        assertEquals(0.dp, Illustration.WELCOME.emptyTopFor(780.dp))
    }

    private val Icon.fileName get() = "ic_${name.lowercase()}"

    private val Illustration.fileName get() = "illustration_${name.lowercase()}"

    private fun resourceId(name: String): Int = R.drawable::class.java.getField(name).getInt(null)

    private fun File.names(prefix: String): Set<String> =
        listFiles()
            .orEmpty()
            .map { it.nameWithoutExtension }
            .filter { it.startsWith(prefix) }
            .toSet()

    private fun File.vectorSize(): DpSize {
        val parser = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        val vector = parser.parse(this).documentElement
        return DpSize(vector.dp("android:width"), vector.dp("android:height"))
    }

    private fun Element.dp(attribute: String) = getAttribute(attribute).removeSuffix("dp").toFloat().dp
}
