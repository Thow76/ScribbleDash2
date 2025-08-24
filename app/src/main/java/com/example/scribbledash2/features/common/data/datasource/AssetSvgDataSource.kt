package com.example.scribbledash2.features.common.data.datasource

import android.content.Context
import android.graphics.Path
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Simple data source for loading SVG files from assets
 * Focused on the basic requirement: convert SVGs to path lists
 */
@Singleton
class AssetSvgDataSource @Inject constructor(
    private val context: Context
) {
    
    /**
     * Load all SVG files from assets directory
     * Convert them to DrawingResource objects with path data
     */
    suspend fun loadSvgResources(): List<DrawingResource> {
        return try {
            val assetManager = context.assets
            val svgFiles = assetManager.list("svg") ?: emptyArray()
            
            svgFiles.mapNotNull { fileName ->
                loadSvgFile(fileName)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
    
    /**
     * Load a single SVG file and convert to DrawingResource
     */
    private fun loadSvgFile(fileName: String): DrawingResource? {
        return try {
            val inputStream = context.assets.open("svg/$fileName")
            val svgContent = inputStream.bufferedReader().use { it.readText() }
            
            // TODO: Implement actual SVG parsing using XMLPullParser and PathParser
            // as suggested in README hints
            val paths = parseSvgToPaths(svgContent)
            
            DrawingResource(
                id = fileName.removeSuffix(".svg"),
                name = fileName.removeSuffix(".svg").replace("_", " ")
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() },
                paths = paths
            )
        } catch (_: Exception) {
            null
        }
    }
    
    /**
     * Parse SVG content to extract path data
     * TODO: Implement using XMLPullParser & PathParser as per README hints
     */
    private fun parseSvgToPaths(@Suppress("UNUSED_PARAMETER") svgContent: String): List<Path> {
        // Placeholder - actual implementation would use:
        // - XMLPullParser to parse SVG XML
        // - PathParser to convert SVG path data to Android Path objects
        // - Handle transforms and stroke-width as needed for the comparison algorithm
        return emptyList()
    }
}
