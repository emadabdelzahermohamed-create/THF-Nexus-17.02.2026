package com.topherofit.thf.pulse

import java.util.Locale

enum class SportKind { WALKING, RUNNING, CYCLING, SWIMMING_POOL, SWIMMING_OPEN_WATER, OTHER }
enum class EvidenceOrigin { PHONE_MEASURED, HEALTH_WEARABLE, HEALTH_IMPORTED, MANUAL, UNKNOWN }
enum class CompetitionTrust { VERIFIED, TRUSTED, IMPORTED, MANUAL, REJECTED }
enum class EvidenceRecordingMethod { ACTIVE, AUTOMATIC, MANUAL, UNKNOWN }

data class SportEvidence(
    val sport: SportKind,
    val origin: EvidenceOrigin,
    val sourcePackage: String? = null,
    val deviceType: String? = null,
    val recordId: String? = null,
    val startEpochMillis: Long,
    val endEpochMillis: Long,
    val hasAcceptedGps: Boolean = false,
    val anomalyRejected: Boolean = false,
    /** Raw Health Connect recording method; swimming requires ACTIVE or AUTOMATIC. */
    val recordingMethod: EvidenceRecordingMethod = EvidenceRecordingMethod.UNKNOWN,
    /** True only after exact Health Connect system device-source and user-state matching. */
    val systemManagedDeviceSourceVerified: Boolean = false,
)

object WearableProvenancePolicy {
    private val wearableDeviceTypes = setOf("watch", "smartwatch", "fitness_band", "fitness_tracker")
    // Exact labels emitted by HealthSourceTrustPolicy.swimmingDeviceLabel().
    // Swimming never accepts aliases such as "smartwatch" or "fitness_tracker".
    private val swimmingDeviceTypes = setOf("watch", "fitness_band")
    private val reconcilableSports = setOf(SportKind.WALKING, SportKind.RUNNING, SportKind.CYCLING)

    private fun hasReviewedWearableDeviceProvenance(evidence: SportEvidence): Boolean =
        HealthSourceTrustPolicy.isApprovedHealthConnectProvider(evidence.sourcePackage) &&
            !evidence.recordId.isNullOrBlank() &&
            evidence.deviceType?.trim()?.lowercase(Locale.ROOT) in wearableDeviceTypes

    private fun hasReviewedSwimmingWearableProvenance(evidence: SportEvidence): Boolean =
        evidence.systemManagedDeviceSourceVerified &&
            HealthSourceTrustPolicy.isApprovedHealthConnectProvider(evidence.sourcePackage) &&
            !evidence.recordId.isNullOrBlank() &&
            evidence.deviceType in swimmingDeviceTypes &&
            evidence.recordingMethod in setOf(
                EvidenceRecordingMethod.ACTIVE,
                EvidenceRecordingMethod.AUTOMATIC,
            )

    private fun isHealthOrigin(origin: EvidenceOrigin): Boolean =
        origin == EvidenceOrigin.HEALTH_WEARABLE || origin == EvidenceOrigin.HEALTH_IMPORTED

    fun classify(evidence: SportEvidence): CompetitionTrust {
        if (evidence.anomalyRejected || evidence.endEpochMillis <= evidence.startEpochMillis) {
            return CompetitionTrust.REJECTED
        }
        if (evidence.origin == EvidenceOrigin.MANUAL) return CompetitionTrust.MANUAL

        if (evidence.sport == SportKind.SWIMMING_POOL || evidence.sport == SportKind.SWIMMING_OPEN_WATER) {
            // Phone GPS/sensors never verify swimming. Pool sessions legitimately need no GPS.
            // Require the same exact watch/band labels and active/automatic method as the
            // Health Connect swimming policy; provider and device metadata are not attestation.
            val wearable = evidence.origin == EvidenceOrigin.HEALTH_WEARABLE &&
                hasReviewedSwimmingWearableProvenance(evidence)
            return if (wearable) CompetitionTrust.VERIFIED else when (evidence.origin) {
                EvidenceOrigin.HEALTH_IMPORTED -> CompetitionTrust.IMPORTED
                EvidenceOrigin.MANUAL -> CompetitionTrust.MANUAL
                else -> CompetitionTrust.REJECTED
            }
        }

        return when (evidence.origin) {
            EvidenceOrigin.PHONE_MEASURED -> if (evidence.hasAcceptedGps) CompetitionTrust.VERIFIED else CompetitionTrust.TRUSTED
            EvidenceOrigin.HEALTH_WEARABLE -> if (hasReviewedWearableDeviceProvenance(evidence)) {
                CompetitionTrust.TRUSTED
            } else {
                CompetitionTrust.IMPORTED
            }
            EvidenceOrigin.HEALTH_IMPORTED -> CompetitionTrust.IMPORTED
            EvidenceOrigin.MANUAL -> CompetitionTrust.MANUAL
            EvidenceOrigin.UNKNOWN -> CompetitionTrust.REJECTED
        }
    }

    fun isDuplicate(a: SportEvidence, b: SportEvidence, toleranceMillis: Long = 120_000L): Boolean {
        if (a.sport != b.sport) return false

        // A stable Health record identity is authoritative only within the same source package.
        if (!a.recordId.isNullOrBlank() && a.recordId == b.recordId && !a.sourcePackage.isNullOrBlank() && a.sourcePackage == b.sourcePackage) return true

        // Time proximity is deliberately limited to the P0 reconciliation case: the same
        // walking/running/cycling session observed by the phone and by Health/watch. Treating
        // arbitrary same-sport records as duplicates can silently erase two legitimate sessions.
        if (a.sport !in reconcilableSports) return false
        val phoneHealthPair =
            (a.origin == EvidenceOrigin.PHONE_MEASURED && isHealthOrigin(b.origin)) ||
                (b.origin == EvidenceOrigin.PHONE_MEASURED && isHealthOrigin(a.origin))
        if (!phoneHealthPair) return false

        val startClose = kotlin.math.abs(a.startEpochMillis - b.startEpochMillis) <= toleranceMillis
        val endClose = kotlin.math.abs(a.endEpochMillis - b.endEpochMillis) <= toleranceMillis
        return startClose && endClose
    }
}
