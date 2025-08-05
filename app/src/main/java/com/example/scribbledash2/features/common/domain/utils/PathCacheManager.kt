package com.example.scribbledash2.features.common.domain.utils

import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.common.domain.model.CacheStatus
import com.example.scribbledash2.features.common.domain.model.CacheConfig
import com.example.scribbledash2.features.common.domain.model.CacheValidation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap

/**
 * Manager for caching DrawingResource objects with lifecycle management
 * Handles memory and disk cache operations, validation, and cleanup
 */
class PathCacheManager {

    private val memoryCache = ConcurrentHashMap<String, CachedResource>()
    private val cacheConfig = CacheConfig()
    private val mutex = Mutex()

    private val _cacheStatus = MutableStateFlow<Map<String, CacheStatus>>(emptyMap())
    val cacheStatus: StateFlow<Map<String, CacheStatus>> = _cacheStatus.asStateFlow()

    /**
     * Internal data class for cached resources with metadata
     */
    private data class CachedResource(
        val resource: DrawingResource,
        val cachedAt: Long,
        val lastAccessed: Long,
        val accessCount: Int = 1
    )

    /**
     * Cache a drawing resource with timestamp and access tracking
     * @param resource The drawing resource to cache
     * @return Success status of the caching operation
     */
    suspend fun cacheResource(resource: DrawingResource): Boolean {
        return mutex.withLock {
            try {
                val currentTime = System.currentTimeMillis()
                val cachedResource = CachedResource(
                    resource = resource,
                    cachedAt = currentTime,
                    lastAccessed = currentTime
                )

                // Check memory cache size limit
                if (memoryCache.size >= cacheConfig.maxMemoryCacheSize) {
                    evictLeastRecentlyUsed()
                }

                memoryCache[resource.id] = cachedResource
                updateCacheStatus(resource.id, CacheStatus.Valid(currentTime))
                true
            } catch (e: Exception) {
                updateCacheStatus(resource.id, CacheStatus.Error(e.message ?: "Unknown caching error"))
                false
            }
        }
    }

    /**
     * Retrieve a cached resource by ID
     * @param resourceId The unique identifier for the resource
     * @return The cached drawing resource or null if not found/expired
     */
    suspend fun getCachedResource(resourceId: String): DrawingResource? {
        return mutex.withLock {
            val cached = memoryCache[resourceId]
            if (cached != null) {
                val currentTime = System.currentTimeMillis()

                // Check if cache entry is expired
                if (currentTime - cached.cachedAt > cacheConfig.maxAgeMs) {
                    memoryCache.remove(resourceId)
                    updateCacheStatus(resourceId, CacheStatus.Expired(cached.cachedAt))
                    return@withLock null
                }

                // Update last accessed time and increment access count
                val updatedCached = cached.copy(
                    lastAccessed = currentTime,
                    accessCount = cached.accessCount + 1
                )
                memoryCache[resourceId] = updatedCached

                cached.resource
            } else {
                null
            }
        }
    }

    /**
     * Get cache status for a specific resource
     * @param resourceId The unique identifier for the resource
     * @return Current cache status of the resource
     */
    suspend fun getCacheStatus(resourceId: String): CacheStatus {
        return mutex.withLock {
            val cached = memoryCache[resourceId]
            if (cached != null) {
                val currentTime = System.currentTimeMillis()
                if (currentTime - cached.cachedAt > cacheConfig.maxAgeMs) {
                    CacheStatus.Expired(cached.cachedAt)
                } else {
                    CacheStatus.Valid(cached.cachedAt)
                }
            } else {
                CacheStatus.Error("Resource not found in cache")
            }
        }
    }

    /**
     * Remove a specific resource from cache
     * @param resourceId The unique identifier for the resource to remove
     * @return Success status of the removal operation
     */
    suspend fun removeCachedResource(resourceId: String): Boolean {
        return mutex.withLock {
            val removed = memoryCache.remove(resourceId) != null
            if (removed) {
                updateCacheStatus(resourceId, null) // Remove from status map
            }
            removed
        }
    }

    /**
     * Clear all cached resources
     * @return Success status of the clear operation
     */
    suspend fun clearAllCache(): Boolean {
        return mutex.withLock {
            try {
                memoryCache.clear()
                _cacheStatus.value = emptyMap()
                true
            } catch (e: Exception) {
                false
            }
        }
    }

    /**
     * Get all currently cached resource IDs with their status
     * @return Map of resource ID to cache status
     */
    suspend fun getAllCacheStatus(): Map<String, CacheStatus> {
        return mutex.withLock {
            val currentTime = System.currentTimeMillis()
            val statusMap = mutableMapOf<String, CacheStatus>()

            memoryCache.forEach { (id, cached) ->
                val status = if (currentTime - cached.cachedAt > cacheConfig.maxAgeMs) {
                    CacheStatus.Expired(cached.cachedAt)
                } else {
                    CacheStatus.Valid(cached.cachedAt)
                }
                statusMap[id] = status
            }

            statusMap
        }
    }

