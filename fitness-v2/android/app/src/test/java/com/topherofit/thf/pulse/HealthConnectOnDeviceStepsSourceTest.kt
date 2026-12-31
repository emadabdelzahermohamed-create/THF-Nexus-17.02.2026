package com.topherofit.thf.pulse

import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.records.metadata.Metadata
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthConnectOnDeviceStepsSourceTest {
    private val appPackage = "com.topherofit.thf.pulse"
    private val syntheticSource = "com.android.healthconnect.phone.a1b2c3d4e5f6a7b8c9d0"

    private fun assess(
        dataOrigin: String,
        currentDeviceStepsSourcePackage: String? = null,
        recordType: String = "StepsRecord",
        deviceType: Int? = Device.TYPE_PHONE,
        exerciseType: Int? = null,
        isExerciseSession: Boolean = false,
    ) = HealthRecordEvidencePolicy.assess(
        appPackageName = appPackage,
        dataOrigin = dataOrigin,
        recordType = recordType,
        recordId = "steps-record-123",
        trustedRecordingMethod = true,
        deviceType = deviceType,
        currentDeviceStepsSourcePackage = currentDeviceStepsSourcePackage,
        recordingMethod = Metadata.RECORDING_METHOD_ACTIVELY_RECORDED,
        exerciseType = exerciseType,
        startEpochMillis = if (isExerciseSession) 1_000L else null,
        endEpochMillis = if (isExerciseSession) 2_000L else null,
        isExerciseSession = isExerciseSession,
        observedAtEpochMillis = 3_000L,
    )

    @Test
    fun legacyAndroidOriginIsAcceptedOnlyForPhoneSteps() {
        val steps = assess(dataOrigin = "android")
        val distance = assess(dataOrigin = "android", recordType = "DistanceRecord")
        val watch = assess(dataOrigin = "android", deviceType = Device.TYPE_WATCH)

        assertTrue(steps.verifiedForRewards)
        assertEquals("APPROVED_ON_DEVICE_STEPS_SOURCE", steps.reason)
        assertFalse(distance.verifiedForRewards)
        assertEquals("UNTRUSTED_PROVIDER", distance.reason)
        assertFalse(watch.verifiedForRewards)
        assertEquals("UNTRUSTED_PROVIDER", watch.reason)
    }

    @Test
    fun syntheticOriginRequiresExactSystemReportedPackageAndPhoneSteps() {
        val accepted = assess(
            dataOrigin = syntheticSource,
            currentDeviceStepsSourcePackage = syntheticSource,
        )
        val wrongSystemSource = assess(
            dataOrigin = syntheticSource,
            currentDeviceStepsSourcePackage = "$syntheticSource.other",
        )
        val caseVariant = assess(
            dataOrigin = syntheticSource.uppercase(),
            currentDeviceStepsSourcePackage = syntheticSource,
        )
        val wrongDevice = assess(
            dataOrigin = syntheticSource,
            currentDeviceStepsSourcePackage = syntheticSource,
            deviceType = Device.TYPE_WATCH,
        )

        assertTrue(accepted.verifiedForRewards)
        assertEquals("APPROVED_ON_DEVICE_STEPS_SOURCE", accepted.reason)
        listOf(wrongSystemSource, caseVariant, wrongDevice).forEach {
            assertFalse(it.verifiedForRewards)
            assertEquals("UNTRUSTED_PROVIDER", it.reason)
        }
    }

    @Test
    fun syntheticOriginCannotAuthorizeOtherHealthRecordFamilies() {
        val distance = assess(
            dataOrigin = syntheticSource,
            currentDeviceStepsSourcePackage = syntheticSource,
            recordType = "DistanceRecord",
        )
        val calories = assess(
            dataOrigin = syntheticSource,
            currentDeviceStepsSourcePackage = syntheticSource,
            recordType = "ActiveCaloriesBurnedRecord",
        )
        val runningSession = assess(
            dataOrigin = syntheticSource,
            currentDeviceStepsSourcePackage = syntheticSource,
            recordType = "ExerciseSessionRecord",
            exerciseType = 56,
            isExerciseSession = true,
        )

        listOf(distance, calories, runningSession).forEach {
            assertFalse(it.verifiedForRewards)
            assertEquals("UNTRUSTED_PROVIDER", it.reason)
        }
    }

    @Test
    fun unknownSyntheticOriginFailsClosedWhenSystemLookupIsUnavailable() {
        val result = assess(dataOrigin = syntheticSource)

        assertFalse(result.verifiedForRewards)
        assertEquals("UNTRUSTED_PROVIDER", result.reason)
    }

    @Test
    fun presentationUsesGenericPhoneLabelAndKeepsPseudonymousIdentity() {
        val result = assess(
            dataOrigin = syntheticSource,
            currentDeviceStepsSourcePackage = syntheticSource,
        )
        val recordId = "private-provider-record-id"
        val evidence = HealthRecordEvidence(
            recordId = recordId,
            canonicalKey = WorkoutIdentity.stableHealthRecordKey(
                syntheticSource,
                "StepsRecord",
                recordId,
            ),
            clientRecordId = "private-client-record-id",
            clientRecordVersion = 1L,
            lastModifiedTime = Instant.parse("2026-12-23T12:00:00Z"),
            recordType = "StepsRecord",
            dataOrigin = syntheticSource,
            recordingMethod = Metadata.RECORDING_METHOD_ACTIVELY_RECORDED,
            deviceType = Device.TYPE_PHONE,
            deviceManufacturer = "Private Manufacturer",
            deviceModel = "Private Model",
            integrityClass = result.integrityClass,
            verifiedForRewards = result.verifiedForRewards,
            verificationReason = result.reason,
        )

        val summary = HealthRecordProvenancePresentationPolicy.summarize(evidence, syntheticSource)

        assertTrue(summary.rewardEligible)
        assertEquals(
            setOf("Your phone / هاتفك"),
            HealthRecordProvenancePresentationPolicy.sourceLabels(listOf(summary)),
        )
        assertEquals("on_device_phone", summary.sourceLabel)
        assertNull(summary.sourcePackage)
        assertNotNull(summary.recordKey)
        assertFalse(summary.toString().contains(syntheticSource))
        assertFalse(summary.toString().contains(recordId))
    }

    @Test
    fun provenanceSummaryRedactsEveryRawProviderPackage() {
        val providerPackages = listOf(
            "com.google.android.apps.fitness",
            "com.sec.android.app.shealth",
            "com.example.unknown",
        )
        val summaries = providerPackages.mapIndexed { index, source ->
            val recordId = "provider-record-$index"
            val evidence = HealthRecordEvidence(
                recordId = recordId,
                canonicalKey = WorkoutIdentity.stableHealthRecordKey(source, "StepsRecord", recordId),
                clientRecordId = null,
                clientRecordVersion = 1L,
                lastModifiedTime = Instant.parse("2026-12-23T12:00:00Z"),
                recordType = "StepsRecord",
                dataOrigin = source,
                recordingMethod = Metadata.RECORDING_METHOD_ACTIVELY_RECORDED,
                deviceType = Device.TYPE_PHONE,
                deviceManufacturer = "Private Manufacturer",
                deviceModel = "Private Model",
                integrityClass = IntegrityClass.SUPPORTED,
                verifiedForRewards = false,
                verificationReason = "UNTRUSTED_PROVIDER",
            )
            HealthRecordProvenancePresentationPolicy.summarize(evidence)
        }

        assertTrue(summaries.all { it.sourcePackage == null })
        assertEquals(
            listOf("google_fit", "samsung_health", "other_health_app"),
            summaries.map { it.sourceLabel },
        )
        assertFalse(summaries.toString().contains("com."))
        assertFalse(summaries.toString().contains("Private Manufacturer"))
        assertFalse(summaries.toString().contains("Private Model"))
    }

    @Test
    fun sourceLabelsUseFriendlyProviderNamesAndRedactUnknownPackages() {
        fun summary(sourcePackage: String?, sourceLabel: String?) = HealthRecordProvenanceSummary(
            recordKey = null,
            sourcePackage = sourcePackage,
            recordType = "StepsRecord",
            recordingMethod = "actively_recorded",
            deviceClass = "phone",
            integrityClass = "SUPPORTED",
            rewardEligible = false,
            verificationReason = "UNTRUSTED_PROVIDER",
            sourceLabel = sourceLabel,
        )

        val labels = HealthRecordProvenancePresentationPolicy.sourceLabels(
            listOf(
                summary("com.google.android.apps.fitness", "google_fit"),
                summary("com.sec.android.app.shealth", "samsung_health"),
                summary("com.samsung.android.wear.shealth", "samsung_health"),
                summary("com.example.unknown", "other_health_app"),
            ),
        )

        assertEquals(
            setOf("Google Fit", "Samsung Health", "Other health app / تطبيق صحي آخر"),
            labels,
        )
        assertFalse(labels.any { it.startsWith("com.") })
    }

    @Test
    fun resolverExtractsOnlyTheSystemReportedDataOriginPackage() {
        val source = FakeDeviceDataSource(FakeDataOrigin(syntheticSource))

        assertEquals(
            syntheticSource,
            HealthConnectDeviceDataSourceResolver.extractPackageName(source),
        )
        assertNull(HealthConnectDeviceDataSourceResolver.extractPackageName(null))
        assertNull(
            HealthConnectDeviceDataSourceResolver.extractPackageName(
                FakeDeviceDataSource(FakeDataOrigin(" ")),
            ),
        )
    }

    @Test
    fun swimmingSourceRequiresExactRegistryOriginTypeAvailabilityAndUserEnabledState() {
        val exerciseSessionClassName = FakeExerciseSessionRecord::class.java.name
        val validSource = FakeSystemDeviceDataSource(
            origin = FakeDataOrigin(syntheticSource),
            device = FakeDevice(Device.TYPE_WATCH),
            typeSources = setOf(
                FakeDeviceDataTypeSource(FakeExerciseSessionRecord::class.java, available = true, enabled = true),
            ),
        )
        val verifiedSources = HealthConnectDeviceDataSourceResolver.extractSystemManagedDeviceSources(
            FakeDeviceDataSourcesResponse(listOf(validSource)),
            exerciseSessionRecordClassName = exerciseSessionClassName,
        )

        assertTrue(
            HealthConnectDeviceDataSourceResolver.isVerifiedSwimmingDeviceSource(
                syntheticSource,
                Device.TYPE_WATCH,
                verifiedSources,
            ),
        )
        assertFalse(
            HealthConnectDeviceDataSourceResolver.isVerifiedSwimmingDeviceSource(
                "$syntheticSource.other",
                Device.TYPE_WATCH,
                verifiedSources,
            ),
        )
        assertFalse(
            HealthConnectDeviceDataSourceResolver.isVerifiedSwimmingDeviceSource(
                syntheticSource,
                Device.TYPE_FITNESS_BAND,
                verifiedSources,
            ),
        )

        val unavailable = HealthConnectDeviceDataSourceResolver.extractSystemManagedDeviceSources(
            FakeDeviceDataSourcesResponse(
                listOf(
                    validSource.copy(
                        typeSources = setOf(
                            FakeDeviceDataTypeSource(FakeExerciseSessionRecord::class.java, available = false, enabled = true),
                        ),
                    ),
                ),
            ),
            exerciseSessionRecordClassName = exerciseSessionClassName,
        )
        val userDisabled = HealthConnectDeviceDataSourceResolver.extractSystemManagedDeviceSources(
            FakeDeviceDataSourcesResponse(
                listOf(
                    validSource.copy(
                        typeSources = setOf(
                            FakeDeviceDataTypeSource(FakeExerciseSessionRecord::class.java, available = true, enabled = false),
                        ),
                    ),
                ),
            ),
            exerciseSessionRecordClassName = exerciseSessionClassName,
        )
        val phone = HealthConnectDeviceDataSourceResolver.extractSystemManagedDeviceSources(
            FakeDeviceDataSourcesResponse(listOf(validSource.copy(device = FakeDevice(Device.TYPE_PHONE)))),
            exerciseSessionRecordClassName = exerciseSessionClassName,
        )

        // A watch may disconnect after recording; current availability is not historical proof.
        assertTrue(
            HealthConnectDeviceDataSourceResolver.isVerifiedSwimmingDeviceSource(
                syntheticSource,
                Device.TYPE_WATCH,
                unavailable,
            ),
        )
        assertFalse(
            HealthConnectDeviceDataSourceResolver.isVerifiedSwimmingDeviceSource(
                syntheticSource,
                Device.TYPE_WATCH,
                userDisabled,
            ),
        )
        assertFalse(
            HealthConnectDeviceDataSourceResolver.isVerifiedSwimmingDeviceSource(
                syntheticSource,
                Device.TYPE_PHONE,
                phone,
            ),
        )
    }

    class FakeDeviceDataSource(private val deviceDataOrigin: FakeDataOrigin) {
        fun getDeviceDataOrigin(): FakeDataOrigin = deviceDataOrigin
    }

    class FakeDeviceDataSourcesResponse(private val deviceDataSources: List<FakeSystemDeviceDataSource>) {
        fun getDeviceDataSources(): List<FakeSystemDeviceDataSource> = deviceDataSources
    }

    data class FakeSystemDeviceDataSource(
        private val origin: FakeDataOrigin,
        private val device: FakeDevice,
        private val typeSources: Set<FakeDeviceDataTypeSource>,
    ) {
        fun getDeviceDataOrigin(): FakeDataOrigin = origin
        fun getDevice(): FakeDevice = device
        fun getDeviceDataTypeSources(): Set<FakeDeviceDataTypeSource> = typeSources
    }

    class FakeDevice(private val type: Int) {
        fun getType(): Int = type
    }

    data class FakeDeviceDataTypeSource(
        private val dataType: Class<*>,
        private val available: Boolean,
        private val enabled: Boolean,
    ) {
        fun getDataType(): Class<*> = dataType
        fun isAvailable(): Boolean = available
        fun isUserEnabled(): Boolean = enabled
    }

    class FakeExerciseSessionRecord

    class FakeDataOrigin(private val packageName: String) {
        fun getPackageName(): String = packageName
    }
}
