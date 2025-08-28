package com.example.scribbledash2.features.common.data.repository

import com.example.scribbledash2.features.common.data.datasource.AssetSvgDataSource
import com.example.scribbledash2.features.common.data.datasource.CacheDataSource
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.common.domain.repository.DrawingResourceRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of DrawingResourceRepository
 * Handles loading, caching, and managing drawing resources
 */
@Singleton
class DrawingResourceRepositoryImpl @Inject constructor(
    private val assetDataSource: AssetSvgDataSource,
    private val cacheDataSource: CacheDataSource
) : DrawingResourceRepository {

    /**
     * Ensure resources are loaded from assets if cache is empty and then return them.
     * Subsequent calls will return cached resources without reloading.
     */
    private suspend fun loadResourcesIfCacheEmpty(): List<DrawingResource> {
        val cached = cacheDataSource.getAllCachedResources()
        if (cached.isNotEmpty()) return cached

        assetDataSource.loadSvgResources()
        return cacheDataSource.getAllCachedResources()
    }

    override suspend fun loadAllResources(): List<DrawingResource> {
        return loadResourcesIfCacheEmpty()
    }

    override suspend fun getRandomResource(): DrawingResource? {
        val resources = loadResourcesIfCacheEmpty()
        return if (resources.isNotEmpty()) resources.random() else null
    }

    override suspend fun getResourceById(resourceId: String): DrawingResource? {
        return loadResourcesIfCacheEmpty().find { it.id == resourceId }
    }
}