    /**
     * Refresh cache for specific resources
     * @param resourceIds List of resource IDs to refresh
     * @return Success status of the refresh operation
     */
    suspend fun refreshCache(resourceIds: List<String>): Boolean {
        return mutex.withLock {
            try {
                var allSuccessful = true
                val currentTime = System.currentTimeMillis()

                resourceIds.forEach { resourceId ->
                    val cached = memoryCache[resourceId]
                    if (cached != null) {
                        // Update the cached timestamp to refresh the entry
                        val refreshedCache = cached.copy(
                            cachedAt = currentTime,
                            lastAccessed = currentTime
                        )
                        memoryCache[resourceId] = refreshedCache
                        updateCacheStatus(resourceId, CacheStatus.Valid(currentTime))
                    } else {
                        allSuccessful = false
                    }
                }

                allSuccessful
            } catch (e: Exception) {
                false
            }
        }
    }

    /**
     * Cleanup expired cache entries
     * @return Number of entries removed
     */
    suspend fun cleanupExpiredEntries(): Int {
        return mutex.withLock {
            val currentTime = System.currentTimeMillis()
            var removedCount = 0

            val expiredIds = memoryCache.filter { (_, cached) ->
                currentTime - cached.cachedAt > cacheConfig.maxAgeMs
            }.keys

            expiredIds.forEach { id ->
                memoryCache.remove(id)
                updateCacheStatus(id, null)
                removedCount++
            }

            removedCount
        }
    }

    /**
     * Get cache statistics for monitoring and debugging
     * @return Map containing cache statistics
     */
    suspend fun getCacheStatistics(): Map<String, Any> {
        return mutex.withLock {
            val currentTime = System.currentTimeMillis()
            val validEntries = memoryCache.count { (_, cached) ->
                currentTime - cached.cachedAt <= cacheConfig.maxAgeMs
            }
            val expiredEntries = memoryCache.size - validEntries
            val totalAccessCount = memoryCache.values.sumOf { it.accessCount }

            mapOf(
                "totalEntries" to memoryCache.size,
                "validEntries" to validEntries,
                "expiredEntries" to expiredEntries,
                "maxCacheSize" to cacheConfig.maxMemoryCacheSize,
                "cacheUtilization" to (memoryCache.size.toDouble() / cacheConfig.maxMemoryCacheSize * 100),
                "totalAccessCount" to totalAccessCount,
                "averageAccessCount" to if (memoryCache.isNotEmpty()) totalAccessCount.toDouble() / memoryCache.size else 0.0
            )
        }
    }

    /**
     * Validate cache integrity and return validation result
     * @return CacheValidation result with status and details
     */
    suspend fun validateCache(): CacheValidation {
        return mutex.withLock {
            try {
                val currentTime = System.currentTimeMillis()
                var isValid = true
                val issues = mutableListOf<String>()

                // Check for corrupted entries
                memoryCache.forEach { (id, cached) ->
                    if (cached.resource.id != id) {
                        issues.add("Resource ID mismatch for entry: $id")
                        isValid = false
                    }

                    if (cached.resource.paths.isEmpty()) {
                        issues.add("Empty paths for resource: $id")
                        isValid = false
                    }
                }

                // Check cache size limits
                if (memoryCache.size > cacheConfig.maxMemoryCacheSize) {
                    issues.add("Cache size exceeds maximum limit")
                    isValid = false
                }

                CacheValidation(
                    isValid = isValid,
                    lastValidationTime = currentTime,
                    reason = if (issues.isNotEmpty()) issues.joinToString("; ") else null
                )
            } catch (e: Exception) {
                CacheValidation(
                    isValid = false,
                    lastValidationTime = System.currentTimeMillis(),
                    reason = "Validation failed: ${e.message}"
                )
            }
        }
    }

    /**
     * Evict least recently used cache entry to make space
     */
    private fun evictLeastRecentlyUsed() {
        val lruEntry = memoryCache.minByOrNull { it.value.lastAccessed }
        lruEntry?.let { (id, _) ->
            memoryCache.remove(id)
            updateCacheStatus(id, null)
        }
    }

    /**
     * Update cache status in the StateFlow
     */
    private fun updateCacheStatus(resourceId: String, status: CacheStatus?) {
        val currentStatus = _cacheStatus.value.toMutableMap()
        if (status != null) {
            currentStatus[resourceId] = status
        } else {
            currentStatus.remove(resourceId)
        }
        _cacheStatus.value = currentStatus
    }
}
