package dev.ryuya.galaxydiag

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class LicenseTextTest {
    @Test
    fun kotlinIncludesThreeCompleteCopiesOfApacheAndRetainsAttributions() {
        val assets = listOf(File("src/main/assets"), File("app/src/main/assets")).first { it.isDirectory }
        val kotlin = assets.resolve("legal/KOTLIN-2.5.0.txt").readText()
        val apache = assets.resolve("legal/APACHE-2.0.txt").readText()
        val marker = "[[INCLUDE:legal/APACHE-2.0.txt]]"
        assertEquals(3, kotlin.lines().count { it == marker })
        assertFalse(kotlin.contains(apache))
        assertTrue(apache.contains("Version 2.0, January 2004"))
        assertTrue(apache.contains("END OF TERMS AND CONDITIONS"))
        assertTrue(apache.contains("limitations under the License."))
        var reads = 0
        val expanded = LicenseText.expand(kotlin) { path ->
            reads++
            assertEquals("legal/APACHE-2.0.txt", path)
            assets.resolve(path).readText()
        }
        assertEquals(1, reads)
        assertFalse(expanded.contains("[[INCLUDE:"))
        assertEquals(3, expanded.split(apache).size - 1)
        assertTrue(expanded.contains("JetBrains"))
        assertTrue(expanded.contains("Google Inc."))
        assertTrue(expanded.contains("The Guava Authors"))
        assertTrue(expanded.contains("Stephen Colebourne & Michael Nascimento Santos"))
        assertTrue(expanded.contains("Neither the name of JSR-310"))
        assertTrue(expanded.contains("Boost Software License - Version 1.0"))
        assertTrue(expanded.trimEnd().endsWith("DEALINGS IN THE SOFTWARE."))
    }

    @Test
    fun ordinaryLicenseDoesNotReadAnyOtherAsset() {
        val text = "MIT License"
        assertEquals(text, LicenseText.expand(text) { error("不要な参照先を読み取りました") })
    }
}
