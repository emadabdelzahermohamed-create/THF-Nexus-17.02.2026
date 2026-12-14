package com.topherofit.thf.pulse

import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.records.metadata.Metadata
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthRecordEvidencePolicyFailClosedTest {
    private fun assess(
        recordType: String,
        dataOrigin: String = "com.sec.android.app.shealth",
        isExerciseSession: Boolean = false,
        exerciseType: Int? = null,
        observedAtEpochMillis: Long? = 3_000L,
        recordingMethod: Int? = Metadata.RECORDING_METHOD_ACTIVELY_RECORDED,
        trustedRecordingMethod: Boolean = true,
    ) = HealthRecordEvidencePolicy.assess(
        appPackageName = "com.topherofit.thf.pulse",
        dataOrigin = dataOrigin,
        recordType = recordType,
        recordId = "record-12345678",
        trustedRecordingMethod = trustedRecordingMethod,
        deviceType = Device.TYPE_PHONE,
        recordingMethod = recordingMethod,
        exerciseType = exerciseType,
        startEpochMillis = if (isExerciseSession) 1_000L else null,
        endEpochMillis = if (isExerciseSession) 2_000L else null,
        isExerciseSession = isExerciseSession,
        observedAtEpochMillis = observedAtEpochMillis,
    )

    @Test
    fun unknownNonSessionRecordTypeStaysSupportedButNeverRewardVerified() {
        val result = assess(recordType = "FutureRecordFromNewSdk")

        assertEquals(IntegrityClass.SUPPORTED, result.integrityClass)
        assertFalse(result.verifiedForRewards)
        assertEquals("UNSUPPORTED_RECORD_TYPE", result.reason)
    }

    @Test
    fun metricTypeCannotBeReclassifiedAsAnExerciseSession() {
        val result = assess(
            recordType = HealthRecordType.STEPS.stableId,
            isExerciseSession = true,
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
        )

        assertEquals(IntegrityClass.SUPPORTED, result.integrityClass)
        assertFalse(result.verifiedForRewards)
        assertEquals("RECORD_TYPE_MISMATCH", result.reason)
    }

    @Test
    fun knownMetricRecordTypesKeepTheirExistingReviewedWriterPath() {
        val result = assess(recordType = HealthRecordType.STEPS.stableId)

        assertEquals(IntegrityClass.VERIFIED, result.integrityClass)
        assertTrue(result.verifiedForRewards)
        assertEquals("APPROVED_PROVIDER_WITH_DEVICE_METADATA", result.reason)
    }

    @Test
    fun typedExerciseSessionRemainsRecognizedWhenRuntimeTypeLabelIsMinified() {
        val result = assess(
            recordType = "a",
            isExerciseSession = true,
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
        )

        assertEquals(IntegrityClass.VERIFIED, result.integrityClass)
        assertTrue(result.verifiedForRewards)
    }

    @Test
    fun futureDatedExerciseSessionIsNotRewardVerified() {
        val result = assess(
            recordType = "a",
            isExerciseSession = true,
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
            observedAtEpochMillis = 1_999L,
        )

        assertEquals(IntegrityClass.SUPPORTED, result.integrityClass)
        assertFalse(result.verifiedForRewards)
        assertEquals("FUTURE_EXERCISE_SESSION", result.reason)
    }

    @Test
    fun exerciseSessionWithoutObservationBoundaryFailsClosed() {
        val result = assess(
            recordType = "a",
            isExerciseSession = true,
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
            observedAtEpochMillis = null,
        )

        assertEquals(IntegrityClass.SUPPORTED, result.integrityClass)
        assertFalse(result.verifiedForRewards)
        assertEquals("MISSING_OBSERVATION_TIME", result.reason)
    }

    @Test
    fun sessionEndingAtObservationBoundaryRemainsEligible() {
        val result = assess(
            recordType = "a",
            isExerciseSession = true,
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
            observedAtEpochMillis = 2_000L,
        )

        assertEquals(IntegrityClass.VERIFIED, result.integrityClass)
        assertTrue(result.verifiedForRewards)
    }

    @Test
    fun unknown_future_exercise_type_stays_supported_but_never_reward_verified() {
        val result = assess(
            recordType = HealthRecordType.EXERCISE_SESSION.stableId,
            isExerciseSession = true,
            exerciseType = Int.MAX_VALUE,
        )

        assertEquals(IntegrityClass.SUPPORTED, result.integrityClass)
        assertFalse(result.verifiedForRewards)
        assertEquals("UNSUPPORTED_EXERCISE_TYPE", result.reason)
    }

    @Test
    fun canonical_other_workout_type_remains_reward_verified() {
        val result = assess(
            recordType = HealthRecordType.EXERCISE_SESSION.stableId,
            isExerciseSession = true,
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_OTHER_WORKOUT,
        )

        assertEquals(IntegrityClass.VERIFIED, result.integrityClass)
        assertTrue(result.verifiedForRewards)
    }

    @Test
    fun trustedCallerFlagCannotOverrideManualRawRecordingMethod() {
        val result = assess(
            recordType = HealthRecordType.STEPS.stableId,
            recordingMethod = Metadata.RECORDING_METHOD_MANUAL_ENTRY,
        )

        assertEquals(IntegrityClass.MANUAL, result.integrityClass)
        assertFalse(result.verifiedForRewards)
        assertEquals("MANUAL_OR_UNKNOWN_METHOD", result.reason)
    }

    @Test
    fun missingRawRecordingMethodCannotBeRewardVerified() {
        val result = assess(
            recordType = HealthRecordType.STEPS.stableId,
            recordingMethod = null,
        )

        assertEquals(IntegrityClass.MANUAL, result.integrityClass)
        assertFalse(result.verifiedForRewards)
        assertEquals("MANUAL_OR_UNKNOWN_METHOD", result.reason)
    }

    @Test
    fun rawActiveMethodCannotOverrideUntrustedCallerClassification() {
        val result = assess(
            recordType = HealthRecordType.STEPS.stableId,
            recordingMethod = Metadata.RECORDING_METHOD_ACTIVELY_RECORDED,
            trustedRecordingMethod = false,
        )

        assertEquals(IntegrityClass.MANUAL, result.integrityClass)
        assertFalse(result.verifiedForRewards)
        assertEquals("MANUAL_OR_UNKNOWN_METHOD", result.reason)
    }


    @Test
    fun whitespacePaddedReviewedProviderCannotBecomeRewardVerified() {
        val result = assess(
            recordType = HealthRecordType.STEPS.stableId,
            dataOrigin = " com.sec.android.app.shealth ",
        )

        assertEquals(IntegrityClass.SUPPORTED, result.integrityClass)
        assertFalse(result.verifiedForRewards)
        assertEquals("UNTRUSTED_PROVIDER", result.reason)
    }

    @Test
    fun whitespacePaddedSelfAuthoredProviderRemainsRejected() {
        val result = assess(
            recordType = HealthRecordType.STEPS.stableId,
            dataOrigin = " com.topherofit.thf.pulse ",
        )

        assertEquals(IntegrityClass.REJECTED, result.integrityClass)
        assertFalse(result.verifiedForRewards)
        assertEquals("SELF_AUTHORED", result.reason)
    }

}
