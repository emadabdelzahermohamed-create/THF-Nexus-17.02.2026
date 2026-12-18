package com.topherofit.thf.pulse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityRestoreDispatchTest {
    @Test
    fun synchronousStartFailureIsRejectedWithoutPublishingPendingState() {
        var starts = 0
        var accepted = 0
        var rejected = 0

        val result = ActivityRestoreDispatch.attempt(
            start = {
                starts += 1
                throw IllegalStateException("foreground service start denied")
            },
            onAccepted = { accepted += 1 },
            onRejected = { rejected += 1 },
        )

        assertFalse(result)
        assertEquals(1, starts)
        assertEquals(0, accepted)
        assertEquals(1, rejected)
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
}
