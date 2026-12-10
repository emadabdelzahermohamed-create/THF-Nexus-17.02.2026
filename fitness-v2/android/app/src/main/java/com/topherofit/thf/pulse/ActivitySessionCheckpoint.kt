package com.topherofit.thf.pulse

data class ActivitySessionCheckpoint(
    val mode: ActivityMode,
    val weightKg: Double,
    val startedAtWallMs: Long,
    val startedAtElapsedMs: Long,
    val savedAtElapsedMs: Long,
    val distanceMetres: Double,
    val stepBaseline: Float?,
    val stepDelta: Int,
    val lastAccuracyMetres: Float?,
    val route: List<ActivityRoutePoint>,
    val phase: ActivitySessionPhase = ActivitySessionPhase.ACTIVE,
    val activatedAtWallMs: Long? = startedAtWallMs,
    val activatedAtElapsedMs: Long? = startedAtElapsedMs,
    val bootCount: Int? = null,
    /** Monotonic start of the current pause, when the checkpoint was saved paused. */
    val pausedAtElapsedMs: Long? = null,
)

/**
 * Chooses durable writes for lifecycle-critical activity checkpoint transitions.
 *
 * Periodic sensor/location updates may use SharedPreferences.apply(); forced lifecycle
 * transitions and checkpoint deletion must complete synchronously before the service returns.
 */
object ActivitySessionCheckpointPersistencePolicy {
    fun persist(
        forceSynchronously: Boolean,
        commit: () -> Boolean,
        apply: () -> Unit,
    ): Boolean {
        if (forceSynchronously) return commit()
        apply()
        return true
    }
}

/**
 * Compact, dependency-free codec for an in-flight activity session.
 * V2 persists ARMED/ACTIVE truth state, V3 adds boot identity, and V4 records the current
 * pause origin so a later forced checkpoint cannot count already-paused time as active. V1–V3
 * remain readable for in-place upgrades; legacy paused checkpoints retain their prior timing limits.
 */
object ActivitySessionCheckpointCodec {
    private const val VERSION_V1 = "1"
    private const val VERSION_V2 = "2"
    private const val VERSION_V3 = "3"
    private const val VERSION_V4 = "4"
    private const val V1_HEADER_FIELDS = 10
    private const val V2_HEADER_FIELDS = 13
    private const val V3_HEADER_FIELDS = 14
    private const val V4_HEADER_FIELDS = 15
    private const val MAX_ROUTE_POINTS = 1200
    private const val MAX_RESTORE_GAP_MS = 24L * 60L * 60L * 1_000L
    private const val LEGACY_MAX_RESTORE_GAP_MS = 120_000L

    fun encode(checkpoint: ActivitySessionCheckpoint): String {
        val header = listOf(
            VERSION_V4,
            checkpoint.mode.wireName,
            checkpoint.weightKg.toString(),
            checkpoint.startedAtWallMs.toString(),
            checkpoint.startedAtElapsedMs.toString(),
            checkpoint.savedAtElapsedMs.toString(),
            checkpoint.distanceMetres.toString(),
            checkpoint.stepBaseline?.toString().orEmpty(),
            checkpoint.stepDelta.toString(),
            checkpoint.lastAccuracyMetres?.toString().orEmpty(),
            checkpoint.phase.wireName,
            checkpoint.activatedAtWallMs?.toString().orEmpty(),
            checkpoint.activatedAtElapsedMs?.toString().orEmpty(),
            checkpoint.bootCount?.toString().orEmpty(),
            checkpoint.pausedAtElapsedMs?.toString().orEmpty(),
        ).joinToString("|")
        val encodedRoute = checkpoint.route.takeLast(MAX_ROUTE_POINTS).joinToString(";") { point ->
            listOf(
                point.latitude.toString(),
                point.longitude.toString(),
                point.altitudeMetres?.toString().orEmpty(),
                point.accuracyMetres.toString(),
                point.elapsedMs.toString(),
            ).joinToString(",")
        }
        return "$header\n$encodedRoute"
    }

    fun decode(raw: String?): ActivitySessionCheckpoint? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val sections = raw.split('\n', limit = 2)
            val fields = sections[0].split('|')
            val version = fields.firstOrNull() ?: return null
            if (version == VERSION_V1 && fields.size != V1_HEADER_FIELDS) return null
            if (version == VERSION_V2 && fields.size != V2_HEADER_FIELDS) return null
            if (version == VERSION_V3 && fields.size != V3_HEADER_FIELDS) return null
            if (version == VERSION_V4 && fields.size != V4_HEADER_FIELDS) return null
            if (version != VERSION_V1 && version != VERSION_V2 && version != VERSION_V3 && version != VERSION_V4) return null

