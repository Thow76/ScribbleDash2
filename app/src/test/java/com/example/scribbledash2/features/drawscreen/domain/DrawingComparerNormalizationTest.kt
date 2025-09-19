package com.example.scribbledash2.features.drawscreen.domain

import android.graphics.Bitmap
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import com.example.scribbledash2.features.drawscreen.components.DrawingStroke
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DrawingComparerNormalizationTest {

    private class CapturingDrawingComparer : DrawingComparer() {
        val capturedStrokeWidths = mutableListOf<Float>()

        override fun renderToBitmap(
            paths: List<AndroidPath>,
            canvasSize: Size,
            scaledStrokeWidthPx: Float
        ): Bitmap {
            capturedStrokeWidths += scaledStrokeWidthPx
            return super.renderToBitmap(paths, canvasSize, scaledStrokeWidthPx)
        }
    }

    @Test
    fun `compare passes normalized stroke widths into bitmap renderer`() {
        val comparer = CapturingDrawingComparer()
        val composePath = Path().apply {
            moveTo(0f, 0f)
            lineTo(10f, 0f)
        }
        val userStrokes = listOf(
            DrawingStroke(
                path = composePath,
                strokeWidth = 5f
            )
        )

        val resourcePath = AndroidPath().apply {
            moveTo(0f, 0f)
            lineTo(200f, 200f)
        }
        val resource = DrawingResource(
            id = "resource-id",
            name = "Resource",
            paths = listOf(resourcePath),
            originalBounds = RectF(0f, 0f, 200f, 200f),
            strokeWidth = 10f,
            category = null
        )

        val difficulty = DifficultyOption.BEGINNER
        val canvasSize = 100f

        val result = comparer.compare(userStrokes, resource, difficulty, canvasSize)

        val (expectedUserWidth, expectedReferenceWidth) = extractNormalizedStrokeWidths(
            comparer,
            userStrokes,
            resource,
            difficulty,
            canvasSize
        )

        assertEquals(2, comparer.capturedStrokeWidths.size)
        assertEquals(expectedUserWidth, comparer.capturedStrokeWidths[0], 0.0001f)
        assertEquals(expectedReferenceWidth, comparer.capturedStrokeWidths[1], 0.0001f)
        assertTrue(comparer.capturedStrokeWidths[0] >= 1f)
        assertTrue(comparer.capturedStrokeWidths[1] >= 1f)

        // The normalized stroke width should incorporate the scale reported by normalization.
        val (userScale, referenceScale) = extractNormalizationScales(
            comparer,
            userStrokes,
            resource,
            difficulty,
            canvasSize
        )
        assertEquals(userStrokes.first().strokeWidth * userScale, expectedUserWidth, 0.0001f)
        val referenceStrokeWidth = difficulty.calculateAdjustedStrokeWidth(userStrokes.first().strokeWidth)
        assertEquals(referenceStrokeWidth * referenceScale, expectedReferenceWidth, 0.0001f)

        result.userBitmap?.recycle()
        result.referenceBitmap?.recycle()
    }

    private fun extractNormalizedStrokeWidths(
        comparer: DrawingComparer,
        userStrokes: List<DrawingStroke>,
        resource: DrawingResource,
        difficulty: DifficultyOption,
        canvasSize: Float
    ): Pair<Float, Float> {
        val method = DrawingComparer::class.java.getDeclaredMethod(
            "normalizePaths",
            List::class.java,
            DrawingResource::class.java,
            DifficultyOption::class.java,
            Size::class.java
        )
        method.isAccessible = true
        val normalized = method.invoke(
            comparer,
            userStrokes,
            resource,
            difficulty,
            Size(canvasSize, canvasSize)
        )

        val userField = normalized.javaClass.getDeclaredField("userScaledStrokeWidthPx").apply {
            isAccessible = true
        }
        val referenceField = normalized.javaClass.getDeclaredField("referenceScaledStrokeWidthPx").apply {
            isAccessible = true
        }

        val userWidth = userField.get(normalized) as Float
        val referenceWidth = referenceField.get(normalized) as Float
        return userWidth to referenceWidth
    }

    private fun extractNormalizationScales(
        comparer: DrawingComparer,
        userStrokes: List<DrawingStroke>,
        resource: DrawingResource,
        difficulty: DifficultyOption,
        canvasSize: Float
    ): Pair<Float, Float> {
        val method = DrawingComparer::class.java.getDeclaredMethod(
            "normalizePaths",
            List::class.java,
            DrawingResource::class.java,
            DifficultyOption::class.java,
            Size::class.java
        )
        method.isAccessible = true
        val normalized = method.invoke(
            comparer,
            userStrokes,
            resource,
            difficulty,
            Size(canvasSize, canvasSize)
        )

        val userScaleField = normalized.javaClass.getDeclaredField("userScale").apply {
            isAccessible = true
        }
        val referenceScaleField = normalized.javaClass.getDeclaredField("referenceScale").apply {
            isAccessible = true
        }

        val userScale = userScaleField.get(normalized) as Float
        val referenceScale = referenceScaleField.get(normalized) as Float
        return userScale to referenceScale
    }
}
