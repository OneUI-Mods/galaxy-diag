package dev.ryuya.galaxydiag

enum class ConnectionState {
    OPEN,
    CLOSED,
    PARTIAL,
    UNKNOWN;

    fun satisfies(operation: String): Boolean =
        when (operation) {
            "enable" -> this == OPEN
            "disable" -> this == CLOSED
            "status" -> this != UNKNOWN
            else -> false
        }
}

/** 電話機の識別子や任意の要求バイト列は外部から受け付けない。 */
object DiagProtocol {
    private val qrtrRow = Regex("""^\s*(\d+)\s+(?:N/A|\d+)\s+(\d+)\s+(\d+)\s+\d+(?=\s|$)""")

    fun request(enable: Boolean) = byteArrayOf(17, 176.toByte(), 0, 5, if (enable) 1 else 0)

    fun hasMpssEndpoints(list: String) = connectionState(list) == ConnectionState.OPEN

    fun connectionState(output: String, exitCode: Int = 0): ConnectionState =
        if (exitCode == 0) connectionState(output.lineSequence()) else ConnectionState.UNKNOWN

    internal fun connectionState(lines: Sequence<String>): ConnectionState {
        var hasValidRow = false
        var hasMalformedDiagRow = false
        var hasCommand = false
        var hasDataCommand = false
        for (line in lines) {
            // 先頭の 5 列だけを検証し、見出しやエラー文だけの出力を解除済みと誤認しない。
            val row = qrtrRow.find(line)
            if (row == null) {
                if (line.trimStart().startsWith("4097")) hasMalformedDiagRow = true
                continue
            }
            hasValidRow = true
            if (row.groupValues[1] != "4097" || row.groupValues[3] != "0") continue
            when (row.groupValues[2].toIntOrNull()) {
                1 -> hasCommand = true
                3 -> hasDataCommand = true
                null -> hasMalformedDiagRow = true
            }
            if (hasCommand && hasDataCommand) return ConnectionState.OPEN
        }
        return when {
            hasCommand || hasDataCommand -> ConnectionState.PARTIAL
            hasValidRow && !hasMalformedDiagRow -> ConnectionState.CLOSED
            else -> ConnectionState.UNKNOWN
        }
    }

    fun shellQuote(value: String) = "'" + value.replace("'", "'\"'\"'") + "'"

    fun shouldRetry(attempt: Int, enabled: Boolean) = enabled && attempt in 0..1
}
