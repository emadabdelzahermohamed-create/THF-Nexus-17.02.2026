package com.topherofit.thf.pulse

import androidx.health.connect.client.records.metadata.Device
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SwimmingEligibilityPolicyTest {
    private fun evidence(
        sport: SportKind = SportKind.SWIMMING_POOL,
        origin: EvidenceOrigin = EvidenceOrigin.HEALTH_WEARABLE,
        source: String? = "com.sec.android.app.shealth",
        device: String? = "watch",
        recordId: String? = "health-record-1",
        kind: SwimmingRecordKind = SwimmingRecordKind.EXERCISE_SESSION,
        method: SwimmingRecordingMethod = SwimmingRecordingMethod.AUTOMATIC,
        start: Long = 1_000_000L,
        end: Long = 1_600_000L,
        anomalyRejected: Boolean = false,
        systemManagedDeviceSourceVerified: Boolean = false,
    ) = SwimmingEvidence(
        sport = sport,
        origin = origin,
        sourcePackage = source,
        deviceType = device,
        recordId = recordId,
        recordKind = kind,
        recordingMethod = method,
        startEpochMillis = start,
        endEpochMillis = end,
        anomalyRejected = anomalyRejected,
        systemManagedDeviceSourceVerified = systemManagedDeviceSourceVerified,
    )

    @Test
    fun compatible_wearable_exercise_records_from_reviewed_writers_are_eligible() {
        val pool = SwimmingEligibilityPolicy.evaluate(evidence(systemManagedDeviceSourceVerified = true))
        val openWater = SwimmingEligibilityPolicy.evaluate(
            evidence(
                sport = SportKind.SWIMMING_OPEN_WATER,
                source = "com.google.android.apps.fitness",
                device = "fitness_band",
                method = SwimmingRecordingMethod.ACTIVE,
                systemManagedDeviceSourceVerified = true,
            ),
        )
        val samsungWearable = SwimmingEligibilityPolicy.evaluate(
            evidence(
                source = "com.samsung.android.wear.shealth",
                device = "watch",
                systemManagedDeviceSourceVerified = true,
            ),
        )

        assertTrue(pool.eligibleForVerifiedSwimmingProgress)
        assertEquals(SwimmingEligibilityReason.ELIGIBLE, pool.reason)
        assertTrue(openWater.eligibleForVerifiedSwimmingProgress)
        assertEquals(SwimmingEligibilityReason.ELIGIBLE, openWater.reason)
        assertTrue(samsungWearable.eligibleForVerifiedSwimmingProgress)
    }

    @Test
    fun synthetic_device_origin_requires_system_managed_registry_proof() {
        val syntheticOrigin = "com.android.healthconnect.device.watch123"
        val metadataOnly = SwimmingEligibilityPolicy.evaluate(evidence(source = syntheticOrigin))
        val registryVerified = SwimmingEligibilityPolicy.evaluate(
            evidence(
                source = syntheticOrigin,
                systemManagedDeviceSourceVerified = true,
            ),
        )

        assertFalse(metadataOnly.eligibleForVerifiedSwimmingProgress)
        assertEquals(SwimmingEligibilityReason.UNTRUSTED_SOURCE_PACKAGE, metadataOnly.reason)
        assertTrue(registryVerified.eligibleForVerifiedSwimmingProgress)
        assertEquals(SwimmingEligibilityReason.ELIGIBLE, registryVerified.reason)
    }

    @Test
    fun metadata_only_watch_or_band_is_not_verified_without_system_managed_source() {
        val result = SwimmingEligibilityPolicy.evaluate(evidence())

        assertFalse(result.eligibleForVerifiedSwimmingProgress)
        assertEquals(SwimmingEligibilityReason.UNVERIFIED_DEVICE_SOURCE, result.reason)
    }

    @Test
    fun swimming_device_labels_match_only_the_reviewed_health_connect_device_mapping() {
        val watch = HealthSourceTrustPolicy.swimmingDeviceLabel(Device.TYPE_WATCH)
        val band = HealthSourceTrustPolicy.swimmingDeviceLabel(Device.TYPE_FITNESS_BAND)

        assertEquals("watch", watch)
        assertEquals("fitness_band", band)
        assertEquals(
            setOf("watch", "fitness_band"),
            listOfNotNull(watch, band).toSet(),
        )
        assertEquals(null, HealthSourceTrustPolicy.swimmingDeviceLabel(Device.TYPE_PHONE))
        assertEquals(null, HealthSourceTrustPolicy.swimmingDeviceLabel(Device.TYPE_RING))
        assertEquals(null, HealthSourceTrustPolicy.swimmingDeviceLabel(Device.TYPE_CHEST_STRAP))
    }

    @Test
    fun aliases_and_malformed_device_labels_cannot_expand_swimming_eligibility() {
        listOf(
            "smartwatch",
            "fitness_tracker",
            "wearable",
            " Watch ",
            "WATCH",
            "",
        ).forEach { label ->
            val result = SwimmingEligibilityPolicy.evaluate(evidence(device = label))
            assertFalse("Unexpectedly accepted device label: $label", result.eligibleForVerifiedSwimmingProgress)
            assertEquals(SwimmingEligibilityReason.INCOMPATIBLE_DEVICE, result.reason)
        }
        val missing = SwimmingEligibilityPolicy.evaluate(evidence(device = null))
        assertFalse(missing.eligibleForVerifiedSwimmingProgress)
        assertEquals(SwimmingEligibilityReason.INCOMPATIBLE_DEVICE, missing.reason)
    }

    @Test
    fun phone_imported_manual_and_unknown_origins_are_rejected() {
        listOf(
            EvidenceOrigin.PHONE_MEASURED,
            EvidenceOrigin.HEALTH_IMPORTED,
            EvidenceOrigin.MANUAL,
            EvidenceOrigin.UNKNOWN,
        ).forEach { origin ->
            val result = SwimmingEligibilityPolicy.evaluate(evidence(origin = origin))
            assertFalse(result.eligibleForVerifiedSwimmingProgress)
            assertEquals(SwimmingEligibilityReason.NON_WEARABLE_ORIGIN, result.reason)
        }
    }

    @Test
    fun source_identity_and_compatible_device_are_required() {
        val missingSource = SwimmingEligibilityPolicy.evaluate(evidence(source = " "))
        val missingRecordId = SwimmingEligibilityPolicy.evaluate(evidence(recordId = null))
        val phone = SwimmingEligibilityPolicy.evaluate(evidence(device = "phone"))
        val genericWearable = SwimmingEligibilityPolicy.evaluate(evidence(device = "wearable"))

        assertEquals(SwimmingEligibilityReason.MISSING_SOURCE_PACKAGE, missingSource.reason)
        assertEquals(SwimmingEligibilityReason.MISSING_RECORD_ID, missingRecordId.reason)
        assertEquals(SwimmingEligibilityReason.INCOMPATIBLE_DEVICE, phone.reason)
        assertEquals(SwimmingEligibilityReason.INCOMPATIBLE_DEVICE, genericWearable.reason)
        assertFalse(missingSource.eligibleForVerifiedSwimmingProgress)
        assertFalse(missingRecordId.eligibleForVerifiedSwimmingProgress)
        assertFalse(phone.eligibleForVerifiedSwimmingProgress)
        assertFalse(genericWearable.eligibleForVerifiedSwimmingProgress)
    }

    @Test
    fun unreviewed_or_malformed_health_connect_writers_cannot_qualify_swimming() {
        listOf("com.example.health", "com.attacker.app", "not-a-package").forEach { source ->
            val result = SwimmingEligibilityPolicy.evaluate(evidence(source = source))
            assertFalse(result.eligibleForVerifiedSwimmingProgress)
            assertEquals(SwimmingEligibilityReason.UNTRUSTED_SOURCE_PACKAGE, result.reason)
        }
    }

    @Test
    fun only_exercise_sessions_with_active_or_automatic_recording_are_eligible() {
        val otherRecord = SwimmingEligibilityPolicy.evaluate(evidence(kind = SwimmingRecordKind.OTHER))
        val manual = SwimmingEligibilityPolicy.evaluate(evidence(method = SwimmingRecordingMethod.MANUAL))
        val unknown = SwimmingEligibilityPolicy.evaluate(evidence(method = SwimmingRecordingMethod.UNKNOWN))

        assertEquals(SwimmingEligibilityReason.NOT_EXERCISE_SESSION, otherRecord.reason)
        assertEquals(SwimmingEligibilityReason.UNSUPPORTED_RECORDING_METHOD, manual.reason)
        assertEquals(SwimmingEligibilityReason.UNSUPPORTED_RECORDING_METHOD, unknown.reason)
    }

    @Test
    fun invalid_time_ranges_and_anomaly_flags_fail_closed() {
        val zeroDuration = SwimmingEligibilityPolicy.evaluate(evidence(end = 1_000_000L))
        val negativeStart = SwimmingEligibilityPolicy.evaluate(evidence(start = -1L))
        val anomaly = SwimmingEligibilityPolicy.evaluate(evidence(anomalyRejected = true))

        assertEquals(SwimmingEligibilityReason.INVALID_TIME_RANGE, zeroDuration.reason)
        assertEquals(SwimmingEligibilityReason.INVALID_TIME_RANGE, negativeStart.reason)
        assertEquals(SwimmingEligibilityReason.ANOMALY_REJECTED, anomaly.reason)
    }

    @Test
    fun non_swimming_records_cannot_enter_swimming_eligibility() {
        val result = SwimmingEligibilityPolicy.evaluate(evidence(sport = SportKind.RUNNING))

        assertFalse(result.eligibleForVerifiedSwimmingProgress)
        assertEquals(SwimmingEligibilityReason.NOT_SWIMMING, result.reason)
    }
}
