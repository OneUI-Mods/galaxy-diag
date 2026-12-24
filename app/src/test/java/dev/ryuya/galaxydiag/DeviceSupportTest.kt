package dev.ryuya.galaxydiag

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceSupportTest {
    @Test
    fun acceptsKnownChipsetsAndVariantsAtTheMinimumOrLater() {
        for (model in listOf("SM8650", "sm8650q-ab", "SM8750-AC", "SM8845", "SM8850-5-AC", "SM8950", "SM8975")) {
            assertTrue(model, DeviceSupport.matches(37, "Samsung", model) { 90_000 })
        }
        assertTrue(DeviceSupport.matches(38, "samsung", "SM8850") { 100_000 })
    }

    @Test
    fun rejectsOlderOrUnreadableSoftwareVersions() {
        assertFalse(DeviceSupport.matches(37, "samsung", "SM8850") { 89_999 })
        assertFalse(DeviceSupport.matches(37, "samsung", "SM8850") { null })
        assertFalse(DeviceSupport.matches(36, "samsung", "SM8850") { error("Unexpected property read") })
    }

    @Test
    fun rejectsUnknownChipsetsAndOtherManufacturersBeforeReadingTheProperty() {
        for (model in listOf("SM8550", "SM8735", "SM88501", "SM9000", "S5E9965", "")) {
            assertFalse(model, DeviceSupport.matches(37, "samsung", model) { error("Unexpected property read") })
        }
        assertFalse(DeviceSupport.matches(37, "Google", "SM8850") { error("Unexpected property read") })
    }

    @Test
    fun retriesAfterAnUnreadableVersionAndCachesSuccess() {
        var reads = 0
        val support =
            DeviceSupport.CachedSupport {
                DeviceSupport.evaluate(37, "samsung", "SM8850") {
                    reads++
                    if (reads == 1) null else 90_000
                }
            }

        assertFalse(support.isSupported())
        assertEquals(1, reads)
        assertTrue(support.isSupported())
        assertTrue(support.isSupported())
        assertEquals(2, reads)
    }

    @Test
    fun cachesAnUnsupportedOneUiVersion() {
        var evaluations = 0
        val support =
            DeviceSupport.CachedSupport {
                evaluations++
                DeviceSupport.evaluate(37, "samsung", "SM8850") { 89_999 }
            }

        assertFalse(support.isSupported())
        assertFalse(support.isSupported())
        assertEquals(1, evaluations)
    }

    @Test
    fun cachesUnsupportedDevicesWithoutReadingTheVersion() {
        val devices =
            listOf(
                Triple(36, "samsung", "SM8850"),
                Triple(37, "Google", "SM8850"),
                Triple(37, "samsung", "SM8550"),
            )
        for ((sdk, manufacturer, model) in devices) {
            var evaluations = 0
            val support =
                DeviceSupport.CachedSupport {
                    evaluations++
                    DeviceSupport.evaluate(sdk, manufacturer, model) {
                        error("非対応端末でプロパティを読み取りました")
                    }
                }

            assertFalse(support.isSupported())
            assertFalse(support.isSupported())
            assertEquals(1, evaluations)
        }
    }

    @Test
    fun skipsFallbackWhenThePrimaryVersionIsAvailable() {
        val version =
            DeviceSupport.resolveOneUiVersion(
                primary = { 89_999 },
                fallback = { error("一次取得の成功後にフォールバックを呼び出しました") },
            )
        assertEquals(89_999, version)
    }

    @Test
    fun usesFallbackWhenThePrimaryVersionIsMissing() {
        assertEquals(90_000, DeviceSupport.resolveOneUiVersion({ null }, { 90_000 }))
        assertNull(DeviceSupport.resolveOneUiVersion({ null }, { null }))
    }

    @Test
    fun usesFallbackWhenSystemPropertiesIsInaccessible() {
        assertEquals(90_000, DeviceSupport.resolveOneUiVersion({ throw SecurityException() }, { 90_000 }))
        assertEquals(90_000, DeviceSupport.resolveOneUiVersion({ throw NoClassDefFoundError() }, { 90_000 }))
    }
}
