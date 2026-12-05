package com.topherofit.thf.pulse

import java.time.Instant

/**
 * Converts Health Connect timestamps to the epoch-millisecond evidence contract.
 *
 * Instant supports a wider range than Long epoch milliseconds. Provider records outside
 * that range must become missing evidence and fail closed in HealthRecordEvidencePolicy;
 * they must not abort the entire Health Connect read with ArithmeticException.
 */
internal object HealthRecordTimePolicy {
    fun epochMillisOrNull(value: Instant?): Long? {
        if (value == null) return null
        return try {
            value.toEpochMilli()
        } catch (_: ArithmeticException) {
            null
        }
    }
}
