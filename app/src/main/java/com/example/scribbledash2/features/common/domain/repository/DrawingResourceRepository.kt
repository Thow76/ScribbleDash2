package com.example.scribbledash2.features.common.domain.repository

import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.common.domain.model.CacheStatus
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for managing drawing resources and their caching
 * Abstracts data source operations for SVG resources, caching, and retrieval
 */
interface DrawingResourceRepository {

    /**
     * Load drawing resources from assets based on difficulty level
     * @param difficulty The difficulty level to filter resources
     * @return Flow of list of drawing resources
     */
    suspend fun loadResourcesByDifficulty(difficulty: DifficultyOption): Flow<List<DrawingResource>>

    /**
     * Load all available drawing resources
     * @return Flow of list of all drawing resources
     */
    suspend fun loadAllResources(): Flow<List<DrawingResource>>

    /**
     * Get a specific drawing resource by ID
     * @param resourceId The unique identifier for the resource
     * @return The drawing resource if found, null otherwise
     */
    suspend fun getResourceById(resourceId: String): DrawingResource?

    /**
     * Get cached resources with their cache status
     * @return Flow of map containing resource ID to cache status
     */
    fun getCachedResourcesStatus(): Flow<Map<String, CacheStatus>>

    /**
     * Cache a drawing resource for offline access
     * @param resource The drawing resource to cache
     * @return Success status of the caching operation
     */
    suspend fun cacheResource(resource: DrawingResource): Boolean

    /**
     * Remove a resource from cache
     * @param resourceId The ID of the resource to remove from cache
     * @return Success status of the removal operation
     */
    suspend fun removeCachedResource(resourceId: String): Boolean

    /**
     * Clear all cached resources
     * @return Success status of the clear operation
     */
    suspend fun clearAllCache(): Boolean

    /**
     * Check if a resource is cached and valid
     * @param resourceId The ID of the resource to check
     * @return Cache status of the resource
     */
    suspend fun getCacheStatus(resourceId: String): CacheStatus

    /**
     * Refresh cache for specific resources
     * @param resourceIds List of resource IDs to refresh
     * @return Success status of the refresh operation
     */
    suspend fun refreshCache(resourceIds: List<String>): Boolean

    /**
     * Get resources by category
     * @param category The category to filter by
     * @return Flow of list of drawing resources in the category
     */
    suspend fun getResourcesByCategory(category: String): Flow<List<DrawingResource>>

    /**
     * Search resources by name or partial name match
     * @param searchQuery The search term
     * @return Flow of list of matching drawing resources
     */
    suspend fun searchResources(searchQuery: String): Flow<List<DrawingResource>>

    /**
     * Get a random drawing resource from available assets
     * Useful for current flat structure implementation
     * @return A random drawing resource, or null if none available
     */
    suspend fun getRandomResource(): DrawingResource?
}
