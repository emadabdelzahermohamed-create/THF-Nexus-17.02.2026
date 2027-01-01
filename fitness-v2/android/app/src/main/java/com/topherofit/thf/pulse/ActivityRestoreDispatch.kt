package com.topherofit.thf.pulse

/**
 * Keeps a failed foreground-service dispatch from being reported as a restored live activity.
 * Only operating-system start denials are recoverable. Unexpected runtime failures must remain
 * visible instead of being silently converted into an ordinary "restore unavailable" result.
 * The persisted checkpoint is deliberately owned by the caller and is not cleared here.
 */
internal object ActivityRestoreDispatch {
    fun attempt(
        start: () -> Unit,
        onAccepted: () -> Unit,
        onRejected: () -> Unit,
        isRecoverableFailure: (RuntimeException) -> Boolean,
    ): Boolean {
        val accepted = try {
            start()
            true
        } catch (failure: RuntimeException) {
            if (!isRecoverableFailure(failure)) throw failure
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


/**
 * Keeps in-memory pause/resume state aligned with the durable checkpoint.
 * A lifecycle transition is not committed to the user-visible session until its forced
 * SharedPreferences write succeeds. If it fails, restore the prior in-memory state.
 */
internal object ActivityCheckpointTransitionPolicy {
    fun persistOrRollback(
        persist: () -> Boolean,
        rollback: () -> Unit,
    ): Boolean {
        val persisted = try {
            persist()
        } catch (failure: RuntimeException) {
            try {
                rollback()
            } catch (rollbackFailure: RuntimeException) {
                failure.addSuppressed(rollbackFailure)
            }
            throw failure
        }
        if (persisted) return true
        rollback()
        return false
    }
}

/**
 * An outdoor activity is not considered started until its first durable checkpoint exists.
 * Registering location/sensor sources before this commit can leave a live-looking session that
 * cannot be recovered if the process dies before the next periodic write.
 */
internal object ActivityInitialCheckpointPolicy {
    fun startAfterDurableCheckpoint(
        persistCheckpoint: () -> Boolean,
        registerSources: () -> Unit,
        rejectStart: () -> Unit,
    ): Boolean {
        val persisted = ActivityCheckpointTransitionPolicy.persistOrRollback(
            persist = persistCheckpoint,
            rollback = rejectStart,
        )
        if (!persisted) return false
        registerSources()
        return true
    }
}

/**
 * Applies the reviewed raw-segment anomaly policy at the Activity Engine admission boundary.
 * The existing GpsDistanceAccumulator remains the only distance calculator: a segment classified
 * as NO_MEASURABLE_MOVEMENT is still offered to that accumulator so its stable-anchor and
 * multi-fix confirmation can preserve slow walking without immediately crediting GPS jitter.
 */
internal enum class ActivityGpsSegmentAdmission {
    ACCEPT_FOR_ACCUMULATOR,
    REANCHOR_WITHOUT_BRIDGING,
    REJECT,
}

internal object ActivityGpsSegmentAdmissionPolicy {
    fun evaluate(
        mode: ActivityMode,
        previous: ActivityGpsFix?,
        current: ActivityGpsFix,
        sessionStartedElapsedMs: Long = previous?.elapsedRealtimeNanos?.div(1_000_000L)
            ?: current.elapsedRealtimeNanos / 1_000_000L,
        nowElapsedMs: Long = current.elapsedRealtimeNanos / 1_000_000L,
    ): ActivityGpsSegmentAdmission {
        if (current.mockLocation || current.sourceLabel?.trim().isNullOrEmpty()) {
            return ActivityGpsSegmentAdmission.REJECT
        }
        if (previous == null) return ActivityGpsSegmentAdmission.ACCEPT_FOR_ACCUMULATOR

        val sport = when (mode) {
            ActivityMode.WALK -> ActivityEvidenceSport.WALKING
            ActivityMode.RUN -> ActivityEvidenceSport.RUNNING
            ActivityMode.CYCLE -> ActivityEvidenceSport.CYCLING
        }
        val assessment = ActivityEvidenceAnomalyPolicy.assessSegment(
            sport = sport,
            previous = previous,
            current = current,
        )
        return when (assessment.decision) {
            ActivityGpsSegmentDecision.CREDITABLE,
            ActivityGpsSegmentDecision.NO_MEASURABLE_MOVEMENT -> ActivityGpsSegmentAdmission.ACCEPT_FOR_ACCUMULATOR
            ActivityGpsSegmentDecision.EXCLUDE_SOURCE_CHANGE ->
                if (acceptsProviderTransition(previous, current, mode, sessionStartedElapsedMs, nowElapsedMs)) {
                    ActivityGpsSegmentAdmission.REANCHOR_WITHOUT_BRIDGING
                } else {
                    ActivityGpsSegmentAdmission.REJECT
                }
            ActivityGpsSegmentDecision.EXCLUDE_MISSING_SOURCE -> {
                if (previous.sourceLabel?.trim().isNullOrEmpty() &&
                    acceptsProviderTransition(previous, current, mode, sessionStartedElapsedMs, nowElapsedMs)
                ) {
                    ActivityGpsSegmentAdmission.REANCHOR_WITHOUT_BRIDGING
                } else {
                    ActivityGpsSegmentAdmission.REJECT
                }
            }
            ActivityGpsSegmentDecision.EXCLUDE_MOCK_LOCATION,
            ActivityGpsSegmentDecision.EXCLUDE_INVALID_COORDINATES,
            ActivityGpsSegmentDecision.EXCLUDE_NON_MONOTONIC_TIME,
            ActivityGpsSegmentDecision.EXCLUDE_LONG_GAP,
            ActivityGpsSegmentDecision.EXCLUDE_POOR_ACCURACY,
            ActivityGpsSegmentDecision.EXCLUDE_IMPLAUSIBLE_SPEED -> ActivityGpsSegmentAdmission.REJECT
        }
    }

    private fun acceptsProviderTransition(
        previous: ActivityGpsFix,
        current: ActivityGpsFix,
        mode: ActivityMode,
        sessionStartedElapsedMs: Long,
        nowElapsedMs: Long,
    ): Boolean = GpsFixGate.acceptsSourceTransition(
        fix = current.toGpsFix(),
        previous = previous.toGpsFix(),
        mode = mode,
        sessionStartedMs = sessionStartedElapsedMs,
        nowMs = nowElapsedMs,
    )

    private fun ActivityGpsFix.toGpsFix() = GpsFix(
        latitude = latitude,
        longitude = longitude,
        accuracyMetres = horizontalAccuracyMeters,
        elapsedMs = elapsedRealtimeNanos / 1_000_000L,
        mock = mockLocation,
        speedMps = null,
        sourceLabel = sourceLabel,
    )
}

