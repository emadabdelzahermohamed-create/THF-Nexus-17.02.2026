package com.topherofit.thf.pulse

import androidx.health.connect.client.records.metadata.Device
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthSourceTrustPolicyTest {
    @Test
    fun only_exact_reviewed_health_connect_writers_are_approved() {
        assertTrue(HealthSourceTrustPolicy.isApprovedHealthConnectProvider("com.google.android.apps.fitness"))
        assertTrue(HealthSourceTrustPolicy.isApprovedHealthConnectProvider("com.sec.android.app.shealth"))
        assertTrue(HealthSourceTrustPolicy.isApprovedHealthConnectProvider("com.samsung.android.wear.shealth"))

        assertFalse(HealthSourceTrustPolicy.isApprovedHealthConnectProvider("com.example.health"))
        assertFalse(HealthSourceTrustPolicy.isApprovedHealthConnectProvider("com.sec.android.app.shealth.attacker"))
        assertFalse(HealthSourceTrustPolicy.isApprovedHealthConnectProvider("com..sec.android.app.shealth"))
        assertFalse(HealthSourceTrustPolicy.isApprovedHealthConnectProvider("not-a-package"))
        assertFalse(HealthSourceTrustPolicy.isApprovedHealthConnectProvider(null))
    }

    @Test
    fun approved_provider_matching_requires_exact_package_identity() {
        assertFalse(HealthSourceTrustPolicy.isApprovedHealthConnectProvider("COM.SEC.ANDROID.APP.SHEALTH"))
        assertFalse(HealthSourceTrustPolicy.isApprovedHealthConnectProvider("  com.sec.android.app.shealth"))
        assertFalse(HealthSourceTrustPolicy.isApprovedHealthConnectProvider("com.sec.android.app.shealth "))
        assertFalse(HealthSourceTrustPolicy.isApprovedHealthConnectProvider("com.sec.android.app.shealth.attacker"))
    }

    @Test
    fun general_activity_device_compatibility_is_explicit() {
        assertTrue(HealthSourceTrustPolicy.isCompatibleActivityDeviceType(Device.TYPE_PHONE))
        assertTrue(HealthSourceTrustPolicy.isCompatibleActivityDeviceType(Device.TYPE_WATCH))
        assertTrue(HealthSourceTrustPolicy.isCompatibleActivityDeviceType(Device.TYPE_FITNESS_BAND))
        assertTrue(HealthSourceTrustPolicy.isCompatibleActivityDeviceType(Device.TYPE_CHEST_STRAP))
        assertTrue(HealthSourceTrustPolicy.isCompatibleActivityDeviceType(Device.TYPE_RING))

        assertFalse(HealthSourceTrustPolicy.isCompatibleActivityDeviceType(null))
        assertFalse(HealthSourceTrustPolicy.isCompatibleActivityDeviceType(-1))
        assertFalse(HealthSourceTrustPolicy.isCompatibleActivityDeviceType(999))
    }

    @Test
    fun swimming_metadata_accepts_only_watch_and_fitness_band_device_classes() {
        assertEquals("watch", HealthSourceTrustPolicy.swimmingDeviceLabel(Device.TYPE_WATCH))
        assertEquals("fitness_band", HealthSourceTrustPolicy.swimmingDeviceLabel(Device.TYPE_FITNESS_BAND))

        assertNull(HealthSourceTrustPolicy.swimmingDeviceLabel(Device.TYPE_PHONE))
        assertNull(HealthSourceTrustPolicy.swimmingDeviceLabel(Device.TYPE_RING))
        assertNull(HealthSourceTrustPolicy.swimmingDeviceLabel(Device.TYPE_CHEST_STRAP))
        assertNull(HealthSourceTrustPolicy.swimmingDeviceLabel(null))
        assertNull(HealthSourceTrustPolicy.swimmingDeviceLabel(-1))
    }
}
