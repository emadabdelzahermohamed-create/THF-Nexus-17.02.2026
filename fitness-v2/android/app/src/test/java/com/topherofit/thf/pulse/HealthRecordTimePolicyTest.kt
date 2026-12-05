package com.topherofit.thf.pulse

import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.records.metadata.Metadata
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class HealthRecordTimePolicyTest {
    @Test
    fun preservesBothRepresentableEpochMillisecondBoundaries() {
        assertEquals(Long.MIN_VALUE, HealthRecordTimePolicy.epochMillisOrNull(Instant.ofEpochMilli(Long.MIN_VALUE)))
        assertEquals(Long.MAX_VALUE, HealthRecordTimePolicy.epochMillisOrNull(Instant.ofEpochMilli(Long.MAX_VALUE)))
    }

    @Test
    fun returnsNullForNullAndInstantsOutsideTheEpochMillisecondRange() {
        assertNull(HealthRecordTimePolicy.epochMillisOrNull(null))
        assertNull(HealthRecordTimePolicy.epochMillisOrNull(Instant.MIN))
        assertNull(HealthRecordTimePolicy.epochMillisOrNull(Instant.MAX))
    }

    @Test
    fun outOfRangeExerciseStartOrEndFailsClosedInsteadOfPromotingEvidence() {
        fun assess(start: Instant, end: Instant) = HealthRecordEvidencePolicy.assess(
            appPackageName = "com.topherofit.thf.pulse",
            dataOrigin = "com.sec.android.app.shealth",
            recordType = HealthRecordType.EXERCISE_SESSION.stableId,
            recordId = "record-12345678",
            trustedRecordingMethod = true,
            deviceType = Device.TYPE_PHONE,
            recordingMethod = Metadata.RECORDING_METHOD_ACTIVELY_RECORDED,
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
            startEpochMillis = HealthRecordTimePolicy.epochMillisOrNull(start),
            endEpochMillis = HealthRecordTimePolicy.epochMillisOrNull(end),
            isExerciseSession = true,
            observedAtEpochMillis = 3_000L,
        )

        val invalidStart = assess(Instant.MAX, Instant.ofEpochMilli(2_000L))
        val invalidEnd = assess(Instant.ofEpochMilli(1_000L), Instant.MAX)

        assertFalse(invalidStart.verifiedForRewards)
        assertEquals(IntegrityClass.SUPPORTED, invalidStart.integrityClass)
        assertEquals("INVALID_EXERCISE_SESSION_TIME", invalidStart.reason)
        assertFalse(invalidEnd.verifiedForRewards)
        assertEquals(IntegrityClass.SUPPORTED, invalidEnd.integrityClass)
        assertEquals("INVALID_EXERCISE_SESSION_TIME", invalidEnd.reason)
    }
}
