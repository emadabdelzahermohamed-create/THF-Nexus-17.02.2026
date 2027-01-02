package com.topherofit.thf.pulse

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.location.Granularity
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max

private fun finishedActivityPayload(snapshot: ActivitySnapshot): String {
    val activityId = ActivityFinishHandoffPolicy.activityId(snapshot.startedAtWallMs)
        ?: throw IllegalArgumentException("Finished activity is missing its stable start identity")
    val route = JSONArray()
    snapshot.route.forEach { point ->
        route.put(
            JSONObject()
                .put("lat", point.latitude)
                .put("lng", point.longitude)
                .put("altitudeMetres", point.altitudeMetres)
                .put("accuracyMetres", point.accuracyMetres)
                .put("elapsedMs", point.elapsedMs),
        )
    }
    return JSONObject()
        .put("activityId", activityId)
        .put("active", false)
        .put("paused", false)
        .put("phase", snapshot.phase.wireName)
        .put("mode", snapshot.mode?.wireName ?: "")
        .put("startedAtWallMs", snapshot.startedAtWallMs)
        .put("elapsedMs", snapshot.elapsedMs)
        .put("distanceMetres", snapshot.distanceMetres)
        .put("steps", snapshot.stepDelta)
        .put("currentSpeedKph", 0.0)
        .put("averageSpeedKph", snapshot.averageSpeedKph)
        .put("paceMinutesPerKm", snapshot.paceMinutesPerKm)
        .put("estimatedCaloriesKcal", snapshot.estimatedCaloriesKcal)
        .put("gpsPointCount", snapshot.gpsPointCount)
        .put("lastAccuracyMetres", snapshot.lastAccuracyMetres)
        .put("observedAccuracyMetres", snapshot.observedAccuracyMetres)
        .put("gpsFixState", snapshot.gpsFixState)
        .put("route", route)
        .toString()
}

private fun pendingFinishedActivityId(payload: String): String? = runCatching {
    val snapshot = JSONObject(payload)
    snapshot.optString("activityId").takeIf { it.isNotBlank() }
        ?: ActivityFinishHandoffPolicy.activityId(snapshot.optLong("startedAtWallMs"))
}.getOrNull()

/**
 * Owns any live tracking session so collection is independent from MainActivity/WebView lifecycle.
 * A foreground notification is deliberately required: if the UI goes to the background, the user
 * can still see that GPS/motion collection is active and can stop it from the notification.
 */
