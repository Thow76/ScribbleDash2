package com.example.scribbledash2.features.common.domain.utils

import android.graphics.Path
import android.graphics.RectF
import com.example.scribbledash2.features.common.domain.model.DrawingResource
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
     * @return Parsed DrawingResource or null if parsing fails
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

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG && parser.name == "path") {
                    val pathData = parser.getAttributeValue(null, "d")
                    pathData?.let { data ->
                        val path = parsePathData(data)
                        path?.let { paths.add(it) }
                    }
                }
                eventType = parser.next()
            }

            DrawingResource(
                id = resourceId,
                name = resourceId,
                paths = paths,
                originalBounds = RectF(),
                strokeWidth = 2f,
                category = null
            )
        } catch (_: Exception) {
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
                    "Z", "z" -> { // Close path
                        path.close()
                        currentX = moveX
                        currentY = moveY
                    }
                }
                i++
            }

            path
        } catch (_: Exception) {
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
}
