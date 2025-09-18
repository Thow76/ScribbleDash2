package com.example.scribbledash2.features.common.domain.utils

import android.graphics.Path
import android.graphics.RectF
import androidx.core.graphics.PathParser
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.InputStream

/**
 * Utility class for parsing SVG files and converting them to Android [Path] objects.
 * Supports basic path commands and shape elements like circle, ellipse and line.
 */
class SvgParser {

    /**
     * Parse an SVG file from [InputStream] and convert to [DrawingResource].
     * Returns `null` if parsing fails.
     */
    fun parseFromInputStream(
        inputStream: InputStream,
        resourceId: String
    ): DrawingResource? {
        return try {
            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(inputStream, null)

            val paths = mutableListOf<Path>()
            val aggregateBounds = RectF()
            var strokeWidth = DEFAULT_STROKE_WIDTH

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    when (parser.name) {
                        "path" -> {
                            val pathData = parser.getAttributeValue(null, "d")
                            val stroke = parser.getAttributeValue(null, "stroke-width")?.toFloatOrNull()
                            stroke?.let { strokeWidth = it }
                            pathData?.let { data ->
                                parsePathData(data)?.let { path ->
                                    paths.add(path)
                                    val bounds = RectF()
                                    path.computeBounds(bounds, true)
                                    aggregateBounds.union(bounds)
                                }
                            }
                        }
                        "rect" -> {
                            val x = parser.getAttributeValue(null, "x")?.toFloatOrNull() ?: 0f
                            val y = parser.getAttributeValue(null, "y")?.toFloatOrNull() ?: 0f
                            val width = parser.getAttributeValue(null, "width")?.toFloatOrNull()
                            val height = parser.getAttributeValue(null, "height")?.toFloatOrNull()
                            val stroke = parser.getAttributeValue(null, "stroke-width")?.toFloatOrNull()
                            stroke?.let { strokeWidth = it }

                            if (width != null && height != null && width > 0f && height > 0f) {
                                val rawRx = parser.getAttributeValue(null, "rx")?.toFloatOrNull()
                                val rawRy = parser.getAttributeValue(null, "ry")?.toFloatOrNull()

                                val rx = when {
                                    rawRx != null -> rawRx
                                    rawRy != null -> rawRy
                                    else -> null
                                }
                                val ry = when {
                                    rawRy != null -> rawRy
                                    rawRx != null -> rawRx
                                    else -> null
                                }

                                val path = Path()
                                val rect = RectF(x, y, x + width, y + height)

                                if ((rx ?: 0f) > 0f || (ry ?: 0f) > 0f) {
                                    val clampedRx = (rx ?: 0f).coerceAtLeast(0f).coerceAtMost(width / 2f)
                                    val clampedRy = (ry ?: 0f).coerceAtLeast(0f).coerceAtMost(height / 2f)
                                    path.addRoundRect(rect, clampedRx, clampedRy, Path.Direction.CW)
                                } else {
                                    path.apply {
                                        moveTo(rect.left, rect.top)
                                        lineTo(rect.right, rect.top)
                                        lineTo(rect.right, rect.bottom)
                                        lineTo(rect.left, rect.bottom)
                                        close()
                                    }
                                }

                                paths.add(path)
                                val bounds = RectF()
                                path.computeBounds(bounds, true)
                                aggregateBounds.union(bounds)
                            }
                        }
                        "circle" -> {
                            val cx = parser.getAttributeValue(null, "cx")?.toFloatOrNull()
                            val cy = parser.getAttributeValue(null, "cy")?.toFloatOrNull()
                            val r = parser.getAttributeValue(null, "r")?.toFloatOrNull()
                            val stroke = parser.getAttributeValue(null, "stroke-width")?.toFloatOrNull()
                            stroke?.let { strokeWidth = it }
                            if (cx != null && cy != null && r != null) {
                                val path = Path().apply { addCircle(cx, cy, r, Path.Direction.CW) }
                                paths.add(path)
                                val bounds = RectF()
                                path.computeBounds(bounds, true)
                                aggregateBounds.union(bounds)
                            }
                        }
                        "ellipse" -> {
                            val cx = parser.getAttributeValue(null, "cx")?.toFloatOrNull()
                            val cy = parser.getAttributeValue(null, "cy")?.toFloatOrNull()
                            val rx = parser.getAttributeValue(null, "rx")?.toFloatOrNull()
                            val ry = parser.getAttributeValue(null, "ry")?.toFloatOrNull()
                            val stroke = parser.getAttributeValue(null, "stroke-width")?.toFloatOrNull()
                            stroke?.let { strokeWidth = it }
                            if (cx != null && cy != null && rx != null && ry != null) {
                                // Correctly calculate ellipse bounds
                                val left = cx - rx
                                val top = cy - ry
                                val right = cx + rx
                                val bottom = cy + ry
                                val rect = RectF(left, top, right, bottom)
                                val path = Path().apply { addOval(rect, Path.Direction.CW) }
                                paths.add(path)
                                val bounds = RectF()
                                path.computeBounds(bounds, true)
                                aggregateBounds.union(bounds)
                            }
                        }
                        "polygon" -> {
                            val pointsAttribute = parser.getAttributeValue(null, "points")
                            val stroke = parser.getAttributeValue(null, "stroke-width")?.toFloatOrNull()
                            stroke?.let { strokeWidth = it }

                            val points = pointsAttribute?.let { parsePointsAttribute(it) }.orEmpty()
                            if (points.size >= 2) {
                                val firstPoint = points.first()
                                val path = Path().apply {
                                    moveTo(firstPoint.first, firstPoint.second)
                                    for (index in 1 until points.size) {
                                        val (x, y) = points[index]
                                        lineTo(x, y)
                                    }
                                    close()
                                }

                                paths.add(path)
                                val bounds = RectF()
                                path.computeBounds(bounds, true)
                                aggregateBounds.union(bounds)
                            }
                        }
                        "polyline" -> {
                            val pointsAttribute = parser.getAttributeValue(null, "points")
                            val stroke = parser.getAttributeValue(null, "stroke-width")?.toFloatOrNull()
                            stroke?.let { strokeWidth = it }

                            val points = pointsAttribute?.let { parsePointsAttribute(it) }.orEmpty()
                            if (points.size >= 2) {
                                val firstPoint = points.first()
                                val path = Path().apply {
                                    moveTo(firstPoint.first, firstPoint.second)
                                    for (index in 1 until points.size) {
                                        val (x, y) = points[index]
                                        lineTo(x, y)
                                    }
                                }

                                paths.add(path)
                                val bounds = RectF()
                                path.computeBounds(bounds, true)
                                aggregateBounds.union(bounds)
                            }
                        }
                        "line" -> {
                            val x1 = parser.getAttributeValue(null, "x1")?.toFloatOrNull()
                            val y1 = parser.getAttributeValue(null, "y1")?.toFloatOrNull()
                            val x2 = parser.getAttributeValue(null, "x2")?.toFloatOrNull()
                            val y2 = parser.getAttributeValue(null, "y2")?.toFloatOrNull()
                            val stroke = parser.getAttributeValue(null, "stroke-width")?.toFloatOrNull()
                            stroke?.let { strokeWidth = it }
                            if (x1 != null && y1 != null && x2 != null && y2 != null) {
                                val path = Path().apply {
                                    moveTo(x1, y1)
                                    lineTo(x2, y2)
                                }
                                paths.add(path)
                                val bounds = RectF()
                                path.computeBounds(bounds, true)
                                aggregateBounds.union(bounds)
                            }
                        }
                    }
                }
                eventType = parser.next()
            }

            DrawingResource(
                id = resourceId,
                name = resourceId,
                paths = paths,
                originalBounds = aggregateBounds,
                strokeWidth = strokeWidth,
                category = null
            )
        } catch (_: Exception) {
            null
        } finally {
            inputStream.close()
        }
    }

    /**
     * Delegate parsing of complex path data to Android's [PathParser].
     */
    private fun parsePathData(pathData: String): Path? = try {
        PathParser.createPathFromPathData(pathData)
    } catch (_: Exception) {
        null
    }

    private fun parsePointsAttribute(pointsString: String): List<Pair<Float, Float>> {
        val tokens = pointsString.trim().split(Regex("[,\\s]+")).filter { it.isNotBlank() }
        return tokens.chunked(2).mapNotNull { values ->
            if (values.size == 2) {
                val x = values[0].toFloatOrNull()
                val y = values[1].toFloatOrNull()
                if (x != null && y != null) {
                    x to y
                } else {
                    null
                }
            } else {
                null
            }
        }
    }

    companion object {
        private const val DEFAULT_STROKE_WIDTH = 2f
    }
}
