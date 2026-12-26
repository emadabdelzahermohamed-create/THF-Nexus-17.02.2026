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


/**
 * Protects a durable activity checkpoint from being overwritten by a fresh Start intent after
 * Android recreates the service but checkpoint restoration was not completed in the UI lifecycle.
 */
internal enum class ActivityStartCheckpointDecision {
    DISPATCH_NEW_START,
    EXISTING_ACTIVITY_RESTORED,
    CHECKPOINT_RESTORE_BLOCKED,
}

internal object ActivityStartCheckpointPolicy {
    fun resolve(
        activityAlreadyRestored: Boolean,
        checkpointAvailable: Boolean,
        restoreCheckpoint: () -> Boolean,
        checkpointStillAvailable: () -> Boolean,
    ): ActivityStartCheckpointDecision {
        if (activityAlreadyRestored || !checkpointAvailable) {
            return ActivityStartCheckpointDecision.DISPATCH_NEW_START
        }
        if (restoreCheckpoint()) {
            return ActivityStartCheckpointDecision.EXISTING_ACTIVITY_RESTORED
        }
        // A malformed/expired checkpoint may be cleared by restore. A valid checkpoint must
        // remain untouched when foreground promotion is denied, and must block a replacement.
        return if (checkpointStillAvailable()) {
            ActivityStartCheckpointDecision.CHECKPOINT_RESTORE_BLOCKED
        } else {
            ActivityStartCheckpointDecision.DISPATCH_NEW_START
        }
    }
}

/**
 * A workout may start while an outdoor activity is already active; the live activity is
 * deliberately paused by startWorkoutInternal(). After process death, restore that activity
 * before starting the workout so the same pause/resume relationship is preserved.
 */
internal enum class ActivityWorkoutCheckpointDecision {
    DISPATCH_WORKOUT,
    CHECKPOINT_RESTORE_BLOCKED,
}

internal object ActivityWorkoutCheckpointPolicy {
    fun resolve(
        activityAlreadyRestored: Boolean,
        checkpointAvailable: Boolean,
        restoreCheckpoint: () -> Boolean,
        checkpointStillAvailable: () -> Boolean,
    ): ActivityWorkoutCheckpointDecision {
        if (activityAlreadyRestored || !checkpointAvailable) {
            return ActivityWorkoutCheckpointDecision.DISPATCH_WORKOUT
        }
        if (restoreCheckpoint()) {
            return ActivityWorkoutCheckpointDecision.DISPATCH_WORKOUT
        }
        // A retained valid checkpoint means restoration was blocked, not that the activity ended.
        return if (checkpointStillAvailable()) {
            ActivityWorkoutCheckpointDecision.CHECKPOINT_RESTORE_BLOCKED
        } else {
            ActivityWorkoutCheckpointDecision.DISPATCH_WORKOUT
        }
    }
}
