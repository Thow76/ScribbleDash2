package com.example.scribbledash2.features.common.domain.model

import android.graphics.Matrix
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import kotlin.math.abs

/**
 * Represents a drawing resource loaded from SVG assets for the comparison algorithm.
 * Contains parsed SVG path data, metadata, and utility functions for normalization.
 */
data class DrawingResource(
    val id: String, // provides unique identification for cache lookup
    val name: String,
    val paths: List<Path>, // property stores the parsed SVG path data
    val originalBounds: RectF, // captures the SVG's coordinate system
    val strokeWidth: Float, //  preserves the original SVG stroke information
    val category: String? = null // enables organized resource management
) {
    /**
     * Get normalized paths for comparison algorithm according to README specs:
     * 1. Compute bounding boxes
     * 2. Inset by half stroke-width (plus extra inset for user)
     * 3. Offset to (0, 0)
     * 4. Scale to canvas size (preserve aspect ratio)
     *
     * @param canvasSize Size of the canvas to scale to.
     * @param strokeWidthOverride Optional stroke width to use for inset calculations. If null,
     * the resource's [strokeWidth] is used.
     * @param extraInset Additional inset amount to apply beyond the stroke width.
     */
    fun getNormalizedPaths(
        canvasSize: Float,
        strokeWidthOverride: Float? = null,
        extraInset: Float = 0f
    ): List<Path> {
        return getNormalizedPathsWithScale(canvasSize, strokeWidthOverride, extraInset).paths
    }

    internal data class NormalizedPaths(
        val paths: List<Path>,
        val scale: Float,
    )

    internal fun getNormalizedPathsWithScale(
        canvasSize: Float,
        strokeWidthOverride: Float? = null,
        extraInset: Float = 0f
    ): NormalizedPaths {
        if (paths.isEmpty()) {
            return NormalizedPaths(emptyList(), 1f)
        }

        val bounds = RectF(originalBounds)
        val tmpBounds = RectF()
        val contentBounds = RectF()
        var hasAnyBounds = false
        var minLeft = Float.POSITIVE_INFINITY
        var minTop = Float.POSITIVE_INFINITY
        var maxRight = Float.NEGATIVE_INFINITY
        var maxBottom = Float.NEGATIVE_INFINITY

        var degenerateAxisDetected = bounds.width() <= 0f || bounds.height() <= 0f

        paths.forEach { path ->
            path.computeBounds(tmpBounds, true)

            if (!tmpBounds.left.isNaN() && !tmpBounds.top.isNaN()) {
                if (bounds.isEmpty) {
                    bounds.union(tmpBounds)
                }

                if (!hasAnyBounds) {
                    contentBounds.set(tmpBounds)
                } else {
                    contentBounds.union(tmpBounds)
                }

                minLeft = minOf(minLeft, tmpBounds.left)
                minTop = minOf(minTop, tmpBounds.top)
                maxRight = maxOf(maxRight, tmpBounds.right)
                maxBottom = maxOf(maxBottom, tmpBounds.bottom)
                hasAnyBounds = true
            }

            if (tmpBounds.width() <= 0f || tmpBounds.height() <= 0f) {
                degenerateAxisDetected = true
            }
        }

        if (bounds.isEmpty) {
            if (!hasAnyBounds) {
                throw IllegalStateException("Unable to compute bounds for resource $id")
            }

            val epsilon = 1e-3f
            val fallbackLeft = if (minLeft.isFinite()) minLeft else 0f
            val fallbackTop = if (minTop.isFinite()) minTop else 0f
            val fallbackWidth = if ((maxRight - minLeft).isFinite() && (maxRight - minLeft) > 0f) {
                maxRight - minLeft
            } else {
                epsilon
            }
            val fallbackHeight = if ((maxBottom - minTop).isFinite() && (maxBottom - minTop) > 0f) {
                maxBottom - minTop
            } else {
                epsilon
            }

            bounds.set(
                fallbackLeft,
                fallbackTop,
                fallbackLeft + fallbackWidth,
                fallbackTop + fallbackHeight
            )

            degenerateAxisDetected = true
        }

        val canonicalMatrix: Matrix? = if (!originalBounds.isEmpty && !contentBounds.isEmpty) {
            val epsilon = 1e-3f
            val differs =
                abs(contentBounds.left - originalBounds.left) > epsilon ||
                    abs(contentBounds.top - originalBounds.top) > epsilon ||
                    abs(contentBounds.right - originalBounds.right) > epsilon ||
                    abs(contentBounds.bottom - originalBounds.bottom) > epsilon

            val contentWidth = contentBounds.width()
            val contentHeight = contentBounds.height()
            val originalWidth = originalBounds.width()
            val originalHeight = originalBounds.height()

            if (
                differs &&
                contentWidth > epsilon &&
                contentHeight > epsilon &&
                originalWidth > epsilon &&
                originalHeight > epsilon
            ) {
                Matrix().apply {
                    setRectToRect(contentBounds, originalBounds, Matrix.ScaleToFit.FILL)
                }
            } else {
                null
            }
        } else {
            null
        }

        val strokeForInset = strokeWidthOverride ?: strokeWidth
        val requestedInset = (strokeForInset / 2f) + extraInset

        val sourceBounds = if (originalBounds.isEmpty) bounds else originalBounds
        val originalWidth = sourceBounds.width()
        val originalHeight = sourceBounds.height()
        val maxInsetX = (originalWidth / 2f).coerceAtLeast(0f)
        val maxInsetY = (originalHeight / 2f).coerceAtLeast(0f)
        val clampedInsetX = if (requestedInset >= 0f) {
            requestedInset
        } else {
            requestedInset.coerceAtLeast(-maxInsetX)
        }
        val clampedInsetY = if (requestedInset >= 0f) {
            requestedInset
        } else {
            requestedInset.coerceAtLeast(-maxInsetY)
        }

        // Expand bounds so stroke envelope is captured when normalizing
        val expandedBounds = RectF(bounds).apply {
            inset(-clampedInsetX, -clampedInsetY)
        }

        if (
            expandedBounds.width() <= 0f ||
            expandedBounds.height() <= 0f ||
            degenerateAxisDetected
        ) {
            val translationMatrix = canonicalMatrix?.let { Matrix(it) } ?: Matrix()
            translationMatrix.postTranslate(-bounds.left, -bounds.top)

            val translatedPaths = mutableListOf<Path>()
            paths.forEach { originalPath ->
                val translatedPath = Path()
                originalPath.transform(translationMatrix, translatedPath)
                translatedPaths.add(translatedPath)
            }

            return NormalizedPaths(translatedPaths, 1f)
        }

        val canonicalBounds = canonicalMatrix?.let { matrix ->
            RectF(contentBounds).apply {
                matrix.mapRect(this)
            }
        } ?: RectF(bounds)

        var geometryBounds = RectF(canonicalBounds)
        val strokeEnvelope = strokeForInset / 2f
        val positiveRequestedInset = requestedInset.coerceAtLeast(0f)
        val oversizeThreshold = maxOf(strokeEnvelope, positiveRequestedInset)
        val oversizeX = oversizeThreshold > maxInsetX
        val oversizeY = oversizeThreshold > maxInsetY
        val expansionMatrix = Matrix()
        var expansionApplied = false

        if (oversizeX || oversizeY) {
            val targetWidth = sourceBounds.width() + (2f * clampedInsetX)
            val targetHeight = sourceBounds.height() + (2f * clampedInsetY)

            val currentWidth = geometryBounds.width()
            val currentHeight = geometryBounds.height()
            val pivotX = geometryBounds.centerX()
            val pivotY = geometryBounds.centerY()

            val scaleX = if (oversizeX && currentWidth > 0f) {
                targetWidth / currentWidth
            } else {
                1f
            }
            val scaleY = if (oversizeY && currentHeight > 0f) {
                targetHeight / currentHeight
            } else {
                1f
            }

            if (scaleX != 1f || scaleY != 1f) {
                val scaleMatrix = Matrix().apply {
                    setScale(scaleX, scaleY, pivotX, pivotY)
                }
                expansionMatrix.postConcat(scaleMatrix)
                scaleMatrix.mapRect(geometryBounds)
                expansionApplied = true
            }

            val targetCenterX = sourceBounds.centerX()
            val targetCenterY = sourceBounds.centerY()
            val translateX = if (oversizeX) targetCenterX - geometryBounds.centerX() else 0f
            val translateY = if (oversizeY) targetCenterY - geometryBounds.centerY() else 0f
            if (translateX != 0f || translateY != 0f) {
                expansionMatrix.postTranslate(translateX, translateY)
                geometryBounds.offset(translateX, translateY)
                expansionApplied = true
            }

            if (oversizeX && currentWidth == 0f) {
                val halfWidth = targetWidth / 2f
                geometryBounds.left = targetCenterX - halfWidth
                geometryBounds.right = targetCenterX + halfWidth
            }
            if (oversizeY && currentHeight == 0f) {
                val halfHeight = targetHeight / 2f
                geometryBounds.top = targetCenterY - halfHeight
                geometryBounds.bottom = targetCenterY + halfHeight
            }
        }

        val translationX = clampedInsetX - geometryBounds.left
        val translationY = clampedInsetY - geometryBounds.top

        val expandedWidth = geometryBounds.width() + (2f * clampedInsetX)
        val expandedHeight = geometryBounds.height() + (2f * clampedInsetY)
        if (expandedWidth <= 0f || expandedHeight <= 0f) {
            val translationMatrix = canonicalMatrix?.let { Matrix(it) } ?: Matrix()
            if (expansionApplied) {
                translationMatrix.postConcat(expansionMatrix)
            }
            translationMatrix.postTranslate(translationX, translationY)

            val translatedPaths = mutableListOf<Path>()
            paths.forEach { originalPath ->
                val translatedPath = Path()
                originalPath.transform(translationMatrix, translatedPath)
                translatedPaths.add(translatedPath)
            }

            return NormalizedPaths(translatedPaths, 1f)
        }

        // Calculate scale factor while preserving aspect ratio
        val scaleX = canvasSize / expandedWidth
        val scaleY = canvasSize / expandedHeight
        val scale = minOf(scaleX, scaleY)

        val matrix = canonicalMatrix?.let { Matrix(it) } ?: Matrix()
        if (expansionApplied) {
            matrix.postConcat(expansionMatrix)
        }
        matrix.postTranslate(translationX, translationY)
        matrix.postScale(scale, scale)

        val normalizedPaths = mutableListOf<Path>()
        paths.forEach { originalPath ->
            val normalizedPath = Path()
            originalPath.transform(matrix, normalizedPath)
            normalizedPaths.add(normalizedPath)
        }

        return NormalizedPaths(normalizedPaths, scale)
    }

    /**
     * Get the total length of normalized paths for scoring algorithm
     */
    fun getNormalizedTotalPathLength(
        canvasSize: Float,
        strokeWidthOverride: Float? = null,
        extraInset: Float = 0f
    ): Float {
        val normalizedPaths = getNormalizedPaths(canvasSize, strokeWidthOverride, extraInset)
        var totalLength = 0f
        normalizedPaths.forEach { path ->
            val measure = PathMeasure(path, false)
            totalLength += measure.length
        }
        return totalLength
    }

    /**
     * Get the total path length for scoring algorithm
     */
    fun getTotalPathLength(): Float {
        var totalLength = 0f
        paths.forEach { path ->
            val measure = PathMeasure(path, false)
            totalLength += measure.length
        }
        return totalLength
    }
}
