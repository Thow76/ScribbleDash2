package com.example.scribbledash2.features.common.data.parser

import android.graphics.Path
import android.graphics.RectF
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import org.xml.sax.Attributes
import org.xml.sax.helpers.DefaultHandler
import javax.xml.parsers.SAXParserFactory
import java.io.StringReader
import org.xml.sax.InputSource

/**
 * Android-specific SVG parser that converts SVG content to DrawingResource objects
 * Handles path parsing, bounds calculation, and metadata extraction
 */
class AndroidSvgParser {

    /**
     * Parse SVG content string into a DrawingResource
     */
    fun parseSvgToDrawingResource(
        svgContent: String,
        resourceId: String,
        difficulty: DifficultyOption
    ): DrawingResource? {
        return try {
            val svgData = parseSvgContent(svgContent)

            if (svgData.paths.isEmpty()) {
                null
            } else {
                DrawingResource(
                    id = resourceId,
                    name = svgData.name ?: extractNameFromId(resourceId),
                    difficulty = difficulty,
                    paths = svgData.paths,
                    originalBounds = svgData.bounds,
                    strokeWidth = svgData.strokeWidth,
                    category = svgData.category
                )
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Parse SVG content and extract path data, bounds, and metadata
     */
    private fun parseSvgContent(svgContent: String): SvgData {
        val handler = SvgHandler()
        val parser = SAXParserFactory.newInstance().newSAXParser()

        parser.parse(InputSource(StringReader(svgContent)), handler)

        return handler.getSvgData()
    }

    /**
     * Extract a readable name from resource ID
     */
    private fun extractNameFromId(resourceId: String): String {
        return resourceId
            .split("_")
            .drop(1) // Remove difficulty prefix
            .joinToString(" ") { word ->
                word.lowercase().replaceFirstChar { it.uppercase() }
            }
    }

    /**
     * SAX handler for parsing SVG elements
     */
    private class SvgHandler : DefaultHandler() {
        private val paths = mutableListOf<Path>()
        private var bounds = RectF()
        private var strokeWidth = 2.0f
        private var name: String? = null
        private var category: String? = null
        private var viewBoxBounds: RectF? = null

        override fun startElement(uri: String?, localName: String?, qName: String?, attributes: Attributes?) {
            when (qName?.lowercase()) {
                "svg" -> {
                    parseSvgAttributes(attributes)
                }
                "path" -> {
                    parsePathElement(attributes)
                }
                "g" -> {
                    parseGroupElement(attributes)
                }
                "title" -> {
                    // Title element content will be handled in characters()
                }
                "metadata" -> {
                    parseMetadataElement(attributes)
                }
            }
        }

        override fun characters(ch: CharArray?, start: Int, length: Int) {
            // Handle text content for title elements
            val content = String(ch ?: return, start, length).trim()
            if (content.isNotEmpty() && name == null) {
                name = content
            }
        }

        /**
         * Parse SVG root element attributes
         */
        private fun parseSvgAttributes(attributes: Attributes?) {
            attributes?.let { attrs ->
                // Parse viewBox for bounds
                val viewBox = attrs.getValue("viewBox")
                if (viewBox != null) {
                    viewBoxBounds = parseViewBox(viewBox)
                }

                // Parse width and height as fallback
                val width = parseFloat(attrs.getValue("width"))
                val height = parseFloat(attrs.getValue("height"))

                if (viewBoxBounds == null && width != null && height != null) {
                    viewBoxBounds = RectF(0f, 0f, width, height)
                }

                // Parse default stroke width
                val strokeWidthAttr = attrs.getValue("stroke-width")
                if (strokeWidthAttr != null) {
                    parseFloat(strokeWidthAttr)?.let { strokeWidth = it }
                }
            }
        }

        /**
         * Parse path element and convert to Android Path
         */
        private fun parsePathElement(attributes: Attributes?) {
            attributes?.let { attrs ->
                val pathData = attrs.getValue("d")
                if (pathData != null) {
                    val path = parsePathData(pathData)
                    if (path != null) {
                        paths.add(path)
                        updateBounds(path)
                    }
                }

                // Parse path-specific stroke width
                val pathStrokeWidth = attrs.getValue("stroke-width")
                if (pathStrokeWidth != null) {
                    parseFloat(pathStrokeWidth)?.let { strokeWidth = maxOf(strokeWidth, it) }
                }
            }
        }

        /**
         * Parse group element for metadata
         */
        private fun parseGroupElement(attributes: Attributes?) {
            attributes?.let { attrs ->
                // Look for category or classification in group attributes
                val id = attrs.getValue("id")
                val className = attrs.getValue("class")

                if (category == null) {
                    category = id ?: className
                }
            }
        }

        /**
         * Parse metadata element
         */
        private fun parseMetadataElement(attributes: Attributes?) {
            attributes?.let { attrs ->
                val categoryAttr = attrs.getValue("category")
                if (categoryAttr != null) {
                    category = categoryAttr
                }
            }
        }

        /**
         * Parse viewBox attribute string
         */
        private fun parseViewBox(viewBoxString: String): RectF? {
            return try {
                val values = viewBoxString.trim().split("\\s+".toRegex())
                if (values.size == 4) {
                    RectF(
                        values[0].toFloat(),
                        values[1].toFloat(),
                        values[0].toFloat() + values[2].toFloat(),
                        values[1].toFloat() + values[3].toFloat()
                    )
                } else null
            } catch (e: Exception) {
                null
            }
        }

        /**
         * Parse SVG path data string into Android Path
         * This is a simplified parser - production would need a more robust implementation
         */
        private fun parsePathData(pathData: String): Path? {
            return try {
                val path = Path()
                val commands = pathData.trim().split("(?=[MmLlHhVvCcSsQqTtAaZz])".toRegex())

                var currentX = 0f
                var currentY = 0f

                for (command in commands) {
                    if (command.isBlank()) continue

                    val cmd = command[0]
                    val params = command.substring(1).trim()
                        .split("\\s+|,".toRegex())
                        .filter { it.isNotBlank() }
                        .mapNotNull { parseFloat(it) }

                    when (cmd.uppercaseChar()) {
                        'M' -> { // MoveTo
                            if (params.size >= 2) {
                                currentX = if (cmd.isUpperCase()) params[0] else currentX + params[0]
                                currentY = if (cmd.isUpperCase()) params[1] else currentY + params[1]
                                path.moveTo(currentX, currentY)
                            }
                        }
                        'L' -> { // LineTo
                            if (params.size >= 2) {
                                currentX = if (cmd.isUpperCase()) params[0] else currentX + params[0]
                                currentY = if (cmd.isUpperCase()) params[1] else currentY + params[1]
                                path.lineTo(currentX, currentY)
                            }
                        }
                        'H' -> { // Horizontal LineTo
                            if (params.isNotEmpty()) {
                                currentX = if (cmd.isUpperCase()) params[0] else currentX + params[0]
                                path.lineTo(currentX, currentY)
                            }
                        }
                        'V' -> { // Vertical LineTo
                            if (params.isNotEmpty()) {
                                currentY = if (cmd.isUpperCase()) params[0] else currentY + params[0]
                                path.lineTo(currentX, currentY)
                            }
                        }
                        'C' -> { // CubicTo
                            if (params.size >= 6) {
                                val x1 = if (cmd.isUpperCase()) params[0] else currentX + params[0]
                                val y1 = if (cmd.isUpperCase()) params[1] else currentY + params[1]
                                val x2 = if (cmd.isUpperCase()) params[2] else currentX + params[2]
                                val y2 = if (cmd.isUpperCase()) params[3] else currentY + params[3]
                                currentX = if (cmd.isUpperCase()) params[4] else currentX + params[4]
                                currentY = if (cmd.isUpperCase()) params[5] else currentY + params[5]
                                path.cubicTo(x1, y1, x2, y2, currentX, currentY)
                            }
                        }
                        'Z' -> { // ClosePath
                            path.close()
                        }
                        // Add more path commands as needed (Q, A, S, T, etc.)
                    }
                }

                path
            } catch (e: Exception) {
                null
            }
        }

        /**
         * Update overall bounds based on path bounds
         */
        private fun updateBounds(path: Path) {
            val pathBounds = RectF()
            path.computeBounds(pathBounds, true)

            if (bounds.isEmpty) {
                bounds.set(pathBounds)
            } else {
                bounds.union(pathBounds)
            }
        }

        /**
         * Parse float value safely
         */
        private fun parseFloat(value: String?): Float? {
            return try {
                value?.replace("[^0-9.-]".toRegex(), "")?.toFloatOrNull()
            } catch (e: Exception) {
                null
            }
        }

        /**
         * Get parsed SVG data
         */
        fun getSvgData(): SvgData {
            // Use viewBox bounds if available, otherwise use computed bounds
            val finalBounds = viewBoxBounds ?: bounds

            return SvgData(
                paths = paths,
                bounds = finalBounds,
                strokeWidth = strokeWidth,
                name = name,
                category = category
            )
        }
    }

    /**
     * Data class to hold parsed SVG information
     */
    private data class SvgData(
        val paths: List<Path>,
        val bounds: RectF,
        val strokeWidth: Float,
        val name: String?,
        val category: String?
    )
}
