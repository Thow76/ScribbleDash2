package com.example.scribbledash2.features.common.domain.model

import android.graphics.Path
import android.graphics.RectF
import android.graphics.Matrix
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption

/**
 * Represents a drawing resource loaded from SVG assets for the comparison algorithm.
 * Contains parsed SVG path data, metadata, and utility functions for normalization.
 */
data class DrawingResource(
    val id: String, // provides unique identification for cache lookup
    val name: String,
    val difficulty: DifficultyOption, // Now uses the feature's domain model
    val paths: List<Path>, // property stores the parsed SVG path data
    val originalBounds: RectF, // captures the SVG's coordinate system
    val strokeWidth: Float, //  preserves the original SVG stroke information
    val category: String? = null // enables organized resource management
) {
    /**
     * Get stroke width adjusted for the specified difficulty level
     * Now uses the domain model's built-in calculation
     */
    fun getDifficultyAdjustedStrokeWidth(userStrokeWidth: Float): Float {
        return difficulty.calculateAdjustedStrokeWidth(userStrokeWidth)
    }

    /**
     * Get normalized paths for comparison algorithm according to README specs:
     * 1. Compute bounding boxes
     * 2. Inset by half stroke-width (plus extra inset for user)
     * 3. Offset to (0, 0)
     * 4. Scale to canvas size (preserve aspect ratio)
     */
    fun getNormalizedPaths(
        canvasSize: Float,
        adjustedStrokeWidth: Float,
        extraInset: Float = 0f
    ): List<Path> {
        val normalizedPaths = mutableListOf<Path>()

        // Calculate inset amount: half stroke width plus extra inset
        val inset = (adjustedStrokeWidth / 2f) + extraInset

        // Create inset bounds
        val insetBounds = RectF(
            originalBounds.left + inset,
            originalBounds.top + inset,
            originalBounds.right - inset,
            originalBounds.bottom - inset
        )

        // Calculate scale factor while preserving aspect ratio
        val scaleX = canvasSize / insetBounds.width()
        val scaleY = canvasSize / insetBounds.height()
        val scale = minOf(scaleX, scaleY)

        // Create transformation matrix
        val matrix = Matrix().apply {
            // First translate to origin
            postTranslate(-insetBounds.left, -insetBounds.top)
            // Then scale to canvas size
            postScale(scale, scale)
        }

        // Apply transformation to each path
        paths.forEach { originalPath ->
            val normalizedPath = Path()
            originalPath.transform(matrix, normalizedPath)
            normalizedPaths.add(normalizedPath)
        }

        return normalizedPaths
    }

    /**
     * Create a copy of this drawing resource with different difficulty settings
     */
    fun withDifficulty(newDifficulty: DifficultyOption): DrawingResource {
        return copy(difficulty = newDifficulty)
    }

    /**
     * Get the total path length for scoring algorithm
     */
    fun getTotalPathLength(): Float {
        // This would need to be implemented based on path measurement utilities
        // For now, return a placeholder - actual implementation would measure each path
        return paths.sumOf { path ->
            // Path length calculation would go here
            // This is a simplified placeholder
            0.0 // Return Double instead of Float to resolve sumOf ambiguity
        }.toFloat()
    }
}
