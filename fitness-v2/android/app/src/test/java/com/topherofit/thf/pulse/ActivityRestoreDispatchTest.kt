package com.topherofit.thf.pulse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityRestoreDispatchTest {
    private fun isRecoverableForegroundStartFailure(failure: RuntimeException): Boolean =
        ActivityForegroundServiceStartFailurePolicy.isRecoverable(
            errorClassName = failure.javaClass.name,
            apiLevel = 34,
        )

    @Test
    fun recoverableForegroundStartDenialIsRejectedWithoutPublishingPendingState() {
        var starts = 0
        var accepted = 0
        var rejected = 0

        val result = ActivityRestoreDispatch.attempt(
            start = {
                starts += 1
                throw SecurityException("foreground service start denied")
            },
            onAccepted = { accepted += 1 },
            onRejected = { rejected += 1 },
            isRecoverableFailure = ::isRecoverableForegroundStartFailure,
        )

        assertFalse(result)
        assertEquals(1, starts)
        assertEquals(0, accepted)
        assertEquals(1, rejected)
    }

    @Test
    fun unexpectedRuntimeFailureIsPropagatedInsteadOfBeingReportedAsARecoverableDenial() {
        var accepted = 0
        var rejected = 0
        val failure = IllegalStateException("unexpected service-start programming error")

        val thrown = assertThrows(IllegalStateException::class.java) {
            ActivityRestoreDispatch.attempt(
                start = { throw failure },
                onAccepted = { accepted += 1 },
                onRejected = { rejected += 1 },
                isRecoverableFailure = ::isRecoverableForegroundStartFailure,
            )
        }

        assertSame(failure, thrown)
        assertEquals(0, accepted)
        assertEquals(0, rejected)
    }

    @Test
    fun acceptedStartPublishesPendingStateExactlyOnce() {
        var starts = 0
        var accepted = 0
        var rejected = 0

        val result = ActivityRestoreDispatch.attempt(
            start = { starts += 1 },
            onAccepted = { accepted += 1 },
            onRejected = { rejected += 1 },
            isRecoverableFailure = ::isRecoverableForegroundStartFailure,
        )

        assertTrue(result)
        assertEquals(1, starts)
        assertEquals(1, accepted)
        assertEquals(0, rejected)
    }

    @Test
    fun everyNotificationControlRestoresAnAvailableCheckpointAfterProcessDeath() {
        val actions = listOf(
            ActivityTrackingService.ACTION_PAUSE_TRACKING,
            ActivityTrackingService.ACTION_RESUME_TRACKING,
            ActivityTrackingService.ACTION_STOP_TRACKING,
        )

        actions.forEach { action ->
            assertTrue(
                ActivityNotificationActionRestorePolicy.requiresCheckpointRestore(
                    action = action,
                    activityAlreadyRestored = false,
                    checkpointAvailable = true,
                ),
            )
        }
    }

    @Test
    fun notificationControlsDoNotRestoreWhenActivityIsAlreadyLiveOrCheckpointIsMissing() {
        val actions = listOf(
            ActivityTrackingService.ACTION_PAUSE_TRACKING,
            ActivityTrackingService.ACTION_RESUME_TRACKING,
            ActivityTrackingService.ACTION_STOP_TRACKING,
        )

        actions.forEach { action ->
            assertFalse(
                ActivityNotificationActionRestorePolicy.requiresCheckpointRestore(
                    action = action,
                    activityAlreadyRestored = true,
                    checkpointAvailable = true,
                ),
            )
            assertFalse(
                ActivityNotificationActionRestorePolicy.requiresCheckpointRestore(
                    action = action,
                    activityAlreadyRestored = false,
                    checkpointAvailable = false,
                ),
            )
        }
    }

    @Test
    fun nonNotificationActionsNeverTriggerCheckpointRestore() {
        val actions = listOf(
            null,
            ActivityTrackingService.ACTION_START_ACTIVITY,
            ActivityTrackingService.ACTION_START_WORKOUT,
            ActivityTrackingService.ACTION_RESTORE_ACTIVITY,
            "unrecognized-action",
        )

        actions.forEach { action ->
            assertFalse(
                ActivityNotificationActionRestorePolicy.requiresCheckpointRestore(
                    action = action,
                    activityAlreadyRestored = false,
                    checkpointAvailable = true,
                ),
            )
        }
    }

    @Test
    fun notificationControlsDispatchOnlyAfterOneSuccessfulCheckpointRestore() {
        val actions = listOf(
            ActivityTrackingService.ACTION_PAUSE_TRACKING,
            ActivityTrackingService.ACTION_RESUME_TRACKING,
            ActivityTrackingService.ACTION_STOP_TRACKING,
        )

        actions.forEach { action ->
            var restoreAttempts = 0
            val allowed = ActivityNotificationActionRestorePolicy.shouldDispatchAfterCheckpointRestore(
                action = action,
                activityAlreadyRestored = false,
                checkpointAvailable = true,
                restoreCheckpoint = {
                    restoreAttempts += 1
                    true
                },
            )

            assertTrue(allowed)
            assertEquals(1, restoreAttempts)
        }
    }

    @Test
    fun notificationControlsDoNotDispatchWhenCheckpointRestoreFails() {
        val actions = listOf(
            ActivityTrackingService.ACTION_PAUSE_TRACKING,
            ActivityTrackingService.ACTION_RESUME_TRACKING,
            ActivityTrackingService.ACTION_STOP_TRACKING,
        )

        actions.forEach { action ->
            var restoreAttempts = 0
            val allowed = ActivityNotificationActionRestorePolicy.shouldDispatchAfterCheckpointRestore(
                action = action,
                activityAlreadyRestored = false,
                checkpointAvailable = true,
                restoreCheckpoint = {
                    restoreAttempts += 1
                    false
                },
            )

            assertFalse(allowed)
            assertEquals(1, restoreAttempts)
        }
    }

    @Test
    fun notificationRestoreGateDoesNotCallRestoreForAlreadyLiveMissingOrUnrelatedActions() {
        val cases = listOf(
            Triple(ActivityTrackingService.ACTION_PAUSE_TRACKING, true, true),
            Triple(ActivityTrackingService.ACTION_STOP_TRACKING, false, false),
            Triple("unrelated-action", false, true),
            Triple(null, false, true),
        )
        var restoreAttempts = 0

        cases.forEach { (action, activityAlreadyRestored, checkpointAvailable) ->
            val allowed = ActivityNotificationActionRestorePolicy.shouldDispatchAfterCheckpointRestore(
                action = action,
                activityAlreadyRestored = activityAlreadyRestored,
                checkpointAvailable = checkpointAvailable,
                restoreCheckpoint = {
                    restoreAttempts += 1
                    false
                },
            )

            assertTrue(allowed)
        }

        assertEquals(0, restoreAttempts)
    }

    @Test
    fun newStartRestoresAnExistingCheckpointInsteadOfReplacingTheActivity() {
        var restoreAttempts = 0
        var checkpointChecks = 0

        val decision = ActivityStartCheckpointPolicy.resolve(
            activityAlreadyRestored = false,
            checkpointAvailable = true,
            restoreCheckpoint = {
                restoreAttempts += 1
                true
            },
            checkpointStillAvailable = {
                checkpointChecks += 1
                true
            },
        )

        assertEquals(ActivityStartCheckpointDecision.EXISTING_ACTIVITY_RESTORED, decision)
        assertEquals(1, restoreAttempts)
        assertEquals(0, checkpointChecks)
    }

    @Test
    fun newStartIsBlockedWhenRestoreFailsButTheDurableCheckpointRemains() {
        var restoreAttempts = 0
        var checkpointChecks = 0

        val decision = ActivityStartCheckpointPolicy.resolve(
            activityAlreadyRestored = false,
            checkpointAvailable = true,
            restoreCheckpoint = {
                restoreAttempts += 1
                false
            },
            checkpointStillAvailable = {
                checkpointChecks += 1
                true
            },
        )

        assertEquals(ActivityStartCheckpointDecision.CHECKPOINT_RESTORE_BLOCKED, decision)
        assertEquals(1, restoreAttempts)
        assertEquals(1, checkpointChecks)
    }

    @Test
    fun newStartMayProceedWhenRestoreClearsAnInvalidCheckpoint() {
        var restoreAttempts = 0
        var checkpointChecks = 0

        val decision = ActivityStartCheckpointPolicy.resolve(
            activityAlreadyRestored = false,
            checkpointAvailable = true,
            restoreCheckpoint = {
                restoreAttempts += 1
                false
            },
            checkpointStillAvailable = {
                checkpointChecks += 1
                false
            },
        )

        assertEquals(ActivityStartCheckpointDecision.DISPATCH_NEW_START, decision)
        assertEquals(1, restoreAttempts)
        assertEquals(1, checkpointChecks)
    }

    @Test
    fun newStartDoesNotAttemptRestoreWhenActivityIsAlreadyLiveOrNoCheckpointExists() {
        var restoreAttempts = 0
        var checkpointChecks = 0
        val cases = listOf(
            true to true,
            false to false,
        )

        cases.forEach { (activityAlreadyRestored, checkpointAvailable) ->
            val decision = ActivityStartCheckpointPolicy.resolve(
                activityAlreadyRestored = activityAlreadyRestored,
                checkpointAvailable = checkpointAvailable,
                restoreCheckpoint = {
                    restoreAttempts += 1
                    false
                },
                checkpointStillAvailable = {
                    checkpointChecks += 1
                    true
                },
            )
            assertEquals(ActivityStartCheckpointDecision.DISPATCH_NEW_START, decision)
        }

        assertEquals(0, restoreAttempts)
        assertEquals(0, checkpointChecks)
    }


    @Test
    fun newWorkoutRestoresAnExistingActivityBeforeDispatch() {
        var restoreAttempts = 0
        var checkpointChecks = 0

        val decision = ActivityWorkoutCheckpointPolicy.resolve(
            activityAlreadyRestored = false,
            checkpointAvailable = true,
            restoreCheckpoint = {
                restoreAttempts += 1
                true
            },
            checkpointStillAvailable = {
                checkpointChecks += 1
                true
            },
        )

        assertEquals(ActivityWorkoutCheckpointDecision.DISPATCH_WORKOUT, decision)
        assertEquals(1, restoreAttempts)
        assertEquals(0, checkpointChecks)
    }

    @Test
    fun newWorkoutIsBlockedWhenActivityRestoreFailsAndCheckpointRemains() {
        var restoreAttempts = 0
        var checkpointChecks = 0

        val decision = ActivityWorkoutCheckpointPolicy.resolve(
            activityAlreadyRestored = false,
            checkpointAvailable = true,
            restoreCheckpoint = {
                restoreAttempts += 1
                false
            },
            checkpointStillAvailable = {
                checkpointChecks += 1
                true
            },
        )

        assertEquals(ActivityWorkoutCheckpointDecision.CHECKPOINT_RESTORE_BLOCKED, decision)
        assertEquals(1, restoreAttempts)
        assertEquals(1, checkpointChecks)
    }

    @Test
    fun newWorkoutMayStartWhenInvalidActivityCheckpointWasCleared() {
        var restoreAttempts = 0
        var checkpointChecks = 0

        val decision = ActivityWorkoutCheckpointPolicy.resolve(
            activityAlreadyRestored = false,
            checkpointAvailable = true,
            restoreCheckpoint = {
                restoreAttempts += 1
                false
            },
            checkpointStillAvailable = {
                checkpointChecks += 1
                false
            },
        )

        assertEquals(ActivityWorkoutCheckpointDecision.DISPATCH_WORKOUT, decision)
        assertEquals(1, restoreAttempts)
        assertEquals(1, checkpointChecks)
    }

    @Test
    fun newWorkoutDoesNotRestoreWhenActivityIsLiveOrNoCheckpointExists() {
        var restoreAttempts = 0
        var checkpointChecks = 0
        val cases = listOf(
            true to true,
            false to false,
        )

        cases.forEach { (activityAlreadyRestored, checkpointAvailable) ->
            val decision = ActivityWorkoutCheckpointPolicy.resolve(
                activityAlreadyRestored = activityAlreadyRestored,
                checkpointAvailable = checkpointAvailable,
                restoreCheckpoint = {
                    restoreAttempts += 1
                    false
                },
                checkpointStillAvailable = {
                    checkpointChecks += 1
                    true
                },
            )
            assertEquals(ActivityWorkoutCheckpointDecision.DISPATCH_WORKOUT, decision)
        }

        assertEquals(0, restoreAttempts)
        assertEquals(0, checkpointChecks)
    }


    @Test
    fun failedCheckpointCommitRollsBackThePauseOrResumeTransition() {
        var paused = true
        var rollbackCalls = 0

        val persisted = ActivityCheckpointTransitionPolicy.persistOrRollback(
            persist = { false },
            rollback = {
                paused = false
                rollbackCalls += 1
            },
        )

        assertFalse(persisted)
        assertFalse(paused)
        assertEquals(1, rollbackCalls)
    }

    @Test
    fun successfulCheckpointCommitKeepsTheTransitionWithoutRollback() {
        var paused = true
        var rollbackCalls = 0

        val persisted = ActivityCheckpointTransitionPolicy.persistOrRollback(
            persist = { true },
            rollback = {
                paused = false
                rollbackCalls += 1
            },
        )

        assertTrue(persisted)
        assertTrue(paused)
        assertEquals(0, rollbackCalls)
    }

    @Test
    fun checkpointCommitExceptionRollsBackAndPropagatesTheOriginalFailure() {
        var paused = true
        val failure = IllegalStateException("checkpoint commit failed")

        val thrown = assertThrows(IllegalStateException::class.java) {
            ActivityCheckpointTransitionPolicy.persistOrRollback(
                persist = { throw failure },
                rollback = { paused = false },
            )
        }

        assertSame(failure, thrown)
        assertFalse(paused)
    }
    @Test
    fun initialActivityStartDoesNotRegisterSourcesWhenCheckpointCommitFails() {
        var sourcesRegistered = false
        var rejected = false

        val started = ActivityInitialCheckpointPolicy.startAfterDurableCheckpoint(
            persistCheckpoint = { false },
            registerSources = { sourcesRegistered = true },
            rejectStart = { rejected = true },
        )

        assertFalse(started)
        assertFalse(sourcesRegistered)
        assertTrue(rejected)
    }

    @Test
    fun initialActivityStartRegistersSourcesOnlyAfterCheckpointCommitSucceeds() {
        var sourcesRegistered = false
        var rejected = false

        val started = ActivityInitialCheckpointPolicy.startAfterDurableCheckpoint(
            persistCheckpoint = { true },
            registerSources = { sourcesRegistered = true },
            rejectStart = { rejected = true },
        )

        assertTrue(started)
        assertTrue(sourcesRegistered)
        assertFalse(rejected)
    }


    private fun gpsEvidenceFix(
        seconds: Long,
        metres: Double = 0.0,
        accuracy: Double = 2.0,
        source: String? = "fused",
        mock: Boolean = false,
    ) = ActivityGpsFix(
        elapsedRealtimeNanos = seconds * 1_000_000_000L,
        latitude = Math.toDegrees(metres / 6_371_000.0),
        longitude = 0.0,
        horizontalAccuracyMeters = accuracy,
        sourceLabel = source,
        mockLocation = mock,
    )

    @Test
    fun creditableGpsSegmentIsAdmittedToTheExistingAccumulator() {
        val admission = ActivityGpsSegmentAdmissionPolicy.evaluate(
            ActivityMode.WALK,
            gpsEvidenceFix(seconds = 0, metres = 0.0),
            gpsEvidenceFix(seconds = 10, metres = 20.0),
        )

        assertEquals(ActivityGpsSegmentAdmission.ACCEPT_FOR_ACCUMULATOR, admission)
    }

    @Test
    fun smallUncertainGpsSegmentStillUsesTheExistingDistanceAccumulator() {
        // The anomaly policy sees no individually creditable movement. The stable-anchor
        // accumulator must still receive the fix so several small slow-walk updates can confirm.
        val admission = ActivityGpsSegmentAdmissionPolicy.evaluate(
            ActivityMode.WALK,
            gpsEvidenceFix(seconds = 0, metres = 0.0),
            gpsEvidenceFix(seconds = 5, metres = 1.25),
        )

        assertEquals(ActivityGpsSegmentAdmission.ACCEPT_FOR_ACCUMULATOR, admission)
    }

    @Test
    fun mockGpsSegmentIsRejectedBeforeRouteAggregation() {
        val admission = ActivityGpsSegmentAdmissionPolicy.evaluate(
            ActivityMode.WALK,
            gpsEvidenceFix(seconds = 0, metres = 0.0),
            gpsEvidenceFix(seconds = 10, metres = 20.0, mock = true),
        )

        assertEquals(ActivityGpsSegmentAdmission.REJECT, admission)
    }

    @Test
    fun providerChangeReanchorsWithoutBridgingDistanceWhenTransitionIsPlausible() {
        val admission = ActivityGpsSegmentAdmissionPolicy.evaluate(
            ActivityMode.WALK,
            gpsEvidenceFix(seconds = 0, metres = 0.0, source = "gps"),
            gpsEvidenceFix(seconds = 10, metres = 20.0, source = "fused"),
            sessionStartedElapsedMs = 0L,
            nowElapsedMs = 10_000L,
        )

        assertEquals(ActivityGpsSegmentAdmission.REANCHOR_WITHOUT_BRIDGING, admission)
    }

    @Test
    fun providerChangeWithImplausibleJumpIsRejectedInsteadOfReanchoring() {
        val admission = ActivityGpsSegmentAdmissionPolicy.evaluate(
            ActivityMode.WALK,
            gpsEvidenceFix(seconds = 0, metres = 0.0, source = "gps"),
            gpsEvidenceFix(seconds = 10, metres = 500.0, source = "fused"),
            sessionStartedElapsedMs = 0L,
            nowElapsedMs = 10_000L,
        )

        assertEquals(ActivityGpsSegmentAdmission.REJECT, admission)
    }

    @Test
    fun missingPreviousProviderCannotBypassTransitionJumpFiltering() {
        val admission = ActivityGpsSegmentAdmissionPolicy.evaluate(
            ActivityMode.WALK,
            gpsEvidenceFix(seconds = 0, metres = 0.0, source = null),
            gpsEvidenceFix(seconds = 10, metres = 500.0, source = "fused"),
            sessionStartedElapsedMs = 0L,
            nowElapsedMs = 10_000L,
        )

        assertEquals(ActivityGpsSegmentAdmission.REJECT, admission)
    }

    @Test
    fun missingPreviousProviderReanchorsButMissingCurrentProviderIsRejected() {
        val reanchor = ActivityGpsSegmentAdmissionPolicy.evaluate(
            ActivityMode.WALK,
            gpsEvidenceFix(seconds = 0, source = null),
            gpsEvidenceFix(seconds = 10, metres = 20.0, source = "fused"),
        )
        val reject = ActivityGpsSegmentAdmissionPolicy.evaluate(
            ActivityMode.WALK,
            gpsEvidenceFix(seconds = 0, source = "fused"),
            gpsEvidenceFix(seconds = 10, metres = 20.0, source = null),
        )

        assertEquals(ActivityGpsSegmentAdmission.REANCHOR_WITHOUT_BRIDGING, reanchor)
        assertEquals(ActivityGpsSegmentAdmission.REJECT, reject)
    }

    @Test
    fun nonMonotonicAndImplausibleGpsSegmentsAreRejected() {
        val nonMonotonic = ActivityGpsSegmentAdmissionPolicy.evaluate(
            ActivityMode.RUN,
            gpsEvidenceFix(seconds = 10, metres = 0.0),
            gpsEvidenceFix(seconds = 10, metres = 20.0),
        )
        val implausible = ActivityGpsSegmentAdmissionPolicy.evaluate(
            ActivityMode.WALK,
            gpsEvidenceFix(seconds = 0, metres = 0.0, accuracy = 1.0),
            gpsEvidenceFix(seconds = 1, metres = 100.0, accuracy = 1.0),
        )

        assertEquals(ActivityGpsSegmentAdmission.REJECT, nonMonotonic)
        assertEquals(ActivityGpsSegmentAdmission.REJECT, implausible)
    }


    @Test
    fun invalidGpsAccuracyAndCoordinatesAreRejectedAtAdmission() {
        val invalidAccuracy = ActivityGpsSegmentAdmissionPolicy.evaluate(
            ActivityMode.RUN,
            gpsEvidenceFix(seconds = 0, metres = 0.0),
            gpsEvidenceFix(seconds = 10, metres = 20.0, accuracy = 51.0),
        )
        val invalidCoordinates = ActivityGpsSegmentAdmissionPolicy.evaluate(
            ActivityMode.RUN,
            gpsEvidenceFix(seconds = 0, metres = 0.0),
            ActivityGpsFix(
                elapsedRealtimeNanos = 10_000_000_000L,
                latitude = 91.0,
                longitude = 0.0,
                horizontalAccuracyMeters = 2.0,
                sourceLabel = "fused",
                mockLocation = false,
            ),
        )

        assertEquals(ActivityGpsSegmentAdmission.REJECT, invalidAccuracy)
        assertEquals(ActivityGpsSegmentAdmission.REJECT, invalidCoordinates)
    }

}
