package dev.ryuya.galaxydiag

import java.io.IOException
import java.util.concurrent.CancellationException
import org.junit.Assert.*
import org.junit.Test

class RootRunnerTest {
    @Test
    fun nsgUsesExistingConnectionWithoutAnotherRequest() {
        val actions = mutableListOf<String>()
        val result = RootRunner.execute("enable", launchNsg = true) { action ->
            actions.add(action)
            CommandOutput.Result(0, "MPSS_STATE=OPEN\n")
        }
        assertEquals(listOf("status"), actions)
        assertTrue(result.operationSucceeded)
        assertTrue(result.canLaunchNsg)
        assertNull(result.rilResult)
    }

    @Test
    fun nsgRechecksAfterARejectedRequestAndUsesMeasuredOpenState() {
        for (initial in listOf("CLOSED", "PARTIAL", "UNKNOWN")) {
            val actions = mutableListOf<String>()
            val result = RootRunner.execute("enable", launchNsg = true) { action ->
                actions.add(action)
                if (action == "status") CommandOutput.Result(0, "MPSS_STATE=$initial")
                else CommandOutput.Result(0, "RIL_RESULT=-37\nMPSS_STATE=OPEN")
            }
            assertEquals(listOf("status", "enable"), actions)
            assertEquals(-37, result.rilResult)
            assertFalse(result.operationSucceeded)
            assertEquals(ConnectionState.OPEN, result.connectionState)
            assertTrue(result.canLaunchNsg)
        }
    }

    @Test
    fun manualReapplyDoesNotSkipTheRequest() {
        val result = RootRunner.execute("enable", false) { action ->
            assertEquals("enable", action)
            CommandOutput.Result(0, "RIL_RESULT=0\nMPSS_STATE=OPEN")
        }
        assertTrue(result.operationSucceeded)
        assertTrue(result.canLaunchNsg)
    }

    @Test
    fun failedOperationKeepsTheMeasuredConnection() {
        for (state in ConnectionState.entries) {
            val result = RootRunner.execute("disable", false) {
                CommandOutput.Result(6, "RIL_RESULT=0\nMPSS_STATE=${state.name}")
            }
            assertFalse(result.operationSucceeded)
            assertEquals(state, result.connectionState)
            assertEquals(state == ConnectionState.OPEN, result.canLaunchNsg)
        }
    }

    @Test
    fun successfulExitAloneCannotProveDisconnection() {
        for (state in ConnectionState.entries) {
            val result = RootRunner.execute("disable", false) {
                CommandOutput.Result(0, "RIL_RESULT=0\nMPSS_STATE=${state.name}")
            }
            assertEquals(state == ConnectionState.CLOSED, result.operationSucceeded)
        }
        val missing = RootRunner.execute("disable", false) {
            CommandOutput.Result(0, "RIL_RESULT=0\nDIAG_ERROR=MPSS_STATE=CLOSED")
        }
        assertFalse(missing.operationSucceeded)
        assertEquals(ConnectionState.UNKNOWN, missing.connectionState)
    }

    @Test
    fun cancellationProducesNoHistoryAndDoesNotRetry() {
        val actions = mutableListOf<String>()
        val result = CommandOutput.unlessCancelled {
            RootRunner.execute("enable", true) { action ->
                actions.add(action)
                throw CancellationException()
            }
        }
        assertNull(result)
        assertEquals(listOf("status"), actions)
    }

    @Test
    fun interruptedCommandAndLateInterruptAreNotDiagnosticFailures() {
        for (late in listOf(false, true)) {
            try {
                val result = CommandOutput.unlessCancelled {
                    RootRunner.execute("enable", false) {
                        if (!late) throw InterruptedException()
                        Thread.currentThread().interrupt()
                        CommandOutput.Result(0, "RIL_RESULT=0\nMPSS_STATE=OPEN")
                    }
                }
                assertNull(result)
                assertTrue(Thread.currentThread().isInterrupted)
            } finally {
                Thread.interrupted()
            }
        }
    }

    @Test
    fun ordinaryCommandErrorsRemainDiagnosticFailures() {
        val result = CommandOutput.unlessCancelled {
            RootRunner.execute("enable", false) { throw IOException("読み込み失敗") }
        }
        assertNotNull(result)
        assertFalse(checkNotNull(result).operationSucceeded)
        assertEquals(ConnectionState.UNKNOWN, result.connectionState)
    }
}
