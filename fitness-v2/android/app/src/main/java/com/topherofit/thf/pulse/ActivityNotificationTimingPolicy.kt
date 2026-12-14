package com.topherofit.thf.pulse

data class ActivityNotificationTiming(
    val whenWallMs: Long,
    val showWhen: Boolean,
    val usesChronometer: Boolean,
)

/**
 * Keeps the system notification clock aligned with measured active time.
 * The snapshot's monotonic elapsed duration is authoritative after pause/resume;
 * the original wall-clock activation timestamp is not, because it includes pauses.
 */
object ActivityNotificationTimingPolicy {
    fun forActivity(snapshot: ActivitySnapshot, nowWallMs: Long): ActivityNotificationTiming {
        val activatedAt = snapshot.startedAtWallMs
        if (snapshot.phase != ActivitySessionPhase.ACTIVE || activatedAt <= 0L) {
            return ActivityNotificationTiming(
                whenWallMs = nowWallMs.coerceAtLeast(0L),
                showWhen = false,
                usesChronometer = false,
            )
        }
        if (snapshot.paused) {
            // A platform chronometer keeps ticking while the notification is paused.
            // Freeze it and let the notification text show the captured elapsed duration.
            return ActivityNotificationTiming(
                whenWallMs = nowWallMs.coerceAtLeast(0L),
                showWhen = false,
                usesChronometer = false,
            )
        }
        val effectiveStartWallMs = (nowWallMs - snapshot.elapsedMs.coerceAtLeast(0L)).coerceAtLeast(0L)
        return ActivityNotificationTiming(
            whenWallMs = effectiveStartWallMs,
            showWhen = true,
            usesChronometer = true,
        )
    }

    fun forWorkout(sessionStartedAtWallMs: Long): ActivityNotificationTiming {
        val start = sessionStartedAtWallMs.takeIf { it > 0L } ?: 0L
        return ActivityNotificationTiming(
            whenWallMs = start,
            showWhen = start > 0L,
            usesChronometer = start > 0L,
        )
    }
}
