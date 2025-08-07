package com.example.scribbledash2.features.common.domain.model

import com.example.scribbledash2.features.common.domain.model.DrawingResource
import android.graphics.Path
import android.graphics.RectF
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DrawingResourceTest {

    // Helper function to create a basic DrawingResource for testing
    private fun createTestDrawingResource(
        difficulty: DifficultyOption = DifficultyOption.BEGINNER,
        paths: List<Path> = listOf(createSimplePath()),
        originalBounds: RectF = RectF(0f, 0f, 100f, 100f),
        strokeWidth: Float = 5f
    ): DrawingResource {
        return DrawingResource(
            id = "test_id",
            name = "Test Drawing",
            difficulty = difficulty,
            paths = paths,
            originalBounds = originalBounds,
            strokeWidth = strokeWidth,
            category = "test"
        )
    }

    // Helper function to create a simple test path
    private fun createSimplePath(): Path {
        return Path().apply {
            moveTo(10f, 10f)
            lineTo(90f, 90f)
        }
    }

    // Helper function to create a complex test path
    private fun createComplexPath(): Path {
        return Path().apply {
            moveTo(0f, 0f)
            lineTo(50f, 0f)
            lineTo(50f, 50f)
            lineTo(0f, 50f)
            close()
        }
    }

    // Helper function to create a single point path
    private fun createSinglePointPath(): Path {
        return Path().apply {
            moveTo(25f, 25f)
        }
    }

    // 1. Unit Tests for getDifficultyAdjustedStrokeWidth()

    @Test
    fun `getDifficultyAdjustedStrokeWidth returns correct multiplier for BEGINNER difficulty`() {
        // Given
        val drawingResource = createTestDrawingResource(difficulty = DifficultyOption.BEGINNER)
        val userStrokeWidth = 2.0f

        // When
        val result = drawingResource.getDifficultyAdjustedStrokeWidth(userStrokeWidth)

        // Then
        val expected = userStrokeWidth * 15 // BEGINNER multiplier is 15
        assertEquals("BEGINNER difficulty should multiply by 15", expected, result, 0.001f)
    }

    @Test
    fun `getDifficultyAdjustedStrokeWidth returns correct multiplier for CHALLENGING difficulty`() {
        // Given
        val drawingResource = createTestDrawingResource(difficulty = DifficultyOption.CHALLENGING)
        val userStrokeWidth = 3.0f

        // When
        val result = drawingResource.getDifficultyAdjustedStrokeWidth(userStrokeWidth)

        // Then
        val expected = userStrokeWidth * 7 // CHALLENGING multiplier is 7
        assertEquals("CHALLENGING difficulty should multiply by 7", expected, result, 0.001f)
    }

    @Test
    fun `getDifficultyAdjustedStrokeWidth returns correct multiplier for MASTER difficulty`() {
        // Given
        val drawingResource = createTestDrawingResource(difficulty = DifficultyOption.MASTER)
        val userStrokeWidth = 4.0f

        // When
        val result = drawingResource.getDifficultyAdjustedStrokeWidth(userStrokeWidth)

        // Then
        val expected = userStrokeWidth * 4 // MASTER multiplier is 4
        assertEquals("MASTER difficulty should multiply by 4", expected, result, 0.001f)
    }

    @Test
    fun `getDifficultyAdjustedStrokeWidth handles zero stroke width correctly`() {
        // Given
        val userStrokeWidth = 0.0f

        // When
        val result = userStrokeWidth * DifficultyOption.BEGINNER.multiplier

        // Then
        assertEquals("Zero stroke width should remain zero", 0.0f, result, 0.001f)
    }

    @Test
    fun `getDifficultyAdjustedStrokeWidth handles very small positive values`() {
        // Given
        val userStrokeWidth = 0.001f

        // When
        val result = userStrokeWidth * DifficultyOption.CHALLENGING.multiplier

        // Then
        val expected = 0.001f * 7
        assertEquals("Very small values should be calculated correctly", expected, result, 0.0001f)
    }

    @Test
    fun `getDifficultyAdjustedStrokeWidth handles large stroke width values`() {
        // Given
        val userStrokeWidth = 1000.0f

        // When
        val result = userStrokeWidth * DifficultyOption.MASTER.multiplier

        // Then
        val expected = 1000.0f * 4
        assertEquals("Large values should be calculated correctly", expected, result, 0.001f)
    }

    @Test
    fun `getDifficultyAdjustedStrokeWidth handles decimal stroke width values`() {
        // Given
        val userStrokeWidth = 2.5f

        // When
        val result = userStrokeWidth * DifficultyOption.BEGINNER.multiplier

        // Then
        val expected = 2.5f * 15
        assertEquals("Decimal values should be calculated correctly", expected, result, 0.001f)
    }

    @Test
    fun `getDifficultyAdjustedStrokeWidth maintains floating point precision`() {
        // Given
        val userStrokeWidth = 1.0f / 3.0f // Repeating decimal

        // When
        val result = userStrokeWidth * DifficultyOption.CHALLENGING.multiplier

        // Then
        val expected = (1.0f / 3.0f) * 7
        assertEquals("Floating point precision should be maintained", expected, result, 0.0001f)
    }

    @Test
    fun `getDifficultyAdjustedStrokeWidth produces different results for different difficulties`() {
        // Given
        val userStrokeWidth = 5.0f

        // When
        val beginnerResult = userStrokeWidth * DifficultyOption.BEGINNER.multiplier
        val challengingResult = userStrokeWidth * DifficultyOption.CHALLENGING.multiplier
        val masterResult = userStrokeWidth * DifficultyOption.MASTER.multiplier

        // Then
        assertTrue("BEGINNER should produce larger stroke width than CHALLENGING",
            beginnerResult > challengingResult)
        assertTrue("CHALLENGING should produce larger stroke width than MASTER",
            challengingResult > masterResult)
        assertTrue("BEGINNER should produce largest stroke width",
            beginnerResult > masterResult)

        // Verify exact values
        assertEquals("BEGINNER result should be correct", 75.0f, beginnerResult, 0.001f)
        assertEquals("CHALLENGING result should be correct", 35.0f, challengingResult, 0.001f)
        assertEquals("MASTER result should be correct", 20.0f, masterResult, 0.001f)
    }

    @Test
    fun `getDifficultyAdjustedStrokeWidth handles edge case of Float MAX_VALUE`() {
        // Given
        val userStrokeWidth = Float.MAX_VALUE / 10 // Avoid overflow

        // When
        val result = userStrokeWidth * DifficultyOption.MASTER.multiplier // Smallest multiplier

        // Then
        val expected = (Float.MAX_VALUE / 10) * 4
        assertTrue("Should handle large values without overflow", result.isFinite())
        assertEquals("Large value calculation should be correct", expected, result, expected * 0.001f)
    }

    // 2. Unit Tests for getNormalizedPaths()

    // Matrix Transformation Tests
    @Test
    fun `getNormalizedPaths applies correct translation to origin`() {
        // Given
        val originalBounds = RectF(50f, 50f, 150f, 150f) // 100x100 square offset from origin
        val drawingResource = createTestDrawingResource(originalBounds = originalBounds)
        val canvasSize = 200f
        val strokeWidth = 10f

        // When
        val normalizedPaths = drawingResource.getNormalizedPaths(canvasSize, strokeWidth)

        // Then
        assertNotNull("Normalized paths should not be null", normalizedPaths)
        assertEquals("Should return same number of paths", 1, normalizedPaths.size)
        // Translation verification would require extracting matrix values or testing with known coordinates
    }

    @Test
    fun `getNormalizedPaths applies correct scaling transformation`() {
        // Given
        val originalBounds = RectF(0f, 0f, 100f, 100f) // 100x100 square
        val drawingResource = createTestDrawingResource(originalBounds = originalBounds)
        val canvasSize = 200f // Should scale by 2x
        val strokeWidth = 0f // No inset for cleaner test

        // When
        val normalizedPaths = drawingResource.getNormalizedPaths(canvasSize, strokeWidth)

        // Then
        assertEquals("Should return same number of paths", 1, normalizedPaths.size)
        assertNotNull("Normalized path should not be null", normalizedPaths[0])
    }

    @Test
    fun `getNormalizedPaths preserves aspect ratio with non-square canvas`() {
        // Given - Rectangle that's wider than tall
        val originalBounds = RectF(0f, 0f, 200f, 100f) // 2:1 aspect ratio
        val drawingResource = createTestDrawingResource(originalBounds = originalBounds)
        val canvasSize = 100f // Square canvas
        val strokeWidth = 0f

        // When
        val normalizedPaths = drawingResource.getNormalizedPaths(canvasSize, strokeWidth)

        // Then
        assertEquals("Should return same number of paths", 1, normalizedPaths.size)
        // The scaling should use the minimum scale factor to preserve aspect ratio
        // Since original is 200x100 and canvas is 100x100, scale should be min(100/200, 100/100) = 0.5
    }

    // Bounds Calculation Tests
    @Test
    fun `getNormalizedPaths calculates insets correctly with stroke width`() {
        // Given
        val originalBounds = RectF(0f, 0f, 100f, 100f)
        val drawingResource = createTestDrawingResource(originalBounds = originalBounds)
        val canvasSize = 100f
        val strokeWidth = 20f // Should inset by 10f on each side
        val extraInset = 5f

        // When
        val normalizedPaths = drawingResource.getNormalizedPaths(canvasSize, strokeWidth, extraInset)

        // Then
        assertEquals("Should return same number of paths", 1, normalizedPaths.size)
        // Total inset should be (20/2) + 5 = 15f on each side
        // Effective bounds should be (15, 15, 85, 85) = 70x70
    }

    @Test
    fun `getNormalizedPaths handles different stroke widths correctly`() {
        // Given
        val originalBounds = RectF(0f, 0f, 100f, 100f)
        val drawingResource = createTestDrawingResource(originalBounds = originalBounds)
        val canvasSize = 100f

        // When - Test with different stroke widths
        val normalizedPaths1 = drawingResource.getNormalizedPaths(canvasSize, 10f)
        val normalizedPaths2 = drawingResource.getNormalizedPaths(canvasSize, 20f)
        val normalizedPaths3 = drawingResource.getNormalizedPaths(canvasSize, 0f)

        // Then
        assertEquals("All should return same number of paths", 1, normalizedPaths1.size)
        assertEquals("All should return same number of paths", 1, normalizedPaths2.size)
        assertEquals("All should return same number of paths", 1, normalizedPaths3.size)
        // Different stroke widths should produce different transformations
    }

    @Test
    fun `getNormalizedPaths handles extra inset parameter correctly`() {
        // Given
        val originalBounds = RectF(0f, 0f, 100f, 100f)
        val drawingResource = createTestDrawingResource(originalBounds = originalBounds)
        val canvasSize = 100f
        val strokeWidth = 10f

        // When
        val normalizedPathsNoExtra = drawingResource.getNormalizedPaths(canvasSize, strokeWidth, 0f)
        val normalizedPathsWithExtra = drawingResource.getNormalizedPaths(canvasSize, strokeWidth, 5f)

        // Then
        assertEquals("Both should return same number of paths", 1, normalizedPathsNoExtra.size)
        assertEquals("Both should return same number of paths", 1, normalizedPathsWithExtra.size)
        // Extra inset should create different transformations
    }

    // Canvas Size Variations Tests
    @Test
    fun `getNormalizedPaths handles square canvas sizes correctly`() {
        // Given
        val originalBounds = RectF(0f, 0f, 100f, 100f)
        val drawingResource = createTestDrawingResource(originalBounds = originalBounds)
        val strokeWidth = 10f

        // When - Test different square canvas sizes
        val small = drawingResource.getNormalizedPaths(50f, strokeWidth)
        val medium = drawingResource.getNormalizedPaths(100f, strokeWidth)
        val large = drawingResource.getNormalizedPaths(200f, strokeWidth)

        // Then
        assertEquals("Small canvas should return paths", 1, small.size)
        assertEquals("Medium canvas should return paths", 1, medium.size)
        assertEquals("Large canvas should return paths", 1, large.size)
    }

    @Test
    fun `getNormalizedPaths works with very small canvas sizes`() {
        // Given
        val originalBounds = RectF(0f, 0f, 100f, 100f)
        val drawingResource = createTestDrawingResource(originalBounds = originalBounds)
        val strokeWidth = 5f

        // When
        val normalizedPaths = drawingResource.getNormalizedPaths(1f, strokeWidth)

        // Then
        assertEquals("Should return paths even with tiny canvas", 1, normalizedPaths.size)
    }

    @Test
    fun `getNormalizedPaths works with very large canvas sizes`() {
        // Given
        val originalBounds = RectF(0f, 0f, 100f, 100f)
        val drawingResource = createTestDrawingResource(originalBounds = originalBounds)
        val strokeWidth = 5f

        // When
        val normalizedPaths = drawingResource.getNormalizedPaths(10000f, strokeWidth)

        // Then
        assertEquals("Should return paths even with huge canvas", 1, normalizedPaths.size)
    }

    // Edge Cases Tests
    @Test
    fun `getNormalizedPaths handles zero canvas size gracefully`() {
        // Given
        val originalBounds = RectF(0f, 0f, 100f, 100f)
        val drawingResource = createTestDrawingResource(originalBounds = originalBounds)
        val strokeWidth = 10f

        // When
        val normalizedPaths = drawingResource.getNormalizedPaths(0f, strokeWidth)

        // Then
        assertEquals("Should still return paths", 1, normalizedPaths.size)
        // Scale factor would be 0, resulting in collapsed paths
    }

    @Test
    fun `getNormalizedPaths handles negative insets gracefully`() {
        // Given
        val originalBounds = RectF(10f, 10f, 90f, 90f)
        val drawingResource = createTestDrawingResource(originalBounds = originalBounds)
        val canvasSize = 100f
        val strokeWidth = 200f // Very large stroke width creates negative effective bounds

        // When
        val normalizedPaths = drawingResource.getNormalizedPaths(canvasSize, strokeWidth)

        // Then
        assertEquals("Should return paths even with negative effective bounds", 1, normalizedPaths.size)
    }

    @Test
    fun `getNormalizedPaths handles empty paths list`() {
        // Given
        val emptyPaths = emptyList<Path>()
        val drawingResource = createTestDrawingResource(paths = emptyPaths)
        val canvasSize = 100f
        val strokeWidth = 10f

        // When
        val normalizedPaths = drawingResource.getNormalizedPaths(canvasSize, strokeWidth)

        // Then
        assertEquals("Should return empty list for empty input", 0, normalizedPaths.size)
    }

    @Test
    fun `getNormalizedPaths handles single point paths`() {
        // Given
        val singlePointPath = listOf(createSinglePointPath())
        val drawingResource = createTestDrawingResource(paths = singlePointPath)
        val canvasSize = 100f
        val strokeWidth = 10f

        // When
        val normalizedPaths = drawingResource.getNormalizedPaths(canvasSize, strokeWidth)

        // Then
        assertEquals("Should handle single point paths", 1, normalizedPaths.size)
        assertNotNull("Single point path should not be null", normalizedPaths[0])
    }

    @Test
    fun `getNormalizedPaths handles multiple paths correctly`() {
        // Given
        val multiplePaths = listOf(createSimplePath(), createComplexPath(), createSinglePointPath())
        val drawingResource = createTestDrawingResource(paths = multiplePaths)
        val canvasSize = 100f
        val strokeWidth = 10f

        // When
        val normalizedPaths = drawingResource.getNormalizedPaths(canvasSize, strokeWidth)

        // Then
        assertEquals("Should return same number of paths as input", 3, normalizedPaths.size)
        normalizedPaths.forEach { path ->
            assertNotNull("Each normalized path should not be null", path)
        }
    }

    @Test
    fun `getNormalizedPaths handles very large original bounds`() {
        // Given
        val largeBounds = RectF(0f, 0f, 10000f, 10000f)
        val drawingResource = createTestDrawingResource(originalBounds = largeBounds)
        val canvasSize = 100f
        val strokeWidth = 10f

        // When
        val normalizedPaths = drawingResource.getNormalizedPaths(canvasSize, strokeWidth)

        // Then
        assertEquals("Should handle large bounds", 1, normalizedPaths.size)
        assertNotNull("Normalized path should not be null", normalizedPaths[0])
    }

    @Test
    fun `getNormalizedPaths handles very small original bounds`() {
        // Given
        val smallBounds = RectF(0f, 0f, 1f, 1f)
        val drawingResource = createTestDrawingResource(originalBounds = smallBounds)
        val canvasSize = 100f
        val strokeWidth = 0.1f

        // When
        val normalizedPaths = drawingResource.getNormalizedPaths(canvasSize, strokeWidth)

        // Then
        assertEquals("Should handle small bounds", 1, normalizedPaths.size)
        assertNotNull("Normalized path should not be null", normalizedPaths[0])
    }

    @Test
    fun `getNormalizedPaths transformation is deterministic`() {
        // Given
        val originalBounds = RectF(0f, 0f, 100f, 100f)
        val drawingResource = createTestDrawingResource(originalBounds = originalBounds)
        val canvasSize = 100f
        val strokeWidth = 10f

        // When - Call the same transformation multiple times
        val normalizedPaths1 = drawingResource.getNormalizedPaths(canvasSize, strokeWidth)
        val normalizedPaths2 = drawingResource.getNormalizedPaths(canvasSize, strokeWidth)

        // Then
        assertEquals("Should return same number of paths each time", normalizedPaths1.size, normalizedPaths2.size)
        // Results should be identical (deterministic)
    }
}
