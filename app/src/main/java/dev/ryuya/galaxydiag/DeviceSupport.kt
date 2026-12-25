package dev.ryuya.galaxydiag

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.WorkerThread
import java.util.Locale

internal object DeviceSupport {
    enum class State {
        SUPPORTED,
        UNSUPPORTED,
        UNKNOWN,
    }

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

    // メインスレッドでは外部コマンドも、判定中のワーカーのロック待ちも発生させない。
    fun quickCheck(): State =
        currentSupport.cached
            ?: evaluate(Build.VERSION.SDK_INT, Build.MANUFACTURER, Build.SOC_MODEL) { null }

    @WorkerThread
    fun resolve(): State = currentSupport.resolve()

    internal fun evaluate(
        sdk: Int,
        manufacturer: String,
        socModel: String,
        oneUiVersion: () -> Int?,
    ): State {
        if (sdk < MIN_ANDROID_SDK || !manufacturer.equals("samsung", ignoreCase = true))
            return State.UNSUPPORTED
        val model =
            socModelPattern.matchEntire(socModel.trim().uppercase(Locale.ROOT))?.groupValues?.get(1)
                ?: return State.UNSUPPORTED
        if (model !in supportedSocs) return State.UNSUPPORTED
        val version = oneUiVersion() ?: return State.UNKNOWN
        return if (version >= MIN_ONE_UI_VERSION) State.SUPPORTED else State.UNSUPPORTED
    }

    internal class CachedSupport(private val evaluator: () -> State) {
        @Volatile
        var cached: State? = null
            private set

        fun resolve(): State =
            cached ?: synchronized(this) {
                // 読み取り失敗による未確定の結果は保存せず、次の参照時に再判定する。
                cached ?: evaluator().also { if (it != State.UNKNOWN) cached = it }
            }
    }

    private fun readOneUiVersion(): Int? =
        resolveOneUiVersion(::readOneUiSystemProperty, ::readOneUiWithGetprop)

    internal fun resolveOneUiVersion(primary: () -> Int?, fallback: () -> Int?): Int? {
        val version =
            try {
                primary()
            } catch (error: Exception) {
                CommandOutput.checkCancellation(error)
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

    private fun readOneUiWithGetprop(): Int? =
        try {
            val process = ProcessBuilder("/system/bin/getprop", ONE_UI_PROPERTY).start()
            val result = CommandOutput.collect(process, GETPROP_TIMEOUT_MILLIS, 128)
            result.text.trim().toIntOrNull()?.takeIf { result.code == 0 }
        } catch (error: Exception) {
            CommandOutput.checkCancellation(error)
            null
        }
}
