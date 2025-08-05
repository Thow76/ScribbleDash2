package com.example.scribbledash2.features.common.domain.model

/**
 * Represents the loading and caching status of drawing resources.
 * Used to implement the Setup requirement: "Cache loaded resources (skip reload if already done)"
 */
sealed class CacheStatus {
    /**
     * Initial state - no loading has been attempted
     */
    object NotStarted : CacheStatus()

    /**
     * Currently loading SVG resources into path lists
     */
    data class Loading(
        val progress: Float = 0f, // 0.0 to 1.0
        val currentlyLoading: String? = null // Name of resource being processed
    ) : CacheStatus()

    /**
     * All resources have been successfully loaded and cached
     */
    data class Loaded(
        val resourceCount: Int,
        val loadTimeMs: Long,
        val lastUpdateTime: Long = System.currentTimeMillis()
    ) : CacheStatus()

    /**
     * Loading failed completely - no resources available
     */
    data class Error(
        val message: String,
        val cause: Throwable? = null,
        val retryCount: Int = 0
    ) : CacheStatus()

    /**
     * Some resources loaded successfully, others failed
     * App can still function with reduced content
     */
    data class PartiallyLoaded(
        val loadedCount: Int,
        val totalCount: Int,
        val failedResources: List<String> = emptyList(),
        val lastUpdateTime: Long = System.currentTimeMillis()
    ) : CacheStatus()

    /**
     * Resource is cached and valid for use
     */
    data class Valid(
        val cachedAt: Long,
        val lastAccessed: Long = System.currentTimeMillis()
    ) : CacheStatus()

    /**
     * Cached resource has expired and needs refresh
     */
    data class Expired(
        val cachedAt: Long,
        val expiredAt: Long = System.currentTimeMillis()
    ) : CacheStatus()
}

/**
 * Configuration for cache behavior and validation
 */
data class CacheConfig(
    val maxAgeMs: Long = 24 * 60 * 60 * 1000L, // 24 hours default
    val enableDiskCache: Boolean = true,
    val enableMemoryCache: Boolean = true,
    val maxMemoryCacheSize: Int = 100, // Max number of DrawingResource objects in memory
    val retryAttempts: Int = 3
)

/**
 * Helper class to validate if cached resources are still valid
 */
data class CacheValidation(
    val isValid: Boolean,
    val lastValidationTime: Long,
    val reason: String? = null
) {
    companion object {
        /**
         * Create a valid cache validation result
         */
        fun valid(): CacheValidation = CacheValidation(
            isValid = true,
            lastValidationTime = System.currentTimeMillis()
        )

        /**
         * Create an invalid cache validation result with reason
         */
        fun invalid(reason: String): CacheValidation = CacheValidation(
            isValid = false,
            lastValidationTime = System.currentTimeMillis(),
            reason = reason
        )

        /**
         * Validate cache based on age and configuration
         */
        fun validateAge(lastUpdateTime: Long, config: CacheConfig): CacheValidation {
            val currentTime = System.currentTimeMillis()
            val age = currentTime - lastUpdateTime

            return if (age <= config.maxAgeMs) {
                valid()
            } else {
                invalid("Cache expired: ${age}ms > ${config.maxAgeMs}ms")
            }
        }
    }
}

/**
 * Extension functions for CacheStatus to provide convenient state checks
 */
fun CacheStatus.isLoaded(): Boolean = this is CacheStatus.Loaded || this is CacheStatus.PartiallyLoaded

fun CacheStatus.canSkipReload(): Boolean = when (this) {
    is CacheStatus.Loaded -> true
    is CacheStatus.PartiallyLoaded -> loadedCount > 0
    else -> false
}

fun CacheStatus.getLoadedResourceCount(): Int = when (this) {
    is CacheStatus.Loaded -> resourceCount
    is CacheStatus.PartiallyLoaded -> loadedCount
    else -> 0
}

fun CacheStatus.hasErrors(): Boolean = this is CacheStatus.Error ||
    (this is CacheStatus.PartiallyLoaded && failedResources.isNotEmpty())

fun CacheStatus.getErrorMessage(): String? = when (this) {
    is CacheStatus.Error -> message
    is CacheStatus.PartiallyLoaded -> if (failedResources.isNotEmpty()) {
        "Failed to load ${failedResources.size} resources: ${failedResources.joinToString(", ")}"
    } else null
    else -> null
}
