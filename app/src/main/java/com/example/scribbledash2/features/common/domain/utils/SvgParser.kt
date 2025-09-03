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

    companion object {
        private const val DEFAULT_STROKE_WIDTH = 2f
    }
}
