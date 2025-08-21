package com.example.scribbledash2.features.common.data.datasource

import android.content.Context
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.common.data.parser.AndroidSvgParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Data source for loading SVG drawing resources from Android assets
 * Loads SVGs from assets/drawings/ directory without difficulty categorization
 */
class AssetSvgDataSource(
    private val context: Context,
    private val svgParser: AndroidSvgParser
) {
    companion object {
        private const val ASSETS_BASE_PATH = "drawings"
        private const val SVG_EXTENSION = ".svg"
    }

    /**
     * Load all SVG resources from assets directory
     * Resources are loaded without difficulty filtering - difficulty is applied in comparison algorithm
     */
    suspend fun loadAllSvgResources(): List<DrawingResource> = withContext(Dispatchers.IO) {
        try {
            val assetManager = context.assets
            val drawingFiles = assetManager.list(ASSETS_BASE_PATH) ?: emptyArray()

            drawingFiles
                .filter { it.endsWith(SVG_EXTENSION) }
                .mapNotNull { fileName ->
                    loadResourceFromAsset(fileName)
                }
        } catch (e: IOException) {
            emptyList()
        }
    }

    /**
     * Get a specific resource by ID
     */
    suspend fun getResourceById(resourceId: String): DrawingResource? {
        val fileName = if (resourceId.endsWith(SVG_EXTENSION)) resourceId else "$resourceId$SVG_EXTENSION"
        return loadResourceFromAsset(fileName)
    }

    /**
     * Get a random resource from assets
     */
    suspend fun getRandomResource(): DrawingResource? {
        val allResources = loadAllSvgResources()
        return allResources.randomOrNull()
    }

    /**
     * Load and parse a single SVG resource from a filename
     */
    private suspend fun loadResourceFromAsset(fileName: String): DrawingResource? {
        return try {
            val assetPath = "$ASSETS_BASE_PATH/$fileName"
            context.assets.open(assetPath).use { inputStream ->
                val resourceId = fileName.removeSuffix(SVG_EXTENSION)
                svgParser.parseFromInputStream(inputStream, resourceId)
            }
        } catch (e: Exception) {
            null // Return null if parsing fails
        }
    }

    /**
     * Get resources by category
     */
    suspend fun getResourcesByCategory(category: String): List<DrawingResource> {
        return loadAllSvgResources().filter { it.category == category }
    }

    /**
     * Search resources by name
     */
    suspend fun searchResources(searchQuery: String): List<DrawingResource> {
        return loadAllSvgResources().filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                    it.id.contains(searchQuery, ignoreCase = true)
        }
    }

    /**
     * Extract a readable name from filename
     * Converts "cat_drawing.svg" to "Cat Drawing"
     */
    private fun extractNameFromFileName(fileName: String): String {
        return fileName
            .removeSuffix(SVG_EXTENSION)
            .split("_", "-")
            .joinToString(" ") { word ->
                word.lowercase().replaceFirstChar { it.uppercase() }
            }
    }

    /**
     * Extract category from filename if it follows a naming convention
     * E.g., "animals_cat.svg" -> "animals"
     */
    private fun extractCategoryFromFileName(fileName: String): String? {
        val nameWithoutExtension = fileName.removeSuffix(SVG_EXTENSION)
        return if (nameWithoutExtension.contains("_")) {
            nameWithoutExtension.split("_").firstOrNull()
        } else {
            null
        }
    }
}