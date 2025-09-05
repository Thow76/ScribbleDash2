package com.example.scribbledash2.features.drawscreen.domain

import android.graphics.Matrix
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath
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
        userStrokes: List<DrawingStroke>,
        resource: DrawingResource,
        difficulty: Difficulty,
        canvasSize: Size
    ): Pair<List<DrawingStroke>, List<Path>> {
        if (userStrokes.isEmpty()) {
            val refs = resource.getNormalizedPaths(minOf(canvasSize.width, canvasSize.height))
            return emptyList<DrawingStroke>() to refs
        }

        // Convert to Android paths and compute combined bounds
        val tmpBounds = RectF()
        val userBounds = RectF()
        val androidPaths = mutableListOf<Path>()
        userStrokes.forEach { stroke ->
            val aPath = stroke.path.asAndroidPath()
            aPath.computeBounds(tmpBounds, true)
            userBounds.union(tmpBounds)
            androidPaths.add(aPath)
        }

        // Determine difficulty factor
        val difficultyFactor = when (difficulty) {
            Difficulty.BEGINNER -> 1f
            Difficulty.CHALLENGING -> 0.75f
            Difficulty.MASTER -> 0.5f
            else -> 1f
        }

        // Calculate inset using maximum stroke width
        val maxStrokeWidth = userStrokes.maxOf { it.strokeWidth } * difficultyFactor
        val inset = maxStrokeWidth / 2f

        val insetBounds = RectF(
            userBounds.left + inset,
            userBounds.top + inset,
            userBounds.right - inset,
            userBounds.bottom - inset
        )

        // Preserve aspect ratio while scaling to canvas size
        val scaleX = canvasSize.width / insetBounds.width()
        val scaleY = canvasSize.height / insetBounds.height()
        val scale = minOf(scaleX, scaleY)

        val matrix = Matrix().apply {
            postTranslate(-insetBounds.left, -insetBounds.top)
            postScale(scale, scale)
        }

        // Apply transformations and adjust stroke widths
        val normalizedUserStrokes = userStrokes.mapIndexed { index, stroke ->
            val transformed = Path()
            androidPaths[index].transform(matrix, transformed)
            stroke.copy(
                path = transformed.asComposePath(),
                strokeWidth = stroke.strokeWidth * scale * difficultyFactor
            )
        }

        // Normalize reference paths using same canvas constraints
        val referencePaths = resource.getNormalizedPaths(
            minOf(canvasSize.width, canvasSize.height)
        )

        return normalizedUserStrokes to referencePaths
    }
}
