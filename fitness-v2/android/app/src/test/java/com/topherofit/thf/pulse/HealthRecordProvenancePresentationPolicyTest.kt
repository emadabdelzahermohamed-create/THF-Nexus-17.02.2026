package com.topherofit.thf.pulse

import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.records.metadata.Metadata
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthRecordProvenancePresentationPolicyTest {
    private fun evidence(
        source: String = "com.samsung.android.wear.shealth",
        type: String = "StepsRecord",
        id: String = "provider-record-private-123",
        canonicalKey: String? = null,
        method: Int = Metadata.RECORDING_METHOD_AUTOMATICALLY_RECORDED,
        device: Int? = Device.TYPE_WATCH,
        integrity: IntegrityClass = IntegrityClass.VERIFIED,
        verified: Boolean = true,
        reason: String = "APPROVED_PROVIDER_WITH_DEVICE_METADATA",
        exerciseType: Int? = null,
        startEpochMillis: Long? = null,
        endEpochMillis: Long? = null,
        observedAtEpochMillis: Long? = 3_000L,
        systemManagedDeviceSourceVerified: Boolean = false,
    ) = HealthRecordEvidence(
        recordId = id,
        canonicalKey = canonicalKey ?: WorkoutIdentity.stableHealthRecordKey(source, type, id),
        clientRecordId = "private-client-record-id",
        clientRecordVersion = 7L,
        lastModifiedTime = Instant.parse("2026-11-13T10:00:00Z"),
        recordType = type,
        dataOrigin = source,
        recordingMethod = method,
        deviceType = device,
        deviceManufacturer = "Private Manufacturer",
        deviceModel = "Private Model",
        integrityClass = integrity,
        verifiedForRewards = verified,
        verificationReason = reason,
        exerciseType = exerciseType,
        startEpochMillis = startEpochMillis,
        endEpochMillis = endEpochMillis,
        observedAtEpochMillis = observedAtEpochMillis,
        systemManagedDeviceSourceVerified = systemManagedDeviceSourceVerified,
    )

    @Test
    fun verifiedRecordProducesStablePseudonymousSourceLabelledSummary() {
        val record = evidence()
        val first = HealthRecordProvenancePresentationPolicy.summarize(record)
        val second = HealthRecordProvenancePresentationPolicy.summarize(record)

        assertEquals(first, second)
        assertNull(first.sourcePackage)
        assertEquals("samsung_health", first.sourceLabel)
        assertEquals("StepsRecord", first.recordType)
        assertEquals("automatically_recorded", first.recordingMethod)
        assertEquals("watch", first.deviceClass)
        assertEquals("VERIFIED", first.integrityClass)
        assertEquals("APPROVED_PROVIDER_WITH_DEVICE_METADATA", first.verificationReason)
        assertTrue(first.rewardEligible)
        assertNotNull(first.recordKey)
        assertTrue(first.recordKey!!.matches(Regex("^thf-health-[0-9a-f]{40}$")))
    }

    @Test
    fun rawProviderAndClientRecordIdsNeverAppearInTheSummary() {
        val record = evidence()
        val summary = HealthRecordProvenancePresentationPolicy.summarize(record)

        assertFalse(summary.toString().contains(record.recordId))
        assertFalse(summary.toString().contains(requireNotNull(record.clientRecordId)))
        assertFalse(summary.toString().contains(requireNotNull(record.deviceManufacturer)))
        assertFalse(summary.toString().contains(requireNotNull(record.deviceModel)))
        assertNotEquals(record.recordId, summary.recordKey)
    }

    @Test
    fun providerAndRecordTypeArePartOfThePseudonymousIdentity() {
        val samsung = HealthRecordProvenancePresentationPolicy.summarize(evidence())
        val google = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(source = "com.google.android.apps.fitness"),
        )
        val distance = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(type = "DistanceRecord"),
        )

        assertNotEquals(samsung.recordKey, google.recordKey)
        assertNotEquals(samsung.recordKey, distance.recordKey)
    }

    @Test
    fun incompleteOrMismatchedIdentityHasNoStableKeyAndCannotQualify() {
        val missingId = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(id = " "),
        )
        val mismatchedKey = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(canonicalKey = "thf-health-0000000000000000000000000000000000000000"),
        )

        assertNull(missingId.recordKey)
        assertFalse(missingId.rewardEligible)
        assertNull(mismatchedKey.recordKey)
        assertFalse(mismatchedKey.rewardEligible)
    }

    @Test
    fun malformedSourcePackageIsNotExposedOrRewardEligible() {
        val summary = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(source = "com.example\n<script>"),
        )

        assertNull(summary.sourcePackage)
        assertNull(summary.recordKey)
        assertFalse(summary.rewardEligible)
    }

    @Test
    fun unknownRecordTypesKeepDiagnosticIdentityButNeverQualify() {
        val summary = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(type = "FutureSensitiveRecord"),
        )

        assertEquals("unknown", summary.recordType)
        assertNotNull(summary.recordKey)
        assertFalse(summary.rewardEligible)
    }

    @Test
    fun unreviewedProviderRemainsSourceLabelledButNotRewardEligible() {
        val summary = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(
                source = "com.example.unreviewed.health",
                integrity = IntegrityClass.SUPPORTED,
                verified = false,
                reason = "UNTRUSTED_PROVIDER",
            ),
        )

        assertNull(summary.sourcePackage)
        assertEquals("other_health_app", summary.sourceLabel)
        assertEquals("SUPPORTED", summary.integrityClass)
        assertFalse(summary.rewardEligible)
    }

    @Test
    fun unreviewedProviderCannotQualifyEvenIfUpstreamEvidenceIsInconsistent() {
        val summary = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(
                source = "com.example.unreviewed.health",
                integrity = IntegrityClass.VERIFIED,
                verified = true,
                reason = "APPROVED_PROVIDER_WITH_DEVICE_METADATA",
            ),
        )

        assertNull(summary.sourcePackage)
        assertEquals("other_health_app", summary.sourceLabel)
        assertEquals("VERIFIED", summary.integrityClass)
        assertFalse(summary.rewardEligible)
    }

    @Test
    fun presentationCannotUpgradeSupportedEvidenceToRewardEligible() {
        val summary = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(integrity = IntegrityClass.SUPPORTED, verified = true),
        )

        assertEquals("SUPPORTED", summary.integrityClass)
        assertFalse(summary.rewardEligible)
    }

    @Test
    fun manualAndUnknownRecordingMethodsAreLabelledAndIneligible() {
        val manual = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(method = Metadata.RECORDING_METHOD_MANUAL_ENTRY),
        )
        val unknown = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(method = Metadata.RECORDING_METHOD_UNKNOWN),
        )

        assertEquals("manual_entry", manual.recordingMethod)
        assertFalse(manual.rewardEligible)
        assertEquals("unknown", unknown.recordingMethod)
        assertFalse(unknown.rewardEligible)
    }

    @Test
    fun incompatibleDeviceClassCannotBePresentedAsRewardEligible() {
        val scale = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(device = Device.TYPE_SCALE),
        )
        val missing = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(device = null),
        )

        assertEquals("scale", scale.deviceClass)
        assertFalse(scale.rewardEligible)
        assertEquals("unknown", missing.deviceClass)
        assertFalse(missing.rewardEligible)
    }

    @Test
    fun sourcePackageIdentityIsNotNormalizedAndReasonIsConstrained() {
        val summary = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(
                source = "COM.SAMSUNG.ANDROID.WEAR.SHEALTH",
                reason = "approved provider\n<script>",
            ),
        )

        assertNull(summary.sourcePackage)
        assertEquals("other_health_app", summary.sourceLabel)
        assertFalse(summary.rewardEligible)
        assertEquals("UNSPECIFIED", summary.verificationReason)
        assertFalse(summary.toString().contains("<script>"))
    }

    @Test
    fun whitespacePaddedSourcePackageIsNotExposedOrRewardEligible() {
        val summary = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(source = " com.sec.android.app.shealth "),
        )

        assertNull(summary.sourcePackage)
        assertNull(summary.recordKey)
        assertFalse(summary.rewardEligible)
    }

    @Test
    fun swimmingPresentationRejectsWatchOrBandWithoutSystemManagedSourceProof() {
        val watch = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(
                type = "ExerciseSessionRecord",
                device = Device.TYPE_WATCH,
                exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
                startEpochMillis = 1_000L,
                endEpochMillis = 2_000L,
            ),
        )
        val band = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(
                type = "ExerciseSessionRecord",
                device = Device.TYPE_FITNESS_BAND,
                exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_OPEN_WATER,
                startEpochMillis = 1_000L,
                endEpochMillis = 2_000L,
            ),
        )

        // Device.type and a reviewed writer are not system-managed source proof.
        // HealthRecordEvidence has no registry proof yet, so presentation must stay closed.
        assertFalse(watch.rewardEligible)
        assertFalse(band.rewardEligible)
    }

    @Test
    fun swimmingPresentationAcceptsWatchOrBandOnlyWithSystemManagedSourceProof() {
        val watch = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(
                source = "com.android.healthconnect.device.watch123",
                type = "ExerciseSessionRecord",
                device = Device.TYPE_WATCH,
                exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
                startEpochMillis = 1_000L,
                endEpochMillis = 2_000L,
                systemManagedDeviceSourceVerified = true,
            ),
        )
        val band = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(
                source = "com.android.healthconnect.device.band456",
                type = "ExerciseSessionRecord",
                device = Device.TYPE_FITNESS_BAND,
                exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_OPEN_WATER,
                startEpochMillis = 1_000L,
                endEpochMillis = 2_000L,
                systemManagedDeviceSourceVerified = true,
            ),
        )

        assertTrue(watch.rewardEligible)
        assertTrue(band.rewardEligible)
        assertEquals("system_managed_wearable", watch.sourceLabel)
        assertEquals("system_managed_wearable", band.sourceLabel)
        assertEquals(
            setOf("Connected wearable / جهاز قابل للارتداء متصل"),
            HealthRecordProvenancePresentationPolicy.sourceLabels(listOf(watch, band)),
        )
        assertNull(watch.sourcePackage)
        assertFalse(watch.toString().contains("com.android.healthconnect.device"))
    }

    @Test
    fun swimmingPresentationRejectsPhoneRingAndChestStrapEvenWithVerifiedUpstreamFlags() {
        listOf(Device.TYPE_PHONE, Device.TYPE_RING, Device.TYPE_CHEST_STRAP).forEach { device ->
            val summary = HealthRecordProvenancePresentationPolicy.summarize(
                evidence(
                    type = "ExerciseSessionRecord",
                    device = device,
                    exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
                    startEpochMillis = 1_000L,
                    endEpochMillis = 2_000L,
                    integrity = IntegrityClass.VERIFIED,
                    verified = true,
                ),
            )
            assertFalse(summary.rewardEligible)
        }
    }

    @Test
    fun swimmingPresentationRejectsMissingSportOrInvalidSessionTimes() {
        val missingSport = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(
                type = "ExerciseSessionRecord",
                device = Device.TYPE_WATCH,
                startEpochMillis = 1_000L,
                endEpochMillis = 2_000L,
            ),
        )
        val missingStart = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(
                type = "ExerciseSessionRecord",
                device = Device.TYPE_WATCH,
                exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
                endEpochMillis = 2_000L,
            ),
        )
        val reversedTime = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(
                type = "ExerciseSessionRecord",
                device = Device.TYPE_WATCH,
                exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
                startEpochMillis = 2_000L,
                endEpochMillis = 1_000L,
            ),
        )

        assertFalse(missingSport.rewardEligible)
        assertFalse(missingStart.rewardEligible)
        assertFalse(reversedTime.rewardEligible)
    }

    @Test
    fun nonSwimmingPhoneSessionKeepsReviewedProviderPathWithValidSessionMetadata() {
        val summary = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(
                type = "ExerciseSessionRecord",
                device = Device.TYPE_PHONE,
                exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
                startEpochMillis = 1_000L,
                endEpochMillis = 2_000L,
            ),
        )

        assertTrue(summary.rewardEligible)
    }

    @Test
    fun unmappedFutureExerciseTypeCannotBePresentedAsRewardEligible() {
        val summary = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(
                type = "ExerciseSessionRecord",
                device = Device.TYPE_WATCH,
                exerciseType = Int.MAX_VALUE,
                startEpochMillis = 1_000L,
                endEpochMillis = 2_000L,
                observedAtEpochMillis = 3_000L,
                integrity = IntegrityClass.VERIFIED,
                verified = true,
            ),
        )

        assertFalse(summary.rewardEligible)
    }

    @Test
    fun reviewedOtherExerciseTypeRemainsEligibleAtPresentationBoundary() {
        val summary = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(
                type = "ExerciseSessionRecord",
                device = Device.TYPE_PHONE,
                exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING,
                startEpochMillis = 1_000L,
                endEpochMillis = 2_000L,
                observedAtEpochMillis = 3_000L,
            ),
        )

        assertTrue(summary.rewardEligible)
    }

    @Test
    fun futureDatedExerciseSessionCannotBePresentedAsRewardEligible() {
        val summary = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(
                type = "ExerciseSessionRecord",
                device = Device.TYPE_WATCH,
                exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
                startEpochMillis = 1_000L,
                endEpochMillis = 4_000L,
                observedAtEpochMillis = 3_000L,
                integrity = IntegrityClass.VERIFIED,
                verified = true,
            ),
        )

        assertFalse(summary.rewardEligible)
    }

    @Test
    fun missingObservationBoundaryCannotBePresentedAsRewardEligible() {
        val summary = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(
                type = "ExerciseSessionRecord",
                device = Device.TYPE_WATCH,
                exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
                startEpochMillis = 1_000L,
                endEpochMillis = 2_000L,
                observedAtEpochMillis = null,
                integrity = IntegrityClass.VERIFIED,
                verified = true,
            ),
        )

        assertFalse(summary.rewardEligible)
    }

    @Test
    fun metricRecordCannotCarryExerciseSessionMetadataIntoRewardPresentation() {
        val summary = HealthRecordProvenancePresentationPolicy.summarize(
            evidence(
                type = "StepsRecord",
                exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
                startEpochMillis = 1_000L,
                endEpochMillis = 2_000L,
            ),
        )

        assertFalse(summary.rewardEligible)
    }

    @Test
    fun healthSnapshotExposesOnlyPrivacyReducedRecordProvenance() {
        val record = evidence()
        val snapshot = HealthSnapshot(
            steps = 120L,
            distanceMeters = null,
            activeCaloriesKcal = null,
            exerciseSessions = null,
            origins = setOf(record.dataOrigin),
            latestSessionEnd = null,
            recordsRead = 1,
            verifiedRecords = 1,
            excludedManualOrUnknownRecords = 0,
            duplicateRecordsExcluded = 0,
            recordEvidence = listOf(record),
            dataReadSuccessfully = true,
            hasVerifiedRewardData = true,
        )

        val summary = snapshot.recordProvenance.single()
        assertNull(summary.sourcePackage)
        assertEquals("samsung_health", summary.sourceLabel)
        assertEquals(record.canonicalKey, summary.recordKey)
        assertTrue(summary.rewardEligible)
        assertFalse(summary.toString().contains(record.recordId))
        assertFalse(summary.toString().contains(requireNotNull(record.clientRecordId)))
    }
}
