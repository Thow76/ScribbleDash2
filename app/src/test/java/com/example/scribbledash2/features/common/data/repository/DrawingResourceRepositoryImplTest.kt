package com.example.scribbledash2.features.common.data.repository

import android.graphics.Path
import android.graphics.RectF
import com.example.scribbledash2.features.common.data.datasource.AssetSvgDataSource
import com.example.scribbledash2.features.common.data.datasource.CacheDataSource
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.clearInvocations
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class DrawingResourceRepositoryImplTest {

    private lateinit var cacheDataSource: CacheDataSource
    private lateinit var assetDataSource: AssetSvgDataSource
    private lateinit var repository: DrawingResourceRepositoryImpl

    private val sampleResource = DrawingResource(
        id = "sample",
        name = "Sample",
        paths = listOf(Path()),
        originalBounds = RectF(0f, 0f, 10f, 10f),
        strokeWidth = 2f,
        category = "test"
    )

    @Before
    fun setup() {
        cacheDataSource = CacheDataSource()
        assetDataSource = mock()
        repository = DrawingResourceRepositoryImpl(assetDataSource, cacheDataSource)
    }

    @Test
    fun loadAllResources_usesCacheAfterInitialLoad() = runTest {
        whenever(assetDataSource.loadSvgResources()).thenAnswer {
            runBlocking {
                cacheDataSource.cacheResource(sampleResource)
            }
            listOf(sampleResource)
        }

        val firstLoad = repository.loadAllResources()
        assertEquals(listOf(sampleResource), firstLoad)

        clearInvocations(assetDataSource)

        val secondLoad = repository.loadAllResources()

        assertEquals(firstLoad, secondLoad)
        verify(assetDataSource, never()).loadSvgResources()
    }
}
