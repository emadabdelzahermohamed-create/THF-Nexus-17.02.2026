package com.topherofit.thf.pulse

import android.content.Context
import android.os.Build
import android.os.ext.SdkExtensions
import androidx.core.content.ContextCompat
import androidx.health.connect.client.records.metadata.Device
import java.lang.reflect.Proxy
import java.util.concurrent.Executor
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Privacy-minimal evidence returned by Health Connect's system-managed device registry.
 * The raw SPN is used only for exact in-memory record matching and is never sent to the UI.
 */
internal data class SystemManagedDeviceSourceEvidence(
    val packageName: String,
    val deviceType: Int,
    val exerciseSessionRecordAvailable: Boolean,
    val exerciseSessionRecordUserEnabled: Boolean,
)

/**
 * Resolves Health Connect system-owned device origins without adding permissions.
 *
 * The framework APIs are available on API 37 or API 34+ with U Extension 22. Reflection keeps
 * the app buildable with the currently pinned compile SDK/Jetpack client. Any unavailable API,
 * permission error or callback failure returns empty evidence; callers must fail closed.
 */
internal object HealthConnectDeviceDataSourceResolver {
    private const val HEALTH_CONNECT_MANAGER_CLASS = "android.health.connect.HealthConnectManager"
    private const val OUTCOME_RECEIVER_CLASS = "android.os.OutcomeReceiver"
    private const val CURRENT_DEVICE_SOURCE_METHOD = "getCurrentDeviceDataSource"
    private const val DEVICE_DATA_SOURCES_METHOD = "getDeviceDataSources"
    private const val PLATFORM_EXERCISE_SESSION_RECORD_CLASS =
        "android.health.connect.datatypes.ExerciseSessionRecord"

    suspend fun currentDeviceStepsSourcePackage(context: Context): String? {
        if (!isApiAvailable()) return null

        val managerClass = runCatching { Class.forName(HEALTH_CONNECT_MANAGER_CLASS) }.getOrNull()
            ?: return null
        val outcomeReceiverClass = runCatching { Class.forName(OUTCOME_RECEIVER_CLASS) }.getOrNull()
            ?: return null
        @Suppress("UNCHECKED_CAST")
        val manager = runCatching {
            context.getSystemService(managerClass as Class<Any>)
        }.getOrNull() ?: return null

        return suspendCancellableCoroutine { continuation ->
            val completed = AtomicBoolean(false)
            fun complete(value: String?) {
                if (completed.compareAndSet(false, true) && continuation.isActive) {
                    continuation.resume(value)
                }
            }

            val receiver = try {
                Proxy.newProxyInstance(
                    outcomeReceiverClass.classLoader,
                    arrayOf(outcomeReceiverClass),
                ) { proxy, method, args ->
                    when (method.name) {
                        "onResult" -> complete(extractPackageName(args?.getOrNull(0)))
                        "onError" -> complete(null)
                        "toString" -> return@newProxyInstance "CurrentDeviceDataSourceOutcomeReceiver"
                        "hashCode" -> return@newProxyInstance System.identityHashCode(proxy)
                        "equals" -> return@newProxyInstance proxy === args?.getOrNull(0)
                    }
                    null
                }
            } catch (_: RuntimeException) {
                complete(null)
                return@suspendCancellableCoroutine
            }

            try {
                val method = managerClass.getMethod(
                    CURRENT_DEVICE_SOURCE_METHOD,
                    Executor::class.java,
                    outcomeReceiverClass,
                )
                method.invoke(manager, ContextCompat.getMainExecutor(context), receiver)
            } catch (_: Exception) {
                complete(null)
            } catch (_: LinkageError) {
                complete(null)
            }
        }
    }

