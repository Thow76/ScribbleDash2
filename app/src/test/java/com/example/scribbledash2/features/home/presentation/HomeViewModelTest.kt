package com.example.scribbledash2.features.home.presentation

import com.example.scribbledash2.features.home.state.GameMode
import com.example.scribbledash2.features.home.state.HomeEvent
import com.example.scribbledash2.features.home.viewmodel.HomeViewModel
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeViewModelTest {

    @Test
    fun initialUiState_isDefault() = runBlocking {
        val viewModel = HomeViewModel()
        val state = viewModel.uiState.first()

        assertEquals("isLoading should be false by default", false, state.isLoading)
        assertEquals("gameModes should contain only OneRoundWonder", listOf(GameMode.OneRoundWonder), state.gameModes)
    }

    @Test
    fun onEvent_gameModeSelected_doesNotChangeState() = runBlocking {
        val viewModel = HomeViewModel()
        val before = viewModel.uiState.first()

        viewModel.onEvent(HomeEvent.GameModeSelected)
        val after = viewModel.uiState.first()

        assertEquals("onEvent GameModeSelected should not alter state", before, after)
    }

    @Test
    fun onEvent_secondaryButtonClicked_doesNotChangeState() = runBlocking {
        val viewModel = HomeViewModel()
        val before = viewModel.uiState.first()

        viewModel.onEvent(HomeEvent.SecondaryButtonClicked)
        val after = viewModel.uiState.first()

        assertEquals("onEvent SecondaryButtonClicked should not alter state", before, after)
    }
}
