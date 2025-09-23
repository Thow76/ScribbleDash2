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
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.toArgb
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
open class DrawingComparer @Inject constructor() {

    private data class NormalizedDrawingData(
        val userPaths: List<Path>,
        val referencePaths: List<Path>,
        val userScaledStrokeWidthPx: Float,
        val referenceScaledStrokeWidthPx: Float,
        val userScale: Float,
        val referenceScale: Float,
    )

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
        val normalized = normalizePaths(userStrokes, resource, difficulty, canvas)

        // Render normalized paths to bitmaps for later calculations
        val scoringUserBitmap = renderToBitmap(
            normalized.userPaths,
            canvas,
            normalized.userScaledStrokeWidthPx
        )
        val scoringReferenceBitmap = renderToBitmap(
            normalized.referencePaths,
            canvas,
            normalized.referenceScaledStrokeWidthPx
        )

        val coverage = calculateCoverage(scoringUserBitmap, scoringReferenceBitmap)
        // Release the scoring bitmaps now that they have served their purpose
        scoringUserBitmap.recycle()
        scoringReferenceBitmap.recycle()

        val displayReferenceBitmap = resource
            .toImageBitmap(canvas.width)
            .asAndroidBitmap()
        val displayUserBitmap = renderUserDisplayBitmap(userStrokes, canvas)
        val penalty = calculateLengthPenalty(normalized.userPaths, normalized.referencePaths)
        // Both coverage and penalty are expressed as percentages in the 0–100 range.
        val rawScore = coverage - penalty
        val finalScore = rawScore.coerceIn(0f, 100f)
        val roundedScore = finalScore.toInt()
        val rating = ScoreRatingMapper.labelForScore(roundedScore)

