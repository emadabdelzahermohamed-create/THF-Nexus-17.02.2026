package com.topherofit.thf.pulse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityFinishHandoffPolicyTest {
    @Test
    fun activityIdentityIsStableAndRequiresAValidStartTime() {
        assertEquals("activity-1700000000123", ActivityFinishHandoffPolicy.activityId(1_700_000_000_123L))
        assertNull(ActivityFinishHandoffPolicy.activityId(0L))
        assertNull(ActivityFinishHandoffPolicy.activityId(-1L))
    }

    @Test
    fun onlyAnExactAcknowledgementMatchesThePendingActivity() {
        assertTrue(ActivityFinishHandoffPolicy.hasMatchingAcknowledgement("activity-10", "activity-10"))
        assertFalse(ActivityFinishHandoffPolicy.hasMatchingAcknowledgement("activity-10", "activity-11"))
        assertFalse(ActivityFinishHandoffPolicy.hasMatchingAcknowledgement("activity-10", null))
        assertFalse(ActivityFinishHandoffPolicy.hasMatchingAcknowledgement(null, "activity-10"))
    }

    @Test
    fun anUnacknowledgedPendingSnapshotCannotBeReplaced() {
        assertFalse(
            ActivityFinishHandoffPolicy.canReplacePending(
                pendingPayloadExists = true,
                pendingId = "activity-10",
                webAcknowledgementId = null,
                durableAcknowledgementId = null,
            ),
        )
        assertFalse(
            ActivityFinishHandoffPolicy.canReplacePending(
                pendingPayloadExists = true,
                pendingId = null,
                webAcknowledgementId = "activity-10",
                durableAcknowledgementId = null,
            ),
        )
    }

    @Test
    fun onlyTheMatchingWebOrDurableAcknowledgementAllowsReplacement() {
        assertTrue(
            ActivityFinishHandoffPolicy.canReplacePending(
                pendingPayloadExists = true,
                pendingId = "activity-10",
                webAcknowledgementId = "activity-10",
                durableAcknowledgementId = null,
            ),
        )
        assertTrue(
            ActivityFinishHandoffPolicy.canReplacePending(
                pendingPayloadExists = true,
                pendingId = "activity-10",
                webAcknowledgementId = null,
                durableAcknowledgementId = "activity-10",
            ),
        )
        assertFalse(
            ActivityFinishHandoffPolicy.canReplacePending(
                pendingPayloadExists = true,
                pendingId = "activity-10",
                webAcknowledgementId = "activity-11",
                durableAcknowledgementId = null,
            ),
        )
    }

    @Test
    fun noPendingSnapshotCanBeReplacedOrCreated() {
        assertTrue(
            ActivityFinishHandoffPolicy.canReplacePending(
                pendingPayloadExists = false,
                pendingId = null,
                webAcknowledgementId = null,
                durableAcknowledgementId = null,
            ),
        )
    }
}
