package com.topherofit.thf.pulse

/**
 * Identity and acknowledgement rules for the native-to-WebView finished-activity handoff.
 * The active checkpoint is never replaced while a previous finished snapshot is unacknowledged.
 */
object ActivityFinishHandoffPolicy {
    fun activityId(startedAtWallMs: Long): String? =
        startedAtWallMs.takeIf { it > 0L }?.let { "activity-$it" }

    fun hasMatchingAcknowledgement(pendingId: String?, acknowledgementId: String?): Boolean =
        !pendingId.isNullOrBlank() && pendingId == acknowledgementId

    fun canReplacePending(
        pendingPayloadExists: Boolean,
        pendingId: String?,
        webAcknowledgementId: String?,
        durableAcknowledgementId: String?,
    ): Boolean = !pendingPayloadExists ||
        hasMatchingAcknowledgement(pendingId, webAcknowledgementId) ||
        hasMatchingAcknowledgement(pendingId, durableAcknowledgementId)
}
