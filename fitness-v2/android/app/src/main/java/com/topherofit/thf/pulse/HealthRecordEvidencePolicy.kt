package com.topherofit.thf.pulse

import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.metadata.Metadata

data class HealthRecordEvidenceAssessment(
    val integrityClass: IntegrityClass,
    val verifiedForRewards: Boolean,
    val reason: String,
)

object HealthRecordEvidencePolicy {
    fun assess(
        appPackageName: String,
        dataOrigin: String,
        recordType: String,
        recordId: String,
        trustedRecordingMethod: Boolean,
        deviceType: Int? = null,
        recordingMethod: Int? = null,
        exerciseType: Int? = null,
        startEpochMillis: Long? = null,
        endEpochMillis: Long? = null,
        isExerciseSession: Boolean = false,
        observedAtEpochMillis: Long? = null,
        currentDeviceStepsSourcePackage: String? = null,
        // Must be derived from the system-managed Health Connect device-source registry;
        // Device.type and a reviewed writer package alone are not sufficient.
        systemManagedDeviceSourceVerified: Boolean = false,
    ): HealthRecordEvidenceAssessment {
        val app = appPackageName.trim()
        val origin = dataOrigin.trim()
        val type = recordType.trim()
        val id = recordId.trim()

        fun supported(reason: String) = HealthRecordEvidenceAssessment(
            integrityClass = IntegrityClass.SUPPORTED,
            verifiedForRewards = false,
            reason = reason,
        )

        if (origin.equals(app, ignoreCase = true) && app.isNotEmpty()) {
            return HealthRecordEvidenceAssessment(
                integrityClass = IntegrityClass.REJECTED,
                verifiedForRewards = false,
                reason = "SELF_AUTHORED",
            )
        }
        // Defense in depth: the caller's classification must agree with the raw
        // Health Connect metadata. A stale or incorrect Boolean must not promote a
        // manual/unknown metric or exercise record into verified evidence.
        val rawMethodIsTrusted =
            recordingMethod == Metadata.RECORDING_METHOD_ACTIVELY_RECORDED ||
                recordingMethod == Metadata.RECORDING_METHOD_AUTOMATICALLY_RECORDED
        if (!trustedRecordingMethod || !rawMethodIsTrusted) {
            return HealthRecordEvidenceAssessment(
                integrityClass = IntegrityClass.MANUAL,
                verifiedForRewards = false,
                reason = "MANUAL_OR_UNKNOWN_METHOD",
            )
        }
        if (origin.isEmpty()) {
            return HealthRecordEvidenceAssessment(
                integrityClass = IntegrityClass.MANUAL,
                verifiedForRewards = false,
                reason = "UNKNOWN_ORIGIN",
            )
        }
        if (type.isEmpty() || id.isEmpty()) {
            return supported("INCOMPLETE_PROVIDER_IDENTITY")
        }

        // The repository passes this typed flag from the actual record instance.
        // Keep the class-name fallback for existing direct policy callers, but do not rely on
        // simpleName alone because runtime minification may rename library classes.
        val isExerciseSessionRecord = isExerciseSession ||
            type == HealthRecordType.EXERCISE_SESSION.stableId ||
            type == ExerciseSessionRecord::class.simpleName
        val supportedNonSessionRecordTypes = setOf(
            HealthRecordType.STEPS.stableId,
            HealthRecordType.DISTANCE.stableId,
            HealthRecordType.ACTIVE_CALORIES.stableId,
        )

        // A nonblank type string is not sufficient provenance. The repository currently reads
        // exactly these four record families; keep future/unknown types out of reward totals.
        if (isExerciseSessionRecord && type in supportedNonSessionRecordTypes) {
            return supported("RECORD_TYPE_MISMATCH")
        }
        if (!isExerciseSessionRecord && type !in supportedNonSessionRecordTypes) {
            return supported("UNSUPPORTED_RECORD_TYPE")
        }
        if (isExerciseSessionRecord && exerciseType == null) {
            return supported("MISSING_EXERCISE_TYPE")
        }
        if (
            isExerciseSessionRecord &&
            (startEpochMillis == null || endEpochMillis == null ||
                startEpochMillis < 0L || endEpochMillis <= startEpochMillis)
        ) {
            return supported("INVALID_EXERCISE_SESSION_TIME")
        }
        if (isExerciseSessionRecord) {
            val observedAt = observedAtEpochMillis
                ?: return supported("MISSING_OBSERVATION_TIME")
            if (requireNotNull(endEpochMillis) > observedAt) {
                return supported("FUTURE_EXERCISE_SESSION")
            }
        }
        // Compare the raw Health Connect DataOrigin package identifier. `origin` above is
        // trimmed for identity handling; using it here would normalize malformed or
        // case-distinct packages into a reviewed writer.
        val approvedOnDeviceStepsSource = HealthSourceTrustPolicy.isApprovedOnDeviceStepsSource(
            rawPackageName = dataOrigin,
            currentDeviceStepsSourcePackage = currentDeviceStepsSourcePackage,
            recordType = type,
            deviceType = deviceType,
        )
        if (!HealthSourceTrustPolicy.isCompatibleActivityDeviceType(deviceType)) {
            return supported("INCOMPATIBLE_OR_UNKNOWN_DEVICE_CLASS")
        }
        if (
            isExerciseSessionRecord &&
            HealthExerciseSessionReconciliationPolicy.kindForExerciseType(requireNotNull(exerciseType)) == null
        ) {
            return supported("UNSUPPORTED_EXERCISE_TYPE")
        }
        val swimmingSport = when (exerciseType) {
            ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL -> SportKind.SWIMMING_POOL
            ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_OPEN_WATER -> SportKind.SWIMMING_OPEN_WATER
            else -> null
        }
        // A system-managed DDP SPN is accepted only for a swimming session after the resolver
        // has matched the exact origin, record Device.type, ExerciseSessionRecord availability
        // and user-enabled state. Never trust an SPN prefix or Device.type alone.
        val systemManagedSwimmingSource =
            isExerciseSessionRecord && swimmingSport != null && systemManagedDeviceSourceVerified
        if (
            !HealthSourceTrustPolicy.isApprovedHealthConnectProvider(dataOrigin) &&
            !approvedOnDeviceStepsSource &&
            !systemManagedSwimmingSource
        ) {
            return supported("UNTRUSTED_PROVIDER")
        }
        if (isExerciseSessionRecord && swimmingSport != null) {
            val deviceLabel = HealthSourceTrustPolicy.swimmingDeviceLabel(deviceType)
            val swimmingOrigin = if (deviceLabel != null) {
                EvidenceOrigin.HEALTH_WEARABLE
            } else {
                EvidenceOrigin.HEALTH_IMPORTED
            }
            val swimmingMethod = when (recordingMethod) {
                Metadata.RECORDING_METHOD_ACTIVELY_RECORDED -> SwimmingRecordingMethod.ACTIVE
                Metadata.RECORDING_METHOD_AUTOMATICALLY_RECORDED -> SwimmingRecordingMethod.AUTOMATIC
                else -> SwimmingRecordingMethod.UNKNOWN
            }
            val decision = SwimmingEligibilityPolicy.evaluate(
                SwimmingEvidence(
                    sport = swimmingSport,
                    origin = swimmingOrigin,
                    sourcePackage = origin,
                    deviceType = deviceLabel,
                    recordId = id,
                    recordKind = SwimmingRecordKind.EXERCISE_SESSION,
                    recordingMethod = swimmingMethod,
                    startEpochMillis = requireNotNull(startEpochMillis),
                    endEpochMillis = requireNotNull(endEpochMillis),
                    systemManagedDeviceSourceVerified = systemManagedDeviceSourceVerified,
                ),
            )
            if (!decision.eligibleForVerifiedSwimmingProgress) {
                return supported("SWIMMING_INELIGIBLE_${decision.reason.name}")
            }
            return HealthRecordEvidenceAssessment(
                integrityClass = IntegrityClass.VERIFIED,
                verifiedForRewards = true,
                reason = "APPROVED_PROVIDER_WITH_SYSTEM_VERIFIED_SWIMMING_DEVICE_SOURCE",
            )
        }

        return HealthRecordEvidenceAssessment(
            integrityClass = IntegrityClass.VERIFIED,
            verifiedForRewards = true,
            reason = if (approvedOnDeviceStepsSource) {
                "APPROVED_ON_DEVICE_STEPS_SOURCE"
            } else {
                "APPROVED_PROVIDER_WITH_DEVICE_METADATA"
            },
        )
    }
}