        return ComparisonResult(
            score = roundedScore,
            rating = rating,
            userBitmap = displayUserBitmap,
            referenceBitmap = displayReferenceBitmap,
        )
    }

    private fun normalizePaths(
        userStrokes: List<DrawingStroke>,
        resource: DrawingResource,
        difficulty: Difficulty,
        canvasSize: Size
    ): NormalizedDrawingData {
        val canvasDim = minOf(canvasSize.width, canvasSize.height)
        val fallbackStrokeWidth = resource.strokeWidth.takeIf { it > 0f } ?: 1f
        if (userStrokes.isEmpty()) {
            val referenceStrokeWidth = difficulty.calculateAdjustedStrokeWidth(fallbackStrokeWidth)
            val referenceNormalization = resource.getNormalizedPathsWithScale(
                canvasDim,
                referenceStrokeWidth
            )
            return NormalizedDrawingData(
                emptyList(),
                referenceNormalization.paths,
                0f,
                referenceStrokeWidth * referenceNormalization.scale,
                userScale = 1f,
                referenceScale = referenceNormalization.scale,
            )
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

        // Calculate inset using maximum stroke width
        val userStrokeWidth = userStrokes.maxOf { it.strokeWidth }.takeIf { it > 0f } ?: fallbackStrokeWidth
        val strokeInset = userStrokeWidth
        val collapsedWidth = userBounds.width() <= 0f
        val collapsedHeight = userBounds.height() <= 0f

        val insetBounds = RectF(userBounds).apply {
            if (collapsedWidth) {
                val halfWidth = userStrokeWidth / 2f
                val centerX = userBounds.centerX()
                left = centerX - halfWidth
                right = centerX + halfWidth
            }
            if (collapsedHeight) {
                val halfHeight = userStrokeWidth / 2f
                val centerY = userBounds.centerY()
                top = centerY - halfHeight
                bottom = centerY + halfHeight
            }
            inset(-strokeInset, -strokeInset)
        }

        val maxInsetDimension = maxOf(insetBounds.width(), insetBounds.height()).takeIf { it > 0f } ?: 1f
        val userScale = if (canvasDim <= 0f) 1f else canvasDim / maxInsetDimension

        val matrix = Matrix().apply {
            postTranslate(-insetBounds.left, -insetBounds.top)
            postScale(userScale, userScale)
        }

        // Apply transformations to produce normalized user paths
        val normalizedUserPaths = androidPaths.map { original ->
            val transformed = Path()
            original.transform(matrix, transformed)
            transformed
        }

        // Normalize reference paths using same canvas dimension and stroke width
        val referenceStrokeWidth = difficulty.calculateAdjustedStrokeWidth(userStrokeWidth)
        val referenceNormalization = resource.getNormalizedPathsWithScale(
            canvasDim,
            referenceStrokeWidth
        )

        return NormalizedDrawingData(
            normalizedUserPaths,
            referenceNormalization.paths,
            userStrokeWidth * userScale,
            referenceStrokeWidth * referenceNormalization.scale,
            userScale = userScale,
            referenceScale = referenceNormalization.scale,
        )
    }

    protected open fun renderToBitmap(
        paths: List<Path>,
        canvasSize: Size,
        scaledStrokeWidthPx: Float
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
            this.strokeWidth = scaledStrokeWidthPx.coerceAtLeast(1f)
        }

        for (path in paths) {
            canvas.drawPath(path, paint)
        }

        return bitmap
    }

    protected open fun renderUserDisplayBitmap(
        userStrokes: List<DrawingStroke>,
        canvasSize: Size,
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(
            canvasSize.width.toInt(),
            canvasSize.height.toInt(),
            Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)

        if (userStrokes.isEmpty()) {
            return bitmap
        }

        val paint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        userStrokes.forEach { stroke ->
            paint.color = stroke.color.toArgb()
            paint.strokeWidth = stroke.strokeWidth.coerceAtLeast(1f)
            canvas.drawPath(stroke.path.asAndroidPath(), paint)
        }

        return bitmap
    }

    private fun calculateCoverage(userBitmap: Bitmap, referenceBitmap: Bitmap): Float {
        val width = userBitmap.width
        val height = userBitmap.height

        val totalPixels = width * height
        if (totalPixels <= 0) {
            return 0f
        }

        val userPixels = IntArray(totalPixels)
        val referencePixels = IntArray(totalPixels)

        userBitmap.getPixels(userPixels, 0, width, 0, 0, width, height)
        referenceBitmap.getPixels(referencePixels, 0, width, 0, 0, width, height)

        var userVisible = 0
        var referenceVisible = 0
        var overlap = 0

        for (i in 0 until totalPixels) {
            val userAlphaVisible = Color.alpha(userPixels[i]) != 0
            val referenceAlphaVisible = Color.alpha(referencePixels[i]) != 0

            if (userAlphaVisible) {
                userVisible++
            }
            if (referenceAlphaVisible) {
                referenceVisible++
            }
            if (userAlphaVisible && referenceAlphaVisible) {
                overlap++
            }
        }

        if (userVisible == 0 || overlap == 0) {
            return 0f
        }
        if (referenceVisible == 0) {
            return 100f
        }

        val precision = overlap / userVisible.toFloat()
        val recall = overlap / referenceVisible.toFloat()
        val denominator = precision + recall
        if (denominator == 0f) {
            return 0f
        }

        val f1Score = (2f * precision * recall) / denominator
        return (f1Score.coerceIn(0f, 1f)) * 100f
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

internal data class ScoreRatingBand(
    val range: IntRange,
    val label: String,
)

internal object ScoreRatingMapper {
    val bands: List<ScoreRatingBand> = listOf(
        ScoreRatingBand(0..39, "Oops"),
        ScoreRatingBand(40..69, "Meh"),
        ScoreRatingBand(70..79, "Good"),
        ScoreRatingBand(80..89, "Great"),
        ScoreRatingBand(90..100, "Woohoo!"),
    )

    fun labelForScore(score: Int): String {
        val normalizedScore = score.coerceIn(0, 100)
        return bands.firstOrNull { normalizedScore in it.range }?.label
            ?: bands.last().label
    }
}
