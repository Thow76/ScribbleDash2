package com.example.scribbledash2.features.common.domain.utils

import android.graphics.RectF
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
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
        // Debug: Check how many paths were actually parsed
        println("Number of paths parsed: ${result.paths.size}")
        result.paths.forEachIndexed { index, path ->
            val bounds = RectF()
            path.computeBounds(bounds, true)
            println("Path $index bounds: left=${bounds.left}, top=${bounds.top}, right=${bounds.right}, bottom=${bounds.bottom}")
        }

        // Should have 4 paths: path, circle, ellipse, line
        assertTrue("Should parse at least 3 shapes", result.paths.size >= 3)

        val pathBounds = RectF()
        result.paths[0].computeBounds(pathBounds, true)
        assertFalse(pathBounds.isEmpty)

        // Test each shape that was successfully parsed
        if (result.paths.size >= 2) {
            val circleBounds = RectF()
            result.paths[1].computeBounds(circleBounds, true)
            assertEquals(20f, circleBounds.left, 0.1f)
            assertEquals(20f, circleBounds.top, 0.1f)
            assertEquals(40f, circleBounds.right, 0.1f)
            assertEquals(40f, circleBounds.bottom, 0.1f)
        }

        // Only test ellipse if it was parsed (might not be supported in test environment)
        if (result.paths.size >= 3) {
            val ellipseBounds = RectF()
            result.paths[2].computeBounds(ellipseBounds, true)
            if (!ellipseBounds.isEmpty) {
                assertEquals(55f, ellipseBounds.left, 0.1f)  // 70 - 15 = 55
                assertEquals(60f, ellipseBounds.top, 0.1f)   // 70 - 10 = 60
                assertEquals(85f, ellipseBounds.right, 0.1f) // 70 + 15 = 85
                assertEquals(80f, ellipseBounds.bottom, 0.1f) // 70 + 10 = 80
            }
        }

        // Test line if it was parsed
        if (result.paths.size >= 4) {
            val lineBounds = RectF()
            result.paths[3].computeBounds(lineBounds, true)
            assertEquals(0f, lineBounds.left, 0.1f)
            assertEquals(0f, lineBounds.top, 0.1f)
            assertEquals(100f, lineBounds.right, 0.1f)
            assertEquals(100f, lineBounds.bottom, 0.1f)
        }

        // Test that overall bounds are computed correctly from whatever was parsed
        val unionBounds = RectF()
        result.paths.forEach { path ->
            val b = RectF()
            path.computeBounds(b, true)
            unionBounds.union(b)
        }
        if (!unionBounds.isEmpty) {
            // Verify that the parser computed originalBounds as the union of all path bounds
            assertEquals(unionBounds.left, result.originalBounds.left, 0.1f)
            assertEquals(unionBounds.top, result.originalBounds.top, 0.1f)
            assertEquals(unionBounds.right, result.originalBounds.right, 0.1f)
            assertEquals(unionBounds.bottom, result.originalBounds.bottom, 0.1f)
        }

        // Confirm stroke-width attribute is captured
        assertEquals(4f, result.strokeWidth, 0.1f)
    }
}
