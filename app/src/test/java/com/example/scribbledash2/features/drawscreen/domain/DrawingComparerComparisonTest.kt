package com.example.scribbledash2.features.drawscreen.domain

import android.graphics.Path as AndroidPath
import android.graphics.RectF
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import com.example.scribbledash2.features.drawscreen.components.DrawingStroke
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DrawingComparerComparisonTest {

    @Test
    fun compare_withIdenticalPaths_returnsWoohoo() {
        val canvasSize = 256f
        val strokeWidth = 5f
        val (androidPath, composePath) = createRectanglePathPair()
        val resource = createRectangleResource(androidPath, strokeWidth)

        val comparer = DrawingComparer()
        val result = comparer.compare(
            userStrokes = listOf(
                DrawingStroke(
                    path = composePath,
                    strokeWidth = strokeWidth
                )
            ),
            resource = resource,
            difficulty = DifficultyOption.BEGINNER,
            canvasSize = canvasSize
        )

        assertEquals(100, result.score)
        assertEquals("Woohoo!", result.rating)

        result.userBitmap?.recycle()
        result.referenceBitmap?.recycle()
    }

    private fun createRectanglePathPair(): Pair<AndroidPath, Path> {
        val left = 0f
        val top = 0f
        val size = 20_000f
        val right = left + size
        val bottom = top + size

        val androidPath = AndroidPath().apply {
            addRect(left, top, right, bottom, AndroidPath.Direction.CW)
        }
        val composePath = Path().apply {
            addRect(Rect(left, top, right, bottom))
        }
        return androidPath to composePath
    }

    private fun createRectangleResource(path: AndroidPath, strokeWidth: Float): DrawingResource {
        val bounds = RectF()
        path.computeBounds(bounds, true)
        return DrawingResource(
            id = "rectangle",
            name = "Rectangle",
            paths = listOf(AndroidPath(path)),
            originalBounds = RectF(bounds),
            strokeWidth = strokeWidth,
            category = null
        )
    }
}
