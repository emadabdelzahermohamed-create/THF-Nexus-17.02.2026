package com.topherofit.thf.pulse

import android.content.Context
import android.os.Build
import android.os.ext.SdkExtensions
import androidx.core.content.ContextCompat
import java.lang.reflect.Proxy
import java.util.concurrent.Executor
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Resolves the system-owned Health Connect DataOrigin for on-device steps without adding
 * permissions. The framework API is available on API 37 or API 34+ with U Extension 22.
 *
 * Reflection keeps the app buildable with the currently pinned compile SDK/Jetpack client,
 * where this framework method is not yet surfaced by the Health Connect Jetpack library.
 * Any unavailable API, permission error or callback failure returns null; callers must then
 * leave an unknown synthetic origin unverified.
 */
internal object HealthConnectDeviceDataSourceResolver {
    private const val HEALTH_CONNECT_MANAGER_CLASS = "android.health.connect.HealthConnectManager"
    private const val OUTCOME_RECEIVER_CLASS = "android.os.OutcomeReceiver"
    private const val CURRENT_DEVICE_SOURCE_METHOD = "getCurrentDeviceDataSource"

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

    internal fun extractPackageName(dataSource: Any?): String? {
        if (dataSource == null) return null
        val origin = runCatching {
            dataSource.javaClass.getMethod("getDeviceDataOrigin").invoke(dataSource)
        }.getOrNull() ?: return null
        return runCatching {
            origin.javaClass.getMethod("getPackageName").invoke(origin) as? String
        }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    private fun isApiAvailable(): Boolean {
        if (Build.VERSION.SDK_INT >= 37) return true
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
            runCatching {
                SdkExtensions.getExtensionVersion(Build.VERSION_CODES.UPSIDE_DOWN_CAKE) >= 22
            }.getOrDefault(false)
    }
}
