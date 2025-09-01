package com.example.scribbledash2.features.common.data.datasource

import android.content.Context
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.common.domain.utils.SvgParser
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Data source for loading SVG files from assets, using in-memory cache
 */
@Singleton
class AssetSvgDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cacheDataSource: CacheDataSource, // Inject cache
    private val svgParser: SvgParser // Directly use SvgParser
) {
    /**
     * Load all SVG files from assets directory, using cache
     */
    suspend fun loadSvgResources(): List<DrawingResource> {
        val cached = cacheDataSource.getAllCachedResources()
        if (cached.isNotEmpty()) return cached

        return try {
            val assetManager = context.assets
            val svgFiles = assetManager.list("drawings") ?: emptyArray()
            val resources = svgFiles.mapNotNull { fileName ->
                loadSvgFile(fileName)
            }
            resources.forEach { cacheDataSource.cacheResource(it) }
            resources
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Load a single SVG file and convert to DrawingResource, using cache
     */
    suspend fun loadSvgFile(fileName: String): DrawingResource? {
        val resourceId = fileName.removeSuffix(".svg")
        val cached = cacheDataSource.getAllCachedResources().find { it.id == resourceId }
        if (cached != null) return cached

        return try {
            val inputStream = context.assets.open("drawings/$fileName")
            val resource = svgParser.parseFromInputStream(inputStream, resourceId)
            resource?.let { cacheDataSource.cacheResource(it) }
            resource
        } catch (_: Exception) {
            null
        }
    }
}
