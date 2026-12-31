package com.topherofit.thf.pulse

import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.records.metadata.Metadata
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthRecordEvidencePolicyTest {
    private fun assess(
        appPackageName: String = APP_PACKAGE,
        dataOrigin: String = "com.google.android.apps.fitness",
        recordType: String = "StepsRecord",
        recordId: String = "health-record-1",
        trustedRecordingMethod: Boolean = true,
        deviceType: Int? = Device.TYPE_PHONE,
        recordingMethod: Int? = Metadata.RECORDING_METHOD_ACTIVELY_RECORDED,
        exerciseType: Int? = null,
        startEpochMillis: Long? = null,
        endEpochMillis: Long? = null,
        isExerciseSession: Boolean = false,
        observedAtEpochMillis: Long? = 3_000L,
        systemManagedDeviceSourceVerified: Boolean = false,
    ) = HealthRecordEvidencePolicy.assess(
        appPackageName = appPackageName,
        dataOrigin = dataOrigin,
        recordType = recordType,
        recordId = recordId,
        trustedRecordingMethod = trustedRecordingMethod,
        deviceType = deviceType,
        recordingMethod = recordingMethod,
        exerciseType = exerciseType,
        startEpochMillis = startEpochMillis,
        endEpochMillis = endEpochMillis,
        isExerciseSession = isExerciseSession,
        observedAtEpochMillis = observedAtEpochMillis,
        systemManagedDeviceSourceVerified = systemManagedDeviceSourceVerified,
    )

    @Test
    fun selfAuthoredRecordsAreRejectedBeforeTheyCanQualify() {
        val result = assess(dataOrigin = APP_PACKAGE.uppercase())

        assertEquals(IntegrityClass.REJECTED, result.integrityClass)
        assertFalse(result.verifiedForRewards)
        assertEquals("SELF_AUTHORED", result.reason)
    }

    @Test
    fun rawManualAndUnknownMethodsCannotBePromotedByTrustedBoolean() {
        val manual = assess(recordingMethod = Metadata.RECORDING_METHOD_MANUAL_ENTRY)
        val unknown = assess(recordingMethod = Metadata.RECORDING_METHOD_UNKNOWN)
        val absent = assess(recordingMethod = null)

        listOf(manual, unknown, absent).forEach { result ->
            assertEquals(IntegrityClass.MANUAL, result.integrityClass)
            assertFalse(result.verifiedForRewards)
            assertEquals("MANUAL_OR_UNKNOWN_METHOD", result.reason)
        }
    }

    @Test
    fun callerCannotPromoteAnUntrustedMethodClassification() {
        val result = assess(
            trustedRecordingMethod = false,
            recordingMethod = Metadata.RECORDING_METHOD_ACTIVELY_RECORDED,
        )

        assertEquals(IntegrityClass.MANUAL, result.integrityClass)
        assertFalse(result.verifiedForRewards)
        assertEquals("MANUAL_OR_UNKNOWN_METHOD", result.reason)
    }

    @Test
    fun incompleteIdentityAndUnknownRecordTypesRemainSupportedButUnverified() {
        val missingId = assess(recordId = " ")
        val missingType = assess(recordType = "")
        val unknownType = assess(recordType = "FutureHealthRecord")

        listOf(missingId, missingType, unknownType).forEach { result ->
            assertEquals(IntegrityClass.SUPPORTED, result.integrityClass)
            assertFalse(result.verifiedForRewards)
        }
        assertEquals("INCOMPLETE_PROVIDER_IDENTITY", missingId.reason)
        assertEquals("INCOMPLETE_PROVIDER_IDENTITY", missingType.reason)
        assertEquals("UNSUPPORTED_RECORD_TYPE", unknownType.reason)
    }

    @Test
    fun onlyExactReviewedWritersAndCompatibleDeviceMetadataVerifyCoreRecords() {
        val approved = assess()
        val unreviewed = assess(dataOrigin = "com.example.unreviewed.health")
        val caseVariant = assess(dataOrigin = "COM.GOOGLE.ANDROID.APPS.FITNESS")
        val missingDevice = assess(deviceType = null)
        val unsupportedDevice = assess(deviceType = Device.TYPE_SCALE)

        assertEquals(IntegrityClass.VERIFIED, approved.integrityClass)
        assertTrue(approved.verifiedForRewards)

        listOf(unreviewed, caseVariant).forEach { result ->
            assertEquals(IntegrityClass.SUPPORTED, result.integrityClass)
            assertFalse(result.verifiedForRewards)
            assertEquals("UNTRUSTED_PROVIDER", result.reason)
        }
        listOf(missingDevice, unsupportedDevice).forEach { result ->
            assertEquals(IntegrityClass.SUPPORTED, result.integrityClass)
            assertFalse(result.verifiedForRewards)
            assertEquals("INCOMPATIBLE_OR_UNKNOWN_DEVICE_CLASS", result.reason)
        }
    }

    @Test
    fun theThreeReviewedMetricRecordFamiliesAreExplicitlyRecognized() {
        val results = listOf(
            assess(recordType = "StepsRecord"),
            assess(recordType = "DistanceRecord"),
            assess(recordType = "ActiveCaloriesBurnedRecord"),
        )

        results.forEach { result ->
            assertEquals(IntegrityClass.VERIFIED, result.integrityClass)
            assertTrue(result.verifiedForRewards)
        }
    }

    @Test
    fun exerciseSessionsRequireMappedTypeValidTimeAndObservationBoundary() {
        val missingType = assess(
            recordType = "ExerciseSessionRecord",
            isExerciseSession = true,
            exerciseType = null,
            startEpochMillis = 1_000L,
            endEpochMillis = 2_000L,
        )
        val invalidTime = assess(
            recordType = "ExerciseSessionRecord",
            isExerciseSession = true,
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_WALKING,
            startEpochMillis = 2_000L,
            endEpochMillis = 1_000L,
        )
        val missingObservation = assess(
            recordType = "ExerciseSessionRecord",
            isExerciseSession = true,
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
            startEpochMillis = 1_000L,
            endEpochMillis = 2_000L,
            observedAtEpochMillis = null,
        )
        val futureSession = assess(
            recordType = "ExerciseSessionRecord",
            isExerciseSession = true,
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_BIKING,
            startEpochMillis = 1_000L,
            endEpochMillis = 4_000L,
            observedAtEpochMillis = 3_000L,
        )

        listOf(missingType, invalidTime, missingObservation, futureSession).forEach { result ->
            assertEquals(IntegrityClass.SUPPORTED, result.integrityClass)
            assertFalse(result.verifiedForRewards)
        }
        assertEquals("MISSING_EXERCISE_TYPE", missingType.reason)
        assertEquals("INVALID_EXERCISE_SESSION_TIME", invalidTime.reason)
        assertEquals("MISSING_OBSERVATION_TIME", missingObservation.reason)
        assertEquals("FUTURE_EXERCISE_SESSION", futureSession.reason)
    }

    @Test
    fun walkingRunningAndCyclingSessionsUseReviewedExerciseTypeMappings() {
        val exerciseTypes = listOf(
            ExerciseSessionRecord.EXERCISE_TYPE_WALKING,
            ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
            ExerciseSessionRecord.EXERCISE_TYPE_BIKING,
        )

        exerciseTypes.forEach { exerciseType ->
            val result = assess(
                recordType = "ExerciseSessionRecord",
                isExerciseSession = true,
                exerciseType = exerciseType,
                startEpochMillis = 1_000L,
                endEpochMillis = 2_000L,
                observedAtEpochMillis = 3_000L,
            )

            assertEquals(IntegrityClass.VERIFIED, result.integrityClass)
            assertTrue(result.verifiedForRewards)
        }
    }

    @Test
    fun swimmingRequiresApprovedProviderAndCompatibleWatchOrBandMetadata() {
        val watch = assess(
            dataOrigin = "com.sec.android.app.shealth",
            recordType = "ExerciseSessionRecord",
            deviceType = Device.TYPE_WATCH,
            recordingMethod = Metadata.RECORDING_METHOD_ACTIVELY_RECORDED,
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
            startEpochMillis = 1_000L,
            endEpochMillis = 2_000L,
            isExerciseSession = true,
            observedAtEpochMillis = 3_000L,
        )
        val band = assess(
            dataOrigin = "com.google.android.apps.fitness",
            recordType = "ExerciseSessionRecord",
            deviceType = Device.TYPE_FITNESS_BAND,
            recordingMethod = Metadata.RECORDING_METHOD_AUTOMATICALLY_RECORDED,
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_OPEN_WATER,
            startEpochMillis = 1_000L,
            endEpochMillis = 2_000L,
            isExerciseSession = true,
            observedAtEpochMillis = 3_000L,
        )
        val phone = assess(
            recordType = "ExerciseSessionRecord",
            deviceType = Device.TYPE_PHONE,
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
            startEpochMillis = 1_000L,
            endEpochMillis = 2_000L,
            isExerciseSession = true,
            observedAtEpochMillis = 3_000L,
        )

        listOf(watch, band).forEach { result ->
            assertEquals(IntegrityClass.SUPPORTED, result.integrityClass)
            assertFalse(result.verifiedForRewards)
            assertEquals("SWIMMING_INELIGIBLE_UNVERIFIED_DEVICE_SOURCE", result.reason)
        }
        assertEquals(IntegrityClass.SUPPORTED, phone.integrityClass)
        assertFalse(phone.verifiedForRewards)
        assertEquals("SWIMMING_INELIGIBLE_NON_WEARABLE_ORIGIN", phone.reason)
    }

    @Test
    fun swimmingNeedsSystemManagedDeviceSourceBeforeRewardEligibility() {
        val verifiedWatch = assess(
            dataOrigin = "com.sec.android.app.shealth",
            recordType = "ExerciseSessionRecord",
            deviceType = Device.TYPE_WATCH,
            recordingMethod = Metadata.RECORDING_METHOD_ACTIVELY_RECORDED,
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
            startEpochMillis = 1_000L,
            endEpochMillis = 2_000L,
            isExerciseSession = true,
            observedAtEpochMillis = 3_000L,
            systemManagedDeviceSourceVerified = true,
        )
        val verifiedBand = assess(
            dataOrigin = "com.google.android.apps.fitness",
            recordType = "ExerciseSessionRecord",
            deviceType = Device.TYPE_FITNESS_BAND,
            recordingMethod = Metadata.RECORDING_METHOD_AUTOMATICALLY_RECORDED,
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_OPEN_WATER,
            startEpochMillis = 1_000L,
            endEpochMillis = 2_000L,
            isExerciseSession = true,
            observedAtEpochMillis = 3_000L,
            systemManagedDeviceSourceVerified = true,
        )

        listOf(verifiedWatch, verifiedBand).forEach { result ->
            assertEquals(IntegrityClass.VERIFIED, result.integrityClass)
            assertTrue(result.verifiedForRewards)
            assertEquals("APPROVED_PROVIDER_WITH_SYSTEM_VERIFIED_SWIMMING_DEVICE_SOURCE", result.reason)
        }
    }

    @Test
    fun syntheticWearableOriginRequiresExactSystemRegistryProof() {
        val syntheticWearableOrigin = "com.android.healthconnect.device.watch123"
        val metadataOnly = assess(
            dataOrigin = syntheticWearableOrigin,
            recordType = "ExerciseSessionRecord",
            deviceType = Device.TYPE_WATCH,
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
            startEpochMillis = 1_000L,
            endEpochMillis = 2_000L,
            isExerciseSession = true,
            observedAtEpochMillis = 3_000L,
        )
        val registryVerified = assess(
            dataOrigin = syntheticWearableOrigin,
            recordType = "ExerciseSessionRecord",
            deviceType = Device.TYPE_WATCH,
            exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
            startEpochMillis = 1_000L,
            endEpochMillis = 2_000L,
            isExerciseSession = true,
            observedAtEpochMillis = 3_000L,
            systemManagedDeviceSourceVerified = true,
        )

        assertFalse(metadataOnly.verifiedForRewards)
        assertEquals("UNTRUSTED_PROVIDER", metadataOnly.reason)
        assertTrue(registryVerified.verifiedForRewards)
        assertEquals(
            "APPROVED_PROVIDER_WITH_SYSTEM_VERIFIED_SWIMMING_DEVICE_SOURCE",
            registryVerified.reason,
        )
    }

    @Test
    fun exerciseFlagAndRawRecordTypeMustAgree() {
        val mismatch = assess(
            recordType = "StepsRecord",
            isExerciseSession = true,
        )

        assertEquals(IntegrityClass.SUPPORTED, mismatch.integrityClass)
        assertFalse(mismatch.verifiedForRewards)
        assertEquals("RECORD_TYPE_MISMATCH", mismatch.reason)
    }

    private companion object {
        const val APP_PACKAGE = "com.topherofit.thf.pulse"
    }
}
