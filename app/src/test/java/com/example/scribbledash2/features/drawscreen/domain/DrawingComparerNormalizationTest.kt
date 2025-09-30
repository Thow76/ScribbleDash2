package com.example.scribbledash2.features.drawscreen.domain

import android.graphics.Bitmap
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import android.graphics.Color as AndroidColor
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.util.packFloats
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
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
        var displayBitmap: Bitmap? = null

        override fun renderToBitmap(
            paths: List<AndroidPath>,
            canvasSize: Size,
            scaledStrokeWidthPx: Float
        ): Bitmap {
            capturedStrokeWidths += scaledStrokeWidthPx
            return super.renderToBitmap(paths, canvasSize, scaledStrokeWidthPx)
        }

        override fun renderUserDisplayBitmap(
            userStrokes: List<DrawingStroke>,
            canvasSize: Size
        ): Bitmap {
            val bitmap = super.renderUserDisplayBitmap(userStrokes, canvasSize)
            displayBitmap = bitmap
            return bitmap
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

    @Test
    fun `compare returns original stroke rendering for results`() {
        val comparer = CapturingDrawingComparer()
        val userPath = Path().apply {
            moveTo(40f, 60f)
            lineTo(80f, 60f)
        }
        val userStrokes = listOf(
            DrawingStroke(
                path = userPath,
                color = Color.Red,
                strokeWidth = 12f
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
        val canvasSize = 120f

        val result = comparer.compare(userStrokes, resource, difficulty, canvasSize)

        val displayBitmap = comparer.displayBitmap
        requireNotNull(displayBitmap) { "Expected display bitmap to be captured" }
        assertTrue(displayBitmap === result.userBitmap)

        var minOpaqueX = displayBitmap.width
        var maxOpaqueX = -1
        for (y in 0 until displayBitmap.height) {
            for (x in 0 until displayBitmap.width) {
                if (AndroidColor.alpha(displayBitmap.getPixel(x, y)) != 0) {
                    if (x < minOpaqueX) minOpaqueX = x
                    if (x > maxOpaqueX) maxOpaqueX = x
                }
            }
        }

        assertTrue("Expected stroke to occupy part of the canvas", maxOpaqueX >= 0)
        // The rendered stroke should remain near its original horizontal range (~40-80px).
        assertTrue("Stroke was unexpectedly normalized towards the left edge", minOpaqueX > 10)
        assertTrue("Stroke was unexpectedly normalized towards the right edge", maxOpaqueX < displayBitmap.width - 10)

        val centerPixel = displayBitmap.getPixel(60, 60)
        assertEquals(Color.Red.toArgb(), centerPixel)

        result.userBitmap?.recycle()
        result.referenceBitmap?.recycle()
    }

    @Test
    fun `centered stroke normalization maintains proportions and coverage`() {
        val comparer = DrawingComparer()
        val composePath = Path().apply {
            moveTo(30f, 30f)
            lineTo(70f, 30f)
            lineTo(70f, 70f)
            lineTo(30f, 70f)
            close()
        }
        val strokeWidth = 8f
        val userStrokes = listOf(
            DrawingStroke(
                path = composePath,
                strokeWidth = strokeWidth
            )
        )

        val resourcePath = AndroidPath().apply {
            moveTo(30f, 30f)
            lineTo(70f, 30f)
            lineTo(70f, 70f)
            lineTo(30f, 70f)
            close()
        }
        val resource = DrawingResource(
            id = "square-id",
            name = "Square",
            paths = listOf(resourcePath),
            originalBounds = RectF(30f, 30f, 70f, 70f),
            strokeWidth = strokeWidth,
            category = null
        )

        val difficulty = DifficultyOption.BEGINNER
        val canvasSize = 128f

        val normalizedBounds = extractNormalizedUserBounds(
            comparer,
            userStrokes,
            resource,
            difficulty,
            canvasSize
        )

        assertTrue("Expected normalized width to be positive", normalizedBounds.width() > 0f)
        assertTrue("Expected normalized height to be positive", normalizedBounds.height() > 0f)
        assertEquals(
            "Normalized stroke should remain square",
            normalizedBounds.width(),
            normalizedBounds.height(),
            0.0001f
        )

        val result = comparer.compare(userStrokes, resource, difficulty, canvasSize)
        assertEquals(100, result.score)

        result.userBitmap?.recycle()
        result.referenceBitmap?.recycle()
    }

    @Test
    fun `calculateCoverage returns 100 when bitmaps match`() {
        val comparer = DrawingComparer()
        val userBitmap = Bitmap.createBitmap(3, 3, Bitmap.Config.ARGB_8888)
        val referenceBitmap = Bitmap.createBitmap(3, 3, Bitmap.Config.ARGB_8888)

        for (y in 0 until 3) {
            for (x in 0 until 3) {
                if (x == y) {
                    userBitmap.setPixel(x, y, AndroidColor.BLACK)
                    referenceBitmap.setPixel(x, y, AndroidColor.BLACK)
                }
            }
        }

        val coverage = invokeCalculateCoverage(comparer, userBitmap, referenceBitmap)

        assertEquals(100f, coverage, 0.0001f)

        userBitmap.recycle()
        referenceBitmap.recycle()
    }

    @Test
    fun `calculateCoverage penalizes missing reference pixels`() {
        val comparer = DrawingComparer()
        val userBitmap = Bitmap.createBitmap(4, 1, Bitmap.Config.ARGB_8888)
        val referenceBitmap = Bitmap.createBitmap(4, 1, Bitmap.Config.ARGB_8888)

        userBitmap.setPixel(0, 0, AndroidColor.BLACK)
        userBitmap.setPixel(1, 0, AndroidColor.BLACK)

        referenceBitmap.setPixel(0, 0, AndroidColor.BLACK)
        referenceBitmap.setPixel(1, 0, AndroidColor.BLACK)
        referenceBitmap.setPixel(2, 0, AndroidColor.BLACK)

        val coverage = invokeCalculateCoverage(comparer, userBitmap, referenceBitmap)

        assertEquals(80f, coverage, 0.0001f)

        userBitmap.recycle()
        referenceBitmap.recycle()
    }

    private fun extractNormalizedStrokeWidths(
        comparer: DrawingComparer,
        userStrokes: List<DrawingStroke>,
        resource: DrawingResource,
        difficulty: DifficultyOption,
        canvasSize: Float
    ): Pair<Float, Float> {
        val normalized = invokeNormalizePaths(
            comparer,
            userStrokes,
            resource,
            difficulty,
            canvasSize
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
        val normalized = invokeNormalizePaths(
            comparer,
            userStrokes,
            resource,
            difficulty,
            canvasSize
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

    private fun extractNormalizedUserBounds(
        comparer: DrawingComparer,
        userStrokes: List<DrawingStroke>,
        resource: DrawingResource,
        difficulty: DifficultyOption,
        canvasSize: Float
    ): RectF {
        val normalized = invokeNormalizePaths(
            comparer,
            userStrokes,
            resource,
            difficulty,
            canvasSize
        )

        val userPathsField = normalized.javaClass.getDeclaredField("userPaths").apply {
            isAccessible = true
        }

        @Suppress("UNCHECKED_CAST")
        val userPaths = userPathsField.get(normalized) as List<AndroidPath>
        require(userPaths.isNotEmpty()) { "Expected at least one normalized user path" }

        return RectF().also { bounds ->
            userPaths.first().computeBounds(bounds, true)
        }
    }

    private fun invokeNormalizePaths(
        comparer: DrawingComparer,
        userStrokes: List<DrawingStroke>,
        resource: DrawingResource,
        difficulty: DifficultyOption,
        canvasSize: Float
    ): Any {
        val method = DrawingComparer::class.java.declaredMethods.first { candidate ->
            candidate.name.startsWith("normalizePaths") &&
                candidate.parameterTypes.contentEquals(
                    arrayOf(
                        List::class.java,
                        DrawingResource::class.java,
                        DifficultyOption::class.java,
                        java.lang.Long.TYPE
                    )
                )
        }
        method.isAccessible = true
        return method.invoke(
            comparer,
            userStrokes,
            resource,
            difficulty,
            packFloats(canvasSize, canvasSize)
        )
    }

    private fun invokeCalculateCoverage(
        comparer: DrawingComparer,
        userBitmap: Bitmap,
        referenceBitmap: Bitmap,
    ): Float {
        val method = DrawingComparer::class.java.getDeclaredMethod(
            "calculateCoverage",
            Bitmap::class.java,
            Bitmap::class.java,
        )
        method.isAccessible = true
        return method.invoke(comparer, userBitmap, referenceBitmap) as Float
    }
}
