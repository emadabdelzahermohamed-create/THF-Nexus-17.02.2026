package com.topherofit.thf.pulse

import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.records.metadata.Metadata

/**
 * Privacy-reduced, UI-safe projection of a selected Health Connect record.
 *
 * The provider record ID, client record ID, manufacturer and model are deliberately omitted.
 * recordKey is a deterministic pseudonymous identity for list reconciliation only; it is not
 * anonymization, hardware attestation, or an authorization token.
 */
data class HealthRecordProvenanceSummary(
    val recordKey: String?,
    /** Always null in this UI projection; raw provider identity stays inside native evidence. */
    val sourcePackage: String?,
    val recordType: String,
    val recordingMethod: String,
    val deviceClass: String,
    val integrityClass: String,
    val rewardEligible: Boolean,
    val verificationReason: String,
    /** Stable UI label; on-device synthetic package names are never exposed as provider labels. */
    val sourceLabel: String? = null,
)

internal object HealthRecordProvenancePresentationPolicy {
    private val packageNamePattern =
        Regex("^[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)+$")
    private val recordTypePattern = Regex("^[A-Za-z][A-Za-z0-9]{0,63}$")
    private val recordKeyPattern = Regex("^thf-health-[0-9a-f]{40}$")
    private val reasonPattern = Regex("^[A-Z0-9_]{1,64}$")

    private val supportedRecordTypes = setOf(
        "StepsRecord",
        "DistanceRecord",
        "ActiveCaloriesBurnedRecord",
        "ExerciseSessionRecord",
    )

    private val rewardCompatibleDeviceClasses = setOf(
        "phone",
        "watch",
        "fitness_band",
        "chest_strap",
        "ring",
    )

    /**
     * Stable source labels for UI summaries. Device-scoped on-device SPNs are represented
     * by their generic label and never forwarded as opaque package identifiers.
     */
    fun sourceLabels(summaries: List<HealthRecordProvenanceSummary>): Set<String> =
        summaries.mapNotNull { summary ->
            when (summary.sourceLabel) {
                "on_device_phone" -> "Your phone / هاتفك"
                "google_fit" -> "Google Fit"
                "samsung_health" -> "Samsung Health"
                "other_health_app" -> "Other health app / تطبيق صحي آخر"
                "system_managed_wearable" -> "Connected wearable / جهاز قابل للارتداء متصل"
                else -> null
            }
        }.toSortedSet()

    /**
     * Expose only a stable source category to UI/bridge consumers. Raw provider package
     * identifiers remain inside native evidence and deduplication, never in the summary.
     */
    private fun stableSourceLabel(
        source: String?,
        isOnDeviceStepsSource: Boolean,
        systemManagedDeviceSourceVerified: Boolean,
    ): String? {
        if (isOnDeviceStepsSource) return "on_device_phone"
        if (systemManagedDeviceSourceVerified) return "system_managed_wearable"
        return when (source) {
            "com.google.android.apps.fitness" -> "google_fit"
            "com.sec.android.app.shealth",
            "com.samsung.android.wear.shealth" -> "samsung_health"
            null -> null
            else -> "other_health_app"
        }
    }

    fun summarize(
        evidence: HealthRecordEvidence,
        currentDeviceStepsSourcePackage: String? = null,
    ): HealthRecordProvenanceSummary {
        val stableRecordType = normalizeRecordType(evidence.recordType)
        val isOnDeviceStepsSource = HealthSourceTrustPolicy.isApprovedOnDeviceStepsSource(
            rawPackageName = evidence.dataOrigin,
            currentDeviceStepsSourcePackage = currentDeviceStepsSourcePackage,
            recordType = stableRecordType.orEmpty(),
            deviceType = evidence.deviceType,
        )
        val source = validateSourcePackage(evidence.dataOrigin)
            ?: evidence.dataOrigin.takeIf { isOnDeviceStepsSource && it == "android" }
        val recordId = evidence.recordId.trim()

        // Recompute and compare rather than trusting an arbitrary string in canonicalKey.
        // Unknown but well-formed record types retain a pseudonymous diagnostic key; they are
        // still labelled "unknown" and cannot qualify for rewards.
        val expectedKey = if (source != null && stableRecordType != null && recordId.isNotEmpty()) {
            WorkoutIdentity.stableHealthRecordKey(source, stableRecordType, recordId)
        } else {
            null
        }
        val recordKey = expectedKey?.takeIf {
            it == evidence.canonicalKey && recordKeyPattern.matches(it)
        }

        val recordingMethod = recordingMethodLabel(evidence.recordingMethod)
        val deviceClass = deviceClassLabel(evidence.deviceType)
        val integrityClass = evidence.integrityClass.name
        val reason = evidence.verificationReason.trim()
            .takeIf { reasonPattern.matches(it) }
            ?: "UNSPECIFIED"
        val isSupportedRecordType = stableRecordType in supportedRecordTypes

        // Defense in depth at the UI boundary: a malformed or stale upstream evidence object
        // must not turn an unreviewed Health Connect writer into reward-eligible provenance.
        // The repository's evidence decision remains authoritative; this layer only fails closed.
        val isSystemManagedSwimmingSource = evidence.systemManagedDeviceSourceVerified &&
            stableRecordType == HealthRecordType.EXERCISE_SESSION.stableId &&
            (evidence.exerciseType == ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL ||
                evidence.exerciseType == ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_OPEN_WATER)
        val approvedSource = source != null && (
            HealthSourceTrustPolicy.isApprovedHealthConnectProvider(evidence.dataOrigin) ||
                isOnDeviceStepsSource ||
                isSystemManagedSwimmingSource
            )
        val sportEvidenceEligible = isSportEvidenceEligible(
            evidence = evidence,
            sourcePackage = source,
            stableRecordType = stableRecordType,
            recordId = recordId,
        )
        val rewardEligible = evidence.verifiedForRewards &&
            evidence.integrityClass == IntegrityClass.VERIFIED &&
            approvedSource &&
            isSupportedRecordType &&
            recordKey != null &&
            recordingMethod in setOf("actively_recorded", "automatically_recorded") &&
            deviceClass in rewardCompatibleDeviceClasses &&
            sportEvidenceEligible

        return HealthRecordProvenanceSummary(
            recordKey = recordKey,
            // Package IDs are required above for native trust and stable-key checks,
            // but are deliberately not copied into the UI-facing provenance summary.
            sourcePackage = null,
            recordType = if (isSupportedRecordType) stableRecordType!! else "unknown",
            recordingMethod = recordingMethod,
            deviceClass = deviceClass,
            integrityClass = integrityClass,
            rewardEligible = rewardEligible,
            verificationReason = reason,
            sourceLabel = stableSourceLabel(
                source,
                isOnDeviceStepsSource,
                evidence.systemManagedDeviceSourceVerified,
            ),
        )
    }

