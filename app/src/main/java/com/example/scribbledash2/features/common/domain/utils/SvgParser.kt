package com.example.scribbledash2.features.common.domain.utils

import android.graphics.Path
import android.graphics.RectF
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.InputStream

/**
 * Utility class for parsing SVG files and converting them to Android Path objects
 * Handles SVG path data parsing and coordinate transformations
 */
class SvgParser {

    /**
     * Parse an SVG file from InputStream and convert to DrawingResource
     * @param inputStream The SVG file input stream
     * @param resourceId Unique identifier for the resource
     * @param difficulty Difficulty level for the drawing
     * @return Parsed DrawingResource or null if parsing fails
     */
    suspend fun parseFromInputStream(
        inputStream: InputStream,
        resourceId: String,
        difficulty: DifficultyOption
    ): DrawingResource? {
        return try {
            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(inputStream, null)

            val paths = mutableListOf<Path>()
            val bounds = RectF()
            var strokeWidth = 2f
            var name = resourceId
            var category: String? = null

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        when (parser.name) {
                            "svg" -> {
                                // Extract SVG dimensions and metadata
                                val width = parser.getAttributeValue(null, "width")?.toFloatOrNull()
                                val height = parser.getAttributeValue(null, "height")?.toFloatOrNull()
                                val viewBox = parser.getAttributeValue(null, "viewBox")

                                if (viewBox != null) {
                                    val viewBoxValues = viewBox.split(" ").mapNotNull { it.toFloatOrNull() }
                                    if (viewBoxValues.size == 4) {
                                        bounds.set(viewBoxValues[0], viewBoxValues[1],
                                                  viewBoxValues[0] + viewBoxValues[2],
                                                  viewBoxValues[1] + viewBoxValues[3])
                                    }
                                } else if (width != null && height != null) {
                                    bounds.set(0f, 0f, width, height)
                                }

                                // Extract metadata
                                name = parser.getAttributeValue(null, "data-name") ?: resourceId
                                category = parser.getAttributeValue(null, "data-category")
                            }

                            "path" -> {
                                val pathData = parser.getAttributeValue(null, "d")
                                val strokeWidthAttr = parser.getAttributeValue(null, "stroke-width")

                                strokeWidthAttr?.toFloatOrNull()?.let { sw ->
                                    strokeWidth = sw
                                }

                                pathData?.let { data ->
                                    val path = parsePathData(data)
                                    path?.let { paths.add(it) }
                                }
                            }

                            "line" -> {
                                val x1 = parser.getAttributeValue(null, "x1")?.toFloatOrNull() ?: 0f
                                val y1 = parser.getAttributeValue(null, "y1")?.toFloatOrNull() ?: 0f
                                val x2 = parser.getAttributeValue(null, "x2")?.toFloatOrNull() ?: 0f
                                val y2 = parser.getAttributeValue(null, "y2")?.toFloatOrNull() ?: 0f

                                val path = Path().apply {
                                    moveTo(x1, y1)
                                    lineTo(x2, y2)
                                }
                                paths.add(path)
                            }

                            "circle" -> {
                                val cx = parser.getAttributeValue(null, "cx")?.toFloatOrNull() ?: 0f
                                val cy = parser.getAttributeValue(null, "cy")?.toFloatOrNull() ?: 0f
                                val r = parser.getAttributeValue(null, "r")?.toFloatOrNull() ?: 0f

                                val path = Path().apply {
                                    addCircle(cx, cy, r, Path.Direction.CW)
                                }
                                paths.add(path)
                            }

                            "rect" -> {
                                val x = parser.getAttributeValue(null, "x")?.toFloatOrNull() ?: 0f
                                val y = parser.getAttributeValue(null, "y")?.toFloatOrNull() ?: 0f
                                val width = parser.getAttributeValue(null, "width")?.toFloatOrNull() ?: 0f
                                val height = parser.getAttributeValue(null, "height")?.toFloatOrNull() ?: 0f

                                val path = Path().apply {
                                    addRect(x, y, x + width, y + height, Path.Direction.CW)
                                }
                                paths.add(path)
                            }
                        }
                    }
                }
                eventType = parser.next()
            }

            // If bounds weren't set from SVG, calculate from paths
            if (bounds.isEmpty && paths.isNotEmpty()) {
                calculateBoundsFromPaths(paths, bounds)
            }

            DrawingResource(
                id = resourceId,
                name = name,
                difficulty = difficulty,
                paths = paths,
                originalBounds = bounds,
                strokeWidth = strokeWidth,
                category = category
            )
        } catch (e: Exception) {
            null
        } finally {
            inputStream.close()
        }
    }

    /**
     * Parse SVG path data string into Android Path object
     * @param pathData The SVG path data string (d attribute)
     * @return Parsed Path object or null if parsing fails
     */
    private fun parsePathData(pathData: String): Path? {
        return try {
            val path = Path()
            val commands = tokenizePathData(pathData)

            var currentX = 0f
            var currentY = 0f
            var moveX = 0f
            var moveY = 0f

            var i = 0
            while (i < commands.size) {
                val command = commands[i]

                when (command.uppercase()) {
                    "M" -> { // Move to (absolute)
                        val x = commands[++i].toFloat()
                        val y = commands[++i].toFloat()
                        path.moveTo(x, y)
                        currentX = x
                        currentY = y
                        moveX = x
                        moveY = y
                    }
                    "m" -> { // Move to (relative)
                        val dx = commands[++i].toFloat()
                        val dy = commands[++i].toFloat()
                        currentX += dx
                        currentY += dy
                        path.moveTo(currentX, currentY)
                        moveX = currentX
                        moveY = currentY
                    }
                    "L" -> { // Line to (absolute)
                        val x = commands[++i].toFloat()
                        val y = commands[++i].toFloat()
                        path.lineTo(x, y)
                        currentX = x
                        currentY = y
                    }
                    "l" -> { // Line to (relative)
                        val dx = commands[++i].toFloat()
                        val dy = commands[++i].toFloat()
                        currentX += dx
                        currentY += dy
                        path.lineTo(currentX, currentY)
                    }
                    "H" -> { // Horizontal line (absolute)
                        val x = commands[++i].toFloat()
                        path.lineTo(x, currentY)
                        currentX = x
                    }
                    "h" -> { // Horizontal line (relative)
                        val dx = commands[++i].toFloat()
                        currentX += dx
                        path.lineTo(currentX, currentY)
                    }
                    "V" -> { // Vertical line (absolute)
                        val y = commands[++i].toFloat()
                        path.lineTo(currentX, y)
                        currentY = y
                    }
                    "v" -> { // Vertical line (relative)
                        val dy = commands[++i].toFloat()
                        currentY += dy
                        path.lineTo(currentX, currentY)
                    }
                    "Z", "z" -> { // Close path
                        path.close()
                        currentX = moveX
                        currentY = moveY
                    }
                    "C" -> { // Cubic Bézier (absolute)
                        val x1 = commands[++i].toFloat()
                        val y1 = commands[++i].toFloat()
                        val x2 = commands[++i].toFloat()
                        val y2 = commands[++i].toFloat()
                        val x = commands[++i].toFloat()
                        val y = commands[++i].toFloat()
                        path.cubicTo(x1, y1, x2, y2, x, y)
                        currentX = x
                        currentY = y
                    }
                    "c" -> { // Cubic Bézier (relative)
                        val dx1 = commands[++i].toFloat()
                        val dy1 = commands[++i].toFloat()
                        val dx2 = commands[++i].toFloat()
                        val dy2 = commands[++i].toFloat()
                        val dx = commands[++i].toFloat()
                        val dy = commands[++i].toFloat()
                        path.cubicTo(
                            currentX + dx1, currentY + dy1,
                            currentX + dx2, currentY + dy2,
                            currentX + dx, currentY + dy
                        )
                        currentX += dx
                        currentY += dy
                    }
                    "Q" -> { // Quadratic Bézier (absolute)
                        val x1 = commands[++i].toFloat()
                        val y1 = commands[++i].toFloat()
                        val x = commands[++i].toFloat()
                        val y = commands[++i].toFloat()
                        path.quadTo(x1, y1, x, y)
                        currentX = x
                        currentY = y
                    }
                    "q" -> { // Quadratic Bézier (relative)
                        val dx1 = commands[++i].toFloat()
                        val dy1 = commands[++i].toFloat()
                        val dx = commands[++i].toFloat()
                        val dy = commands[++i].toFloat()
                        path.quadTo(
                            currentX + dx1, currentY + dy1,
                            currentX + dx, currentY + dy
                        )
                        currentX += dx
                        currentY += dy
                    }
                }
                i++
            }

            path
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Tokenize SVG path data string into individual commands and coordinates
     */
    private fun tokenizePathData(pathData: String): List<String> {
        val tokens = mutableListOf<String>()
        val cleanData = pathData.replace(",", " ").replace("  ", " ").trim()

        var currentToken = StringBuilder()

        for (char in cleanData) {
            when {
                char.isLetter() -> {
                    if (currentToken.isNotEmpty()) {
                        tokens.add(currentToken.toString())
                        currentToken.clear()
                    }
                    tokens.add(char.toString())
                }
                char == ' ' -> {
                    if (currentToken.isNotEmpty()) {
                        tokens.add(currentToken.toString())
                        currentToken.clear()
                    }
                }
                char == '-' && currentToken.isNotEmpty() -> {
                    tokens.add(currentToken.toString())
                    currentToken.clear()
                    currentToken.append(char)
                }
                else -> {
                    currentToken.append(char)
                }
            }
        }

        if (currentToken.isNotEmpty()) {
            tokens.add(currentToken.toString())
        }

        return tokens.filter { it.isNotBlank() }
    }

    /**
     * Calculate bounds from a list of paths
     */
    private fun calculateBoundsFromPaths(paths: List<Path>, bounds: RectF) {
        val pathBounds = RectF()
        var first = true

        for (path in paths) {
            path.computeBounds(pathBounds, true)
            if (first) {
                bounds.set(pathBounds)
                first = false
            } else {
                bounds.union(pathBounds)
            }
        }
    }
}
