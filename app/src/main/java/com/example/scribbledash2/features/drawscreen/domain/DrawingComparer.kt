package com.example.scribbledash2.features.drawscreen.domain

import android.content.Context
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
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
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
class DrawingComparer @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private data class NormalizedDrawingData(
        val userPaths: List<Path>,
        val referencePaths: List<Path>,
        val userStrokeWidth: Float,
        val referenceStrokeWidth: Float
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
        val userBitmap = renderToBitmap(
            normalized.userPaths,
            canvas,
            normalized.userStrokeWidth
        )
        val referenceBitmap = renderToBitmap(
            normalized.referencePaths,
            canvas,
            normalized.referenceStrokeWidth
        )

        val userBitmapPath = persistBitmap(userBitmap, prefix = "user")
        val referenceBitmapPath = persistBitmap(referenceBitmap, prefix = "reference")

        val coverage = calculateCoverage(userBitmap, referenceBitmap)
        val penalty = calculateLengthPenalty(normalized.userPaths, normalized.referencePaths)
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

        val result = ComparisonResult(
            score = finalScore.toInt(),
            rating = rating,
            userBitmapPath = userBitmapPath,
            referenceBitmapPath = referenceBitmapPath,
        )
        return result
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
            val refs = resource.getNormalizedPaths(
                canvasDim,
                referenceStrokeWidth
            )
            return NormalizedDrawingData(
                emptyList(),
                refs,
                0f,
                referenceStrokeWidth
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
        val extraInset = userStrokeWidth / 2f
        val inset = (userStrokeWidth / 2f) + extraInset

        val insetBounds = RectF(userBounds).apply {
            inset(inset, inset)
            if (width() <= 0f) {
                val halfWidth = userStrokeWidth / 2f
                val centerX = userBounds.centerX()
                left = centerX - halfWidth
                right = centerX + halfWidth
            }
            if (height() <= 0f) {
                val halfHeight = userStrokeWidth / 2f
                val centerY = userBounds.centerY()
                top = centerY - halfHeight
                bottom = centerY + halfHeight
            }
        }

        val maxInsetDimension = maxOf(insetBounds.width(), insetBounds.height()).takeIf { it > 0f } ?: 1f
        val scale = if (canvasDim <= 0f) 1f else canvasDim / maxInsetDimension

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
        val referenceStrokeWidth = difficulty.calculateAdjustedStrokeWidth(userStrokeWidth)
        val referencePaths = resource.getNormalizedPaths(
            canvasDim,
            referenceStrokeWidth
        )

        return NormalizedDrawingData(
            normalizedUserPaths,
            referencePaths,
            userStrokeWidth,
            referenceStrokeWidth
        )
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
            this.strokeWidth = strokeWidth.coerceAtLeast(1f)
        }

        for (path in paths) {
            canvas.drawPath(path, paint)
        }

        return bitmap
    }

    private fun persistBitmap(bitmap: Bitmap, prefix: String): String? {
        val cacheDirectory = File(context.cacheDir, "comparison").apply {
            if (!exists()) {
                mkdirs()
            }
        }

        return try {
            val tempFile = File.createTempFile(prefix, ".png", cacheDirectory)
            FileOutputStream(tempFile).use { outputStream ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)) {
                    tempFile.delete()
                    return null
                }
            }
            tempFile.absolutePath
        } catch (error: Exception) {
            null
        }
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
