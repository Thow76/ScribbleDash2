package com.example.scribbledash2.features.common.data.repository

import android.util.Log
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

    companion object {
        private const val TAG = "DrawingResourceRepo"
    }

    /**
     * Ensure resources are loaded from assets if cache is empty and then return them.
     * Subsequent calls will return cached resources without reloading.
     */
    private suspend fun loadResourcesIfCacheEmpty(): List<DrawingResource> {
        val cached = cacheDataSource.getAllCachedResources()
        if (cached.isNotEmpty()) {
            Log.d(TAG, "Returning ${cached.size} drawing resources from cache")
            return cached
        }

        Log.d(TAG, "Cache empty. Loading drawing resources from assets")
        assetDataSource.loadSvgResources()
        val refreshed = cacheDataSource.getAllCachedResources()
        Log.d(TAG, "Loaded ${refreshed.size} drawing resources into cache")
        return refreshed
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
