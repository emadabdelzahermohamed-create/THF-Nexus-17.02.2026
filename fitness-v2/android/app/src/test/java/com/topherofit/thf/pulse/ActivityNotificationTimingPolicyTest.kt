package com.topherofit.thf.pulse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityNotificationTimingPolicyTest {
    private fun snapshot(
        phase: ActivitySessionPhase,
        startedAtWallMs: Long,
        elapsedMs: Long = 0L,
        paused: Boolean = false,
    ) = ActivitySnapshot(
        active = true,
        mode = ActivityMode.WALK,
        startedAtWallMs = startedAtWallMs,
        elapsedMs = elapsedMs,
        distanceMetres = 0.0,
        stepDelta = 0,
        currentSpeedKph = 0.0,
        averageSpeedKph = 0.0,
        paceMinutesPerKm = null,
        estimatedCaloriesKcal = 0.0,
        gpsPointCount = 0,
        lastAccuracyMetres = null,
        route = emptyList(),
        phase = phase,
        paused = paused,
    )

    @Test
    fun armedActivityDoesNotShowAnElapsedChronometer() {
        val timing = ActivityNotificationTimingPolicy.forActivity(
            snapshot(ActivitySessionPhase.ARMED, startedAtWallMs = 1_000L),
            nowWallMs = 9_000L,
        )

        assertEquals(9_000L, timing.whenWallMs)
        assertFalse(timing.showWhen)
        assertFalse(timing.usesChronometer)
    }

    @Test
    fun activeChronometerUsesMonotonicElapsedDurationAsItsWallClockBase() {
        val timing = ActivityNotificationTimingPolicy.forActivity(
            snapshot(
                ActivitySessionPhase.ACTIVE,
                startedAtWallMs = 1_000L,
                elapsedMs = 6_500L,
            ),
            nowWallMs = 9_000L,
        )

        assertEquals(2_500L, timing.whenWallMs)
        assertTrue(timing.showWhen)
        assertTrue(timing.usesChronometer)
    }

    @Test
    fun pausedActivityFreezesThePlatformChronometer() {
        val timing = ActivityNotificationTimingPolicy.forActivity(
            snapshot(
                ActivitySessionPhase.ACTIVE,
                startedAtWallMs = 1_000L,
                elapsedMs = 6_500L,
                paused = true,
            ),
            nowWallMs = 9_000L,
        )

        assertEquals(9_000L, timing.whenWallMs)
        assertFalse(timing.showWhen)
        assertFalse(timing.usesChronometer)
    }

    @Test
    fun workoutChronometerStillUsesTheWorkoutStart() {
        val timing = ActivityNotificationTimingPolicy.forWorkout(sessionStartedAtWallMs = 1_500L)

        assertEquals(1_500L, timing.whenWallMs)
        assertTrue(timing.showWhen)
        assertTrue(timing.usesChronometer)
    }
}
