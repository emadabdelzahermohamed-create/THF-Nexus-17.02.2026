package com.topherofit.thf.pulse

enum class IntegrityClass { VERIFIED, SUPPORTED, MANUAL, REJECTED }

enum class ActivitySourceKind { HEALTH_CONNECT, DEVICE_SENSOR, MANUAL }

data class ActivityProvenance(
    val source: ActivitySourceKind,
    val providerPackageName: String? = null,
    val providerRecordId: String? = null,
    val selfAuthoredByThf: Boolean = false,
    val duplicate: Boolean = false,
    val monotonicTimestamps: Boolean = true,
    val providerDeviceType: Int? = null,
    val trustedRecordingMethod: Boolean = false,
)

data class ActivityIntegrityInput(
    val provenance: ActivityProvenance,
    val durationMs: Long,
    val speedMps: Double? = null,
    val cadenceSpm: Double? = null,
)

object ActivityIntegrityClassifier {
    private const val MAX_SPEED_MPS = 45.0
    private const val MAX_CADENCE_SPM = 240.0
    private const val THF_PACKAGE_NAME = "com.topherofit.thf.pulse"

    fun classify(input: ActivityIntegrityInput): IntegrityClass {
        val provenance = input.provenance
        if (input.durationMs <= 0L) return IntegrityClass.REJECTED
        if (provenance.duplicate || provenance.selfAuthoredByThf || !provenance.monotonicTimestamps) {
            return IntegrityClass.REJECTED
        }
        if (!metricPlausible(input.speedMps, MAX_SPEED_MPS)) return IntegrityClass.REJECTED
        if (!metricPlausible(input.cadenceSpm, MAX_CADENCE_SPM)) return IntegrityClass.REJECTED

        return when (provenance.source) {
            ActivitySourceKind.MANUAL -> IntegrityClass.MANUAL
            ActivitySourceKind.DEVICE_SENSOR -> IntegrityClass.SUPPORTED
            ActivitySourceKind.HEALTH_CONNECT -> classifyHealthConnect(provenance)
        }
    }

    private fun classifyHealthConnect(provenance: ActivityProvenance): IntegrityClass {
        val rawProvider = provenance.providerPackageName.orEmpty()
        val providerForSelfCheck = rawProvider.trim()
        val recordId = provenance.providerRecordId?.trim().orEmpty()
        if (providerForSelfCheck.equals(THF_PACKAGE_NAME, ignoreCase = true)) return IntegrityClass.REJECTED
        // HealthSourceTrustPolicy deliberately matches the raw DataOrigin package exactly.
        // Do not trim or case-normalize it: malformed writer identity must not become trusted.
        if (!HealthSourceTrustPolicy.isApprovedHealthConnectProvider(rawProvider)) return IntegrityClass.SUPPORTED
        if (recordId.isEmpty()) return IntegrityClass.SUPPORTED
        if (!provenance.trustedRecordingMethod) return IntegrityClass.SUPPORTED
        if (!HealthSourceTrustPolicy.isCompatibleActivityDeviceType(provenance.providerDeviceType)) {
            return IntegrityClass.SUPPORTED
        }
        return IntegrityClass.VERIFIED
    }

    private fun metricPlausible(value: Double?, maximum: Double): Boolean {
        if (value == null) return true
        return value.isFinite() && value >= 0.0 && value <= maximum
    }
}
