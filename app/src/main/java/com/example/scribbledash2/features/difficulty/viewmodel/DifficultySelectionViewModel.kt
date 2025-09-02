package com.example.scribbledash2.features.difficulty.viewmodel

import androidx.lifecycle.ViewModel
import com.example.scribbledash2.features.difficulty.domain.usecase.GetDifficultyOptionsUseCase
import com.example.scribbledash2.features.difficulty.state.DifficultySelectionEvent
import com.example.scribbledash2.features.difficulty.state.DifficultyUiState
import com.example.scribbledash2.features.difficulty.state.DifficultyOptionUi
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel for the Difficulty Selection screen
 * Now uses domain layer for business logic
 */
@HiltViewModel
class DifficultySelectionViewModel @Inject constructor(
    private val getDifficultyOptionsUseCase: GetDifficultyOptionsUseCase
) : ViewModel() {

    // Private mutable state flow
    private val _uiState = MutableStateFlow(DifficultyUiState())

    // Public immutable state flow exposed to the UI
    val uiState: StateFlow<DifficultyUiState> = _uiState.asStateFlow()

    init {
        // Load difficulty options when the ViewModel is created
        loadDifficultyOptions()
    }

    // Keep track of last selected difficulty option for potential future use
    private var lastSelectedDifficulty: DifficultyOption? = null

    /**
     * Handles UI events from the DifficultySelectionScreen
     */
    fun onEvent(event: DifficultySelectionEvent) {
        when (event) {
            is DifficultySelectionEvent.DifficultySelected<*> -> {
                // Accept either a DifficultyOptionUi or a String ID and convert it
                val difficulty: DifficultyOption = when (val payload = event.difficulty) {
                    is DifficultyOptionUi -> payload.domainOption
                    is String -> getDifficultyOptionsUseCase.getDifficultyById(payload)
                        ?: getDifficultyOptionsUseCase.getDefaultOption()
                    else -> getDifficultyOptionsUseCase.getDefaultOption()
                }
                lastSelectedDifficulty = difficulty
                // Additional handling could be added here if needed
            }
            is DifficultySelectionEvent.Retry -> {
                // When retry is requested, reload difficulty options
                loadDifficultyOptions()
            }
        }
    }

    /**
     * Loads the difficulty options using domain layer and updates the UI state
     */
    private fun loadDifficultyOptions() {
        try {
            // Set loading state first
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null  // Clear any previous errors
            )

            // Load options from domain layer
            val domainOptions = getDifficultyOptionsUseCase.execute()

            // Convert domain options to UI options
            val uiOptions = DifficultyOptionUi.fromDomainList(domainOptions)

            // Update UI state with loaded options
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                difficultyOptions = uiOptions
            )

        } catch (e: Exception) {
            // Handle errors by updating UI state with error message
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                error = e.message ?: "Failed to load difficulty options"
            )
        }
    }
}