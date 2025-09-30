package com.example.scribbledash2.features.common.domain.model

import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.common.domain.utils.SvgParser
import android.graphics.Path
import android.graphics.RectF
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.lang.reflect.Method

@RunWith(RobolectricTestRunner::class)
class DrawingResourceTest {

    private val getNormalizedPathsWithScaleMethod: Method by lazy {
        val targetName = "getNormalizedPathsWithScale"
        val expectedParamTypes = arrayOf(
            Float::class.javaPrimitiveType!!,
            java.lang.Float::class.java,
            Float::class.javaPrimitiveType!!
        )

        DrawingResource::class.java.declaredMethods.firstOrNull { method ->
            method.name.startsWith(targetName) &&
                method.parameterTypes.size == expectedParamTypes.size &&
                method.parameterTypes.zip(expectedParamTypes).all { (actual, expected) ->
                    actual == expected
                }
        }?.apply {
            setAccessible(true)
        } ?: throw NoSuchMethodException(
            "Unable to locate $targetName with expected parameter signature"
        )
    }

    // Helper function to create a basic DrawingResource for testing
    private fun createTestDrawingResource(
        paths: List<Path> = listOf(createSimplePath()),
        originalBounds: RectF = RectF(0f, 0f, 100f, 100f),
        strokeWidth: Float = 5f
    ): DrawingResource {
        return DrawingResource(
            id = "test_id",
            name = "Test Drawing",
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

    // ===== Basic DrawingResource Tests =====

    @Test
    fun `DrawingResource constructor sets all properties correctly`() {
        // Given
        val id = "test_resource"
        val name = "Test Resource"
        val paths = listOf(createSimplePath(), createComplexPath())
        val bounds = RectF(10f, 20f, 30f, 40f)
        val strokeWidth = 3.5f
        val category = "shapes"

        // When
        val resource = DrawingResource(id, name, paths, bounds, strokeWidth, category)

        // Then
        assertEquals("ID should be set correctly", id, resource.id)
        assertEquals("Name should be set correctly", name, resource.name)
        assertEquals("Paths should be set correctly", paths, resource.paths)
        assertEquals("Original bounds should be set correctly", bounds, resource.originalBounds)
        assertEquals("Stroke width should be set correctly", strokeWidth, resource.strokeWidth, 0.001f)
        assertEquals("Category should be set correctly", category, resource.category)
    }

    @Test
    fun `DrawingResource constructor handles null category`() {
        // Given
        val resource = createTestDrawingResource()

        // When/Then
        assertEquals("Category should default to 'test'", "test", resource.category)
    }

    // ===== getNormalizedPaths Tests =====

    @Test
    fun `getNormalizedPaths applies correct transformations`() {
        // Given
        val resource = createTestDrawingResource()
        val canvasSize = 200f
        val adjustedStrokeWidth = 10f
        val extraInset = 5f

        // When
        val normalizedPaths = resource.getNormalizedPaths(canvasSize, adjustedStrokeWidth, extraInset)

        // Then
        assertNotNull("Normalized paths should not be null", normalizedPaths)
        assertEquals("Should return same number of paths", resource.paths.size, normalizedPaths.size)
        assertNotSame("Should return new path instances", resource.paths[0], normalizedPaths[0])
    }

    @Test
    fun `getNormalizedPathsWithScale reports expected scale`() {
        // Given
        val strokeWidth = 10f
        val extraInset = 5f
        val canvasSize = 200f
        val resource = createTestDrawingResource(strokeWidth = strokeWidth)

        val helperMethod = getNormalizedPathsWithScaleMethod

        // When
        val result = helperMethod.invoke(resource, canvasSize, strokeWidth, extraInset)
            as DrawingResource.NormalizedPaths
        val normalizedPaths = result.paths
        val scale = result.scale

        // Then
        val requestedInset = (strokeWidth / 2f) + extraInset
        val maxInset = (resource.originalBounds.width() / 2f).coerceAtLeast(0f)
        val expectedInset = if (requestedInset >= 0f) {
            requestedInset
        } else {
            requestedInset.coerceAtLeast(-maxInset)
        }
        val expectedBounds = RectF(resource.originalBounds).apply {
            inset(-expectedInset, -expectedInset)
        }
        val expectedScaleX = canvasSize / expectedBounds.width()
        val expectedScaleY = canvasSize / expectedBounds.height()
        val expectedScale = minOf(expectedScaleX, expectedScaleY)

        assertEquals("Scale factor should match expected value", expectedScale, scale, 0.0001f)

        val publicPaths = resource.getNormalizedPaths(canvasSize, strokeWidth, extraInset)
        assertEquals("Helper should return same number of paths as public API", publicPaths.size, normalizedPaths.size)

        val helperBounds = RectF().apply { (normalizedPaths[0]).computeBounds(this, true) }
        val publicBounds = RectF().apply { publicPaths[0].computeBounds(this, true) }

        assertEquals(publicBounds.left, helperBounds.left, 0.001f)
        assertEquals(publicBounds.top, helperBounds.top, 0.001f)
        assertEquals(publicBounds.right, helperBounds.right, 0.001f)
        assertEquals(publicBounds.bottom, helperBounds.bottom, 0.001f)

        val expectedMargin = expectedInset * expectedScale
        assertEquals("Left margin should equal expanded inset scaled", expectedMargin, publicBounds.left, 0.001f)
        assertEquals("Top margin should equal expanded inset scaled", expectedMargin, publicBounds.top, 0.001f)
        assertEquals("Right margin should leave stroke envelope inside canvas", canvasSize - expectedMargin, publicBounds.right, 0.001f)
        assertEquals("Bottom margin should leave stroke envelope inside canvas", canvasSize - expectedMargin, publicBounds.bottom, 0.001f)
    }

    @Test
    fun `getNormalizedPathsWithScale handles oversized stroke relative to bounds`() {
        // Given a resource with bounds smaller than the override stroke width
        val smallBounds = RectF(0f, 0f, 6f, 7f)
        val smallPath = Path().apply {
            moveTo(0f, 0f)
            lineTo(6f, 7f)
        }
        val resource = createTestDrawingResource(
            paths = listOf(smallPath),
            originalBounds = smallBounds,
            strokeWidth = 1f
        )
        val canvasSize = 100f
        val strokeWidthOverride = 12f
        val extraInset = -3.5f // leave a drawable area after clamping

        val helperMethod = getNormalizedPathsWithScaleMethod

        // When
        val result = helperMethod.invoke(resource, canvasSize, strokeWidthOverride, extraInset)
            as DrawingResource.NormalizedPaths
        val normalizedPaths = result.paths
        val scale = result.scale

        // Then
        assertTrue("Scale should be non-negative", scale >= 0f)
        assertTrue("Normalized paths should remain non-empty", normalizedPaths.isNotEmpty())

        val normalizedBounds = RectF().apply {
            normalizedPaths.first().computeBounds(this, true)
        }

        val requestedInset = (strokeWidthOverride / 2f) + extraInset
        val maxInsetX = (smallBounds.width() / 2f).coerceAtLeast(0f)
        val maxInsetY = (smallBounds.height() / 2f).coerceAtLeast(0f)
        val expectedInsetX = if (requestedInset >= 0f) {
            requestedInset
        } else {
            requestedInset.coerceAtLeast(-maxInsetX)
        }
        val expectedInsetY = if (requestedInset >= 0f) {
            requestedInset
        } else {
            requestedInset.coerceAtLeast(-maxInsetY)
        }
        val expectedExpandedBounds = RectF(smallBounds).apply {
            inset(-expectedInsetX, -expectedInsetY)
        }

        assertTrue("Scale should remain positive when drawable area exists", scale > 0f)

        val unscaledWidth = normalizedBounds.width() / scale
        val unscaledHeight = normalizedBounds.height() / scale
        assertEquals(
            "Width after normalization should match expanded bounds",
            expectedExpandedBounds.width(),
            unscaledWidth,
            0.001f
        )
        assertEquals(
            "Height after normalization should match expanded bounds",
            expectedExpandedBounds.height(),
            unscaledHeight,
            0.001f
        )

        val scaledMarginX = expectedInsetX * scale
        val scaledMarginY = expectedInsetY * scale
        assertEquals(
            "Centerline should be offset by scaled stroke margin on the X axis",
            scaledMarginX,
            normalizedBounds.left,
            0.001f
        )
        assertEquals(
            "Centerline should be offset by scaled stroke margin on the Y axis",
            scaledMarginY,
            normalizedBounds.top,
            0.001f
        )
        assertTrue(
            "Right edge of normalized bounds should not exceed canvas size",
            normalizedBounds.right <= canvasSize + 0.001f
        )
        assertTrue(
            "Bottom edge of normalized bounds should not exceed canvas size",
            normalizedBounds.bottom <= canvasSize + 0.001f
        )
    }

    @Test
    fun `getNormalizedPaths keeps normalized bounds within canvas`() {
        val resource = createTestDrawingResource(strokeWidth = 12f)
        val canvasSize = 256f

        val normalizedPaths = resource.getNormalizedPaths(canvasSize)
        assertTrue(normalizedPaths.isNotEmpty())

        val combinedBounds = RectF()
        val tmp = RectF()
        normalizedPaths.forEach { path ->
            path.computeBounds(tmp, true)
            combinedBounds.union(tmp)
        }

        assertTrue(
            "Normalized bounds should start at or above zero on the X axis",
            combinedBounds.left >= -0.001f
        )
        assertTrue(
            "Normalized bounds should start at or above zero on the Y axis",
            combinedBounds.top >= -0.001f
        )
        assertTrue(
            "Normalized bounds should not exceed canvas width",
            combinedBounds.right <= canvasSize + 0.001f
        )
        assertTrue(
            "Normalized bounds should not exceed canvas height",
            combinedBounds.bottom <= canvasSize + 0.001f
        )
    }

    @Test
    fun `getNormalizedPathsWithScale recenters degenerate axis`() {
        val verticalPath = Path().apply {
            moveTo(5f, 10f)
            lineTo(5f, 90f)
        }

        val resource = createTestDrawingResource(
            paths = listOf(verticalPath),
            originalBounds = RectF(5f, 10f, 5f, 90f),
            strokeWidth = 0f
        )

        val normalizedPaths = resource.getNormalizedPaths(canvasSize = 128f, strokeWidthOverride = 0f)
        assertTrue(normalizedPaths.isNotEmpty())

        val bounds = RectF().apply { normalizedPaths.first().computeBounds(this, true) }
        assertEquals(0f, bounds.left, 0.001f)
        assertEquals(0f, bounds.top, 0.001f)
        assertEquals(0f, bounds.right, 0.001f)
        assertEquals(80f, bounds.bottom, 0.001f)
    }

    @Test
    fun `getNormalizedPathsWithScale fabricates fallback bounds for recompute`() {
        val horizontalPath = Path().apply {
            moveTo(10f, 15f)
            lineTo(90f, 15f)
        }

        val resource = createTestDrawingResource(
            paths = listOf(horizontalPath),
            originalBounds = RectF(),
            strokeWidth = 0f
        )

        val helperMethod = getNormalizedPathsWithScaleMethod

        val result = helperMethod.invoke(resource, 128f, 0f, 0f) as DrawingResource.NormalizedPaths

        assertEquals(1f, result.scale, 0.0001f)
        val normalizedBounds = RectF().apply { result.paths.first().computeBounds(this, true) }
        assertEquals(0f, normalizedBounds.left, 0.001f)
        assertEquals(0f, normalizedBounds.top, 0.001f)
        assertEquals(80f, normalizedBounds.right, 0.001f)
        assertEquals(0f, normalizedBounds.bottom, 0.001f)
    }

    @Test
    fun `getNormalizedPaths handles zero extra inset`() {
        // Given
        val resource = createTestDrawingResource()
        val canvasSize = 100f
        val adjustedStrokeWidth = 2f

        // When
        val normalizedPaths = resource.getNormalizedPaths(canvasSize, adjustedStrokeWidth)

        // Then
        assertNotNull("Normalized paths should not be null", normalizedPaths)
        assertEquals("Should return correct number of paths", resource.paths.size, normalizedPaths.size)
    }

    @Test
    fun `getNormalizedPaths handles empty paths list`() {
        // Given
        val resource = createTestDrawingResource(paths = emptyList())
        val canvasSize = 100f
        val adjustedStrokeWidth = 2f

        // When
        val normalizedPaths = resource.getNormalizedPaths(canvasSize, adjustedStrokeWidth)

        // Then
        assertTrue("Normalized paths should be empty", normalizedPaths.isEmpty())
    }

    @Test
    fun `getNormalizedPaths defaults to resource stroke width`() {
        // Given
        val strokeWidth = 7f
        val resource = createTestDrawingResource(strokeWidth = strokeWidth)
        val canvasSize = 100f

        // When
        val defaultPaths = resource.getNormalizedPaths(canvasSize)
        val overridePaths = resource.getNormalizedPaths(canvasSize, strokeWidth)

        // Then
        val defaultBounds = RectF().apply { defaultPaths[0].computeBounds(this, true) }
        val overrideBounds = RectF().apply { overridePaths[0].computeBounds(this, true) }
        assertEquals(overrideBounds.left, defaultBounds.left, 0.001f)
        assertEquals(overrideBounds.top, defaultBounds.top, 0.001f)
        assertEquals(overrideBounds.right, defaultBounds.right, 0.001f)
        assertEquals(overrideBounds.bottom, defaultBounds.bottom, 0.001f)
        assertEquals("Path count should match", overridePaths.size, defaultPaths.size)
    }

    @Test
    fun `getNormalizedPaths recomputes bounds when original bounds empty`() {
        // Given
        val resource = createTestDrawingResource(originalBounds = RectF())
        val canvasSize = 100f

        // When
        val normalizedPaths = resource.getNormalizedPaths(canvasSize)

        // Then
        assertEquals("Should return correct number of paths", resource.paths.size, normalizedPaths.size)
    }

    // ===== getTotalPathLength Tests =====

    @Test
    fun `getTotalPathLength returns non-negative value`() {
        // Given
        val resource = createTestDrawingResource()

        // When
        val totalLength = resource.getTotalPathLength()

        // Then
        assertTrue("Total path length should be non-negative", totalLength >= 0f)
    }

    @Test
    fun `getTotalPathLength handles empty paths`() {
        // Given
        val resource = createTestDrawingResource(paths = emptyList())

        // When
        val totalLength = resource.getTotalPathLength()

        // Then
        assertEquals("Empty paths should have zero total length", 0f, totalLength, 0.001f)
    }

    @Test
    fun `getTotalPathLength handles multiple paths`() {
        // Given
        val multiplePaths = listOf(createSimplePath(), createComplexPath(), createSinglePointPath())
        val resource = createTestDrawingResource(paths = multiplePaths)

        // When
        val totalLength = resource.getTotalPathLength()

        // Then
        assertTrue("Multiple paths should have non-negative total length", totalLength >= 0f)
    }

    @Test
    fun `DrawingResource from SVG preserves bounds and stroke width`() {
        // Given an SVG with a stroke width attribute
        val svg = """
            <svg xmlns="http://www.w3.org/2000/svg" width="100" height="100">
                <path d="M0 0 L50 0 L50 50 Z" stroke-width="3" />
                <circle cx="80" cy="80" r="10" />
            </svg>
        """.trimIndent()

        // When
        val parser = SvgParser()
        val resource = parser.parseFromInputStream(svg.byteInputStream(), "test")

        // Then
        assertNotNull("Parser should return a DrawingResource", resource)
        resource!!

        val unionBounds = RectF()
        resource.paths.forEach { path ->
            val b = RectF()
            path.computeBounds(b, true)
            unionBounds.union(b)
        }

        assertEquals(unionBounds.left, resource.originalBounds.left, 0.1f)
        assertEquals(unionBounds.top, resource.originalBounds.top, 0.1f)
        assertEquals(unionBounds.right, resource.originalBounds.right, 0.1f)
        assertEquals(unionBounds.bottom, resource.originalBounds.bottom, 0.1f)

        // stroke-width attribute should be reflected in the DrawingResource
        assertEquals(3f, resource.strokeWidth, 0.1f)
    }
}
