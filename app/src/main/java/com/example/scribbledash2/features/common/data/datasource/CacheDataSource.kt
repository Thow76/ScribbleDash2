package com.example.scribbledash2.features.common.data.datasource

import com.example.scribbledash2.features.common.domain.model.DrawingResource
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap

/**
 * Simplified in-memory cache for DrawingResource objects
 * Only loads resources once per session, no metadata or expiry
 */
class CacheDataSource {
    // Thread-safe cache storage
    private val resourceCache = ConcurrentHashMap<String, DrawingResource>()
    private val cacheMutex = Mutex()

    /**
     * Cache a drawing resource
     */
    suspend fun cacheResource(resource: DrawingResource): Boolean = cacheMutex.withLock {
        resourceCache[resource.id] = resource
        return true
    }

    /**
     * Get all cached resources
     */
    suspend fun getAllCachedResources(): List<DrawingResource> = cacheMutex.withLock {
        return resourceCache.values.toList()
    }

    /**
     * Remove a resource from cache
     */
    suspend fun removeResource(resourceId: String): Boolean = cacheMutex.withLock {
        return resourceCache.remove(resourceId) != null
    }

    /**
     * Clear all cached resources
     */
    suspend fun clearCache(): Boolean = cacheMutex.withLock {
        resourceCache.clear()
        return true
    }
}