            val mode = ActivityMode.fromWire(fields[1]) ?: return null
            val weightKg = fields[2].toDouble()
            val startedAtWallMs = fields[3].toLong()
            val startedAtElapsedMs = fields[4].toLong()
            val savedAtElapsedMs = fields[5].toLong()
            val distanceMetres = fields[6].toDouble()
            val stepBaseline = fields[7].takeIf { it.isNotEmpty() }?.toFloat()
            val stepDelta = fields[8].toInt()
            val lastAccuracyMetres = fields[9].takeIf { it.isNotEmpty() }?.toFloat()
            val phase = if (version == VERSION_V1) {
                ActivitySessionPhase.ACTIVE
            } else {
                ActivitySessionPhase.entries.firstOrNull { it.wireName == fields[10] } ?: return null
            }
            val activatedAtWallMs = if (version == VERSION_V1) startedAtWallMs else fields[11].takeIf { it.isNotEmpty() }?.toLong()
            val activatedAtElapsedMs = if (version == VERSION_V1) startedAtElapsedMs else fields[12].takeIf { it.isNotEmpty() }?.toLong()
            val bootCount = if (version == VERSION_V3 || version == VERSION_V4) fields[13].takeIf { it.isNotEmpty() }?.toInt() else null
            val pausedAtElapsedMs = if (version == VERSION_V4) fields[14].takeIf { it.isNotEmpty() }?.toLong() else null

            if (!weightKg.isFinite() || weightKg !in 30.0..250.0) return null
            if (startedAtWallMs <= 0L || startedAtElapsedMs <= 0L || savedAtElapsedMs < startedAtElapsedMs) return null
            if (!distanceMetres.isFinite() || distanceMetres < 0.0) return null
            if (stepBaseline != null && (!stepBaseline.isFinite() || stepBaseline < 0f)) return null
            if (stepDelta < 0) return null
            if (lastAccuracyMetres != null && (!lastAccuracyMetres.isFinite() || lastAccuracyMetres < 0f)) return null
            if (bootCount != null && bootCount < 0) return null
            if (pausedAtElapsedMs != null &&
                (pausedAtElapsedMs < startedAtElapsedMs || pausedAtElapsedMs > savedAtElapsedMs)
            ) return null
            if (phase == ActivitySessionPhase.ARMED && (activatedAtWallMs != null || activatedAtElapsedMs != null)) return null
            if (phase == ActivitySessionPhase.ACTIVE) {
                if (activatedAtWallMs == null || activatedAtElapsedMs == null) return null
                if (activatedAtWallMs <= 0L || activatedAtElapsedMs < startedAtElapsedMs || activatedAtElapsedMs > savedAtElapsedMs) return null
            }

