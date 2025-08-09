package com.example.scribbledash2.features.common.data.datasource

import android.content.Context
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.common.data.parser.AndroidSvgParser
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Data source for loading SVG drawing resources from Android assets
 * Loads SVGs from flat assets/drawings/ structure - difficulty is applied algorithmically
 */
class AssetSvgDataSource(
    private val context: Context,
    private val svgParser: AndroidSvgParser
) {
    companion object {
        private const val ASSETS_BASE_PATH = "drawings"
        private const val SVG_EXTENSION = ".svg"
    }

    // =============================================================================
    // CURRENT IMPLEMENTATION - Flat Structure Methods
    // =============================================================================

    /**
     * Get a random SVG resource from the flat directory structure
     * This is the primary method for current implementation
     */
    suspend fun getRandomResource(): DrawingResource? =
        withContext(Dispatchers.IO) {
            val allResources = loadAllBaseSvgFiles()
            allResources.randomOrNull()
        }

    /**
     * Get all available resources from flat structure
     * Returns all SVGs with extracted names and categories from filenames
     */
    suspend fun getAllAvailableResources(): List<DrawingResource> =
        withContext(Dispatchers.IO) {
            loadAllBaseSvgFiles()
        }

    // =============================================================================
    // FUTURE IMPLEMENTATION - Category and Difficulty Methods
    // =============================================================================
    // These methods are kept for future iterations when category/difficulty
    // selection becomes a requirement

    /**
     * Load all SVG resources and apply the specified difficulty level
     * Since difficulty affects algorithm parameters, not specific content,
     * any SVG can be used at any difficulty level
     *
     * [FUTURE USE] - Currently returns all resources with applied difficulty
     */
    suspend fun loadResourcesByDifficulty(difficulty: DifficultyOption): List<DrawingResource> =
        withContext(Dispatchers.IO) {
            // Load all available SVGs and apply the difficulty setting
            val allSvgs = loadAllBaseSvgFiles()
            allSvgs.map { baseSvg ->
                baseSvg.withDifficulty(difficulty)
            }
        }

    /**
     * Load all available SVG resources with default difficulty (can be changed later)
     *
     * [FUTURE USE] - Same as getAllAvailableResources() for now
     */
    suspend fun loadAllResources(): List<DrawingResource> =
        withContext(Dispatchers.IO) {
            loadAllBaseSvgFiles()
        }

    /**
     * Get a specific resource by its ID
     * The ID is based on the filename without difficulty prefix
     */
    suspend fun getResourceById(resourceId: String): DrawingResource? =
        withContext(Dispatchers.IO) {
            try {
                val fileName = "$resourceId$SVG_EXTENSION"
                val assetPath = "$ASSETS_BASE_PATH/$fileName"

                // Try to load the specific file
                context.assets.open(assetPath).use { inputStream ->
                    val svgContent = inputStream.bufferedReader().use { it.readText() }
                    svgParser.parseSvgToDrawingResource(
                        svgContent = svgContent,
                        resourceId = resourceId,
                        difficulty = DifficultyOption.BEGINNER // Default difficulty, can be changed
                    )
                }
            } catch (e: Exception) {
                null // File not found
            }
        }

    /**
     * Get a random resource for the specified difficulty level
     * Implements "random example SVG" requirement from README
     *
     * [FUTURE USE] - Currently same as getRandomResource() with difficulty applied
     */
    suspend fun getRandomResourceForDifficulty(difficulty: DifficultyOption): DrawingResource? =
        withContext(Dispatchers.IO) {
            val allResources = loadResourcesByDifficulty(difficulty)
            allResources.randomOrNull()
        }

    /**
     * Get resources by category
     *
     * [FUTURE USE] - Will filter by filename-based categories
     */
    suspend fun getResourcesByCategory(category: String): List<DrawingResource> =
        withContext(Dispatchers.IO) {
            val allResources = loadAllBaseSvgFiles()
            allResources.filter { resource ->
                resource.category?.equals(category, ignoreCase = true) == true ||
                resource.name.contains(category, ignoreCase = true)
            }
        }

    /**
     * Search resources by name or partial match
     *
     * [FUTURE USE] - Search functionality for later iterations
     */
    suspend fun searchResources(searchQuery: String): List<DrawingResource> =
        withContext(Dispatchers.IO) {
            val allResources = loadAllBaseSvgFiles()
            allResources.filter { resource ->
                resource.name.contains(searchQuery, ignoreCase = true) ||
                resource.id.contains(searchQuery, ignoreCase = true) ||
                resource.category?.contains(searchQuery, ignoreCase = true) == true
            }
        }

    /**
     * Load all SVG files from the flat assets/drawings/ directory
     * Private method that handles the actual file loading
     */
    private suspend fun loadAllBaseSvgFiles(): List<DrawingResource> {
        return try {
            val assetFiles = context.assets.list(ASSETS_BASE_PATH) ?: emptyArray()

            assetFiles
                .filter { it.endsWith(SVG_EXTENSION) }
                .mapNotNull { fileName ->
                    loadSvgResource(fileName)
                }
        } catch (e: IOException) {
            emptyList()
        }
    }

    /**
     * Load and parse a single SVG resource from a filename
     * Uses default difficulty - can be changed later via withDifficulty()
     */
    private suspend fun loadSvgResource(fileName: String): DrawingResource? {
        return try {
            val assetPath = "$ASSETS_BASE_PATH/$fileName"
            context.assets.open(assetPath).use { inputStream ->
                val svgContent = inputStream.bufferedReader().use { it.readText() }
                val resourceId = fileName.removeSuffix(SVG_EXTENSION)

                svgParser.parseSvgToDrawingResource(
                    svgContent = svgContent,
                    resourceId = resourceId,
                    difficulty = DifficultyOption.BEGINNER // Default - difficulty applied later
                )
            }
        } catch (e: Exception) {
            null // Return null if parsing fails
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