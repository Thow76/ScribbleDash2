package com.example.scribbledash2.features.common.data.parser

import android.graphics.Path
import android.graphics.RectF
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.common.domain.utils.SvgParser
import java.io.InputStream

/**
 * Android-specific SVG parser that converts SVG content to DrawingResource objects
 * Delegates to SvgParser for actual parsing logic
 */
class AndroidSvgParser {

    private val svgParser = SvgParser()

    /**
     * Parse SVG content from InputStream into a DrawingResource
     * @param inputStream The SVG content input stream
     * @param resourceId Unique identifier for the resource
     * @return Parsed DrawingResource or null if parsing fails
     */
    suspend fun parseFromInputStream(
        inputStream: InputStream,
        resourceId: String
    ): DrawingResource? {
        return svgParser.parseFromInputStream(inputStream, resourceId)
    }
}