class ActivityTrackingService : Service(), SensorEventListener {
    companion object {
        const val ACTION_START_ACTIVITY = "com.topherofit.thf.pulse.START_ACTIVITY"
        const val ACTION_START_WORKOUT = "com.topherofit.thf.pulse.START_WORKOUT"
        const val ACTION_STOP_TRACKING = "com.topherofit.thf.pulse.STOP_TRACKING"
        const val ACTION_RESTORE_ACTIVITY = "com.topherofit.thf.pulse.RESTORE_ACTIVITY"
        private const val PENDING_FINISHED_ACTIVITY_KEY = "pending_finished_activity_json"
        private const val PENDING_FINISHED_ACTIVITY_ACK_KEY = "pending_finished_activity_ack_id"
        private const val WEB_PREFS_NAME = "thf_fitness_v2_local"
        private const val WEB_FINISHED_ACTIVITY_ACK_KEY = "web_activityFinishAck"
        const val ACTION_PAUSE_TRACKING = "com.topherofit.thf.pulse.PAUSE_TRACKING"
        const val ACTION_RESUME_TRACKING = "com.topherofit.thf.pulse.RESUME_TRACKING"
        const val EXTRA_MODE = "mode"
        const val EXTRA_WEIGHT_KG = "weight_kg"
        const val EXTRA_SESSION_ID = "session_id"
        const val EXTRA_SENSOR_PROFILE = "sensor_profile"

        private const val TAG = "ActivityTrackingService"
        private const val CHANNEL_ID = "thf_live_tracking"
        private const val NOTIFICATION_ID = 51009
        private const val MAX_ROUTE_POINTS = 1200
        private const val ACTIVITY_CHECKPOINT_PREFS = "thf_activity_tracking"
        private const val ACTIVITY_CHECKPOINT_KEY = "active_activity_checkpoint"
        private const val ACTIVITY_CHECKPOINT_INTERVAL_MS = 10_000L
        private const val LOCATION_FALLBACK_POLL_MS = 4_000L

        @Volatile private var instance: ActivityTrackingService? = null
        @Volatile private var lastActivitySnapshot = ActivitySnapshot(
            active = false,
            phase = ActivitySessionPhase.ARMED,
            mode = null,
            startedAtWallMs = 0L,
            elapsedMs = 0L,
            distanceMetres = 0.0,
            stepDelta = 0,
            currentSpeedKph = 0.0,
            averageSpeedKph = 0.0,
            paceMinutesPerKm = null,
            estimatedCaloriesKcal = 0.0,
            gpsPointCount = 0,
            lastAccuracyMetres = null,
            route = emptyList(),
        )
        @Volatile private var lastWorkoutEvidence: MotionEvidence? = null

        fun hasActiveTracking(): Boolean = instance?.hasLiveSession() == true

        fun restorePersistedActivityIfAvailable(context: Context): Boolean {
            if (instance?.hasLiveSession() == true) return true
            val prefs = context.getSharedPreferences(ACTIVITY_CHECKPOINT_PREFS, Context.MODE_PRIVATE)
            val raw = prefs.getString(ACTIVITY_CHECKPOINT_KEY, null)
            if (raw.isNullOrBlank()) return false
            val checkpoint = ActivitySessionCheckpointCodec.decode(raw)
            val nowElapsed = SystemClock.elapsedRealtime()
            val bootCount = readBootCount(context)
            if (checkpoint == null || !ActivitySessionCheckpointCodec.canRestore(checkpoint, nowElapsed, bootCount)) {
                val editor = prefs.edit().remove(ACTIVITY_CHECKPOINT_KEY).remove("activity_paused")
                if (!ActivitySessionCheckpointPersistencePolicy.persist(
                        forceSynchronously = true,
                        commit = editor::commit,
                        apply = editor::apply,
                    )
                ) {
                    android.util.Log.e(TAG, "Failed to synchronously clear an invalid activity checkpoint")
                }
                lastActivitySnapshot = lastActivitySnapshot.copy(active = false, currentSpeedKph = 0.0)
                return false
            }

            val paused = prefs.getBoolean("activity_paused", false) || checkpoint.pausedAtElapsedMs != null
            val pendingSnapshot = ActivitySnapshotPolicy.build(
                sessionActive = true,
                phase = checkpoint.phase,
                mode = checkpoint.mode,
                armedStartedAtWallMs = checkpoint.startedAtWallMs,
                activatedAtWallMs = checkpoint.activatedAtWallMs,
                activatedAtElapsedMs = ActivitySessionCheckpointCodec.adjustedActivatedAtElapsedMs(checkpoint, nowElapsed),
                nowElapsedMs = nowElapsed,
                measuredDistanceMetres = checkpoint.distanceMetres,
                measuredStepDelta = checkpoint.stepDelta,
                currentSpeedKph = 0.0,
                weightKg = checkpoint.weightKg,
                acceptedRoute = if (checkpoint.phase == ActivitySessionPhase.ACTIVE) checkpoint.route else emptyList(),
                lastAccuracyMetres = checkpoint.lastAccuracyMetres,
            ).copy(
                paused = paused,
                currentSpeedKph = 0.0,
                gpsFixState = if (paused) "paused" else "acquiring",
                lastAccuracyMetres = null,
                observedAccuracyMetres = null,
            )

            val intent = Intent(context, ActivityTrackingService::class.java).setAction(ACTION_RESTORE_ACTIVITY)
            return ActivityRestoreDispatch.attempt(
                start = { startForegroundCompat(context, intent) },
                onAccepted = { lastActivitySnapshot = pendingSnapshot },
                onRejected = { lastActivitySnapshot = lastActivitySnapshot.copy(active = false, currentSpeedKph = 0.0) },
                isRecoverableFailure = { failure ->
                    ActivityForegroundServiceStartFailurePolicy.isRecoverable(
                        errorClassName = failure.javaClass.name,
                        apiLevel = Build.VERSION.SDK_INT,
                    )
                },
            )
        }

        private fun readBootCount(context: Context): Int? = runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT)
        }.getOrNull()?.takeIf { it >= 0 }

        fun activitySnapshot(): ActivitySnapshot = instance?.buildActivitySnapshot(active = true) ?: lastActivitySnapshot
        fun workoutSnapshot(): MotionEvidence? = instance?.workoutEngine?.snapshot() ?: lastWorkoutEvidence

        fun startActivity(context: Context, mode: ActivityMode, weightKg: Double) {
            val intent = Intent(context, ActivityTrackingService::class.java)
                .setAction(ACTION_START_ACTIVITY)
                .putExtra(EXTRA_MODE, mode.wireName)
                .putExtra(EXTRA_WEIGHT_KG, weightKg)
            startForegroundCompat(context, intent)
        }

        fun startWorkout(context: Context, sessionId: String, profile: MotionSensorProfile) {
            val intent = Intent(context, ActivityTrackingService::class.java)
                .setAction(ACTION_START_WORKOUT)
                .putExtra(EXTRA_SESSION_ID, sessionId)
                .putExtra(EXTRA_SENSOR_PROFILE, profile.wireName)
            startForegroundCompat(context, intent)
        }

        fun pauseActivity() { instance?.pauseActivityInternal() }

        fun resumeActivity() { instance?.resumeActivityInternal() }

        /**
         * Returns an unacknowledged finished snapshot without consuming it. The WebView first
         * persists the activity, then writes the matching ID through the existing setPref bridge.
         * Promote that bridge marker to this store with a synchronous commit before removing the
         * pending snapshot. If the process dies between the two commits, the durable marker lets
         * the next read finish the removal without losing the already-persisted WebView record.
         */
        fun takePendingFinishedActivitySnapshot(context: Context): String {
            val prefs = context.getSharedPreferences(ACTIVITY_CHECKPOINT_PREFS, Context.MODE_PRIVATE)
            val pending = prefs.getString(PENDING_FINISHED_ACTIVITY_KEY, "") ?: ""
            val webPreferences = context.getSharedPreferences(WEB_PREFS_NAME, Context.MODE_PRIVATE)
            if (pending.isBlank()) {
                prefs.edit().remove(PENDING_FINISHED_ACTIVITY_ACK_KEY).commit()
                webPreferences.edit().remove(WEB_FINISHED_ACTIVITY_ACK_KEY).commit()
                return ""
            }

            val pendingId = pendingFinishedActivityId(pending) ?: return pending
            val durableAcknowledgementId = prefs.getString(PENDING_FINISHED_ACTIVITY_ACK_KEY, null)
            if (ActivityFinishHandoffPolicy.hasMatchingAcknowledgement(pendingId, durableAcknowledgementId)) {
                val removed = prefs.edit()
                    .remove(PENDING_FINISHED_ACTIVITY_KEY)
                    .remove(PENDING_FINISHED_ACTIVITY_ACK_KEY)
                    .commit()
                if (!removed) {
                    prefs.edit()
                        .putString(PENDING_FINISHED_ACTIVITY_KEY, pending)
                        .putString(PENDING_FINISHED_ACTIVITY_ACK_KEY, pendingId)
                        .apply()
                    android.util.Log.e(TAG, "Failed to remove an acknowledged finished activity snapshot")
                    return pending
                }
                webPreferences.edit().remove(WEB_FINISHED_ACTIVITY_ACK_KEY).commit()
                return ""
            }

            val webAcknowledgementId = webPreferences.getString(WEB_FINISHED_ACTIVITY_ACK_KEY, null)
            if (ActivityFinishHandoffPolicy.hasMatchingAcknowledgement(pendingId, webAcknowledgementId)) {
                val prepared = prefs.edit().putString(PENDING_FINISHED_ACTIVITY_ACK_KEY, pendingId).commit()
                if (!prepared) {
                    android.util.Log.e(TAG, "Failed to durably prepare finished activity acknowledgement")
                    return pending
                }
                val removed = prefs.edit()
                    .remove(PENDING_FINISHED_ACTIVITY_KEY)
                    .remove(PENDING_FINISHED_ACTIVITY_ACK_KEY)
                    .commit()
                if (!removed) {
                    prefs.edit()
                        .putString(PENDING_FINISHED_ACTIVITY_KEY, pending)
                        .putString(PENDING_FINISHED_ACTIVITY_ACK_KEY, pendingId)
                        .apply()
                    android.util.Log.e(TAG, "Finished activity acknowledgement removal will be retried")
                    return pending
                }
                webPreferences.edit().remove(WEB_FINISHED_ACTIVITY_ACK_KEY).commit()
                return ""
            }
            return pending
        }

        fun finishActivity(): ActivitySnapshot {
            val service = instance ?: return lastActivitySnapshot
            return service.finishActivityInternal()
        }

        fun finishWorkout(): MotionEvidence? {
            val service = instance ?: return lastWorkoutEvidence
            return service.finishWorkoutInternal()
        }

        private fun startForegroundCompat(context: Context, intent: Intent) {
            if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(intent) else context.startService(intent)
        }
    }

    private lateinit var notificationManager: NotificationManager
    private lateinit var locationManager: LocationManager
    private lateinit var fusedLocationClient: com.google.android.gms.location.FusedLocationProviderClient
    private lateinit var sensorManager: SensorManager
    private var stepCounter: Sensor? = null

    private var activityMode: ActivityMode? = null
    private var activityWeightKg = 70.0
    private var activityStartedAtWallMs = 0L
    private var activityStartedAtElapsedMs = 0L
    private var activityPhase = ActivitySessionPhase.ARMED
    private var activityPaused = false
    private var activityPauseStartedElapsedMs = 0L
    private var activityActivatedAtWallMs: Long? = null
    private var activityActivatedAtElapsedMs: Long? = null
    private var activityDistanceMetres = 0.0
    private var activityStepBaseline: Float? = null
    private var activityStepDelta = 0
    private var activityStepEvidenceBaseline = 0
    private var activityStepEvidenceStartedElapsedMs = 0L
    private var currentSpeedKph = 0.0
    private var lastLocation: Location? = null
    private val gpsDistanceAccumulator = GpsDistanceAccumulator()
    private var lastObservedLocation: Location? = null
    private var lastAccuracyMetres: Float? = null
    private var lastObservedAccuracyMetres: Float? = null
    private val route = mutableListOf<ActivityRoutePoint>()
    private var sessionStartedAtWallMs = 0L
    private var lastActivityCheckpointWriteElapsedMs = 0L
    private val notificationHandler = Handler(Looper.getMainLooper())
    private val locationFallbackHandler = Handler(Looper.getMainLooper())
    private var locationRequestStartedElapsedMs = 0L
    private var legacyLocationProvidersRegistered = false
    private var legacyLocationListener: LocationListener? = null
    private var legacyLocationRegistrationGeneration = 0L
    private var legacyLocationProvider: ActivityLocationFallbackPolicy.LegacyProvider? = null
    private var legacyProviderAttemptStartedElapsedMs = 0L
    private var legacyProviderRegistrationFailureCount = 0
    private var legacyProviderNextAttemptElapsedMs = 0L
    private var locationPermissionBlocked = false
    private var foregroundStarted = false
    private val locationFallbackWatchdog = object : Runnable {
        override fun run() {
            val mode = activityMode ?: return
            if (activityPaused) return
            val nowElapsed = SystemClock.elapsedRealtime()
            val lastAcceptedElapsed = lastLocation?.elapsedRealtimeNanos?.div(1_000_000L)
            val finePermissionGranted =
                checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val coarsePermissionGranted =
                checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val networkProviderEnabled = if (legacyLocationProvider == ActivityLocationFallbackPolicy.LegacyProvider.GPS) {
                runCatching { locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
            } else {
                false
            }
            val hasLocationPermission = finePermissionGranted || coarsePermissionGranted
            val hasLiveLocationState = lastLocation != null || lastObservedLocation != null ||
                lastAccuracyMetres != null || lastObservedAccuracyMetres != null
            val shouldSuspendLocationSources = ActivityLocationFallbackPolicy.shouldSuspendLocationSources(
                hasLocationPermission = hasLocationPermission,
                fusedCallbackRegistered = fusedLocationCallback != null,
                legacyProviderRegistered = legacyLocationProvidersRegistered ||
                    legacyLocationListener != null || legacyLocationProvider != null,
                hasLiveLocationState = hasLiveLocationState,
            )
            if (!hasLocationPermission) {
                locationPermissionBlocked = true
                if (shouldSuspendLocationSources) {
                    // Revoking the final location grant must stop both FLP and framework callbacks.
                    registerLegacyLocationProviders(mode)
                }
            } else if (ActivityLocationFallbackPolicy.shouldResumeLocationSources(
                    permissionWasBlocked = locationPermissionBlocked,
                    hasLocationPermission = hasLocationPermission,
                    sessionModeMatches = activityMode == mode,
                    paused = activityPaused,
                )
            ) {
                locationPermissionBlocked = false
                // Re-register FLP after a permission grant; a callback removed on revocation
                // cannot be assumed to resume automatically.
                registerActivitySources(mode)
                return
            } else {
                val legacyProviderPermissionInvalid = legacyLocationProvider != null &&
                    !ActivityLocationFallbackPolicy.isLegacyProviderAuthorized(
                        provider = legacyLocationProvider,
                        finePermissionGranted = finePermissionGranted,
                        coarsePermissionGranted = coarsePermissionGranted,
                    )
                val permissionOrSignalFallback = ActivityLocationFallbackPolicy.shouldFallbackFromGpsToNetwork(
                    currentProvider = legacyLocationProvider,
                    finePermissionGranted = finePermissionGranted,
                    coarsePermissionGranted = coarsePermissionGranted,
                    networkProviderEnabled = networkProviderEnabled,
                    gpsRegistrationSucceeded = legacyLocationProvidersRegistered,
                    providerAttemptStartedElapsedMs = legacyProviderAttemptStartedElapsedMs,
                    lastAcceptedElapsedMs = lastAcceptedElapsed,
                    nowElapsedMs = nowElapsed,
                )
                val shouldRegisterFallback = hasLocationPermission &&
                    ActivityLocationFallbackPolicy.shouldRegisterLegacyProviders(
                        requestStartedElapsedMs = locationRequestStartedElapsedMs,
                        lastAcceptedElapsedMs = lastAcceptedElapsed,
                        nowElapsedMs = nowElapsed,
                    )
                if (legacyProviderPermissionInvalid || permissionOrSignalFallback || shouldRegisterFallback) {
                    registerLegacyLocationProviders(mode)
                }
            }
            if (activityMode == mode && !activityPaused) {
                locationFallbackHandler.postDelayed(this, LOCATION_FALLBACK_POLL_MS)
            }
        }
    }
    // Each async FLP request owns a unique callback and generation. A late completion
    // must never resurrect location updates after Pause, Stop, or a replacement session.
    private var locationRequestGeneration = 0L
    private var fusedLocationCallback: LocationCallback? = null
    private val notificationTicker = object : Runnable {
        override fun run() {
            if (!hasLiveSession()) return
            notificationManager.notify(NOTIFICATION_ID, buildNotification())
            notificationHandler.postDelayed(this, 5_000L)
        }
    }

    private fun startNotificationUpdates() {
        notificationHandler.removeCallbacks(notificationTicker)
        notificationHandler.postDelayed(notificationTicker, 5_000L)
    }

    internal var workoutEngine: MotionSessionEngine? = null
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        notificationManager = getSystemService(NotificationManager::class.java)
        locationManager = getSystemService(LocationManager::class.java)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        sensorManager = getSystemService(SensorManager::class.java)
        stepCounter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null) {
            if (restorePersistedActivity()) return START_STICKY
            stopSelf(startId)
            return START_NOT_STICKY
        }
        val action = intent.action
        val checkpointAvailable = getSharedPreferences(ACTIVITY_CHECKPOINT_PREFS, MODE_PRIVATE)
            .getString(ACTIVITY_CHECKPOINT_KEY, null)
            ?.isNotBlank() == true
        if (!ActivityNotificationActionRestorePolicy.shouldDispatchAfterCheckpointRestore(
                action = action,
                activityAlreadyRestored = activityMode != null,
                checkpointAvailable = checkpointAvailable,
                restoreCheckpoint = ::restorePersistedActivity,
            )
        ) {
            // A notification control must never act on an empty service after process death.
            // restorePersistedActivity retains a valid checkpoint if foreground promotion is denied.
            stopSelf(startId)
            return START_NOT_STICKY
        }
        when (action) {
            ACTION_START_ACTIVITY -> {
                when (
                    ActivityStartCheckpointPolicy.resolve(
                        activityAlreadyRestored = activityMode != null,
                        checkpointAvailable = checkpointAvailable,
                        restoreCheckpoint = ::restorePersistedActivity,
                        checkpointStillAvailable = {
                            getSharedPreferences(ACTIVITY_CHECKPOINT_PREFS, MODE_PRIVATE)
                                .getString(ACTIVITY_CHECKPOINT_KEY, null)
                                ?.isNotBlank() == true
                        },
                    )
                ) {
                    ActivityStartCheckpointDecision.EXISTING_ACTIVITY_RESTORED -> return START_STICKY
                    ActivityStartCheckpointDecision.CHECKPOINT_RESTORE_BLOCKED -> {
                        // Never replace a durable session when restoration is temporarily denied.
                        stopSelf(startId)
                        return START_NOT_STICKY
                    }
                    ActivityStartCheckpointDecision.DISPATCH_NEW_START -> Unit
                }
                val mode = ActivityMode.fromWire(intent.getStringExtra(EXTRA_MODE)) ?: return START_NOT_STICKY
                startActivityInternal(mode, intent.getDoubleExtra(EXTRA_WEIGHT_KG, 70.0))
            }
            ACTION_START_WORKOUT -> {
                val sessionId = intent.getStringExtra(EXTRA_SESSION_ID).orEmpty().trim()
                if (sessionId.isNotEmpty()) {
                    when (
                        ActivityWorkoutCheckpointPolicy.resolve(
                            activityAlreadyRestored = activityMode != null,
                            checkpointAvailable = checkpointAvailable,
                            restoreCheckpoint = ::restorePersistedActivity,
                            checkpointStillAvailable = {
                                getSharedPreferences(ACTIVITY_CHECKPOINT_PREFS, MODE_PRIVATE)
                                    .getString(ACTIVITY_CHECKPOINT_KEY, null)
                                    ?.isNotBlank() == true
                            },
                        )
                    ) {
                        ActivityWorkoutCheckpointDecision.DISPATCH_WORKOUT ->
                            startWorkoutInternal(
                                sessionId,
                                MotionSensorProfile.fromWire(intent.getStringExtra(EXTRA_SENSOR_PROFILE)),
                            )
                        ActivityWorkoutCheckpointDecision.CHECKPOINT_RESTORE_BLOCKED -> {
                            // Do not start a second session over an outdoor activity that could
                            // not be restored. Keep the durable activity checkpoint for recovery.
                            stopSelf(startId)
                            return START_NOT_STICKY
                        }
                    }
                }
            }
            ACTION_STOP_TRACKING -> finishFromNotification()
            ACTION_RESTORE_ACTIVITY -> {
                if (!restorePersistedActivity()) {
                    lastActivitySnapshot = lastActivitySnapshot.copy(active = false, currentSpeedKph = 0.0)
                    stopSelf(startId)
                    return START_NOT_STICKY
                }
            }
            ACTION_PAUSE_TRACKING -> pauseActivityInternal()
            ACTION_RESUME_TRACKING -> resumeActivityInternal()
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTaskRemoved(rootIntent: Intent?) {
        // Deliberately keep the foreground session alive when the task UI is swiped away.
        // The visible notification remains the user's stop/control surface.
        saveActivityCheckpoint(force = true)
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        if (activityMode != null) saveActivityCheckpoint(force = true)
        notificationHandler.removeCallbacks(notificationTicker)
        unregisterActivitySources()
        workoutEngine?.let { engine ->
            lastWorkoutEvidence = runCatching { engine.stopSession() }.getOrNull() ?: lastWorkoutEvidence
            engine.onHostPause()
        }
        workoutEngine = null
        if (instance === this) instance = null
        super.onDestroy()
    }

    private fun hasLiveSession(): Boolean = activityMode != null || workoutEngine?.currentState()?.active == true

    private fun startActivityInternal(mode: ActivityMode, weightKg: Double) {
        if (!ActivitySessionStartPolicy.shouldStart(activityMode, mode)) {
            publishActivitySnapshot()
            return
        }
        stopCurrentSession(keepService = true)
        activityMode = mode
        activityPaused = false
        activityPauseStartedElapsedMs = 0L
        activityWeightKg = weightKg.coerceIn(30.0, 250.0)
        activityStartedAtWallMs = System.currentTimeMillis()
        sessionStartedAtWallMs = activityStartedAtWallMs
        activityStartedAtElapsedMs = SystemClock.elapsedRealtime()
        activityPhase = ActivitySessionPhase.ARMED
        activityActivatedAtWallMs = null
        activityActivatedAtElapsedMs = null
        activityDistanceMetres = 0.0
        activityStepBaseline = null
        activityStepDelta = 0
        activityStepEvidenceBaseline = 0
        activityStepEvidenceStartedElapsedMs = activityStartedAtElapsedMs
        currentSpeedKph = 0.0
        lastLocation = null
        gpsDistanceAccumulator.reset()
        lastObservedLocation = null
        lastAccuracyMetres = null
        lastObservedAccuracyMetres = null
        route.clear()
        if (!startForegroundForCurrentSession(buildNotification())) {
            val rejectedSnapshot = buildActivitySnapshot(active = false).copy(currentSpeedKph = 0.0)
            unregisterActivitySources()
            clearActivityCheckpoint()
            activityMode = null
            activityPaused = false
            activityPauseStartedElapsedMs = 0L
            lastActivitySnapshot = rejectedSnapshot
            stopSelf()
            return
        }
        val startedWithDurableCheckpoint = ActivityInitialCheckpointPolicy.startAfterDurableCheckpoint(
            persistCheckpoint = { saveActivityCheckpoint(force = true) },
            registerSources = { registerActivitySources(mode) },
            rejectStart = {
                // Do not leave a foreground session that has no recoverable initial checkpoint.
                val rejectedSnapshot = buildActivitySnapshot(active = false).copy(currentSpeedKph = 0.0)
                unregisterActivitySources()
                clearActivityCheckpoint()
                activityMode = null
                activityPaused = false
                activityPauseStartedElapsedMs = 0L
                lastActivitySnapshot = rejectedSnapshot
                notificationHandler.removeCallbacks(notificationTicker)
                stopForeground(STOP_FOREGROUND_REMOVE)
                foregroundStarted = false
                stopSelf()
            },
        )
        if (!startedWithDurableCheckpoint) {
            android.util.Log.e(TAG, "Activity start was rejected because its initial checkpoint was not durable")
            return
        }
        publishActivitySnapshot()
        startNotificationUpdates()
    }

    private fun startWorkoutInternal(sessionId: String, profile: MotionSensorProfile) {
        if (workoutEngine?.currentState()?.sessionId == sessionId) return
        if (activityMode != null) {
            pauseActivityInternal()
        } else {
            stopCurrentSession(keepService = true)
        }
        val engine = MotionSessionEngine(AndroidMotionSensorGateway(this))
        engine.onHostResume()
        engine.startSession(sessionId, profile)
        workoutEngine = engine
        sessionStartedAtWallMs = System.currentTimeMillis()
        if (!startForegroundForCurrentSession(buildNotification())) {
            lastWorkoutEvidence = runCatching { engine.stopSession() }.getOrNull() ?: lastWorkoutEvidence
            engine.onHostPause()
            workoutEngine = null
            stopSelf()
            return
        }
        startNotificationUpdates()
    }

    private fun registerActivitySources(mode: ActivityMode) {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
        ) {
            locationPermissionBlocked = true
            registerStepSource(mode)
            // Keep a lightweight permission-state watchdog so a grant made in Settings can
            // restart location collection without requiring a new activity session.
            locationFallbackHandler.removeCallbacks(locationFallbackWatchdog)
            locationFallbackHandler.postDelayed(locationFallbackWatchdog, LOCATION_FALLBACK_POLL_MS)
            return
        }

        locationPermissionBlocked = false
        registerStepSource(mode)
        locationRequestStartedElapsedMs = SystemClock.elapsedRealtime()
        legacyLocationProvidersRegistered = false
        legacyLocationProvider = null
        legacyProviderAttemptStartedElapsedMs = 0L
        legacyProviderRegistrationFailureCount = 0
        legacyProviderNextAttemptElapsedMs = 0L
        locationRequestGeneration += 1L
        val requestGeneration = locationRequestGeneration
        val finePermissionGranted =
            checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1_000L)
            .setMinUpdateIntervalMillis(1_000L)
            // Never seed a new session with a cached last-known fix from before Start.
            .setMaxUpdateAgeMillis(0L)
            .setMinUpdateDistanceMeters(1f)
            // Outdoor activity tracking is latency-sensitive: avoid batched fixes so the
            // route and live pace stay responsive, and let FLP briefly prefer a precise
            // first fix instead of immediately surfacing a coarse initial estimate.
            .setMaxUpdateDelayMillis(0L)
            .setGranularity(Granularity.GRANULARITY_PERMISSION_LEVEL)
            .setWaitForAccurateLocation(finePermissionGranted)
            .build()
        val playServicesReady = GoogleApiAvailability.getInstance()
            .isGooglePlayServicesAvailable(this) == ConnectionResult.SUCCESS
        if (playServicesReady) {
            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    if (!ActivityLocationFallbackPolicy.shouldKeepFusedLocationRegistration(
                            sessionModeMatches = activityMode == mode,
                            paused = activityPaused,
                            generationMatches = requestGeneration == locationRequestGeneration,
                        )
                    ) return

                    if (!hasLocationPermission()) {
                        locationPermissionBlocked = true
                        registerLegacyLocationProviders(mode)
                        return
                    }

                    // The Fused subscription stays alive while the framework provider is a
                    // fallback, but only one source may feed route/distance state at a time.
                    if (legacyLocationProvidersRegistered) {
                        val nowElapsed = SystemClock.elapsedRealtime()
                        val currentAcceptedElapsedMs =
                            lastLocation?.elapsedRealtimeNanos?.div(1_000_000L)
                        val currentAcceptedFixFresh = currentAcceptedElapsedMs?.let {
                            GpsFixGate.isFreshElapsedTime(it, nowElapsed)
                        } == true
                        // A more accurate Fused point is not sufficient if it implies an
                        // impossible cross-provider jump from the currently accepted fix.
                        // Keep stationary promotion possible, but enforce monotonic time and
                        // the sport-specific displacement/speed ceiling across the handoff.
                        var transitionPrevious = lastLocation?.takeIf { currentAcceptedFixFresh }?.toGpsFix()
                        val acceptedFusedLocations = result.locations
                            .sortedBy { it.elapsedRealtimeNanos }
                            .mapNotNull { location ->
                                val fix = location.toGpsFix()
                                if (fix.sourceLabel?.equals("fused", ignoreCase = true) != true ||
                                    !GpsFixGate.acceptsSourceTransition(
                                        fix,
                                        previous = transitionPrevious,
                                        mode = mode,
                                        sessionStartedMs = activityStartedAtElapsedMs,
                                        nowMs = nowElapsed,
                                    )
                                ) {
                                    null
                                } else {
                                    transitionPrevious = fix
                                    location to fix
                                }
                            }
                        val newestAcceptedFusedFix =
                            acceptedFusedLocations.maxByOrNull { it.second.elapsedMs }?.second
                        if (!ActivityLocationFallbackPolicy.shouldPromoteFusedLocation(
                                sessionModeMatches = activityMode == mode,
                                paused = activityPaused,
                                legacyProviderActive = legacyLocationProvidersRegistered,
                                fusedFixAccuracyMetres = newestAcceptedFusedFix?.accuracyMetres,
                                fusedFixElapsedMs = newestAcceptedFusedFix?.elapsedMs,
                                currentAcceptedAccuracyMetres = lastLocation?.accuracy?.toDouble()
                                    ?: lastAccuracyMetres?.toDouble(),
                                currentAcceptedElapsedMs = currentAcceptedElapsedMs,
                                currentAcceptedFixFresh = currentAcceptedFixFresh,
                            )
                        ) return
                        promoteFusedLocationSource()
                        // A batched Fused result may contain fixes older than the framework
                        // fix that just owned the route. Never append those points after promotion.
                        val promotedFusedLocations = if (currentAcceptedFixFresh && currentAcceptedElapsedMs != null) {
                            acceptedFusedLocations.filter { it.second.elapsedMs > currentAcceptedElapsedMs }
                        } else {
                            acceptedFusedLocations
                        }
                        promotedFusedLocations.sortedBy { it.second.elapsedMs }
                            .forEach { (location, _) -> handleLocationChanged(location) }
                        return
                    }
                    result.locations.forEach(::handleLocationChanged)
                }
            }
            fusedLocationCallback = callback
            runCatching {
                fusedLocationClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
                    .addOnSuccessListener {
                        if (!ActivityLocationFallbackPolicy.shouldKeepFusedLocationRegistration(
                                sessionModeMatches = activityMode == mode,
                                paused = activityPaused,
                                generationMatches = requestGeneration == locationRequestGeneration,
                            )
                        ) {
                            runCatching { fusedLocationClient.removeLocationUpdates(callback) }
                            if (fusedLocationCallback === callback) fusedLocationCallback = null
                        }
                    }
                    .addOnFailureListener {
                        if (fusedLocationCallback === callback) fusedLocationCallback = null
                        if (ActivityLocationFallbackPolicy.shouldKeepFusedLocationRegistration(
                                sessionModeMatches = activityMode == mode,
                                paused = activityPaused,
                                generationMatches = requestGeneration == locationRequestGeneration,
                            )
                        ) {
                            registerLegacyLocationProviders(mode)
                        }
                    }
            }.onFailure {
                if (fusedLocationCallback === callback) fusedLocationCallback = null
                if (ActivityLocationFallbackPolicy.shouldKeepFusedLocationRegistration(
                        sessionModeMatches = activityMode == mode,
                        paused = activityPaused,
                        generationMatches = requestGeneration == locationRequestGeneration,
                    )
                ) {
                    registerLegacyLocationProviders(mode)
                }
            }
        } else {
            registerLegacyLocationProviders(mode)
        }
        // A successful FLP subscription does not guarantee that this device will ever deliver
        // a fix. Start the Android framework GPS/network providers if no accepted fix arrives.
        locationFallbackHandler.removeCallbacks(locationFallbackWatchdog)
        locationFallbackHandler.postDelayed(locationFallbackWatchdog, LOCATION_FALLBACK_POLL_MS * 2)
    }

    /**
     * Returns metric ownership to Fused only after its newest fix passes the same admission
     * gate and is no worse than the current fresh framework fix. Reset only the live anchor;
     * keep accumulated distance and the visible route history intact.
     */
    private fun promoteFusedLocationSource() {
        removeLegacyLocationUpdates()
        legacyLocationProvider = null
        legacyProviderAttemptStartedElapsedMs = 0L
        legacyProviderRegistrationFailureCount = 0
        legacyProviderNextAttemptElapsedMs = 0L
        lastLocation = null
        lastObservedLocation = null
        lastAccuracyMetres = null
        lastObservedAccuracyMetres = null
        gpsDistanceAccumulator.reset()
        currentSpeedKph = 0.0
    }

    private fun registerLegacyLocationProviders(mode: ActivityMode) {
        val finePermissionGranted =
            checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarsePermissionGranted =
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!finePermissionGranted && !coarsePermissionGranted) {
            // Permission revocation must tear down both FLP and framework callbacks.
            locationPermissionBlocked = true
            removeFusedLocationUpdates()
            removeLegacyLocationUpdates()
            legacyLocationProvider = null
            legacyProviderAttemptStartedElapsedMs = 0L
            legacyProviderRegistrationFailureCount = 0
            legacyProviderNextAttemptElapsedMs = 0L
            lastLocation = null
            lastObservedLocation = null
            lastAccuracyMetres = null
            lastObservedAccuracyMetres = null
            gpsDistanceAccumulator.reset()
            currentSpeedKph = 0.0
            return
        }
        // Android 12+ users may grant approximate-only location. Never attempt GPS_PROVIDER
        // without fine permission, and never attempt NETWORK_PROVIDER without coarse permission.
        val gpsProviderEnabled = runCatching {
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        }.getOrDefault(false)
        val networkProviderEnabled = runCatching {
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }.getOrDefault(false)
        val nowElapsed = SystemClock.elapsedRealtime()
        val shouldSwitchToNetwork = ActivityLocationFallbackPolicy.shouldFallbackFromGpsToNetwork(
            currentProvider = legacyLocationProvider,
            finePermissionGranted = finePermissionGranted,
            coarsePermissionGranted = coarsePermissionGranted,
            networkProviderEnabled = networkProviderEnabled,
            gpsRegistrationSucceeded = legacyLocationProvidersRegistered,
            providerAttemptStartedElapsedMs = legacyProviderAttemptStartedElapsedMs,
            lastAcceptedElapsedMs = lastLocation?.elapsedRealtimeNanos?.div(1_000_000L),
            nowElapsedMs = nowElapsed,
        )
        val currentProviderAvailable = when (legacyLocationProvider) {
            ActivityLocationFallbackPolicy.LegacyProvider.GPS -> gpsProviderEnabled
            ActivityLocationFallbackPolicy.LegacyProvider.NETWORK -> networkProviderEnabled
            null -> false
        }
        val providerUnavailable = legacyLocationProvider != null && !currentProviderAvailable
        val providerNoLongerAuthorized = legacyLocationProvider != null &&
            !ActivityLocationFallbackPolicy.isLegacyProviderAuthorized(
                provider = legacyLocationProvider,
                finePermissionGranted = finePermissionGranted,
                coarsePermissionGranted = coarsePermissionGranted,
            )
        val allowProviderSwitch = shouldSwitchToNetwork || providerUnavailable || providerNoLongerAuthorized
        if (!ActivityLocationFallbackPolicy.shouldRegisterLegacyLocationProvider(
                sessionModeMatches = activityMode == mode,
                paused = activityPaused,
                alreadyRegistered = legacyLocationProvidersRegistered,
                allowProviderSwitch = allowProviderSwitch,
            )
        ) return

        val selectedProvider = if (shouldSwitchToNetwork) {
            ActivityLocationFallbackPolicy.LegacyProvider.NETWORK
        } else {
            ActivityLocationFallbackPolicy.selectLegacyProvider(
                finePermissionGranted = finePermissionGranted,
                coarsePermissionGranted = coarsePermissionGranted,
                gpsProviderEnabled = gpsProviderEnabled,
                networkProviderEnabled = networkProviderEnabled,
                preferredProvider = legacyLocationProvider,
            )
        }
        if (selectedProvider == null) {
            removeLegacyLocationUpdates()
            legacyLocationProvider = null
            legacyProviderAttemptStartedElapsedMs = 0L
            legacyProviderRegistrationFailureCount = 0
            legacyProviderNextAttemptElapsedMs = 0L
            // No framework source is authorized/available. Do not leave a stale fix or
            // accuracy value presented as the current live signal; preserve route history
            // and cumulative distance while requiring a fresh anchor before credit resumes.
            lastLocation = null
            lastObservedLocation = null
            lastAccuracyMetres = null
            lastObservedAccuracyMetres = null
            gpsDistanceAccumulator.reset()
            currentSpeedKph = 0.0
            return
        }

        if (selectedProvider != legacyLocationProvider) {
            removeLegacyLocationUpdates()
            legacyLocationProvider = selectedProvider
            legacyProviderAttemptStartedElapsedMs = nowElapsed
            legacyProviderRegistrationFailureCount = 0
            legacyProviderNextAttemptElapsedMs = 0L
            // A provider change starts a new measurement source. Do not compare its first
            // fix with a stale fix from the previous provider or bridge distance across sources.
            lastLocation = null
            lastObservedLocation = null
            lastAccuracyMetres = null
            lastObservedAccuracyMetres = null
            gpsDistanceAccumulator.reset()
            currentSpeedKph = 0.0
        }
        if (legacyLocationProvidersRegistered) return

        val provider = when (selectedProvider) {
            ActivityLocationFallbackPolicy.LegacyProvider.GPS -> LocationManager.GPS_PROVIDER
            ActivityLocationFallbackPolicy.LegacyProvider.NETWORK -> LocationManager.NETWORK_PROVIDER
        }
        val providerEnabled = runCatching { locationManager.isProviderEnabled(provider) }.getOrDefault(false)
        if (!providerEnabled) {
            legacyLocationProvidersRegistered = false
            legacyLocationProvider = null
            legacyProviderAttemptStartedElapsedMs = 0L
            legacyProviderRegistrationFailureCount = 0
            legacyProviderNextAttemptElapsedMs = 0L
            return
        }
        if (nowElapsed < legacyProviderNextAttemptElapsedMs) return
        val minTimeMs = if (provider == LocationManager.GPS_PROVIDER) 1_000L else 2_500L
        val minDistanceMetres = if (provider == LocationManager.GPS_PROVIDER) 1f else 4f
        val registrationGeneration = legacyLocationRegistrationGeneration + 1L
        legacyLocationRegistrationGeneration = registrationGeneration
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                if (!ActivityLocationFallbackPolicy.shouldAcceptLegacyProviderCallback(
                        expectedProvider = selectedProvider,
                        callbackProvider = location.provider,
                        registrationGenerationMatches = registrationGeneration == legacyLocationRegistrationGeneration,
                    )
                ) return
                handleLocationChanged(location)
            }

            override fun onProviderEnabled(providerName: String) {
                if (registrationGeneration == legacyLocationRegistrationGeneration) refreshLegacyProviderSelection()
            }

            override fun onProviderDisabled(providerName: String) {
                if (registrationGeneration == legacyLocationRegistrationGeneration) refreshLegacyProviderSelection()
            }

            @Suppress("DEPRECATION")
            override fun onStatusChanged(providerName: String?, status: Int, extras: Bundle?) = Unit
        }
        legacyLocationListener = listener
        val registered = runCatching {
            locationManager.requestLocationUpdates(provider, minTimeMs, minDistanceMetres, listener, Looper.getMainLooper())
            true
        }.getOrDefault(false)
        legacyLocationProvidersRegistered = registered
        if (registered) {
            legacyProviderRegistrationFailureCount = 0
            legacyProviderNextAttemptElapsedMs = 0L
            // Keep Fused subscribed as a recovery candidate while the framework provider
            // is active. The callback arbitrates by freshness and accuracy before it can
            // retake metric ownership. Lifecycle invalidation remains in unregisterActivitySources().
        } else {
            if (legacyLocationListener === listener) {
                legacyLocationListener = null
                legacyLocationRegistrationGeneration += 1L
                runCatching { locationManager.removeUpdates(listener) }
            }
            legacyProviderRegistrationFailureCount += 1
            legacyProviderNextAttemptElapsedMs = nowElapsed +
                ActivityLocationFallbackPolicy.legacyProviderRetryDelayMs(legacyProviderRegistrationFailureCount)
        }
    }

    private fun removeLegacyLocationUpdates() {
        legacyLocationRegistrationGeneration += 1L
        val listener = legacyLocationListener
        legacyLocationListener = null
        legacyLocationProvidersRegistered = false
        if (listener != null) runCatching { locationManager.removeUpdates(listener) }
    }

    private fun removeFusedLocationUpdates() {
        // Invalidate queued and in-flight callbacks before removing the exact FLP callback.
        locationRequestGeneration += 1L
        val callback = fusedLocationCallback
        fusedLocationCallback = null
        if (callback != null) runCatching { fusedLocationClient.removeLocationUpdates(callback) }
    }

    private fun refreshLegacyProviderSelection() {
        val mode = activityMode ?: return
        if (activityPaused) return
        registerLegacyLocationProviders(mode)
    }

    private fun registerStepSource(mode: ActivityMode) {
        if (mode.usesSteps && hasActivityRecognitionPermission()) {
            stepCounter?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
        }
    }

    private fun unregisterActivitySources() {
        locationFallbackHandler.removeCallbacks(locationFallbackWatchdog)
        removeLegacyLocationUpdates()
        legacyLocationProvider = null
        legacyProviderAttemptStartedElapsedMs = 0L
        legacyProviderRegistrationFailureCount = 0
        legacyProviderNextAttemptElapsedMs = 0L
        locationRequestStartedElapsedMs = 0L
        removeFusedLocationUpdates()
        gpsDistanceAccumulator.reset()
        runCatching { sensorManager.unregisterListener(this) }
    }

    private fun handleLocationChanged(location: Location) {
        val mode = activityMode ?: return
        if (activityPaused) return
        val nowElapsed = SystemClock.elapsedRealtime()
        var previous = lastLocation
        val previousElapsedMs = previous?.elapsedRealtimeNanos?.div(1_000_000L)
        if (previousElapsedMs != null && !GpsFixGate.isFreshElapsedTime(previousElapsedMs, nowElapsed)) {
            // A location gap beyond the freshness window is a discontinuity, not a segment.
            // Keep the same activity and route history, but restart live distance evidence here.
            previous = null
            lastLocation = null
            lastAccuracyMetres = null
            gpsDistanceAccumulator.reset()
            currentSpeedKph = 0.0
        }
        val observedFix = location.toGpsFix()
        if (observedFix.latitude.isFinite() && observedFix.latitude in -90.0..90.0 &&
            observedFix.longitude.isFinite() && observedFix.longitude in -180.0..180.0 &&
            observedFix.accuracyMetres.isFinite() && observedFix.accuracyMetres > 0.0
        ) {
            lastObservedLocation = Location(location)
            lastObservedAccuracyMetres = location.accuracy
        }
        // Apply raw-source/mock/time/accuracy/segment plausibility before the one existing
        // distance accumulator. A provider handoff is a new anchor, never a bridged segment.
        when (
            ActivityGpsSegmentAdmissionPolicy.evaluate(
                mode = mode,
                previous = previous?.toActivityGpsFix(),
                current = location.toActivityGpsFix(),
                sessionStartedElapsedMs = activityStartedAtElapsedMs,
                nowElapsedMs = nowElapsed,
            )
        ) {
            ActivityGpsSegmentAdmission.REJECT -> {
                publishActivitySnapshot()
                return
            }
            ActivityGpsSegmentAdmission.REANCHOR_WITHOUT_BRIDGING -> {
                previous = null
                lastLocation = null
                lastAccuracyMetres = null
                gpsDistanceAccumulator.reset()
                currentSpeedKph = 0.0
            }
            ActivityGpsSegmentAdmission.ACCEPT_FOR_ACCUMULATOR -> Unit
        }
        // Keep weak/stale fixes visible for signal UX, but never let them poison distance/route.
        if (!GpsFixGate.accepts(observedFix, previous?.toGpsFix(), mode, activityStartedAtElapsedMs, nowElapsed)) {
            publishActivitySnapshot()
            return
        }
        // ARMED fixes are candidates only. Once movement activates the session, the activation
        // window is credited separately and the accumulator is seeded at its final raw fix.
        val distanceCredit = if (activityPhase == ActivitySessionPhase.ACTIVE) {
            gpsDistanceAccumulator.offer(observedFix)
        } else {
            gpsDistanceAccumulator.seed(observedFix)
            null
        }
        if (activityPhase == ActivitySessionPhase.ACTIVE) {
            if (distanceCredit != null) {
                activityDistanceMetres += distanceCredit.distanceMetres
                currentSpeedKph = ActivityMetrics.averageSpeedKph(
                    distanceCredit.distanceMetres,
                    distanceCredit.elapsedMs,
                )
            } else {
                currentSpeedKph = 0.0
            }
        }
        lastLocation = Location(location)
        lastAccuracyMetres = location.accuracy
        if (route.size >= MAX_ROUTE_POINTS) route.removeAt(0)
        route += ActivityRoutePoint(
            latitude = location.latitude,
            longitude = location.longitude,
            altitudeMetres = if (location.hasAltitude()) location.altitude else null,
            accuracyMetres = location.accuracy,
            elapsedMs = (location.elapsedRealtimeNanos / 1_000_000L - activityStartedAtElapsedMs).coerceAtLeast(0L),
        )
        maybeActivateActivity(nowElapsed)
        publishActivitySnapshot()
        saveActivityCheckpoint()
    }

    private fun Location.toActivityGpsFix(): ActivityGpsFix {
        val fix = toGpsFix()
        return ActivityGpsFix(
            elapsedRealtimeNanos = elapsedRealtimeNanos,
            latitude = fix.latitude,
            longitude = fix.longitude,
            horizontalAccuracyMeters = fix.accuracyMetres,
            sourceLabel = fix.sourceLabel,
            mockLocation = fix.mock,
        )
    }

    @Suppress("DEPRECATION")
    private fun Location.toGpsFix() = GpsFix(
        latitude = latitude,
        longitude = longitude,
        accuracyMetres = if (hasAccuracy()) accuracy.toDouble() else Double.NaN,
        elapsedMs = elapsedRealtimeNanos / 1_000_000L,
        mock = if (Build.VERSION.SDK_INT >= 31) isMock else isFromMockProvider,
        speedMps = if (hasSpeed()) speed.toDouble() else null,
        sourceLabel = provider,
        speedAccuracyMps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && hasSpeedAccuracy()) speedAccuracyMetersPerSecond.toDouble() else null,
    )

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_STEP_COUNTER || activityMode?.usesSteps != true || activityPaused) return
        val raw = event.values.firstOrNull() ?: return
        if (!raw.isFinite() || raw < 0f) return
        val nowElapsed = SystemClock.elapsedRealtime()
        val baseline = activityStepBaseline
        if (baseline == null || raw < baseline) {
            activityStepBaseline = raw
            activityStepDelta = 0
            activityStepEvidenceBaseline = 0
            activityStepEvidenceStartedElapsedMs = nowElapsed
        } else {
            activityStepDelta = max(0, (raw - baseline).toInt())
        }
        maybeActivateActivity(nowElapsed)
        publishActivitySnapshot()
        saveActivityCheckpoint()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun maybeActivateActivity(nowElapsed: Long) {
        val mode = activityMode ?: return
        if (activityPhase == ActivitySessionPhase.ACTIVE) return

        // Prefer the shortest recent window that proves sustained movement. Older ARMED fixes
        // must not move the activation clock backwards or inflate elapsed time/calories.
        val gpsWindow = ActivityGpsActivationWindowPolicy.select(route, mode)
        val gpsDisplacementMetres = gpsWindow?.displacementMetres ?: 0.0
        val gpsDurationMs = gpsWindow?.durationMs ?: 0L
        val worstGpsAccuracyMetres = gpsWindow?.worstAccuracyMetres ?: Double.NaN
        var stepEvidenceDurationMs = (nowElapsed - activityStepEvidenceStartedElapsedMs).coerceAtLeast(0L)
        if (stepEvidenceDurationMs > ActivityStepActivationPolicy.MAX_WINDOW_MS) {
            activityStepEvidenceBaseline = activityStepDelta
            activityStepEvidenceStartedElapsedMs = nowElapsed
            stepEvidenceDurationMs = 0L
        }
        val stepEvidenceDelta = (activityStepDelta - activityStepEvidenceBaseline).coerceAtLeast(0)
        val trustedStepDelta = ActivityStepActivationPolicy.confirmedSteps(stepEvidenceDelta, stepEvidenceDurationMs)
        if (!ActivityActivationGate.shouldActivate(
                mode = mode,
                gpsDisplacementMetres = gpsDisplacementMetres,
                stepEvidenceDelta = stepEvidenceDelta,
                stepEvidenceDurationMs = stepEvidenceDurationMs,
                acceptedGpsPoints = gpsWindow?.pointCount ?: 0,
                gpsDurationMs = gpsDurationMs,
                worstGpsAccuracyMetres = worstGpsAccuracyMetres,
            )
        ) return

        // Do not credit unconfirmed pre-activation counter noise. Keep only a plausible
        // step window; GPS-confirmed activation starts step credit at the current counter.
        val rawCounterBaseline = activityStepBaseline
        if (rawCounterBaseline != null) {
            val currentRawCounter = rawCounterBaseline + activityStepDelta.toFloat()
            val creditedSteps = trustedStepDelta ?: 0
            activityStepBaseline = currentRawCounter - creditedSteps.toFloat()
            activityStepDelta = creditedSteps
        }
        activityPhase = ActivitySessionPhase.ACTIVE
        if (gpsWindow != null) {
            val firstPoint = gpsWindow.firstPoint
            val lastPoint = gpsWindow.lastPoint
            // Count only validated net displacement for the movement window. Earlier stationary
            // drift and warm-up points are deliberately excluded from the measured route.
            activityDistanceMetres = gpsWindow.displacementMetres
            route.clear()
            route += firstPoint
            if (lastPoint != firstPoint) route += lastPoint
            currentSpeedKph = ActivityMetrics.averageSpeedKph(
                gpsWindow.displacementMetres,
                gpsWindow.durationMs,
            )
            lastAccuracyMetres = lastPoint.accuracyMetres
            activityActivatedAtWallMs = activityStartedAtWallMs + firstPoint.elapsedMs
            activityActivatedAtElapsedMs = activityStartedAtElapsedMs + firstPoint.elapsedMs
            gpsDistanceAccumulator.seed(lastLocation?.toGpsFix())
        } else {
            // Step evidence can activate walk/run without GPS. Discard all pre-activation GPS
            // candidates and start a fresh route anchor after activation.
            activityDistanceMetres = 0.0
            currentSpeedKph = 0.0
            route.clear()
            lastLocation = null
            gpsDistanceAccumulator.reset()
            lastAccuracyMetres = null
            activityActivatedAtWallMs = System.currentTimeMillis()
            activityActivatedAtElapsedMs = nowElapsed
        }
        saveActivityCheckpoint(force = true)
    }

    private fun buildActivitySnapshot(active: Boolean): ActivitySnapshot {
        if (activityPaused && activityMode != null) {
            return lastActivitySnapshot.copy(
                active = active,
                paused = true,
                currentSpeedKph = 0.0,
                gpsFixState = "paused",
                lastAccuracyMetres = null,
                observedAccuracyMetres = null,
            )
        }
        val mode = activityMode ?: return lastActivitySnapshot
        val fixState = gpsFixState()
        val visibleAccuracy = GpsAccuracyPresentationPolicy.visibleAccuracy(fixState, lastAccuracyMetres)
        return ActivitySnapshotPolicy.build(
            sessionActive = active,
            phase = activityPhase,
            mode = mode,
            armedStartedAtWallMs = activityStartedAtWallMs,
            activatedAtWallMs = activityActivatedAtWallMs,
            activatedAtElapsedMs = activityActivatedAtElapsedMs,
            nowElapsedMs = SystemClock.elapsedRealtime(),
            measuredDistanceMetres = activityDistanceMetres,
            measuredStepDelta = activityStepDelta,
            currentSpeedKph = currentSpeedKph,
            weightKg = activityWeightKg,
            acceptedRoute = route.toList(),
            lastAccuracyMetres = visibleAccuracy,
        ).copy(
            gpsFixState = fixState,
            observedAccuracyMetres = if (fixState == "filtered") lastObservedAccuracyMetres else null,
            paused = false,
        )
    }

    private fun publishActivitySnapshot() {
        if (activityMode != null) lastActivitySnapshot = buildActivitySnapshot(active = true)
    }

    private fun pauseActivityInternal() {
        val mode = activityMode ?: return
        if (activityPaused) return
        lastActivitySnapshot = buildActivitySnapshot(active = true).copy(paused = true, currentSpeedKph = 0.0)
        activityPaused = true
        activityPauseStartedElapsedMs = SystemClock.elapsedRealtime()
        unregisterActivitySources()
        val persisted = ActivityCheckpointTransitionPolicy.persistOrRollback(
            persist = { saveActivityCheckpoint(force = true) },
            rollback = {
                // A failed durable pause must not leave the UI paused while the stored
                // checkpoint still says active. Resume collection and keep the same session.
                activityPaused = false
                activityPauseStartedElapsedMs = 0L
                registerActivitySources(mode)
            },
        )
        if (!persisted) {
            android.util.Log.e(TAG, "Pause transition was rolled back because its checkpoint was not durable")
            publishActivitySnapshot()
            if (hasLiveSession()) {
                startForegroundForCurrentSession(buildNotification())
                notificationManager.notify(NOTIFICATION_ID, buildNotification())
            }
            return
        }
        publishActivitySnapshot()
        if (hasLiveSession()) {
            startForegroundForCurrentSession(buildNotification())
            notificationManager.notify(NOTIFICATION_ID, buildNotification())
        }
    }

    private fun resumeActivityInternal() {
        val mode = activityMode ?: return
        if (!activityPaused) return
        val previousStartedAtElapsedMs = activityStartedAtElapsedMs
        val previousActivatedAtElapsedMs = activityActivatedAtElapsedMs
        val previousPauseStartedElapsedMs = activityPauseStartedElapsedMs
        val previousStepEvidenceBaseline = activityStepEvidenceBaseline
        val previousStepEvidenceStartedElapsedMs = activityStepEvidenceStartedElapsedMs
        val resumedAtElapsedMs = SystemClock.elapsedRealtime()
        val pausedFor = (resumedAtElapsedMs - previousPauseStartedElapsedMs).coerceAtLeast(0L)
        activityActivatedAtElapsedMs = activityActivatedAtElapsedMs?.plus(pausedFor)
        activityStartedAtElapsedMs += pausedFor
        activityPauseStartedElapsedMs = 0L
        activityPaused = false
        if (activityPhase == ActivitySessionPhase.ARMED) {
            activityStepEvidenceBaseline = activityStepDelta
            activityStepEvidenceStartedElapsedMs = resumedAtElapsedMs
        }
        lastLocation = null
        lastObservedLocation = null
        lastObservedAccuracyMetres = null
        lastAccuracyMetres = null
        gpsDistanceAccumulator.reset()
        currentSpeedKph = 0.0
        registerActivitySources(mode)
        val persisted = ActivityCheckpointTransitionPolicy.persistOrRollback(
            persist = { saveActivityCheckpoint(force = true) },
            rollback = {
                // Keep the prior paused checkpoint and roll the live service back to it.
                activityStartedAtElapsedMs = previousStartedAtElapsedMs
                activityActivatedAtElapsedMs = previousActivatedAtElapsedMs
                activityPauseStartedElapsedMs = previousPauseStartedElapsedMs
                activityPaused = true
                activityStepEvidenceBaseline = previousStepEvidenceBaseline
                activityStepEvidenceStartedElapsedMs = previousStepEvidenceStartedElapsedMs
                unregisterActivitySources()
            },
        )
        if (!persisted) {
            android.util.Log.e(TAG, "Resume transition was rolled back because its checkpoint was not durable")
            publishActivitySnapshot()
            notificationManager.notify(NOTIFICATION_ID, buildNotification())
            return
        }
        publishActivitySnapshot()
        if (hasLiveSession()) {
            startForegroundForCurrentSession(buildNotification())
            notificationManager.notify(NOTIFICATION_ID, buildNotification())
        }
    }

    private fun persistFinishedActivitySnapshot(snapshot: ActivitySnapshot): Boolean {
        val preferences = getSharedPreferences(ACTIVITY_CHECKPOINT_PREFS, MODE_PRIVATE)
        val previousPendingFinished = preferences.getString(PENDING_FINISHED_ACTIVITY_KEY, null)
        val previousPendingId = previousPendingFinished
            ?.takeIf { it.isNotBlank() }
            ?.let(::pendingFinishedActivityId)
        val previousDurableAcknowledgementId =
            preferences.getString(PENDING_FINISHED_ACTIVITY_ACK_KEY, null)
        val webPreferences = getSharedPreferences(WEB_PREFS_NAME, MODE_PRIVATE)
        val webAcknowledgementId = webPreferences.getString(WEB_FINISHED_ACTIVITY_ACK_KEY, null)

        if (!ActivityFinishHandoffPolicy.canReplacePending(
                pendingPayloadExists = !previousPendingFinished.isNullOrBlank(),
                pendingId = previousPendingId,
                webAcknowledgementId = webAcknowledgementId,
                durableAcknowledgementId = previousDurableAcknowledgementId,
            )
        ) {
            android.util.Log.e(TAG, "Refusing to replace a finished activity that WebView has not acknowledged")
            return false
        }

        val editor = preferences.edit()
            .putString(PENDING_FINISHED_ACTIVITY_KEY, finishedActivityPayload(snapshot))
            .remove(PENDING_FINISHED_ACTIVITY_ACK_KEY)
            .remove(ACTIVITY_CHECKPOINT_KEY)
            .remove("activity_paused")
        val persisted = ActivitySessionCheckpointPersistencePolicy.persist(
            forceSynchronously = true,
            commit = editor::commit,
            apply = editor::apply,
        )
        if (!persisted) {
            val rollback = preferences.edit()
            if (previousPendingFinished.isNullOrBlank()) {
                rollback.remove(PENDING_FINISHED_ACTIVITY_KEY)
            } else {
                rollback.putString(PENDING_FINISHED_ACTIVITY_KEY, previousPendingFinished)
            }
            if (previousDurableAcknowledgementId == null) {
                rollback.remove(PENDING_FINISHED_ACTIVITY_ACK_KEY)
            } else {
                rollback.putString(PENDING_FINISHED_ACTIVITY_ACK_KEY, previousDurableAcknowledgementId)
            }
            rollback.apply()
            android.util.Log.e(TAG, "Failed to atomically persist the finished activity handoff")
            return false
        }
        webPreferences.edit().remove(WEB_FINISHED_ACTIVITY_ACK_KEY).commit()
        lastActivityCheckpointWriteElapsedMs = 0L
        return true
    }

    private fun finishActivityInternal(): ActivitySnapshot {
        if (activityMode == null) return lastActivitySnapshot
        val final = ActivitySnapshotPolicy.finish(buildActivitySnapshot(active = false))
        if (!persistFinishedActivitySnapshot(final)) {
            // Keep the same live session, sensors and notification until its finished snapshot
            // can be handed off durably and any older pending snapshot has been acknowledged.
            saveActivityCheckpoint(force = true)
            throw IllegalStateException("Unable to durably hand off finished activity; the session remains active")
        }
        lastActivitySnapshot = final
        unregisterActivitySources()
        activityMode = null
        activityPaused = false
        activityPauseStartedElapsedMs = 0L
        notificationHandler.removeCallbacks(notificationTicker)
        stopForeground(STOP_FOREGROUND_REMOVE)
        foregroundStarted = false
        stopSelf()
        return final
    }

    private fun finishWorkoutInternal(): MotionEvidence? {
        val engine = workoutEngine ?: return lastWorkoutEvidence
        val evidence = engine.stopSession()
        engine.onHostPause()
        workoutEngine = null
        if (evidence != null) lastWorkoutEvidence = evidence
        if (activityMode != null) {
            if (activityPaused) resumeActivityInternal()
            startForegroundForCurrentSession(buildNotification())
            startNotificationUpdates()
        } else {
            notificationHandler.removeCallbacks(notificationTicker)
            stopForeground(STOP_FOREGROUND_REMOVE)
            foregroundStarted = false
            stopSelf()
        }
        return evidence
    }

    private fun finishFromNotification() {
        if (activityMode != null) {
            val final = ActivitySnapshotPolicy.finish(buildActivitySnapshot(active = false))
            if (!persistFinishedActivitySnapshot(final)) {
                android.util.Log.e(TAG, "Notification Stop remains active until the finished activity handoff is durable")
                saveActivityCheckpoint(force = true)
                notificationManager.notify(NOTIFICATION_ID, buildNotification())
                return
            }
        }
        stopCurrentSession()
    }

    private fun stopCurrentSession(keepService: Boolean = false) {
        if (activityMode != null) {
            lastActivitySnapshot = ActivitySnapshotPolicy.finish(buildActivitySnapshot(active = false))
            unregisterActivitySources()
            clearActivityCheckpoint()
            activityMode = null
            activityPaused = false
            activityPauseStartedElapsedMs = 0L
        }
        workoutEngine?.let { engine ->
            lastWorkoutEvidence = engine.stopSession() ?: lastWorkoutEvidence
            engine.onHostPause()
        }
        workoutEngine = null
        if (!keepService) {
            notificationHandler.removeCallbacks(notificationTicker)
            stopForeground(STOP_FOREGROUND_REMOVE)
            foregroundStarted = false
            stopSelf()
        }
    }

    private fun saveActivityCheckpoint(force: Boolean = false): Boolean {
        val mode = activityMode ?: return false
        val nowElapsed = SystemClock.elapsedRealtime()
        if (!force && nowElapsed - lastActivityCheckpointWriteElapsedMs < ACTIVITY_CHECKPOINT_INTERVAL_MS) return true
        val checkpoint = ActivitySessionCheckpoint(
            mode = mode,
            weightKg = activityWeightKg,
            startedAtWallMs = activityStartedAtWallMs,
            startedAtElapsedMs = activityStartedAtElapsedMs,
            savedAtElapsedMs = nowElapsed,
            distanceMetres = activityDistanceMetres,
            stepBaseline = activityStepBaseline,
            stepDelta = activityStepDelta,
            lastAccuracyMetres = lastAccuracyMetres,
            route = route.toList(),
            phase = activityPhase,
            activatedAtWallMs = activityActivatedAtWallMs,
            activatedAtElapsedMs = activityActivatedAtElapsedMs,
            bootCount = readBootCount(this),
            pausedAtElapsedMs = activityPauseStartedElapsedMs.takeIf { activityPaused && it > 0L },
        )
        val editor = getSharedPreferences(ACTIVITY_CHECKPOINT_PREFS, MODE_PRIVATE)
            .edit()
            .putString(ACTIVITY_CHECKPOINT_KEY, ActivitySessionCheckpointCodec.encode(checkpoint))
            // Keep the pause state in the same SharedPreferences transaction as the session.
            .putBoolean("activity_paused", activityPaused)
        val persisted = ActivitySessionCheckpointPersistencePolicy.persist(
            forceSynchronously = force,
            commit = editor::commit,
            apply = editor::apply,
        )
        if (!persisted) {
            android.util.Log.e(TAG, "Failed to synchronously persist an activity checkpoint")
            return false
        }
        lastActivityCheckpointWriteElapsedMs = nowElapsed
        return true
    }

    private fun clearActivityCheckpoint(): Boolean {
        val editor = getSharedPreferences(ACTIVITY_CHECKPOINT_PREFS, MODE_PRIVATE)
            .edit()
            .remove(ACTIVITY_CHECKPOINT_KEY)
            .remove("activity_paused")
        val persisted = ActivitySessionCheckpointPersistencePolicy.persist(
            forceSynchronously = true,
            commit = editor::commit,
            apply = editor::apply,
        )
        if (!persisted) {
            android.util.Log.e(TAG, "Failed to synchronously clear the activity checkpoint")
            return false
        }
        lastActivityCheckpointWriteElapsedMs = 0L
        return true
    }

    private fun restorePersistedActivity(): Boolean {
        val raw = getSharedPreferences(ACTIVITY_CHECKPOINT_PREFS, MODE_PRIVATE)
            .getString(ACTIVITY_CHECKPOINT_KEY, null)
        val checkpoint = ActivitySessionCheckpointCodec.decode(raw)
        val nowElapsed = SystemClock.elapsedRealtime()
        if (checkpoint == null || !ActivitySessionCheckpointCodec.canRestore(checkpoint, nowElapsed, readBootCount(this))) {
            clearActivityCheckpoint()
            lastActivitySnapshot = lastActivitySnapshot.copy(active = false, currentSpeedKph = 0.0)
            return false
        }

        activityMode = checkpoint.mode
        val restorePaused = getSharedPreferences(ACTIVITY_CHECKPOINT_PREFS, MODE_PRIVATE).getBoolean("activity_paused", false) || checkpoint.pausedAtElapsedMs != null
        activityPaused = false
        activityPauseStartedElapsedMs = 0L
        activityWeightKg = checkpoint.weightKg
        activityStartedAtWallMs = checkpoint.startedAtWallMs
        sessionStartedAtWallMs = checkpoint.startedAtWallMs
        activityStartedAtElapsedMs = ActivitySessionCheckpointCodec.adjustedStartedAtElapsedMs(checkpoint, nowElapsed)
        activityPhase = checkpoint.phase
        activityActivatedAtWallMs = checkpoint.activatedAtWallMs
        activityActivatedAtElapsedMs = ActivitySessionCheckpointCodec.adjustedActivatedAtElapsedMs(checkpoint, nowElapsed)
        activityDistanceMetres = if (checkpoint.phase == ActivitySessionPhase.ARMED) 0.0 else checkpoint.distanceMetres
        activityStepBaseline = checkpoint.stepBaseline
        activityStepDelta = checkpoint.stepDelta
        activityStepEvidenceBaseline = activityStepDelta
        activityStepEvidenceStartedElapsedMs = nowElapsed
        currentSpeedKph = 0.0
        gpsDistanceAccumulator.reset()
        // A restored route is historical display data. Only a very recent checkpoint fix may
        // act as the live speed-gate anchor; an older point must not reject the first fresh fix
        // after process death or allow distance to bridge an unobserved gap.
        lastAccuracyMetres = null
        lastObservedLocation = null
        lastObservedAccuracyMetres = null
        route.clear()
        if (checkpoint.phase == ActivitySessionPhase.ACTIVE) {
            route += checkpoint.route.takeLast(MAX_ROUTE_POINTS)
        }
        val checkpointFixElapsedMs =
            ActivitySessionCheckpointCodec.restorableLastFixElapsedMs(checkpoint, restorePaused)
        lastLocation = if (
            checkpoint.phase == ActivitySessionPhase.ACTIVE &&
            checkpointFixElapsedMs != null &&
            GpsFixGate.isFreshElapsedTime(checkpointFixElapsedMs, nowElapsed)
        ) {
            checkpoint.route.lastOrNull()?.let { point ->
                Location("thf_checkpoint").apply {
                    latitude = point.latitude
                    longitude = point.longitude
                    point.altitudeMetres?.let { altitude = it }
                    accuracy = point.accuracyMetres
                    elapsedRealtimeNanos = checkpointFixElapsedMs * 1_000_000L
                }
            }
        } else {
            null
        }
        lastActivityCheckpointWriteElapsedMs = nowElapsed
        lastActivitySnapshot = buildActivitySnapshot(active = true).copy(paused = restorePaused, currentSpeedKph = if (restorePaused) 0.0 else currentSpeedKph)
        activityPaused = restorePaused
        activityPauseStartedElapsedMs = if (restorePaused) nowElapsed else 0L
        if (!startForegroundForCurrentSession(buildNotification())) {
            val blockedSnapshot = buildActivitySnapshot(active = false).copy(currentSpeedKph = 0.0)
            activityMode = null
            activityPaused = false
            activityPauseStartedElapsedMs = 0L
            lastActivitySnapshot = blockedSnapshot
            // Keep the durable checkpoint. It can be restored after an eligible FGS
            // prerequisite is available again; do not silently delete the user's activity.
            return false
        }
        if (!activityPaused) registerActivitySources(checkpoint.mode)
        publishActivitySnapshot()
        startNotificationUpdates()
        return true
    }

    private fun buildNotification(): Notification {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = launchIntent?.let {
            PendingIntent.getActivity(this, 51009, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
        val pauseResumeAction = if (activityPaused) ACTION_RESUME_TRACKING else ACTION_PAUSE_TRACKING
        val pauseResumeLabel = if (activityPaused) "استئناف" else "إيقاف مؤقت"
        val pauseResumeIntent = PendingIntent.getService(this, 51011, Intent(this, ActivityTrackingService::class.java).setAction(pauseResumeAction), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val stopIntent = PendingIntent.getService(
            this,
            51010,
            Intent(this, ActivityTrackingService::class.java).setAction(ACTION_STOP_TRACKING),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val snapshot = if (activityMode != null) buildActivitySnapshot(active = true) else null
        val waitingForMovement = snapshot?.phase == ActivitySessionPhase.ARMED
        val title = when (activityMode) {
            ActivityMode.WALK -> if (activityPaused) "Top Hero Fit · المشي متوقف مؤقتًا" else if (waitingForMovement) "Top Hero Fit · في انتظار الحركة" else "Top Hero Fit · المشي مستمر"
            ActivityMode.RUN -> if (activityPaused) "Top Hero Fit · الجري متوقف مؤقتًا" else if (waitingForMovement) "Top Hero Fit · في انتظار الحركة" else "Top Hero Fit · الجري مستمر"
            ActivityMode.CYCLE -> if (activityPaused) "Top Hero Fit · الدراجة متوقفة مؤقتًا" else if (waitingForMovement) "Top Hero Fit · في انتظار الحركة" else "Top Hero Fit · ركوب الدراجة مستمر"
            null -> "Top Hero Fit · التمرين مستمر"
        }
        val state = workoutEngine?.currentState()
        val evidence = workoutEngine?.snapshot()
        val profile = state?.profile
        val stepAvailable = if (state != null && profile?.showStepMetrics == true) {
            val caps = state.capabilities
            caps.activityRecognitionPermission && (caps.stepCounter || caps.stepDetector)
        } else null
        val content = if (snapshot != null) {
            LiveNotificationText.activity(snapshot, stepCounter != null && hasActivityRecognitionPermission(), gpsStatus())
        } else {
            val profileName = when (profile) {
                MotionSensorProfile.STEP_DRILL -> "تمرين خطوات"
                MotionSensorProfile.IMPACT_JUMP -> "تمرين قفز"
                MotionSensorProfile.STATIC_HOLD -> "تمرين ثبات"
                else -> "تمرين حركة"
            }
            // Counter and detector observe the same steps; never add them together.
            val measuredSteps = evidence?.let { max(it.stepDelta, it.stepDetectorCount) }
            LiveNotificationText.workout(measuredSteps, profileName, stepAvailable)
        }
        val notificationTiming = snapshot?.let {
            ActivityNotificationTimingPolicy.forActivity(it, System.currentTimeMillis())
        } ?: ActivityNotificationTimingPolicy.forWorkout(sessionStartedAtWallMs)
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(title)
            .setContentText(content.compact)
            .setStyle(Notification.BigTextStyle().bigText(content.expanded))
            .setWhen(notificationTiming.whenWallMs)
            .setShowWhen(notificationTiming.showWhen)
            .setUsesChronometer(notificationTiming.usesChronometer)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setContentIntent(contentIntent)
            .addAction(Notification.Action.Builder(null, pauseResumeLabel, pauseResumeIntent).build())
            .addAction(Notification.Action.Builder(null, "إنهاء وحفظ", stopIntent).build())
            .build()
    }

    private fun startForegroundForCurrentSession(notification: Notification): Boolean {
        val api34Type = if (Build.VERSION.SDK_INT >= 34 && activityMode != null) {
            when (
                ActivityForegroundServiceTypePolicy.forActivity(
                    locationPermissionGranted = hasLocationPermission(),
                    locationServicesEnabled = runCatching { locationManager.isLocationEnabled }.getOrDefault(false),
                    activityRecognitionPermissionGranted = hasActivityRecognitionPermission(),
                )
            ) {
                ActivityForegroundServiceKind.LOCATION -> ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
                ActivityForegroundServiceKind.HEALTH -> ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH
                null -> null
            }
        } else if (Build.VERSION.SDK_INT >= 34 && hasActivityRecognitionPermission()) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH
        } else if (Build.VERSION.SDK_INT >= 34) {
            null
        } else {
            null
        }

        if (Build.VERSION.SDK_INT >= 34 && api34Type == null) {
            if (foregroundStarted) {
                // Keep the already-running foreground notification visible, but never
                // attempt an invalid new type after a permission downgrade.
                notificationManager.notify(NOTIFICATION_ID, notification)
                return true
            }
            android.util.Log.w(TAG, "No eligible foreground-service type; refusing to start session")
            return false
        }

        try {
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(NOTIFICATION_ID, notification, requireNotNull(api34Type))
            } else if (Build.VERSION.SDK_INT >= 29) {
                val locationEligible = hasLocationPermission() &&
                    runCatching { locationManager.isLocationEnabled }.getOrDefault(false)
                val type = if (activityMode != null && locationEligible) {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
                } else {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_NONE
                }
                startForeground(NOTIFICATION_ID, notification, type)
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (failure: RuntimeException) {
            if (!ActivityForegroundServiceStartFailurePolicy.isRecoverable(
                    errorClassName = failure.javaClass.name,
                    apiLevel = Build.VERSION.SDK_INT,
                )
            ) {
                throw failure
            }
            // Permission can change between the preflight and startForeground(), and Android
            // 12+ can reject a background promotion. Treat only those OS denials as a blocked
            // start: callers can preserve the durable checkpoint and retry from a valid state.
            android.util.Log.w(
                TAG,
                "Foreground-service promotion was rejected; retaining activity recovery state",
                failure,
            )
            return false
        }
        foregroundStarted = true
        return true
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "تتبع النشاط والتمرين",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "إشعار دائم أثناء قياس نشاط أو تمرين في الخلفية"
            setShowBadge(false)
        }
        notificationManager.createNotificationChannel(channel)
    }

    private fun hasActivityRecognitionPermission(): Boolean =
        Build.VERSION.SDK_INT < 29 || checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED

    private fun hasLocationPermission(): Boolean =
        checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    private fun gpsFixState(): String {
        if (activityMode != null && activityPaused) return "paused"
        val permissionGranted = hasLocationPermission()
        val locationServicesEnabled = if (!permissionGranted) {
            false
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // The system-wide location switch is the right signal for Fused Location Provider.
            // Checking GPS or NETWORK independently can report "on" even when the only enabled
            // provider is not eligible for this app's granted precision.
            runCatching { locationManager.isLocationEnabled }.getOrDefault(false)
        } else {
            val finePermissionGranted =
                checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val coarsePermissionGranted =
                checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val gpsEnabled = finePermissionGranted && runCatching {
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            }.getOrDefault(false)
            val networkEnabled = coarsePermissionGranted && runCatching {
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            }.getOrDefault(false)
            gpsEnabled || networkEnabled
        }
        return GpsFixPresentationPolicy.state(
            locationPermissionGranted = permissionGranted,
            locationServicesEnabled = locationServicesEnabled,
            observedElapsedMs = lastObservedLocation?.elapsedRealtimeNanos?.div(1_000_000L),
            acceptedElapsedMs = lastLocation?.elapsedRealtimeNanos?.div(1_000_000L),
            nowElapsedMs = SystemClock.elapsedRealtime(),
        )
    }

    private fun gpsStatus(): String = GpsFixPresentationPolicy.statusText(
        gpsFixState = if (activityPaused) "paused" else gpsFixState(),
        provider = lastLocation?.provider,
        acceptedAccuracyMetres = lastAccuracyMetres,
        observedAccuracyMetres = lastObservedAccuracyMetres,
    )
}