package dev.ryuya.galaxydiag

import android.annotation.SuppressLint
import android.os.Build
import java.util.Locale

internal object DeviceSupport {
    private const val MIN_ANDROID_SDK = 37
    private const val MIN_ONE_UI_VERSION = 90_000
    private const val ONE_UI_PROPERTY = "ro.build.version.oneui"
    private const val GETPROP_TIMEOUT_MILLIS = 2_000L
    private val socModelPattern = Regex("(SM[0-9]{4})Q?(?:-[A-Z0-9]+)*")
    private val supportedSocs = setOf("SM8650", "SM8750", "SM8845", "SM8850", "SM8950", "SM8975")

    private val currentSupport =
        CachedSupport {
            evaluate(Build.VERSION.SDK_INT, Build.MANUFACTURER, Build.SOC_MODEL, ::readOneUiVersion)
        }

    val current: Boolean
        get() = currentSupport.isSupported()

    fun matches(sdk: Int, manufacturer: String, socModel: String, oneUiVersion: () -> Int?): Boolean =
        evaluate(sdk, manufacturer, socModel, oneUiVersion) == true

    internal fun evaluate(
        sdk: Int,
        manufacturer: String,
        socModel: String,
        oneUiVersion: () -> Int?,
    ): Boolean? {
        if (sdk < MIN_ANDROID_SDK || !manufacturer.equals("samsung", ignoreCase = true)) return false
        val model = socModelPattern.matchEntire(socModel.trim().uppercase(Locale.ROOT))?.groupValues?.get(1)
            ?: return false
        if (model !in supportedSocs) return false
        return oneUiVersion()?.let { it >= MIN_ONE_UI_VERSION }
    }

    internal class CachedSupport(private val evaluator: () -> Boolean?) {
        private val lock = Any()
        @Volatile private var cached: Boolean? = null

        fun isSupported(): Boolean {
            cached?.let { return it }
            return synchronized(lock) {
                // 読み取り失敗による未確定の結果は保存せず、次の参照時に再判定する。
                cached ?: evaluator()?.also { cached = it } ?: false
            }
        }
    }

    private fun readOneUiVersion(): Int? =
        resolveOneUiVersion(::readOneUiSystemProperty, ::readOneUiWithGetprop)

    internal fun resolveOneUiVersion(primary: () -> Int?, fallback: () -> Int?): Int? {
        val version =
            try {
                primary()
            } catch (_: Exception) {
                null
            } catch (_: LinkageError) {
                null
            }
        return version ?: fallback()
    }

    @SuppressLint("PrivateApi")
    private fun readOneUiSystemProperty(): Int? {
        val getter =
            Class.forName("android.os.SystemProperties")
                .getMethod("get", String::class.java, String::class.java)
        return (getter.invoke(null, ONE_UI_PROPERTY, "") as? String)?.trim()?.toIntOrNull()
    }

    private fun readOneUiWithGetprop(): Int? = runCatching {
        val process = ProcessBuilder("/system/bin/getprop", ONE_UI_PROPERTY).start()
        val result = CommandOutput.collect(process, timeoutMillis = GETPROP_TIMEOUT_MILLIS, maximumBytes = 128)
        result.text.trim().toIntOrNull()?.takeIf { result.code == 0 }
    }.getOrNull()
}