    /**
     * Re-check session shape and swimming-specific wearable eligibility at the presentation
     * boundary. This prevents an inconsistent upstream VERIFIED flag from making a phone,
     * ring or chest-strap swimming record reward-eligible.
     */
    private fun isSportEvidenceEligible(
        evidence: HealthRecordEvidence,
        sourcePackage: String?,
        stableRecordType: String?,
        recordId: String,
    ): Boolean {
        val isExerciseSession = stableRecordType == HealthRecordType.EXERCISE_SESSION.stableId
        if (!isExerciseSession) {
            return evidence.exerciseType == null &&
                evidence.startEpochMillis == null &&
                evidence.endEpochMillis == null
        }

        val exerciseType = evidence.exerciseType ?: return false
        // Mirror the repository evidence boundary: a future or unmapped Health Connect
        // exercise type must not become reward-eligible merely because it is not swimming.
        // Keep the reviewed mapper/reconciliation allowlist as the single type authority.
        if (HealthExerciseSessionReconciliationPolicy.kindForExerciseType(exerciseType) == null) {
            return false
        }
        val start = evidence.startEpochMillis ?: return false
        val end = evidence.endEpochMillis ?: return false
        if (start < 0L || end <= start) return false
        val observedAt = evidence.observedAtEpochMillis ?: return false
        if (end > observedAt) return false

        val swimmingSport = when (exerciseType) {
            ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL -> SportKind.SWIMMING_POOL
            ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_OPEN_WATER -> SportKind.SWIMMING_OPEN_WATER
            else -> null
        } ?: return true

        val swimmingDevice = HealthSourceTrustPolicy.swimmingDeviceLabel(evidence.deviceType)
        val swimmingMethod = when (evidence.recordingMethod) {
            Metadata.RECORDING_METHOD_ACTIVELY_RECORDED -> SwimmingRecordingMethod.ACTIVE
            Metadata.RECORDING_METHOD_AUTOMATICALLY_RECORDED -> SwimmingRecordingMethod.AUTOMATIC
            Metadata.RECORDING_METHOD_MANUAL_ENTRY -> SwimmingRecordingMethod.MANUAL
            else -> SwimmingRecordingMethod.UNKNOWN
        }
        return SwimmingEligibilityPolicy.evaluate(
            SwimmingEvidence(
                sport = swimmingSport,
                origin = if (swimmingDevice != null) {
                    EvidenceOrigin.HEALTH_WEARABLE
                } else {
                    EvidenceOrigin.HEALTH_IMPORTED
                },
                sourcePackage = sourcePackage,
                deviceType = swimmingDevice,
                recordId = recordId,
                recordKind = SwimmingRecordKind.EXERCISE_SESSION,
                recordingMethod = swimmingMethod,
                startEpochMillis = start,
                endEpochMillis = end,
                anomalyRejected = evidence.integrityClass == IntegrityClass.REJECTED,
                systemManagedDeviceSourceVerified = evidence.systemManagedDeviceSourceVerified,
            ),
        ).eligibleForVerifiedSwimmingProgress
    }

    private fun validateSourcePackage(raw: String): String? =
        raw.takeIf { it.length <= 255 && packageNamePattern.matches(it) }

    private fun normalizeRecordType(raw: String): String? {
        val normalized = raw.trim()
        return normalized.takeIf { recordTypePattern.matches(it) }
    }

    private fun recordingMethodLabel(value: Int): String = when (value) {
        Metadata.RECORDING_METHOD_ACTIVELY_RECORDED -> "actively_recorded"
        Metadata.RECORDING_METHOD_AUTOMATICALLY_RECORDED -> "automatically_recorded"
        Metadata.RECORDING_METHOD_MANUAL_ENTRY -> "manual_entry"
        else -> "unknown"
    }

    private fun deviceClassLabel(value: Int?): String = when (value) {
        Device.TYPE_PHONE -> "phone"
        Device.TYPE_WATCH -> "watch"
        Device.TYPE_FITNESS_BAND -> "fitness_band"
        Device.TYPE_CHEST_STRAP -> "chest_strap"
        Device.TYPE_RING -> "ring"
        Device.TYPE_SCALE -> "scale"
        else -> "unknown"
    }
}
