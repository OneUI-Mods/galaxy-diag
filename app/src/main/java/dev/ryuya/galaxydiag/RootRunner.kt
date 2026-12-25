package dev.ryuya.galaxydiag

import android.content.Context
import androidx.annotation.WorkerThread
import java.io.IOException

internal object RootRunner {
    val executor = BackgroundExecutors.serial("GalaxyDiagCommands")

    fun prefs(context: Context) = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    data class Result(
        val operation: String,
        val operationSucceeded: Boolean,
        val connectionState: ConnectionState,
        val message: String,
        val rilResult: Int? = null,
        val measuredAt: Long = System.currentTimeMillis(),
    ) {
        val canLaunchNsg: Boolean
            get() = connectionState == ConnectionState.OPEN
    }

    @WorkerThread
    fun run(context: Context, operation: String, launchNsg: Boolean = false): Result {
        check(DeviceSupport.resolve() == DeviceSupport.State.SUPPORTED)
        val apk = DiagProtocol.shellQuote(context.applicationInfo.sourceDir)
        return execute(operation, launchNsg) { action ->
            val command =
                "CLASSPATH=$apk /system/bin/app_process /system/bin dev.ryuya.galaxydiag.RootMain $action"
            val process = ProcessBuilder("su", "-c", command).redirectErrorStream(true).start()
            CommandOutput.collect(process, 70_000, 32_768)
        }
    }

    internal fun execute(
        operation: String,
        launchNsg: Boolean,
        command: (String) -> CommandOutput.Result,
    ): Result {
        require(operation == "enable" || operation == "disable" || operation == "status")
        require(!launchNsg || operation == "enable")

        fun perform(action: String): Result {
            CommandOutput.checkCancellation()
            return try {
                val response = command(action)
                CommandOutput.checkCancellation()
                parse(action, response)
            } catch (error: Exception) {
                CommandOutput.checkCancellation(error)
                val message =
                    if (error is IOException && error.message?.contains("error=2") == true) {
                        "KernelSUなどのroot管理アプリでGalaxy DIAGへのroot許可を有効にしてから、再適用してください。"
                    } else "実行できませんでした：" + (error.message ?: error.javaClass.simpleName)
                Result(action, false, ConnectionState.UNKNOWN, message)
            }
        }

        // NSG 起動時だけ先に実測する。明示的な再適用では必ず設定要求を送る。
        if (launchNsg) {
            val current = perform("status")
            if (current.canLaunchNsg) return current
        }
        return perform(operation)
    }

    private fun parse(operation: String, response: CommandOutput.Result): Result {
        var state = ConnectionState.UNKNOWN
        var rilResult: Int? = null
        for (line in response.text.lineSequence()) {
            when {
                line.startsWith("MPSS_STATE=") -> {
                    val name = line.substringAfter('=')
                    state = ConnectionState.entries.firstOrNull { it.name == name } ?: ConnectionState.UNKNOWN
                }
                line.startsWith("RIL_RESULT=") -> rilResult = line.substringAfter('=').toIntOrNull()
            }
        }
        val accepted = operation == "status" || (rilResult ?: -1) >= 0
        val succeeded = response.code == 0 && accepted && state.satisfies(operation)
        val measurement =
            when (state) {
                ConnectionState.OPEN -> "MPSS接続を確認しました。NSGで測定できます。"
                ConnectionState.CLOSED -> "MPSSは公開されていません。"
                ConnectionState.PARTIAL -> "MPSSの接続先が片方だけ公開されています。"
                ConnectionState.UNKNOWN -> "MPSSの状態を確認できませんでした。"
            }
        val message =
            when {
                succeeded && operation == "disable" -> "DIAG許可を解除しました。"
                succeeded -> measurement
                "PHONE_SERVICE_UNAVAILABLE" in response.text ->
                    "Samsungの電話サービスを利用できません。\n$measurement"
                rilResult != null -> "設定要求の結果：$rilResult\n$measurement"
                else -> "$measurement\nroot許可と端末の状態を確認してください。\n" +
                    response.text.trim().takeLast(500)
            }
        return Result(operation, succeeded, state, message, rilResult)
    }

    // ジョブの停止と競合しないよう、呼び出し側で完了を受理した時点でのみ記録する。
    fun save(context: Context, result: Result) {
        val settings = prefs(context)
        val editor = settings.edit()
            .putString("last_message", result.message)
            .putLong("last_at", result.measuredAt)
            .putString("last_operation", result.operation)
            .putBoolean("last_success", result.operationSucceeded)
            .putString("last_connection", result.connectionState.name)
        if (result.operation == "enable" && result.operationSucceeded && !settings.getBoolean("initialized", false)) {
            if (!settings.contains("auto_boot")) editor.putBoolean("auto_boot", true)
            editor.putBoolean("initialized", true)
        }
        editor.apply()
    }

    fun saved(context: Context): Result? {
        val settings = prefs(context)
        val measuredAt = settings.getLong("last_at", 0)
        if (measuredAt == 0L) return null
        val operation = settings.getString("last_operation", null).orEmpty()
        val succeeded = settings.getBoolean("last_success", false)
        val state =
            when (val stored = settings.getString("last_connection", null)) {
                "true" -> ConnectionState.OPEN
                "false" -> ConnectionState.CLOSED
                null -> when {
                    succeeded && operation == "enable" -> ConnectionState.OPEN
                    succeeded && operation == "disable" -> ConnectionState.CLOSED
                    else -> ConnectionState.UNKNOWN
                }
                else -> ConnectionState.entries.firstOrNull { it.name == stored } ?: ConnectionState.UNKNOWN
            }
        return Result(
            operation, succeeded, state, settings.getString("last_message", null).orEmpty(),
            measuredAt = measuredAt,
        )
    }
}
