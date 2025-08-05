package com.example.scribbledash2.features.common.domain.usecase

import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.common.domain.model.CacheStatus
import com.example.scribbledash2.features.common.domain.repository.DrawingResourceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * Use case for managing cached resources with business logic
 * Handles cache validation, cleanup, and retrieval operations
 */
class GetCachedResourcesUseCase(
    private val repository: DrawingResourceRepository
) {

    /**
     * Get all cached resources with their status
     * @param includeExpired Whether to include expired cache entries
     * @return Flow of map containing resource ID to cache status
     */
    fun execute(includeExpired: Boolean = false): Flow<Result<Map<String, CacheStatus>>> {
        return repository.getCachedResourcesStatus()
            .map { cacheMap ->
                val filteredCache = if (includeExpired) {
                    cacheMap
                } else {
                    cacheMap.filterValues { status ->
                        when (status) {
                            is CacheStatus.Valid -> true
                            is CacheStatus.Loading -> true
                            is CacheStatus.Error -> false
                            is CacheStatus.Expired -> false
                            is CacheStatus.Loaded -> true
                            is CacheStatus.NotStarted -> false
                            is CacheStatus.PartiallyLoaded -> true
                        }
                    }
                }
                Result.success(filteredCache)
            }
            .catch { exception ->
                emit(Result.failure(exception))
            }
    }

    /**
     * Get cache status for a specific resource
     * @param resourceId The ID of the resource to check
     * @return Result containing the cache status
     */
    suspend fun executeForResource(resourceId: String): Result<CacheStatus> {
        return try {
            if (resourceId.isBlank()) {
                Result.failure(IllegalArgumentException("Resource ID cannot be blank"))
            } else {
                val status = repository.getCacheStatus(resourceId)
                Result.success(status)
            }
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    /**
     * Cache a resource with validation
     * @param resource The drawing resource to cache
     * @return Result of the caching operation
     */
    suspend fun cacheResource(resource: DrawingResource): Result<Boolean> {
        return try {
            // Validate resource before caching
            if (resource.id.isBlank()) {
                Result.failure(IllegalArgumentException("Resource ID cannot be blank"))
            } else if (resource.paths.isEmpty()) {
                Result.failure(IllegalArgumentException("Resource must have at least one path"))
            } else {
                val success = repository.cacheResource(resource)
                Result.success(success)
            }
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    /**
     * Remove a resource from cache with validation
     * @param resourceId The ID of the resource to remove
     * @return Result of the removal operation
     */
    suspend fun removeCachedResource(resourceId: String): Result<Boolean> {
        return try {
            if (resourceId.isBlank()) {
                Result.failure(IllegalArgumentException("Resource ID cannot be blank"))
            } else {
                val success = repository.removeCachedResource(resourceId)
                Result.success(success)
            }
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    /**
     * Clear all cached resources
     * @return Result of the clear operation
     */
    suspend fun clearAllCache(): Result<Boolean> {
        return try {
            val success = repository.clearAllCache()
            Result.success(success)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    /**
     * Refresh cache for specific resources with validation
     * @param resourceIds List of resource IDs to refresh
     * @return Result of the refresh operation
     */
    suspend fun refreshCache(resourceIds: List<String>): Result<Boolean> {
        return try {
            if (resourceIds.isEmpty()) {
                Result.failure(IllegalArgumentException("Resource IDs list cannot be empty"))
            } else if (resourceIds.any { it.isBlank() }) {
                Result.failure(IllegalArgumentException("Resource IDs cannot be blank"))
            } else {
                val success = repository.refreshCache(resourceIds)
                Result.success(success)
            }
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    /**
     * Get expired cache entries for cleanup
     * @return Flow of map containing expired resource IDs to their cache status
     */
    fun getExpiredCacheEntries(): Flow<Result<Map<String, CacheStatus>>> {
        return repository.getCachedResourcesStatus()
            .map { cacheMap ->
                val expiredEntries = cacheMap.filterValues { status ->
                    status is CacheStatus.Expired
                }
                Result.success(expiredEntries)
            }
            .catch { exception ->
                emit(Result.failure(exception))
            }
    }

    /**
     * Cleanup expired cache entries automatically
     * @return Result of the cleanup operation with count of removed entries
     */
    suspend fun cleanupExpiredCache(): Result<Int> {
        return try {
            val expiredEntries = repository.getCachedResourcesStatus()
                .map { cacheMap ->
                    cacheMap.filterValues { status ->
                        status is CacheStatus.Expired
                    }.keys.toList()
                }

            var removedCount = 0
            expiredEntries.collect { expiredIds ->
                expiredIds.forEach { resourceId ->
                    if (repository.removeCachedResource(resourceId)) {
                        removedCount++
                    }
                }
            }

            Result.success(removedCount)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
