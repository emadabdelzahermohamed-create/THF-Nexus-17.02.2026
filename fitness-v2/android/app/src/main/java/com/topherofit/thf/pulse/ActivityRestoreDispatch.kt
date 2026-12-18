package com.topherofit.thf.pulse

/**
 * Keeps a failed foreground-service dispatch from being reported as a restored live activity.
 * The persisted checkpoint is deliberately owned by the caller and is not cleared here.
 */
internal object ActivityRestoreDispatch {
    fun attempt(
        start: () -> Unit,
        onAccepted: () -> Unit,
        onRejected: () -> Unit,
    ): Boolean {
        val accepted = try {
            start()
            true
        } catch (_: RuntimeException) {
            false
        }
        if (accepted) onAccepted() else onRejected()
        return accepted
    }
}

/**
 * A notification PendingIntent can recreate the service after process death. Restore the durable
 * activity checkpoint before dispatching any activity control, otherwise the in-memory mode is
 * null and Pause/Resume silently no-op while Stop can bypass the finished-activity handoff.
 */
internal object ActivityNotificationActionRestorePolicy {
    fun requiresCheckpointRestore(
        action: String?,
        activityAlreadyRestored: Boolean,
        checkpointAvailable: Boolean,
    ): Boolean {
        if (activityAlreadyRestored || !checkpointAvailable) return false
        return action == ActivityTrackingService.ACTION_STOP_TRACKING ||
            action == ActivityTrackingService.ACTION_PAUSE_TRACKING ||
            action == ActivityTrackingService.ACTION_RESUME_TRACKING
    }

    /**
     * Returns whether a notification action may be dispatched. When a durable checkpoint must
     * be restored, dispatch is allowed only after the restore callback succeeds.
     */
    fun shouldDispatchAfterCheckpointRestore(
        action: String?,
        activityAlreadyRestored: Boolean,
        checkpointAvailable: Boolean,
        restoreCheckpoint: () -> Boolean,
    ): Boolean {
        if (!requiresCheckpointRestore(action, activityAlreadyRestored, checkpointAvailable)) return true
        return restoreCheckpoint()
    }
}
