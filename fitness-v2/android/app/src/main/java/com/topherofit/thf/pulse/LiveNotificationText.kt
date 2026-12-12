package com.topherofit.thf.pulse

import java.util.Locale

data class LiveNotificationContent(val compact: String, val expanded: String)

/** Presentation of measured session values; never substitutes daily totals or invented metrics. */
object LiveNotificationText {
    fun activity(s: ActivitySnapshot, stepsAvailable: Boolean, gpsStatus: String): LiveNotificationContent {
        val distance = String.format(Locale.US, "%.2f km", s.distanceMetres / 1000.0)
        val calories = String.format(Locale.US, "%.0f kcal تقديرية", s.estimatedCaloriesKcal)
        val steps = if (stepsAvailable) "${s.stepDelta} خطوة في الجلسة" else "الخطوات غير متاحة"
        val pace = s.paceMinutesPerKm?.takeIf { it.isFinite() && it > 0 }?.let {
            val seconds = (it.coerceAtMost(99.0) * 60).toInt()
            String.format(Locale.US, "%d:%02d /km", seconds / 60, seconds % 60)
        } ?: "— /km"
        val speed = String.format(Locale.US, "%.1f km/h", s.averageSpeedKph)
        val waitingForMovement = s.phase == ActivitySessionPhase.ARMED
        val phaseLabel = when {
            s.paused -> "النشاط متوقف مؤقتًا"
            waitingForMovement -> "بانتظار حركة مقاسة"
            else -> "النشاط مستمر"
        }
        val pausedDuration = if (s.paused) "المدة ${formatElapsed(s.elapsedMs)}" else null
        val compactMetrics = if (s.mode == ActivityMode.WALK) "$steps · $distance" else "$distance · $calories"
        val compactPrefix = if (s.paused || waitingForMovement) phaseLabel else null
        val compact = listOfNotNull(compactPrefix, compactMetrics, pausedDuration).joinToString(" · ")
        val detail = if (s.mode == ActivityMode.CYCLE) "$distance · $speed" else "$steps\n$distance · $pace"
        val expandedMetrics = "$detail\n$calories\n$gpsStatus"
        val expandedPrefix = if (s.paused || waitingForMovement) "$phaseLabel\n" else ""
        val expandedSuffix = pausedDuration?.let { "\n$it" }.orEmpty()
        val expanded = "$expandedPrefix$expandedMetrics$expandedSuffix"
        return LiveNotificationContent(compact, expanded)
    }

    private fun formatElapsed(elapsedMs: Long): String {
        val totalSeconds = elapsedMs.coerceAtLeast(0L) / 1_000L
        val hours = totalSeconds / 3_600L
        val minutes = (totalSeconds % 3_600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%d:%02d", totalSeconds / 60L, seconds)
        }
    }

    fun workout(steps: Int?, profile: String, stepSensorAvailable: Boolean?): LiveNotificationContent {
        val measurement = when (stepSensorAvailable) {
            true -> "${steps ?: 0} خطوة في الجلسة"
            false -> "الخطوات غير متاحة"
            null -> "خطوات غير مقاسة لهذا التمرين"
        }
        return LiveNotificationContent("$profile · $measurement", "$profile\n$measurement\nقياس الحركة مستمر · افتح التطبيق لتفاصيل التمرين")
    }
}