            val route = decodeRoute(sections.getOrNull(1)) ?: return null
            ActivitySessionCheckpoint(
                mode = mode,
                weightKg = weightKg,
                startedAtWallMs = startedAtWallMs,
                startedAtElapsedMs = startedAtElapsedMs,
                savedAtElapsedMs = savedAtElapsedMs,
                distanceMetres = distanceMetres,
                stepBaseline = stepBaseline,
                stepDelta = stepDelta,
                lastAccuracyMetres = lastAccuracyMetres,
                route = route,
                phase = phase,
                activatedAtWallMs = activatedAtWallMs,
                activatedAtElapsedMs = activatedAtElapsedMs,
                bootCount = bootCount,
                pausedAtElapsedMs = pausedAtElapsedMs,
            )
        }.getOrNull()
    }

    private fun decodeRoute(encoded: String?): List<ActivityRoutePoint>? {
        if (encoded.isNullOrBlank()) return emptyList()
        val rows = encoded.split(';')
        if (rows.size > MAX_ROUTE_POINTS) return null
        var previousRouteElapsedMs: Long? = null
        return rows.map { row ->
            val values = row.split(',')
            if (values.size != 5) return null
            val latitude = values[0].toDoubleOrNull() ?: return null
            val longitude = values[1].toDoubleOrNull() ?: return null
            val altitude = values[2].takeIf { it.isNotEmpty() }?.toDoubleOrNull()
            val accuracy = values[3].toFloatOrNull() ?: return null
            val elapsedMs = values[4].toLongOrNull() ?: return null
            if (!latitude.isFinite() || latitude !in -90.0..90.0) return null
            if (!longitude.isFinite() || longitude !in -180.0..180.0) return null
            if (values[2].isNotEmpty() && altitude == null) return null
            if (altitude != null && !altitude.isFinite()) return null
            if (!accuracy.isFinite() || accuracy <= 0f || elapsedMs < 0L) return null
            val previousElapsedMs = previousRouteElapsedMs
            if (previousElapsedMs != null && elapsedMs <= previousElapsedMs) return null
            previousRouteElapsedMs = elapsedMs
            ActivityRoutePoint(latitude, longitude, altitude, accuracy, elapsedMs)
        }
    }

    fun canRestore(
        checkpoint: ActivitySessionCheckpoint,
        nowElapsedMs: Long,
        currentBootCount: Int? = null,
    ): Boolean {
        if (nowElapsedMs <= 0L || nowElapsedMs < checkpoint.savedAtElapsedMs) return false
        checkpoint.pausedAtElapsedMs?.let {
            if (it < checkpoint.startedAtElapsedMs || it > checkpoint.savedAtElapsedMs) return false
        }
        val restoreGapMs = nowElapsedMs - checkpoint.savedAtElapsedMs
        val bootIdentityAvailable = checkpoint.bootCount != null && currentBootCount != null
        if (bootIdentityAvailable && checkpoint.bootCount != currentBootCount) return false
        val maxRestoreGapMs = if (bootIdentityAvailable) MAX_RESTORE_GAP_MS else LEGACY_MAX_RESTORE_GAP_MS
        if (restoreGapMs > maxRestoreGapMs) return false
        val lastRouteElapsed = checkpoint.route.lastOrNull()?.elapsedMs ?: 0L
        return lastRouteElapsed <= checkpoint.savedAtElapsedMs - checkpoint.startedAtElapsedMs
    }

    /**
     * Returns the persisted route fix's original monotonic timestamp.
     *
     * Route elapsedMs values are offsets from the checkpoint's saved session-start base.
     * Do not add the post-process-death adjusted start: doing so moves an old fix forward
     * by the entire downtime and can make a stale location look freshly observed.
     */
    fun restorableLastFixElapsedMs(
        checkpoint: ActivitySessionCheckpoint,
        paused: Boolean,
    ): Long? {
        if (paused || checkpoint.pausedAtElapsedMs != null || checkpoint.phase != ActivitySessionPhase.ACTIVE) return null
        val maxAcceptedAccuracyMetres = GpsFixGate.maxAcceptedAccuracyMetres(checkpoint.mode).toFloat()
        if (checkpoint.lastAccuracyMetres?.let {
                it.isFinite() && it > 0f && it <= maxAcceptedAccuracyMetres
            } != true
        ) return null
        val point = checkpoint.route.lastOrNull() ?: return null
        if (!point.accuracyMetres.isFinite() || point.accuracyMetres <= 0f ||
            point.accuracyMetres > maxAcceptedAccuracyMetres
        ) return null
        val maxRouteElapsedMs = checkpoint.savedAtElapsedMs - checkpoint.startedAtElapsedMs
        if (maxRouteElapsedMs < 0L || point.elapsedMs !in 0L..maxRouteElapsedMs) return null
        return runCatching { Math.addExact(checkpoint.startedAtElapsedMs, point.elapsedMs) }.getOrNull()
    }

    /** Time already spent paused before the most recent checkpoint write. */
    private fun pausedDurationAtSaveMs(checkpoint: ActivitySessionCheckpoint): Long =
        checkpoint.pausedAtElapsedMs?.let {
            (checkpoint.savedAtElapsedMs - it).coerceAtLeast(0L)
        } ?: 0L

    fun adjustedStartedAtElapsedMs(checkpoint: ActivitySessionCheckpoint, nowElapsedMs: Long): Long {
        val interruptedMs = (nowElapsedMs - checkpoint.savedAtElapsedMs).coerceAtLeast(0L)
        return checkpoint.startedAtElapsedMs + pausedDurationAtSaveMs(checkpoint) + interruptedMs
    }

    fun adjustedActivatedAtElapsedMs(checkpoint: ActivitySessionCheckpoint, nowElapsedMs: Long): Long? {
        val activated = checkpoint.activatedAtElapsedMs ?: return null
        val interruptedMs = (nowElapsedMs - checkpoint.savedAtElapsedMs).coerceAtLeast(0L)
        return activated + pausedDurationAtSaveMs(checkpoint) + interruptedMs
    }
}