package com.example.scribbledash2.features.common.data.datasource

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.scribbledash2.features.common.domain.utils.SvgParser
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AssetSvgDataSourceTest {

    private lateinit var assetDataSource: AssetSvgDataSource

    @Before
    fun setup() {
        val context: Context = ApplicationProvider.getApplicationContext()
        assetDataSource = AssetSvgDataSource(context, CacheDataSource(), SvgParser())
    }

    @Test
    fun loadSvgResources_returnsNonEmptyList() = runBlocking {
        val resources = assetDataSource.loadSvgResources()
        assertTrue("Should load at least one resource", resources.isNotEmpty())
    }

    @Test
    fun loadSvgFile_returnsResource() = runBlocking {
        val resource = assetDataSource.loadSvgFile("cat.svg")
        assertNotNull("Should parse cat.svg", resource)
    }
}
