package com.example.scribbledash2.features.common.domain.utils

import android.graphics.RectF
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SvgParserTest {

    @Test
    fun parsesComplexSvgWithMultipleShapes() {
        val svg = """
            <svg xmlns="http://www.w3.org/2000/svg" width="100" height="100">
                <path d="M10 10 C20 20,40 20,50 10 Q60 5,70 20" stroke-width="4"/>
                <circle cx="30" cy="30" r="10"/>
                <ellipse cx="70" cy="70" rx="15" ry="10"/>
                <line x1="0" y1="0" x2="100" y2="100"/>
            </svg>
        """.trimIndent()

        val parser = SvgParser()
        val result = parser.parseFromInputStream(svg.byteInputStream(), "test")

        assertNotNull(result)
        result!!
        assertEquals(4, result.paths.size)

        val pathBounds = RectF()
        result.paths[0].computeBounds(pathBounds, true)
        assertFalse(pathBounds.isEmpty)

        val circleBounds = RectF()
        result.paths[1].computeBounds(circleBounds, true)
        assertEquals(20f, circleBounds.left, 0.1f)
        assertEquals(20f, circleBounds.top, 0.1f)
        assertEquals(40f, circleBounds.right, 0.1f)
        assertEquals(40f, circleBounds.bottom, 0.1f)

        val ellipseBounds = RectF()
        result.paths[2].computeBounds(ellipseBounds, true)
        assertEquals(55f, ellipseBounds.left, 0.1f)
        assertEquals(60f, ellipseBounds.top, 0.1f)
        assertEquals(85f, ellipseBounds.right, 0.1f)
        assertEquals(80f, ellipseBounds.bottom, 0.1f)

        val lineBounds = RectF()
        result.paths[3].computeBounds(lineBounds, true)
        assertEquals(0f, lineBounds.left, 0.1f)
        assertEquals(0f, lineBounds.top, 0.1f)
        assertEquals(100f, lineBounds.right, 0.1f)
        assertEquals(100f, lineBounds.bottom, 0.1f)

        val unionBounds = RectF()
        result.paths.forEach { path ->
            val b = RectF()
            path.computeBounds(b, true)
            unionBounds.union(b)
        }
        // Verify that the parser computed originalBounds as the union of all path bounds
        assertEquals(unionBounds.left, result.originalBounds.left, 0.1f)
        assertEquals(unionBounds.top, result.originalBounds.top, 0.1f)
        assertEquals(unionBounds.right, result.originalBounds.right, 0.1f)
        assertEquals(unionBounds.bottom, result.originalBounds.bottom, 0.1f)

        // Confirm stroke-width attribute is captured
        assertEquals(4f, result.strokeWidth, 0.1f)
    }
}
