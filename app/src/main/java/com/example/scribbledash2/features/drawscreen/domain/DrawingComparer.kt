package com.example.scribbledash2.features.drawscreen.domain

import android.graphics.Path
import androidx.compose.ui.geometry.Size
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import com.example.scribbledash2.features.drawscreen.components.DrawingStroke
import javax.inject.Inject
import javax.inject.Singleton

typealias Difficulty = DifficultyOption

/**
 * Compares a user's drawing against a reference [DrawingResource].
 *
 * Responsibilities include:
 * - Normalizing user strokes and resource paths to a common coordinate space
 * - Rendering both sets of paths to pixel maps for evaluation
 * - Scoring the similarity while taking [DifficultyOption] into account
 */
@Singleton
class DrawingComparer @Inject constructor() {

    /**
     * Compare user-drawn strokes with a target resource.
     *
     * @param userStrokes strokes produced by the user on the canvas
     * @param resource drawing resource loaded from assets
     * @param difficulty active difficulty which adjusts scoring rules
     * @param canvasSize size of the drawing canvas used for normalization
     * @return [ComparisonResult] describing how closely the user's drawing matches the resource
     */
    fun compare(
        userStrokes: List<DrawingStroke>,
        resource: DrawingResource,
        difficulty: DifficultyOption,
        canvasSize: Float
    ): ComparisonResult {
        // TODO: Implement drawing comparison algorithm
        return ComparisonResult(0, "")
    }

    private fun normalizePaths(
        userStrokes: List<Path>,
        resource: DrawingResource,
        difficulty: Difficulty,
        canvasSize: Size
    ): Pair<List<Path>, List<Path>> {
        // TODO: Normalize user paths and resource paths for comparison

        // Retrieve normalized reference paths aligned to the canvas
        val referencePaths = resource.getNormalizedPaths(
            minOf(canvasSize.width, canvasSize.height)
        )

        return emptyList<Path>() to referencePaths
    }
}
