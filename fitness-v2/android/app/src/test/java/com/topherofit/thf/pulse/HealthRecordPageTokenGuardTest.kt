package com.topherofit.thf.pulse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthRecordPageTokenGuardTest {
    @Test
    fun acceptsDistinctOpaqueTokensAndTerminalNull() {
        val guard = HealthRecordPageTokenGuard()

        guard.validate("page-token-1")
        guard.validate("page-token-2")
        guard.validate(null)
    }

    @Test
    fun rejectsRepeatedTokenAfterSeveralPages() {
        val guard = HealthRecordPageTokenGuard()
        guard.validate("page-token-1")
        guard.validate("page-token-2")

        val failure = runCatching { guard.validate("page-token-1") }.exceptionOrNull()

        assertTrue(failure is IllegalStateException)
        assertEquals("Health Connect returned a repeated page token", failure?.message)
    }

    @Test
    fun rejectsEmptyContinuationInsteadOfStartingAnUnboundedRead() {
        val guard = HealthRecordPageTokenGuard()

        val failure = runCatching { guard.validate("") }.exceptionOrNull()

        assertTrue(failure is IllegalArgumentException)
        assertEquals("Health Connect returned an empty page token", failure?.message)
    }

    @Test
    fun comparesOpaqueTokensExactlyWithoutCaseNormalization() {
        val guard = HealthRecordPageTokenGuard()

        guard.validate("Page-Token")
        guard.validate("page-token")
    }
}
