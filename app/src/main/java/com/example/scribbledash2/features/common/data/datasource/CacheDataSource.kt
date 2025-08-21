package com.example.scribbledash2.features.common.data.datasource

import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.common.domain.model.CacheStatus
import com.example.scribbledash2.features.common.domain.model.CacheConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap

/**
 * In-memory cache data source for DrawingResource objects
 * Manages caching, retrieval, and cache status tracking
 */
class CacheDataSource(
    private val cacheConfig: CacheConfig = CacheConfig()
) {

    // Thread-safe cache storage
    private val resourceCache = ConcurrentHashMap<String, DrawingResource>()
    private val cacheMetadata = ConcurrentHashMap<String, CacheMetadata>()

    // Cache status flow for observing cache state
    private val _cacheStatusFlow = MutableStateFlow<Map<String, CacheStatus>>(emptyMap())

    // Mutex for thread-safe cache operations
    private val cacheMutex = Mutex()

    /**
     * Cache a drawing resource with metadata tracking
     */
    suspend fun cacheResource(resource: DrawingResource): Boolean = cacheMutex.withLock {
        return try {
            // Check if cache is at capacity and remove oldest if needed
            if (resourceCache.size >= cacheConfig.maxMemoryCacheSize && !resourceCache.containsKey(resource.id)) {
                removeOldestCachedResource()
            }

            val currentTime = System.currentTimeMillis()

            // Store resource and metadata
            resourceCache[resource.id] = resource
            cacheMetadata[resource.id] = CacheMetadata(
                cachedAt = currentTime,
                lastAccessed = currentTime,
                accessCount = 1
            )

            // Update cache status
            updateCacheStatus(resource.id, CacheStatus.Valid(currentTime, currentTime))

            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Get a cached resource by ID
     */
    suspend fun getCachedResource(resourceId: String): DrawingResource? = cacheMutex.withLock {
        val resource = resourceCache[resourceId]

        if (resource != null) {
            // Update access metadata
            val metadata = cacheMetadata[resourceId]
            if (metadata != null) {
                val currentTime = System.currentTimeMillis()
                cacheMetadata[resourceId] = metadata.copy(
                    lastAccessed = currentTime,
                    accessCount = metadata.accessCount + 1
                )

                // Check if cache is still valid
                if (isCacheValid(metadata, currentTime)) {
                    updateCacheStatus(resourceId, CacheStatus.Valid(metadata.cachedAt, currentTime))
                } else {
                    updateCacheStatus(resourceId, CacheStatus.Expired(metadata.cachedAt, currentTime))
                    return null // Return null for expired cache
                }
            }
        }

        return resource
    }

    /**
     * Get all cached resources
     */
    suspend fun getAllCachedResources(): List<DrawingResource> = cacheMutex.withLock {
        val currentTime = System.currentTimeMillis()
        return resourceCache.values.filter { resource ->
            val metadata = cacheMetadata[resource.id]
            metadata != null && isCacheValid(metadata, currentTime)
        }
    }

    /**
     * Get all cached resources (alias for getAllCachedResources for compatibility)
     */
    suspend fun getCachedResources(): List<DrawingResource> = getAllCachedResources()

    /**
     * Cache multiple resources at once
     */
    suspend fun cacheResources(resources: List<DrawingResource>): Boolean {
        return try {
            resources.forEach { resource ->
                cacheResource(resource)
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Get cached resources by category
     */
    suspend fun getCachedResourcesByCategory(category: String): List<DrawingResource> = cacheMutex.withLock {
        val currentTime = System.currentTimeMillis()
        return resourceCache.values.filter { resource ->
            val metadata = cacheMetadata[resource.id]
            resource.category?.equals(category, ignoreCase = true) == true &&
            metadata != null &&
            isCacheValid(metadata, currentTime)
        }
    }

    /**
     * Search cached resources by query
     */
    suspend fun searchCachedResources(searchQuery: String): List<DrawingResource> = cacheMutex.withLock {
        val currentTime = System.currentTimeMillis()
        return resourceCache.values.filter { resource ->
            val metadata = cacheMetadata[resource.id]
            val matchesQuery = resource.name.contains(searchQuery, ignoreCase = true) ||
                             resource.id.contains(searchQuery, ignoreCase = true) ||
                             resource.category?.contains(searchQuery, ignoreCase = true) == true

            matchesQuery && metadata != null && isCacheValid(metadata, currentTime)
        }
    }

    /**
     * Remove a resource from cache
     */
    suspend fun removeResource(resourceId: String): Boolean = cacheMutex.withLock {
        val removed = resourceCache.remove(resourceId) != null
        cacheMetadata.remove(resourceId)

        if (removed) {
            updateCacheStatus(resourceId, CacheStatus.NotStarted)
        }

        return removed
    }

    /**
     * Clear all cached resources
     */
    suspend fun clearCache(): Boolean = cacheMutex.withLock {
        return try {
            resourceCache.clear()
            cacheMetadata.clear()
            _cacheStatusFlow.value = emptyMap()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Get cache status for a specific resource
     */
    fun getCacheStatus(resourceId: String): CacheStatus {
        val metadata = cacheMetadata[resourceId] ?: return CacheStatus.NotStarted
        val currentTime = System.currentTimeMillis()

        return if (isCacheValid(metadata, currentTime)) {
            CacheStatus.Valid(metadata.cachedAt, metadata.lastAccessed)
        } else {
            CacheStatus.Expired(metadata.cachedAt, currentTime)
        }
    }

    /**
     * Get cache status flow for observing cache state
     */
    fun getCacheStatusFlow(): Flow<Map<String, CacheStatus>> = _cacheStatusFlow.asStateFlow()

    /**
     * Get cache statistics
     */
    suspend fun getCacheStats(): CacheStats = cacheMutex.withLock {
        val currentTime = System.currentTimeMillis()
        val validResources = cacheMetadata.values.count { isCacheValid(it, currentTime) }
        val expiredResources = cacheMetadata.size - validResources

        return CacheStats(
            totalCached = resourceCache.size,
            validCached = validResources,
            expiredCached = expiredResources,
            cacheHitRatio = calculateCacheHitRatio(),
            memoryUsageBytes = estimateMemoryUsage()
        )
    }

    /**
     * Check if cached resource is still valid based on config
     */
    private fun isCacheValid(metadata: CacheMetadata, currentTime: Long): Boolean {
        return (currentTime - metadata.cachedAt) < cacheConfig.maxAgeMs
    }

    /**
     * Remove the oldest cached resource to make room for new ones
     */
    private fun removeOldestCachedResource() {
        val oldestEntry = cacheMetadata.minByOrNull { it.value.lastAccessed }
        oldestEntry?.let { (resourceId, _) ->
            resourceCache.remove(resourceId)
            cacheMetadata.remove(resourceId)
            updateCacheStatus(resourceId, CacheStatus.NotStarted)
        }
    }

    /**
     * Update cache status in the flow
     */
    private fun updateCacheStatus(resourceId: String, status: CacheStatus) {
        val currentStatuses = _cacheStatusFlow.value.toMutableMap()
        if (status is CacheStatus.NotStarted) {
            currentStatuses.remove(resourceId)
        } else {
            currentStatuses[resourceId] = status
        }
        _cacheStatusFlow.value = currentStatuses
    }

    /**
     * Calculate cache hit ratio for performance monitoring
     */
    private fun calculateCacheHitRatio(): Float {
        val totalAccesses = cacheMetadata.values.sumOf { it.accessCount }
        return if (totalAccesses > 0) {
            cacheMetadata.size.toFloat() / totalAccesses.toFloat()
        } else {
            0f
        }
    }

    /**
     * Estimate memory usage of cached resources
     */
    private fun estimateMemoryUsage(): Long {
        // Rough estimation - would need more precise calculation in production
        return resourceCache.size * 50L * 1024L // Assume ~50KB per resource
    }

    /**
     * Internal data class for tracking cache metadata
     */
    private data class CacheMetadata(
        val cachedAt: Long,
        val lastAccessed: Long,
        val accessCount: Int
    )
}

/**
 * Cache statistics data class
 */
data class CacheStats(
    val totalCached: Int,
    val validCached: Int,
    val expiredCached: Int,
    val cacheHitRatio: Float,
    val memoryUsageBytes: Long
)
