package com.topherofit.thf.pulse

/**
 * Health Connect metadata required before a swimming record may enter the verified-progress path.
 */
enum class SwimmingRecordKind { EXERCISE_SESSION, OTHER }
enum class SwimmingRecordingMethod { AUTOMATIC, ACTIVE, MANUAL, UNKNOWN }

enum class SwimmingEligibilityReason {
    ELIGIBLE,
    NOT_SWIMMING,
    ANOMALY_REJECTED,
    INVALID_TIME_RANGE,
    NON_WEARABLE_ORIGIN,
    MISSING_SOURCE_PACKAGE,
    UNTRUSTED_SOURCE_PACKAGE,
    INCOMPATIBLE_DEVICE,
    UNVERIFIED_DEVICE_SOURCE,
    NOT_EXERCISE_SESSION,
    UNSUPPORTED_RECORDING_METHOD,
    MISSING_RECORD_ID,
}

data class SwimmingEvidence(
    val sport: SportKind,
    val origin: EvidenceOrigin,
    val sourcePackage: String?,
    val deviceType: String?,
    val recordId: String?,
    val recordKind: SwimmingRecordKind,
    val recordingMethod: SwimmingRecordingMethod,
    val startEpochMillis: Long,
    val endEpochMillis: Long,
    val anomalyRejected: Boolean = false,
    /**
     * True only when the exact Health Connect DataOrigin is matched to a system-managed
     * device data source that has ExerciseSessionRecord enabled for the user. Device.type
     * metadata alone must never set this flag.
     */
    val systemManagedDeviceSourceVerified: Boolean = false,
)

data class SwimmingEligibilityDecision(
    val eligibleForVerifiedSwimmingProgress: Boolean,
    val reason: SwimmingEligibilityReason,
)

/**
 * Conservative provenance gate only. It does not attest that a watch or sensor is genuine,
 * water-resistant, or physically worn. A record is not eligible unless the exact source is
 * also matched to a system-managed Health Connect device source with ExerciseSessionRecord
 * enabled for the user. Physical-device and downstream anti-cheat checks remain separate gates.
 */
object SwimmingEligibilityPolicy {
    // These are the exact labels emitted by HealthSourceTrustPolicy.swimmingDeviceLabel()
    // for Health Connect Device.TYPE_WATCH and Device.TYPE_FITNESS_BAND. Do not accept
    // caller-invented aliases such as "fitness_tracker" or "smartwatch" as device evidence.
    private val compatibleDeviceTypes = setOf("watch", "fitness_band")

    fun evaluate(evidence: SwimmingEvidence): SwimmingEligibilityDecision {
        fun reject(reason: SwimmingEligibilityReason) = SwimmingEligibilityDecision(false, reason)

        if (evidence.sport != SportKind.SWIMMING_POOL && evidence.sport != SportKind.SWIMMING_OPEN_WATER) {
            return reject(SwimmingEligibilityReason.NOT_SWIMMING)
        }
        if (evidence.anomalyRejected) return reject(SwimmingEligibilityReason.ANOMALY_REJECTED)
        if (evidence.startEpochMillis < 0L || evidence.endEpochMillis <= evidence.startEpochMillis) {
            return reject(SwimmingEligibilityReason.INVALID_TIME_RANGE)
        }
        if (evidence.origin != EvidenceOrigin.HEALTH_WEARABLE) {
            return reject(SwimmingEligibilityReason.NON_WEARABLE_ORIGIN)
        }
        if (evidence.sourcePackage.isNullOrBlank()) {
            return reject(SwimmingEligibilityReason.MISSING_SOURCE_PACKAGE)
        }
        if (
            !evidence.systemManagedDeviceSourceVerified &&
            !HealthSourceTrustPolicy.isApprovedHealthConnectProvider(evidence.sourcePackage)
        ) {
            return reject(SwimmingEligibilityReason.UNTRUSTED_SOURCE_PACKAGE)
        }
        // Exact label matching is intentional: the source mapper owns the Device.TYPE
        // translation, and unreviewed aliases must not silently expand wearable eligibility.
        if (evidence.deviceType !in compatibleDeviceTypes) {
            return reject(SwimmingEligibilityReason.INCOMPATIBLE_DEVICE)
        }
        if (evidence.recordKind != SwimmingRecordKind.EXERCISE_SESSION) {
            return reject(SwimmingEligibilityReason.NOT_EXERCISE_SESSION)
        }
        if (evidence.recordingMethod != SwimmingRecordingMethod.AUTOMATIC &&
            evidence.recordingMethod != SwimmingRecordingMethod.ACTIVE) {
            return reject(SwimmingEligibilityReason.UNSUPPORTED_RECORDING_METHOD)
        }
        if (evidence.recordId.isNullOrBlank()) {
            return reject(SwimmingEligibilityReason.MISSING_RECORD_ID)
        }
        if (!evidence.systemManagedDeviceSourceVerified) {
            return reject(SwimmingEligibilityReason.UNVERIFIED_DEVICE_SOURCE)
        }
        return SwimmingEligibilityDecision(true, SwimmingEligibilityReason.ELIGIBLE)
    }
}
