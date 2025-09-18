package com.example.scribbledash2.features.common.domain.utils

import android.graphics.RectF
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class SvgParserTest {

    @Test
    fun parsesRectPolygonAndPolylineWithRoundedCorners() {
        val svg = """
            <svg xmlns="http://www.w3.org/2000/svg" width="300" height="300">
                <rect x="10" y="20" width="80" height="40" rx="50" ry="25"/>
                <polygon points="150,30 190,80 130,100 120,50"/>
                <polyline points="40,120 80,160 20,170"/>
            </svg>
        """.trimIndent()

        val parser = SvgParser()
        val result = parser.parseFromInputStream(svg.byteInputStream(), "rect_polygon_polyline")

        assertNotNull(result)
        val resource = result!!

        assertEquals("Expected one path per supported element", 3, resource.paths.size)

        val roundedRectBounds = RectF()
        resource.paths[0].computeBounds(roundedRectBounds, true)
        assertEquals(10f, roundedRectBounds.left, 0.001f)
        assertEquals(20f, roundedRectBounds.top, 0.001f)
        assertEquals(90f, roundedRectBounds.right, 0.001f)
        assertEquals(60f, roundedRectBounds.bottom, 0.001f)

        val rectForCheck = RectF()
        assertFalse(
            "Rounded rectangle should not be treated as a standard rect",
            resource.paths[0].isRect(rectForCheck)
        )

        val polygonBounds = RectF()
        resource.paths[1].computeBounds(polygonBounds, true)
        assertEquals(120f, polygonBounds.left, 0.001f)
        assertEquals(30f, polygonBounds.top, 0.001f)
        assertEquals(190f, polygonBounds.right, 0.001f)
        assertEquals(100f, polygonBounds.bottom, 0.001f)

        val polylineBounds = RectF()
        resource.paths[2].computeBounds(polylineBounds, true)
        assertEquals(20f, polylineBounds.left, 0.001f)
        assertEquals(120f, polylineBounds.top, 0.001f)
        assertEquals(80f, polylineBounds.right, 0.001f)
        assertEquals(170f, polylineBounds.bottom, 0.001f)

        val expectedAggregate = RectF(10f, 20f, 190f, 170f)
        assertEquals(expectedAggregate.left, resource.originalBounds.left, 0.001f)
        assertEquals(expectedAggregate.top, resource.originalBounds.top, 0.001f)
        assertEquals(expectedAggregate.right, resource.originalBounds.right, 0.001f)
        assertEquals(expectedAggregate.bottom, resource.originalBounds.bottom, 0.001f)
    }
}
