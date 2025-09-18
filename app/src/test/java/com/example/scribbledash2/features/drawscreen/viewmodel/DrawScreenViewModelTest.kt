package com.example.scribbledash2.features.drawscreen.viewmodel

import android.content.Context
import androidx.compose.ui.geometry.Offset
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.common.domain.repository.DrawingResourceRepository
import com.example.scribbledash2.features.common.domain.usecase.LoadSvgResourcesUseCase
import com.example.scribbledash2.features.drawscreen.domain.DrawingComparer
import com.example.scribbledash2.features.drawscreen.state.DrawScreenEvent
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock

class DrawScreenViewModelTest {

    private lateinit var viewModel: DrawScreenViewModel

    @Before
    fun setUp() {
        val repository = object : DrawingResourceRepository {
            override suspend fun loadAllResources(): List<DrawingResource> = emptyList()

            override suspend fun getRandomResource(): DrawingResource? = null

            override suspend fun getResourceById(resourceId: String): DrawingResource? = null
        }
        val loadSvgResourcesUseCase = LoadSvgResourcesUseCase(repository)
        val comparer = DrawingComparer()
        val context: Context = mock()

        viewModel = DrawScreenViewModel(
            loadSvgResourcesUseCase = loadSvgResourcesUseCase,
            comparer = comparer,
            context = context
        )
    }

    @Test
    fun handleEndStroke_keepsAllStrokesBeyondFive() {
        repeat(6) { index ->
            val start = Offset(index.toFloat(), index.toFloat())
            viewModel.onEvent(DrawScreenEvent.StartStroke(start))
            viewModel.onEvent(DrawScreenEvent.UpdateStroke(start))
            viewModel.onEvent(DrawScreenEvent.EndStroke)
        }

        val strokes = viewModel.uiState.value.strokes
        assertEquals(6, strokes.size)
    }
}
