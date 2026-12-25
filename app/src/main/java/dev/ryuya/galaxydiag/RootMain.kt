package dev.ryuya.galaxydiag

import android.os.IBinder
import android.system.Os
import java.io.File
import kotlin.system.exitProcess

/** 署名済み APK 内で要求ごとに起動し、処理後に終了する補助プロセス。 */
object RootMain {
    @JvmStatic
    fun main(args: Array<String>) {
        try {
            require(args.size == 1 && args[0] in setOf("enable", "disable", "status")) {
                "INVALID_OPERATION"
            }
            check(Os.getuid() == 0) { "ROOT_REQUIRED" }
            val operation = args[0]
            if (operation != "status") {
                // 固定の通知を送るときだけ、Samsung の電話サービスが受け付ける UID に変更する。
                Os.setgid(1000)
                Os.setuid(1000)
                try {
                    val result = requestPermission(operation == "enable")
                    println("RIL_RESULT=$result")
                } catch (error: Exception) {
                    CommandOutput.checkCancellation(error)
                    report(error)
                }
            }

            // RIL の拒否や例外だけでは、すでに公開中の接続の有無は判断できない。
            val attempts = if (operation == "status") 1 else 5
            for (attempt in 1..attempts) {
                val state = measure()
                if (state.satisfies(operation) || attempt == attempts) {
                    println("MPSS_STATE=${state.name}")
                    if (state == ConnectionState.OPEN || state == ConnectionState.CLOSED) {
                        println("MPSS_OPEN=${state == ConnectionState.OPEN}")
                    }
                    if (!state.satisfies(operation)) exitProcess(6)
                    return
                }
                Thread.sleep(3000)
            }
        } catch (error: Throwable) {
            report(error)
            exitProcess(5)
        }
    }

    private fun requestPermission(enable: Boolean): Int {
        val binder =
            Class.forName("android.os.ServiceManager")
                .getMethod("getService", String::class.java)
                .invoke(null, "isemtelephony") as? IBinder
                ?: error("PHONE_SERVICE_UNAVAILABLE")
        val service =
            Class.forName("com.android.internal.telephony.ISemTelephony\$Stub")
                .getMethod("asInterface", IBinder::class.java)
                .invoke(null, binder)
        return service.javaClass
            .getMethod(
                "invokeOemRilRequestRawForPhone",
                Int::class.javaPrimitiveType,
                ByteArray::class.java,
                ByteArray::class.java,
            )
            .invoke(service, 0, DiagProtocol.request(enable), ByteArray(200)) as Int
    }

    private fun measure(): ConnectionState =
        try {
            val process =
                ProcessBuilder("/vendor/bin/qrtr-lookup").redirectError(File("/dev/null")).start()
            val response = CommandOutput.collect(process, 5_000, 1_048_576)
            DiagProtocol.connectionState(response.text, response.code)
        } catch (error: Exception) {
            CommandOutput.checkCancellation(error)
            report(error)
            ConnectionState.UNKNOWN
        }

    private fun report(error: Throwable) {
        val cause = error.cause ?: error
        System.err.println("DIAG_ERROR=" + cause.javaClass.simpleName + ":" + cause.message)
    }
}
