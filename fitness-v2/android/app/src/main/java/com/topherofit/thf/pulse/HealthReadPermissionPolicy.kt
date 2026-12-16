package com.topherofit.thf.pulse

/** Core Health Connect record families that can be read independently under partial consent. */
enum class HealthReadMetric {
    STEPS,
    EXERCISE_SESSIONS,
    DISTANCE,
    ACTIVE_CALORIES,
}

/**
 * A permission-derived read plan. It never infers access from provider availability or from
 * another metric's grant. Missing permission is distinct from an allowed read that returns zero.
 *
 * Invalid mappings fail closed: a missing, blank, or reused permission identifier cannot grant
 * access to a metric, and prevents the plan from reporting that all core read permissions exist.
 */
data class HealthReadPermissionPlan internal constructor(
    val readableMetrics: Set<HealthReadMetric>,
    val missingPermissions: Set<String>,
    val invalidMappings: Set<HealthReadMetric> = emptySet(),
) {
    val hasAnyReadPermission: Boolean
        get() = readableMetrics.isNotEmpty()

    val hasAllReadPermissions: Boolean
        get() = missingPermissions.isEmpty() && invalidMappings.isEmpty()

    fun canRead(metric: HealthReadMetric): Boolean = metric in readableMetrics

    /** Returns null for a missing permission while preserving a real zero from an allowed read. */
    fun <T> valueIfReadable(metric: HealthReadMetric, value: T): T? =
        if (canRead(metric)) value else null
}

object HealthReadPermissionPolicy {
    fun plan(
        grantedPermissions: Set<String>,
        permissionByMetric: Map<HealthReadMetric, String>,
    ): HealthReadPermissionPlan {
        val readable = linkedSetOf<HealthReadMetric>()
        val missing = linkedSetOf<String>()
        val invalid = linkedSetOf<HealthReadMetric>()

        // A single granted identifier must never unlock more than one Health record family.
        val ambiguousPermissions = permissionByMetric.entries
            .filter { it.value.isNotBlank() }
            .groupBy { it.value }
            .filterValues { it.size > 1 }
            .keys

        // Iterate the complete core metric set, not only entries supplied by the caller.
        // Otherwise an incomplete map would incorrectly make hasAllReadPermissions true.
        HealthReadMetric.values().forEach { metric ->
            val permission = permissionByMetric[metric]
            when {
                permission.isNullOrBlank() -> invalid += metric
                permission in ambiguousPermissions -> invalid += metric
                permission in grantedPermissions -> readable += metric
                else -> missing += permission
            }
        }

        return HealthReadPermissionPlan(
            readableMetrics = readable.toSet(),
            missingPermissions = missing.toSet(),
            invalidMappings = invalid.toSet(),
        )
    }
}
