package com.topherofit.thf.pulse

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutIdentityHealthRecordKeyTest {
    @Test
    fun healthRecordKeyPreservesExactWriterPackageIdentity() {
        val reviewed = WorkoutIdentity.stableHealthRecordKey(
            dataOrigin = "com.sec.android.app.shealth",
            recordType = HealthRecordType.STEPS.stableId,
            recordId = "same-provider-record-id",
        )
        val caseVariant = WorkoutIdentity.stableHealthRecordKey(
            dataOrigin = "COM.SEC.ANDROID.APP.SHEALTH",
            recordType = HealthRecordType.STEPS.stableId,
            recordId = "same-provider-record-id",
        )
        val whitespacePadded = WorkoutIdentity.stableHealthRecordKey(
            dataOrigin = " com.sec.android.app.shealth ",
            recordType = HealthRecordType.STEPS.stableId,
            recordId = "same-provider-record-id",
        )

        assertNotEquals(reviewed, caseVariant)
        assertNotEquals(reviewed, whitespacePadded)
    }

    @Test
    fun unreviewedOriginVariantCannotSupersedeReviewedRecordDuringVersionDeduplication() {
        val reviewedKey = WorkoutIdentity.stableHealthRecordKey(
            dataOrigin = "com.sec.android.app.shealth",
            recordType = HealthRecordType.STEPS.stableId,
            recordId = "same-provider-record-id",
        )
        val unreviewedKey = WorkoutIdentity.stableHealthRecordKey(
            dataOrigin = "COM.SEC.ANDROID.APP.SHEALTH",
            recordType = HealthRecordType.STEPS.stableId,
            recordId = "same-provider-record-id",
        )

        val result = HealthRecordDeduplicationPolicy.selectLatest(
            listOf(
                HealthRecordVersion(
                    stableKey = reviewedKey,
                    clientRecordVersion = 1L,
                    lastModifiedTime = Instant.ofEpochMilli(1_000L),
                    value = "reviewed",
                    payloadFingerprint = "reviewed-payload",
                ),
                HealthRecordVersion(
                    stableKey = unreviewedKey,
                    clientRecordVersion = 2L,
                    lastModifiedTime = Instant.ofEpochMilli(2_000L),
                    value = "unreviewed",
                    payloadFingerprint = "unreviewed-payload",
                ),
            ),
        )

        assertEquals(listOf("reviewed", "unreviewed"), result.selected.map { it.value })
        assertEquals(0, result.duplicateCount)
        assertTrue(result.conflicting.isEmpty())
    }
}
