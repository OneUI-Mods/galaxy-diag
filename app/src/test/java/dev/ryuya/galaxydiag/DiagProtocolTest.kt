package dev.ryuya.galaxydiag

import org.junit.Assert.*
import org.junit.Test

class DiagProtocolTest {
    @Test
    fun fixedPermissionBytes() {
        assertArrayEquals(byteArrayOf(0x11, 0xb0.toByte(), 0, 5, 1), DiagProtocol.request(true))
        assertArrayEquals(byteArrayOf(0x11, 0xb0.toByte(), 0, 5, 0), DiagProtocol.request(false))
    }

    @Test
    fun localRouterAndOtherProcessorsDoNotProveMpss() {
        assertFalse(
            DiagProtocol.hasMpssEndpoints(
                "4097 N/A 0 1 16419\n4097 N/A 2 1 16421\n4097 N/A 65 5 56"
            )
        )
        assertFalse(DiagProtocol.hasMpssEndpoints("4097 N/A 1 1 380\n4097 N/A 3 1 383"))
        assertFalse(DiagProtocol.hasMpssEndpoints("4097 N/A 1 0 380"))
    }

    @Test
    fun remoteInstancesAndNodeBothRequired() {
        assertTrue(
            DiagProtocol.hasMpssEndpoints(
                " 4097 N/A 1 0 389 DIAG service (MODEM:CMD)\n 4097 N/A 3 0 392 DIAG service (MODEM:DCI_CMD)"
            )
        )
        assertFalse(DiagProtocol.hasMpssEndpoints("4097 N/A 1 0 389\n4097 N/A 3 24 392"))
        assertFalse(
            DiagProtocol.hasMpssEndpoints("SERVICE VERSION INSTANCE NODE PORT\ngarbage\n4097")
        )
    }

    @Test
    fun onlyBothRemoteEndpointsOpenAndOnlyNeitherCloses() {
        val command = "4097 N/A 1 0 389"
        val dataCommand = "4097\tN/A  3  0 392 DIAG service"
        val other = "4097 N/A 1 1 380\n4097 N/A 3 24 392\n15 1 3 0 33"
        assertEquals(ConnectionState.OPEN, DiagProtocol.connectionState("$other\n$dataCommand\n$command"))
        assertEquals(ConnectionState.CLOSED, DiagProtocol.connectionState(other))
        for (remaining in listOf(command, dataCommand)) {
            val partial = DiagProtocol.connectionState("$remaining\n$other\n$remaining")
            assertEquals(ConnectionState.PARTIAL, partial)
            assertFalse(partial.satisfies("enable"))
            assertFalse(partial.satisfies("disable"))
            assertTrue(partial.satisfies("status"))
        }
        for (state in ConnectionState.entries) {
            assertEquals(state == ConnectionState.CLOSED, state.satisfies("disable"))
            assertEquals(state == ConnectionState.OPEN, state.satisfies("enable"))
        }
    }

    @Test
    fun errorsAndUnparseableMeasurementsCannotProveClosure() {
        for (text in listOf("", "SERVICE VERSION INSTANCE NODE PORT", "error", "4097 N/A 1 0", "4097 N/A 3 0 ?")) {
            assertEquals(ConnectionState.UNKNOWN, DiagProtocol.connectionState(text))
        }
        val rows = "4097 N/A 1 0 389\n4097 N/A 3 0 392"
        assertEquals(ConnectionState.UNKNOWN, DiagProtocol.connectionState(rows, exitCode = 1))
        assertEquals(ConnectionState.UNKNOWN, DiagProtocol.connectionState("15 1 3 0 33\n4097 N/A 1 0"))
        assertFalse(ConnectionState.UNKNOWN.satisfies("status"))
    }

    @Test
    fun parsingStopsAtTheSecondRequiredEndpoint() {
        val rows = sequence {
            yield("4097 N/A 1 0 389")
            yield("4097 N/A 3 0 392")
            error("両方の接続先を確認した後に次の行を読み取りました")
        }
        assertEquals(ConnectionState.OPEN, DiagProtocol.connectionState(rows))
    }

    @Test
    fun shellQuotesCannotExecutePathMetacharacters() {
        assertEquals("'/data/app/base.apk'", DiagProtocol.shellQuote("/data/app/base.apk"))
        assertEquals("'a'\"'\"'b'", DiagProtocol.shellQuote("a'b"))
    }

    @Test
    fun automaticRetriesAreBounded() {
        assertTrue(DiagProtocol.shouldRetry(0, true))
        assertTrue(DiagProtocol.shouldRetry(1, true))
        assertFalse(DiagProtocol.shouldRetry(2, true))
        assertFalse(DiagProtocol.shouldRetry(0, false))
        assertFalse(DiagProtocol.shouldRetry(-1, true))
    }
}
