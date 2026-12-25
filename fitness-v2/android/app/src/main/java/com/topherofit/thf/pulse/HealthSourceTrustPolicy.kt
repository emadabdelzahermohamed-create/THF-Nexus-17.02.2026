package com.topherofit.thf.pulse

import androidx.health.connect.client.records.metadata.Device
/**
 * Exact package allowlist for Health Connect writers reviewed by the current product lane.
 * Package identifiers are matched without case or whitespace normalization: a distinct or
 * malformed DataOrigin must never be promoted into a reviewed writer.
 * This identifies the writing app only; it is not cryptographic device or wearable attestation.
 * Unknown writers remain importable as supported evidence, but cannot independently qualify rewards.
 */
internal object HealthSourceTrustPolicy {
    private val approvedProviderPackages = setOf(
        "com.google.android.apps.fitness",
        "com.sec.android.app.shealth",
        "com.samsung.android.wear.shealth",
    )

    private const val LEGACY_ON_DEVICE_STEPS_PACKAGE = "android"

    /**
     * Health Connect's built-in phone step source is not a reviewed third-party writer.
     * Before the June 2026 attribution change its DataOrigin was exactly "android"; newer
     * releases use a device-scoped synthetic package obtained from the system API. Only
     * the exact system-reported package (or the documented legacy origin) may qualify, and
     * only for phone-authored StepsRecord data. Never infer trust from an SPN prefix.
     */
    fun isApprovedOnDeviceStepsSource(
        rawPackageName: String?,
        currentDeviceStepsSourcePackage: String?,
        recordType: String,
        deviceType: Int?,
    ): Boolean {
        if (recordType != HealthRecordType.STEPS.stableId || deviceType != Device.TYPE_PHONE) return false
        val origin = rawPackageName ?: return false
        return origin == LEGACY_ON_DEVICE_STEPS_PACKAGE ||
            (!currentDeviceStepsSourcePackage.isNullOrBlank() && origin == currentDeviceStepsSourcePackage)
    }

    private val compatibleActivityDeviceTypes = setOf(
        Device.TYPE_PHONE,
        Device.TYPE_WATCH,
        Device.TYPE_FITNESS_BAND,
        Device.TYPE_CHEST_STRAP,
        Device.TYPE_RING,
    )

    fun isCompatibleActivityDeviceType(deviceType: Int?): Boolean =
        deviceType != null && deviceType in compatibleActivityDeviceTypes

    /**
     * Health Connect device metadata must identify a water-compatible wearable for swimming.
     * Phone, ring, chest-strap, scale, and unknown device classes do not qualify.
     *
     * This is a metadata gate, not hardware attestation.
     */
    fun swimmingDeviceLabel(deviceType: Int?): String? = when (deviceType) {
        Device.TYPE_WATCH -> "watch"
        Device.TYPE_FITNESS_BAND -> "fitness_band"
        else -> null
    }

    fun isApprovedHealthConnectProvider(rawPackageName: String?): Boolean =
        rawPackageName != null && rawPackageName in approvedProviderPackages
}
