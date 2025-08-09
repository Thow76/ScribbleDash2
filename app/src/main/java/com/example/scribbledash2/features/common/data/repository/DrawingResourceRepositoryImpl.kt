package com.example.scribbledash2.features.common.data.repository

import com.example.scribbledash2.features.common.domain.repository.DrawingResourceRepository
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.common.domain.model.CacheStatus
import com.example.scribbledash2.features.common.data.datasource.AssetSvgDataSource
import com.example.scribbledash2.features.common.data.datasource.CacheDataSource
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Concrete implementation of DrawingResourceRepository
 * Coordinates between asset loading and caching data sources
 */
class DrawingResourceRepositoryImpl(
    private val assetDataSource: AssetSvgDataSource,
    private val cacheDataSource: CacheDataSource
) : DrawingResourceRepository {

    override suspend fun loadResourcesByDifficulty(difficulty: DifficultyOption): Flow<List<DrawingResource>> = flow {
        // Check cache first
        val cachedResources = cacheDataSource.getCachedResourcesByDifficulty(difficulty.id)
        if (cachedResources.isNotEmpty()) {
            emit(cachedResources)
            return@flow
        }

        // Load from assets if not in cache
        val resources = assetDataSource.loadResourcesByDifficulty(difficulty)

        // Cache the loaded resources
        resources.forEach { resource ->
            cacheDataSource.cacheResource(resource)
        }

        emit(resources)
    }

    override suspend fun loadAllResources(): Flow<List<DrawingResource>> = flow {
        // Check cache first
        val cachedResources = cacheDataSource.getAllCachedResources()
        if (cachedResources.isNotEmpty()) {
            emit(cachedResources)
            return@flow
        }

        // Load from assets if not in cache
        val resources = assetDataSource.loadAllResources()

        // Cache all loaded resources
        resources.forEach { resource ->
            cacheDataSource.cacheResource(resource)
        }

        emit(resources)
    }

    override suspend fun getResourceById(resourceId: String): DrawingResource? {
        // Check cache first
        val cachedResource = cacheDataSource.getCachedResource(resourceId)
        if (cachedResource != null) {
            return cachedResource
        }

        // Load from assets if not in cache
        val resource = assetDataSource.getResourceById(resourceId)

        // Cache if found
        resource?.let { cacheDataSource.cacheResource(it) }

        return resource
    }

    override fun getCachedResourcesStatus(): Flow<Map<String, CacheStatus>> {
        return cacheDataSource.getCacheStatusFlow()
    }

    override suspend fun cacheResource(resource: DrawingResource): Boolean {
        return cacheDataSource.cacheResource(resource)
    }

    override suspend fun removeCachedResource(resourceId: String): Boolean {
        return cacheDataSource.removeResource(resourceId)
    }

    override suspend fun clearAllCache(): Boolean {
        return cacheDataSource.clearCache()
    }

    override suspend fun getCacheStatus(resourceId: String): CacheStatus {
        return cacheDataSource.getCacheStatus(resourceId)
    }

    override suspend fun refreshCache(resourceIds: List<String>): Boolean {
        var allSuccessful = true

        resourceIds.forEach { resourceId ->
            try {
                // Remove from cache
                cacheDataSource.removeResource(resourceId)

                // Reload from assets
                val resource = assetDataSource.getResourceById(resourceId)

                if (resource != null) {
                    cacheDataSource.cacheResource(resource)
                } else {
                    allSuccessful = false
                }
            } catch (e: Exception) {
                allSuccessful = false
            }
        }

        return allSuccessful
    }

    override suspend fun getResourcesByCategory(category: String): Flow<List<DrawingResource>> = flow {
        // Check cache first
        val cachedResources = cacheDataSource.getCachedResourcesByCategory(category)
        if (cachedResources.isNotEmpty()) {
            emit(cachedResources)
            return@flow
        }

        // Load from assets if not in cache
        val resources = assetDataSource.getResourcesByCategory(category)

        // Cache the loaded resources
        resources.forEach { resource ->
            cacheDataSource.cacheResource(resource)
        }

        emit(resources)
    }

    override suspend fun searchResources(searchQuery: String): Flow<List<DrawingResource>> = flow {
        // For search, we combine cached and asset results
        val cachedResults = cacheDataSource.searchCachedResources(searchQuery)
        val assetResults = assetDataSource.searchResources(searchQuery)

        // Merge results and remove duplicates
        val allResults = (cachedResults + assetResults).distinctBy { it.id }

        // Cache any new results from assets
        assetResults.forEach { resource ->
            if (!cachedResults.any { it.id == resource.id }) {
                cacheDataSource.cacheResource(resource)
            }
        }

        emit(allResults)
    }

    override suspend fun getRandomResource(): DrawingResource? {
        // Try cache first for a random resource
        val cachedResources = cacheDataSource.getAllCachedResources()
        if (cachedResources.isNotEmpty()) {
            return cachedResources.randomOrNull()
        }

        // If no cached resources, get random from assets
        val randomResource = assetDataSource.getRandomResource()

        // Cache the resource if found
        randomResource?.let { cacheDataSource.cacheResource(it) }

        return randomResource
    }
}
