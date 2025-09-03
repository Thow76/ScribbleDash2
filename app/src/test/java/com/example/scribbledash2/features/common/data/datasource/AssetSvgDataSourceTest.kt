package com.example.scribbledash2.features.common.data.datasource

import android.content.Context
import android.content.res.AssetManager
import org.robolectric.annotation.Config
import com.example.scribbledash2.features.common.domain.utils.SvgParser
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.coroutines.test.runTest
import org.mockito.kotlin.*
import org.robolectric.RobolectricTestRunner
import java.io.ByteArrayInputStream

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class AssetSvgDataSourceTest {

    private lateinit var assetDataSource: AssetSvgDataSource
    private lateinit var mockContext: Context
    private lateinit var mockAssetManager: AssetManager
    private lateinit var svgParser: SvgParser
    private lateinit var cacheDataSource: CacheDataSource

    private val testSvg = """
        <svg width="100" height="100" xmlns="http://www.w3.org/2000/svg">
            <path d="M10,10 L90,90" />
        </svg>
    """.trimIndent()

    private val catSvg = """
        <svg width="200" height="200" xmlns="http://www.w3.org/2000/svg">
            <circle cx="100" cy="100" r="50" />
        </svg>
    """.trimIndent()

    @Before
    fun setup() {
        // Use real instances instead of mocks for simpler testing
        svgParser = SvgParser()
        cacheDataSource = CacheDataSource()

        // Mock asset manager
        mockAssetManager = mock()
        whenever(mockAssetManager.list("drawings")).thenReturn(arrayOf("cat.svg", "dog.svg"))
        whenever(mockAssetManager.open("drawings/cat.svg")).thenReturn(ByteArrayInputStream(catSvg.toByteArray()))
        whenever(mockAssetManager.open(argThat<String> { contains("dog.svg") })).thenReturn(ByteArrayInputStream(testSvg.toByteArray()))

        // Mock context
        mockContext = mock()
        whenever(mockContext.assets).thenReturn(mockAssetManager)

        // Create the data source under test
        assetDataSource = AssetSvgDataSource(mockContext, cacheDataSource, svgParser)
    }

    @Test
    fun loadSvgResources_returnsNonEmptyList() = runTest {
        val resources = assetDataSource.loadSvgResources()
        assertTrue("Should load at least one resource", resources.isNotEmpty())
    }

    @Test
    fun loadSvgFile_returnsResource() = runTest {
        val resource = assetDataSource.loadSvgFile("cat.svg")
        assertNotNull("Should parse cat.svg", resource)
    }
}
