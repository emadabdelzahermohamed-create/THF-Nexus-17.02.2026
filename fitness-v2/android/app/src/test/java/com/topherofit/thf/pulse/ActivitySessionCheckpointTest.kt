package com.topherofit.thf.pulse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivitySessionCheckpointTest {
    private fun checkpoint(bootCount: Int? = 7) = ActivitySessionCheckpoint(
        mode = ActivityMode.RUN,
        weightKg = 72.5,
        startedAtWallMs = 1_700_000_000_000L,
        startedAtElapsedMs = 50_000L,
        savedAtElapsedMs = 65_000L,
        distanceMetres = 1_234.5,
        stepBaseline = 4_000f,
        stepDelta = 321,
        lastAccuracyMetres = 4.5f,
        route = listOf(
            ActivityRoutePoint(30.0444, 31.2357, 22.0, 4.5f, 5_000L),
            ActivityRoutePoint(30.0450, 31.2361, null, 5.0f, 10_000L),
        ),
        bootCount = bootCount,
    )

    @Test
    fun checkpointRoundTripsWithoutLosingMeasuredSessionState() {
        val original = checkpoint()
        val decoded = requireNotNull(ActivitySessionCheckpointCodec.decode(ActivitySessionCheckpointCodec.encode(original)))

        assertEquals(original, decoded)
        assertTrue(ActivitySessionCheckpointCodec.canRestore(decoded, nowElapsedMs = 70_000L, currentBootCount = 7))
        assertEquals(55_000L, ActivitySessionCheckpointCodec.adjustedStartedAtElapsedMs(decoded, 70_000L))
    }

    @Test
    fun processDeathAfterSeveralMinutesRestoresOnSameBoot() {
        val decoded = requireNotNull(ActivitySessionCheckpointCodec.decode(ActivitySessionCheckpointCodec.encode(checkpoint())))

        assertTrue(ActivitySessionCheckpointCodec.canRestore(decoded, nowElapsedMs = 500_000L, currentBootCount = 7))
        assertEquals(485_000L, ActivitySessionCheckpointCodec.adjustedStartedAtElapsedMs(decoded, 500_000L))
    }

    @Test
    fun sameBootRecoveryExpiresAfterTwentyFourHours() {
        val decoded = requireNotNull(ActivitySessionCheckpointCodec.decode(ActivitySessionCheckpointCodec.encode(checkpoint())))
        val expiredAt = 65_000L + 24L * 60L * 60L * 1_000L + 1L

        assertFalse(ActivitySessionCheckpointCodec.canRestore(decoded, nowElapsedMs = expiredAt, currentBootCount = 7))
    }

    @Test
    fun changedBootCountRejectsCheckpointEvenWhenElapsedClockIsHigher() {
        val decoded = requireNotNull(ActivitySessionCheckpointCodec.decode(ActivitySessionCheckpointCodec.encode(checkpoint())))

        assertFalse(ActivitySessionCheckpointCodec.canRestore(decoded, nowElapsedMs = 70_000L, currentBootCount = 8))
    }

    @Test
    fun legacyV2CheckpointUsesConservativeRestoreWindow() {
        val legacyV2 = "2|run|72.5|1700000000000|50000|65000|1234.5|4000.0|321|4.5|active|1700000001000|51000\n" +
            "30.0444,31.2357,22.0,4.5,5000;30.0450,31.2361,,5.0,10000"
        val decoded = requireNotNull(ActivitySessionCheckpointCodec.decode(legacyV2))

        assertNull(decoded.bootCount)
        assertTrue(ActivitySessionCheckpointCodec.canRestore(decoded, nowElapsedMs = 70_000L, currentBootCount = 7))
        assertFalse(ActivitySessionCheckpointCodec.canRestore(decoded, nowElapsedMs = 185_001L, currentBootCount = 7))
    }

    @Test
    fun rebootLikeElapsedRealtimeResetFailsClosed() {
        val original = checkpoint()

        assertFalse(ActivitySessionCheckpointCodec.canRestore(original, nowElapsedMs = 40_000L, currentBootCount = 7))
    }

    @Test
    fun impossibleOrCorruptStateIsRejected() {
        assertNull(ActivitySessionCheckpointCodec.decode(""))
        assertNull(ActivitySessionCheckpointCodec.decode("1|run|NaN|1|1|1|0||0|\n"))
        assertNull(ActivitySessionCheckpointCodec.decode("1|run|70|1|1|1|-2||0|\n"))
        assertNull(ActivitySessionCheckpointCodec.decode("1|run|70|1|1|1|0||0|\n95,31,,5,0"))
    }

    @Test
    fun routeCheckpointAcceptsValidMonotonicRouteAfterHeaderNewline() {
        val validHeader = "1|run|70|1|1|3|0||0|\n"
        val decoded = requireNotNull(
            ActivitySessionCheckpointCodec.decode(
                validHeader + "30,31,,5,1;30.1,31.1,,6,2",
            ),
        )

        assertEquals(2, decoded.route.size)
        assertEquals(5f, decoded.route.first().accuracyMetres)
        assertEquals(2L, decoded.route.last().elapsedMs)
    }

    @Test
    fun routeCheckpointRejectsZeroAccuracyAndNonMonotonicElapsedTimes() {
        val validHeader = "1|run|70|1|1|3|0||0|\n"
        assertNull(ActivitySessionCheckpointCodec.decode(validHeader + "30,31,,0,0"))
        assertNull(ActivitySessionCheckpointCodec.decode(validHeader + "30,31,,5,1;30.1,31.1,,5,1"))
        assertNull(ActivitySessionCheckpointCodec.decode(validHeader + "30,31,,5,2;30.1,31.1,,5,1"))
    }

    @Test
    fun forcedLifecycleCheckpointUsesSynchronousCommit() {
        var commitCalls = 0
        var applyCalls = 0

        val persisted = ActivitySessionCheckpointPersistencePolicy.persist(
            forceSynchronously = true,
            commit = { commitCalls += 1; true },
            apply = { applyCalls += 1 },
        )

        assertTrue(persisted)
        assertEquals(1, commitCalls)
        assertEquals(0, applyCalls)
    }

    @Test
    fun periodicCheckpointUsesAsynchronousApply() {
        var commitCalls = 0
        var applyCalls = 0

        val persisted = ActivitySessionCheckpointPersistencePolicy.persist(
            forceSynchronously = false,
            commit = { commitCalls += 1; true },
            apply = { applyCalls += 1 },
        )

        assertTrue(persisted)
        assertEquals(0, commitCalls)
        assertEquals(1, applyCalls)
    }

    @Test
    fun failedSynchronousCheckpointCommitIsNotReportedAsPersisted() {
        var applyCalls = 0

        val persisted = ActivitySessionCheckpointPersistencePolicy.persist(
            forceSynchronously = true,
            commit = { false },
            apply = { applyCalls += 1 },
        )

        assertFalse(persisted)
        assertEquals(0, applyCalls)
    }

    @Test
    fun restoredAnchorUsesOriginalFixTimeInsteadOfDowntimeAdjustedSessionStart() {
        val original = checkpoint()
        val nowElapsedMs = 165_000L
        val anchorElapsedMs = requireNotNull(
            ActivitySessionCheckpointCodec.restorableLastFixElapsedMs(original, paused = false),
        )

        assertEquals(60_000L, anchorElapsedMs)
        assertEquals(150_000L, ActivitySessionCheckpointCodec.adjustedStartedAtElapsedMs(original, nowElapsedMs))
        assertFalse(GpsFixGate.isFreshElapsedTime(anchorElapsedMs, nowElapsedMs))
    }

    @Test
    fun recentRestoredAnchorRemainsFreshWithinTheThirtySecondWindow() {
        val original = checkpoint()
        val anchorElapsedMs = requireNotNull(
            ActivitySessionCheckpointCodec.restorableLastFixElapsedMs(original, paused = false),
        )

        assertTrue(GpsFixGate.isFreshElapsedTime(anchorElapsedMs, nowMs = 70_000L))
    }

    @Test
    fun restoredAnchorMustMeetTheCurrentSportSpecificAccuracyThreshold() {
        fun withAccuracy(mode: ActivityMode, accuracyMetres: Float): ActivitySessionCheckpoint {
            val original = checkpoint().copy(mode = mode)
            return original.copy(
                lastAccuracyMetres = accuracyMetres,
                route = original.route.map { it.copy(accuracyMetres = accuracyMetres) },
            )
        }

        assertTrue(
            ActivitySessionCheckpointCodec.restorableLastFixElapsedMs(
                withAccuracy(ActivityMode.WALK, 25f),
                paused = false,
            ) != null,
        )
        assertNull(
            ActivitySessionCheckpointCodec.restorableLastFixElapsedMs(
                withAccuracy(ActivityMode.WALK, 25.1f),
                paused = false,
            ),
        )
        assertTrue(
            ActivitySessionCheckpointCodec.restorableLastFixElapsedMs(
                withAccuracy(ActivityMode.RUN, 25f),
                paused = false,
            ) != null,
        )
        assertNull(
            ActivitySessionCheckpointCodec.restorableLastFixElapsedMs(
                withAccuracy(ActivityMode.RUN, 25.1f),
                paused = false,
            ),
        )
        assertTrue(
            ActivitySessionCheckpointCodec.restorableLastFixElapsedMs(
                withAccuracy(ActivityMode.CYCLE, 40f),
                paused = false,
            ) != null,
        )
        assertNull(
            ActivitySessionCheckpointCodec.restorableLastFixElapsedMs(
                withAccuracy(ActivityMode.CYCLE, 40.1f),
                paused = false,
            ),
        )
    }

    @Test
    fun pausedOrMissingAccuracyCheckpointCannotSeedALiveAnchor() {
        val original = checkpoint()

        assertNull(ActivitySessionCheckpointCodec.restorableLastFixElapsedMs(original, paused = true))
        assertNull(
            ActivitySessionCheckpointCodec.restorableLastFixElapsedMs(
                original.copy(lastAccuracyMetres = null),
                paused = false,
            ),
        )
    }

    @Test
    fun repeatedRestoreWithoutANewAcceptedFixCannotReviveHistoricalRouteAnchor() {
        val restoredWithoutNewFix = checkpoint().copy(
            startedAtElapsedMs = 150_000L,
            savedAtElapsedMs = 160_000L,
            lastAccuracyMetres = null,
        )

        assertNull(
            ActivitySessionCheckpointCodec.restorableLastFixElapsedMs(
                restoredWithoutNewFix,
                paused = false,
            ),
        )
    }

    @Test
    fun newFixAfterRestoreUsesTheAdjustedSessionStartAsItsNewTimeBase() {
        val afterRestoreAndNewFix = checkpoint().copy(
            startedAtElapsedMs = 150_000L,
            savedAtElapsedMs = 175_000L,
            lastAccuracyMetres = 5f,
            route = listOf(ActivityRoutePoint(30.0460, 31.2370, null, 5f, 20_000L)),
            activatedAtElapsedMs = 150_000L,
        )

        val anchorElapsedMs = requireNotNull(
            ActivitySessionCheckpointCodec.restorableLastFixElapsedMs(afterRestoreAndNewFix, paused = false),
        )
        assertEquals(170_000L, anchorElapsedMs)
        assertTrue(GpsFixGate.isFreshElapsedTime(anchorElapsedMs, nowMs = 175_000L))
    }


    @Test
    fun pausedCheckpointRoundTripsAndExcludesPauseTimeBeforeSaveAndDuringProcessDeath() {
        val pausedCheckpoint = checkpoint().copy(
            savedAtElapsedMs = 75_000L,
            activatedAtElapsedMs = 55_000L,
            pausedAtElapsedMs = 65_000L,
        )
        val decoded = requireNotNull(
            ActivitySessionCheckpointCodec.decode(ActivitySessionCheckpointCodec.encode(pausedCheckpoint)),
        )

        assertEquals(pausedCheckpoint, decoded)
        assertTrue(ActivitySessionCheckpointCodec.canRestore(decoded, nowElapsedMs = 95_000L, currentBootCount = 7))
        assertEquals(80_000L, ActivitySessionCheckpointCodec.adjustedStartedAtElapsedMs(decoded, 95_000L))
        assertEquals(85_000L, ActivitySessionCheckpointCodec.adjustedActivatedAtElapsedMs(decoded, 95_000L))

        // The user remains paused for another five seconds after restore, then resumes.
        val resumedActivationElapsedMs =
            requireNotNull(ActivitySessionCheckpointCodec.adjustedActivatedAtElapsedMs(decoded, 95_000L)) + 5_000L
        assertEquals(10_000L, 100_000L - resumedActivationElapsedMs)
    }

    @Test
    fun activeCheckpointDoesNotAddAnyPausedDuration() {
        val activeCheckpoint = checkpoint().copy(activatedAtElapsedMs = 55_000L)
        assertEquals(80_000L, ActivitySessionCheckpointCodec.adjustedStartedAtElapsedMs(activeCheckpoint, 95_000L))
        assertEquals(85_000L, ActivitySessionCheckpointCodec.adjustedActivatedAtElapsedMs(activeCheckpoint, 95_000L))
    }

    @Test
    fun invalidPauseTimestampIsRejectedAndLegacyV3RemainsReadable() {
        assertNull(
            ActivitySessionCheckpointCodec.decode(
                ActivitySessionCheckpointCodec.encode(checkpoint().copy(pausedAtElapsedMs = 49_999L)),
            ),
        )
        assertNull(
            ActivitySessionCheckpointCodec.decode(
                ActivitySessionCheckpointCodec.encode(checkpoint().copy(pausedAtElapsedMs = 65_001L)),
            ),
        )

        val legacyV3 =
            "3|run|72.5|1700000000000|50000|65000|1234.5|4000.0|321|4.5|active|1700000001000|51000|7\n" +
                "30.0444,31.2357,22.0,4.5,5000;30.0450,31.2361,,5.0,10000"
        val decodedLegacy = requireNotNull(ActivitySessionCheckpointCodec.decode(legacyV3))
        assertNull(decodedLegacy.pausedAtElapsedMs)
        assertEquals(55_000L, ActivitySessionCheckpointCodec.adjustedStartedAtElapsedMs(decodedLegacy, 70_000L))
    }

    @Test
    fun checkpointPauseMarkerCannotSeedALiveGpsAnchorEvenIfCallerFlagIsStale() {
        val pausedCheckpoint = checkpoint().copy(pausedAtElapsedMs = 64_000L)
        assertNull(ActivitySessionCheckpointCodec.restorableLastFixElapsedMs(pausedCheckpoint, paused = false))
    }

}