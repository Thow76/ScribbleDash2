package com.example.scribbledash2.features.common.data.repository

import com.example.scribbledash2.features.common.data.datasource.AssetSvgDataSource
import com.example.scribbledash2.features.common.data.datasource.CacheDataSource
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.common.domain.repository.DrawingResourceRepository
import javax.inject.Inject

/**
 * Implementation of DrawingResourceRepository
 * Handles loading, caching, and managing drawing resources
 */
class DrawingResourceRepositoryImpl @Inject constructor(
    private val assetDataSource: AssetSvgDataSource,
    private val cacheDataSource: CacheDataSource
) : DrawingResourceRepository {

    override suspend fun loadAllResources(): List<DrawingResource> {
        return cacheDataSource.getAllCachedResources()
    }

    override suspend fun getRandomResource(): DrawingResource? {
        val resources = cacheDataSource.getAllCachedResources()
        return if (resources.isNotEmpty()) resources.random() else null
    }

    override suspend fun getResourceById(resourceId: String): DrawingResource? {
        return cacheDataSource.getAllCachedResources().find { it.id == resourceId }
    }
}
