package com.example.scribbledash2.features.drawscreen.domain

import android.graphics.Color
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.ui.graphics.asAndroidBitmap
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PreviewBitmapTest {

    private fun createRectangleResource(strokeWidth: Float = 12f): DrawingResource {
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(100f, 0f)
            lineTo(100f, 100f)
            lineTo(0f, 100f)
            close()
        }

        return DrawingResource(
            id = "rect",
            name = "Rectangle",
            paths = listOf(path),
            originalBounds = RectF(0f, 0f, 100f, 100f),
            strokeWidth = strokeWidth,
            category = null
        )
    }

    @Test
    fun `toImageBitmap renders stroke envelope without clipping`() {
        val canvasSize = 200f
        val resource = createRectangleResource(strokeWidth = 16f)

        val imageBitmap = resource.toImageBitmap(canvasSize)
        val bitmap = imageBitmap.asAndroidBitmap()

        assertEquals(canvasSize.roundToInt(), bitmap.width)
        assertEquals(canvasSize.roundToInt(), bitmap.height)

        var minX = bitmap.width
        var minY = bitmap.height
        var maxX = -1
        var maxY = -1

        for (y in 0 until bitmap.height) {
            for (x in 0 until bitmap.width) {
                val alpha = Color.alpha(bitmap.getPixel(x, y))
                if (alpha > 0) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }

        assertTrue("Expected rendered content", maxX >= 0 && maxY >= 0)
        assertEquals("Rendered stroke should reach the left edge", 0, minX)
        assertEquals("Rendered stroke should reach the top edge", 0, minY)
        assertEquals("Rendered stroke should reach the right edge", bitmap.width - 1, maxX)
        assertEquals("Rendered stroke should reach the bottom edge", bitmap.height - 1, maxY)
    }
}
