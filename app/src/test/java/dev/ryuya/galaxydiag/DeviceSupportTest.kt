package dev.ryuya.galaxydiag

import dev.ryuya.galaxydiag.DeviceSupport.State
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeviceSupportTest {
    @Test
    fun acceptsKnownChipsetsAndVariantsAtTheMinimumOrLater() {
        for (model in listOf("SM8650", "sm8650q-ab", "SM8750-AC", "SM8845", "SM8850-5-AC", "SM8950", "SM8975")) {
            assertEquals(model, State.SUPPORTED, DeviceSupport.evaluate(37, "Samsung", model) { 90_000 })
        }
        assertEquals(State.SUPPORTED, DeviceSupport.evaluate(38, "samsung", "SM8850") { 100_000 })
    }

    @Test
    fun distinguishesUnverifiedSoftwareFromOlderVersions() {
        assertEquals(State.UNSUPPORTED, DeviceSupport.evaluate(37, "samsung", "SM8850") { 89_999 })
        assertEquals(State.UNKNOWN, DeviceSupport.evaluate(37, "samsung", "SM8850") { null })
        assertEquals(State.UNSUPPORTED, DeviceSupport.evaluate(36, "samsung", "SM8850") { error("非対応端末でプロパティを読み取りました") })
    }

    @Test
    fun rejectsUnknownChipsetsAndOtherManufacturersBeforeReadingTheProperty() {
        for (model in listOf("SM8550", "SM8735", "SM88501", "SM9000", "S5E9965", "")) {
            assertEquals(model, State.UNSUPPORTED, DeviceSupport.evaluate(37, "samsung", model) { error("非対応端末でプロパティを読み取りました") })
        }
        assertEquals(State.UNSUPPORTED, DeviceSupport.evaluate(37, "Google", "SM8850") { error("非対応端末でプロパティを読み取りました") })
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

        assertEquals(State.UNKNOWN, support.resolve())
        assertNull(support.cached)
        assertEquals(1, reads)
        assertEquals(State.SUPPORTED, support.resolve())
        assertEquals(State.SUPPORTED, support.resolve())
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

        assertEquals(State.UNSUPPORTED, support.resolve())
        assertEquals(State.UNSUPPORTED, support.resolve())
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

            assertEquals(State.UNSUPPORTED, support.resolve())
            assertEquals(State.UNSUPPORTED, support.resolve())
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
