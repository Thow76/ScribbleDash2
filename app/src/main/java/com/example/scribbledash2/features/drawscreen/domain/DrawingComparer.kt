package com.example.scribbledash2.features.drawscreen.domain

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.PorterDuff
import android.graphics.RectF
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asAndroidPath
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import com.example.scribbledash2.features.drawscreen.components.DrawingStroke
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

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
        // Normalize both the user and reference paths to a common space
        val canvas = Size(canvasSize, canvasSize)
        val (
            normalizedUserPaths,
            normalizedReferencePaths,
            strokeWidth
        ) = normalizePaths(userStrokes, resource, difficulty, canvas)

        // Render normalized paths to bitmaps for later calculations
        val userBitmap = renderToBitmap(normalizedUserPaths, canvas, strokeWidth)
        val referenceBitmap = renderToBitmap(normalizedReferencePaths, canvas, strokeWidth)

        val coverage = calculateCoverage(userBitmap, referenceBitmap)
        val penalty = calculateLengthPenalty(normalizedUserPaths, normalizedReferencePaths)
        // Both coverage and penalty are expressed as percentages in the 0–100 range.
        val rawScore = coverage - penalty
        val finalScore = rawScore.coerceIn(0f, 100f)

        val rating = when (finalScore) {
            in 0f..<20f -> "Oops"
            in 20f..<40f -> "Meh"
            in 40f..<60f -> "Good"
            in 60f..<80f -> "Great"
            else -> "Woohoo!"
        }

        return ComparisonResult(finalScore.roundToInt(), rating)
    }

    private fun normalizePaths(
        userStrokes: List<DrawingStroke>,
        resource: DrawingResource,
        difficulty: Difficulty,
        canvasSize: Size
    ): Triple<List<Path>, List<Path>, Float> {
        val canvasDim = minOf(canvasSize.width, canvasSize.height)
        if (userStrokes.isEmpty()) {
            val refs = resource.getNormalizedPaths(canvasDim)
            return Triple(emptyList(), refs, 0f)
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

        // Preserve aspect ratio while scaling to a square canvas
        val scale = canvasDim / maxOf(insetBounds.width(), insetBounds.height())

        val matrix = Matrix().apply {
            postTranslate(-insetBounds.left, -insetBounds.top)
            postScale(scale, scale)
        }

        // Apply transformations to produce normalized user paths
        val normalizedUserPaths = androidPaths.map { original ->
            val transformed = Path()
            original.transform(matrix, transformed)
            transformed
        }

        // Normalize reference paths using same canvas dimension and stroke width
        val referencePaths = resource.getNormalizedPaths(
            canvasDim,
            maxStrokeWidth
        )

        return Triple(normalizedUserPaths, referencePaths, maxStrokeWidth)
    }

    private fun renderToBitmap(
        paths: List<Path>,
        canvasSize: Size,
        strokeWidth: Float
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(
            canvasSize.width.toInt(),
            canvasSize.height.toInt(),
            Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)

        val paint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            color = Color.BLACK
            this.strokeWidth = strokeWidth
        }

        for (path in paths) {
            canvas.drawPath(path, paint)
        }

        return bitmap
    }

    private fun calculateCoverage(userBitmap: Bitmap, referenceBitmap: Bitmap): Float {
        val width = userBitmap.width
        val height = userBitmap.height

        val userPixels = IntArray(width * height)
        val referencePixels = IntArray(width * height)

        userBitmap.getPixels(userPixels, 0, width, 0, 0, width, height)
        referenceBitmap.getPixels(referencePixels, 0, width, 0, 0, width, height)

        var visible = 0
        var matched = 0

        for (i in userPixels.indices) {
            if (Color.alpha(userPixels[i]) != 0) {
                visible++
                if (Color.alpha(referencePixels[i]) != 0) {
                    matched++
                }
            }
        }

        if (visible == 0) return 0f
        return (matched / visible.toFloat()) * 100f
    }

    private fun calculateLengthPenalty(userPaths: List<Path>, referencePaths: List<Path>): Float {
        var userLength = 0f
        for (path in userPaths) {
            userLength += PathMeasure(path, false).length
        }

        var referenceLength = 0f
        for (path in referencePaths) {
            referenceLength += PathMeasure(path, false).length
        }

        if (referenceLength == 0f) return 0f

        val ratio = userLength / referenceLength
        val penalty = if (ratio < 0.7f) 100f - (ratio * 100f) else 0f
        return penalty
    }
}