    /**
     * Reads system-managed device metadata only when the caller has already granted a relevant
     * Health Connect read permission. The repository calls this only with READ_EXERCISE granted.
     */
    suspend fun systemManagedDeviceSources(context: Context): List<SystemManagedDeviceSourceEvidence> {
        if (!isApiAvailable()) return emptyList()

        val managerClass = runCatching { Class.forName(HEALTH_CONNECT_MANAGER_CLASS) }.getOrNull()
            ?: return emptyList()
        val outcomeReceiverClass = runCatching { Class.forName(OUTCOME_RECEIVER_CLASS) }.getOrNull()
            ?: return emptyList()
        @Suppress("UNCHECKED_CAST")
        val manager = runCatching {
            context.getSystemService(managerClass as Class<Any>)
        }.getOrNull() ?: return emptyList()

        return suspendCancellableCoroutine { continuation ->
            val completed = AtomicBoolean(false)
            fun complete(value: List<SystemManagedDeviceSourceEvidence>) {
                if (completed.compareAndSet(false, true) && continuation.isActive) {
                    continuation.resume(value)
                }
            }

            val receiver = try {
                Proxy.newProxyInstance(
                    outcomeReceiverClass.classLoader,
                    arrayOf(outcomeReceiverClass),
                ) { proxy, method, args ->
                    when (method.name) {
                        "onResult" -> complete(
                            extractSystemManagedDeviceSources(args?.getOrNull(0)),
                        )
                        "onError" -> complete(emptyList())
                        "toString" -> return@newProxyInstance "DeviceDataSourcesOutcomeReceiver"
                        "hashCode" -> return@newProxyInstance System.identityHashCode(proxy)
                        "equals" -> return@newProxyInstance proxy === args?.getOrNull(0)
                    }
                    null
                }
            } catch (_: RuntimeException) {
                complete(emptyList())
                return@suspendCancellableCoroutine
            }

            try {
                val method = managerClass.getMethod(
                    DEVICE_DATA_SOURCES_METHOD,
                    Executor::class.java,
                    outcomeReceiverClass,
                )
                method.invoke(manager, ContextCompat.getMainExecutor(context), receiver)
            } catch (_: Exception) {
                complete(emptyList())
            } catch (_: LinkageError) {
                complete(emptyList())
            }
        }
    }

    internal fun extractPackageName(dataSource: Any?): String? {
        if (dataSource == null) return null
        val origin = runCatching {
            dataSource.javaClass.getMethod("getDeviceDataOrigin").invoke(dataSource)
        }.getOrNull() ?: return null
        return runCatching {
            origin.javaClass.getMethod("getPackageName").invoke(origin) as? String
        }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    internal fun extractSystemManagedDeviceSources(
        response: Any?,
        exerciseSessionRecordClassName: String = PLATFORM_EXERCISE_SESSION_RECORD_CLASS,
    ): List<SystemManagedDeviceSourceEvidence> {
        if (response == null) return emptyList()
        val rawSources = runCatching {
            response.javaClass.getMethod("getDeviceDataSources").invoke(response) as? Iterable<*>
        }.getOrNull() ?: return emptyList()

        return rawSources.mapNotNull { source ->
            if (source == null) return@mapNotNull null
            val packageName = extractPackageName(source) ?: return@mapNotNull null
            val deviceType = extractDeviceType(source) ?: return@mapNotNull null
            val typeSources = runCatching {
                source.javaClass.getMethod("getDeviceDataTypeSources").invoke(source) as? Iterable<*>
            }.getOrNull() ?: return@mapNotNull null
            val exerciseSource = typeSources.firstOrNull { typeSource ->
                typeSource != null && extractDataTypeName(typeSource) == exerciseSessionRecordClassName
            } ?: return@mapNotNull null

            SystemManagedDeviceSourceEvidence(
                packageName = packageName,
                deviceType = deviceType,
                exerciseSessionRecordAvailable = extractBoolean(exerciseSource, "isAvailable"),
                exerciseSessionRecordUserEnabled = extractBoolean(exerciseSource, "isUserEnabled"),
            )
        }
    }

    internal fun isVerifiedSwimmingDeviceSource(
        rawPackageName: String,
        recordDeviceType: Int?,
        sources: List<SystemManagedDeviceSourceEvidence>,
    ): Boolean {
        if (rawPackageName.isBlank()) return false
        if (recordDeviceType != Device.TYPE_WATCH && recordDeviceType != Device.TYPE_FITNESS_BAND) {
            return false
        }
        return sources.any { source ->
            source.packageName == rawPackageName &&
                source.deviceType == recordDeviceType &&
                // isAvailable is a current connection state; a disconnected watch must not
                // invalidate a previously recorded session. User-enabled state is the consent gate.
                source.exerciseSessionRecordUserEnabled
        }
    }

    private fun extractDeviceType(dataSource: Any): Int? {
        val device = runCatching {
            dataSource.javaClass.getMethod("getDevice").invoke(dataSource)
        }.getOrNull() ?: return null
        return runCatching {
            (device.javaClass.getMethod("getType").invoke(device) as? Number)?.toInt()
        }.getOrNull()
    }

    private fun extractDataTypeName(typeSource: Any): String? {
        val dataType = runCatching {
            typeSource.javaClass.getMethod("getDataType").invoke(typeSource)
        }.getOrNull() as? Class<*> ?: return null
        return dataType.name
    }

    private fun extractBoolean(target: Any, methodName: String): Boolean =
        runCatching {
            target.javaClass.getMethod(methodName).invoke(target) as? Boolean
        }.getOrNull() ?: false

    private fun isApiAvailable(): Boolean {
        if (Build.VERSION.SDK_INT >= 37) return true
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
            runCatching {
                SdkExtensions.getExtensionVersion(Build.VERSION_CODES.UPSIDE_DOWN_CAKE) >= 22
            }.getOrDefault(false)
    }
}
