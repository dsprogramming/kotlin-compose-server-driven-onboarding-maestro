package io.routeready.android

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class ManifestContractTest {
    private val androidNamespace = "http://schemas.android.com/apk/res/android"
    private val manifest =
        DocumentBuilderFactory
            .newInstance()
            .apply { isNamespaceAware = true }
            .newDocumentBuilder()
            .parse(File("src/main/AndroidManifest.xml"))

    @Test
    fun `manifest declares no INTERNET permission`() {
        val permissions = manifest.getElementsByTagName("uses-permission")
        val internetDeclared =
            (0 until permissions.length)
                .map { permissions.item(it) as Element }
                .any { it.getAttributeNS(androidNamespace, "name") == "android.permission.INTERNET" }

        assertFalse(internetDeclared)
    }

    @Test
    fun `manifest disables backup`() {
        val application = manifest.getElementsByTagName("application").item(0) as Element

        assertEquals("false", application.getAttributeNS(androidNamespace, "allowBackup"))
    }

    @Test
    fun `manifest exports only the launcher activity`() {
        val components =
            listOf("activity", "service", "receiver", "provider")
                .flatMap { tag ->
                    val nodes = manifest.getElementsByTagName(tag)
                    (0 until nodes.length).map { nodes.item(it) as Element }
                }
        val exported = components.filter { it.getAttributeNS(androidNamespace, "exported") == "true" }

        assertEquals(1, exported.size)
        val activity = exported.single()
        assertEquals("activity", activity.tagName)
        assertEquals(".MainActivity", activity.getAttributeNS(androidNamespace, "name"))
        val actionNames =
            (0 until manifest.getElementsByTagName("action").length)
                .map { manifest.getElementsByTagName("action").item(it) as Element }
                .map { it.getAttributeNS(androidNamespace, "name") }
        val categoryNames =
            (0 until manifest.getElementsByTagName("category").length)
                .map { manifest.getElementsByTagName("category").item(it) as Element }
                .map { it.getAttributeNS(androidNamespace, "name") }

        assertTrue("android.intent.action.MAIN" in actionNames)
        assertTrue("android.intent.category.LAUNCHER" in categoryNames)
    }
}
