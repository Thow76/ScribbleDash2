package com.example.scribbledash2.features.home.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import com.example.scribbledash2.features.home.state.GameMode
import com.example.scribbledash2.features.home.state.HomeEvent
import com.example.scribbledash2.features.home.state.HomeUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel for the HomeScreen following MVVM + StateFlow pattern
 */
@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {

    // Private mutable state flow that stores the current UI state
    private val _uiState = MutableStateFlow(HomeUiState())

    // Public immutable state flow exposed to the UI
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // Initialize with default game modes
        _uiState.value = HomeUiState(
            isLoading = false,
            gameModes = listOf(GameMode.Companion.OneRoundWonder)
        )
    }

    /**
     * Handles UI events from the HomeScreen
     */
    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.GameModeSelected -> {
                // This would handle any state updates needed when a game mode is selected
                // For now, navigation is handled at the UI layer
            }
            is HomeEvent.SecondaryButtonClicked -> {
                // Will be implemented in Milestone 2
            }
        }
    }
}