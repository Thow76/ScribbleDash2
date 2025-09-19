package com.example.scribbledash2.features.drawscreen.domain

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.RectF
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

fun DrawingResource.toImageBitmap(canvasSize: Float): ImageBitmap {
    val normalizedPaths = getNormalizedPaths(canvasSize)
    val size = canvasSize.coerceAtLeast(1f).roundToInt()
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)

    if (normalizedPaths.isEmpty()) {
        return bitmap.asImageBitmap()
    }

    val canvas = Canvas(bitmap)
    canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)

    val paint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.STROKE
        color = Color.BLACK
        strokeWidth = calculateNormalizedStrokeWidth(canvasSize)
    }

    normalizedPaths.forEach { path ->
        canvas.drawPath(path, paint)
    }

    return bitmap.asImageBitmap()
}

private fun DrawingResource.calculateNormalizedStrokeWidth(canvasSize: Float): Float {
    if (strokeWidth <= 0f) {
        return 1f
    }

    val bounds = RectF(originalBounds)
    if (bounds.isEmpty) {
        val tmp = RectF()
        paths.forEach { path ->
            path.computeBounds(tmp, true)
            bounds.union(tmp)
        }
    }

    val strokeMargin = strokeWidth / 2f
    val expandedBounds = RectF(bounds).apply {
        inset(-strokeMargin, -strokeMargin)
    }

    val expandedWidth = expandedBounds.width()
    val expandedHeight = expandedBounds.height()

    if (expandedWidth <= 0f || expandedHeight <= 0f) {
        return max(strokeWidth, 1f)
    }

    val normalizedCanvas = canvasSize.coerceAtLeast(1f)
    val scaleX = normalizedCanvas / expandedWidth
    val scaleY = normalizedCanvas / expandedHeight
    val scale = min(scaleX, scaleY)

    return max(strokeWidth * scale, 1f)
}
