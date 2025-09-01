package com.example.scribbledash2.features.drawscreen.viewmodel

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scribbledash2.features.drawscreen.components.DrawingStroke
import com.example.scribbledash2.features.drawscreen.state.DrawScreenEvent
import com.example.scribbledash2.features.drawscreen.state.DrawScreenUiState
import com.example.scribbledash2.features.drawscreen.state.SubmissionResult
import com.example.scribbledash2.features.common.domain.usecase.LoadSvgResourcesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for the DrawScreen that manages drawing state and operations
 */
@HiltViewModel
class DrawScreenViewModel @Inject constructor(
    private val loadSvgResourcesUseCase: LoadSvgResourcesUseCase
) : ViewModel() {

    // Private mutable state flow
    private val _uiState = MutableStateFlow(DrawScreenUiState())

    // Public immutable state flow exposed to the UI
    val uiState: StateFlow<DrawScreenUiState> = _uiState.asStateFlow()

    companion object {
        private const val MAX_UNDO_STROKES = 5
        private const val MAX_REDO_STROKES = 5
    }

    /**
     * Initialize the DrawScreen with the selected difficulty
     */
    fun initialize(difficulty: String) {
        _uiState.value = _uiState.value.copy(
            difficulty = difficulty,
            isLoading = true
        )

        viewModelScope.launch {
            try {
                val resource = loadSvgResourcesUseCase.getRandomResource()
                _uiState.value = _uiState.value.copy(
                    targetResource = resource,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load drawing resources: ${e.message}"
                )
            }
        }
    }

    /**
     * Handles UI events from the DrawScreen
     */
    fun onEvent(event: DrawScreenEvent) {
        when (event) {
            is DrawScreenEvent.StartStroke -> handleStartStroke(event.position)
            is DrawScreenEvent.UpdateStroke -> handleUpdateStroke(event.position)
            is DrawScreenEvent.EndStroke -> handleEndStroke()
            is DrawScreenEvent.UndoStroke -> handleUndo()
            is DrawScreenEvent.RedoStroke -> handleRedo()
            is DrawScreenEvent.ClearCanvas -> handleClearCanvas()
            is DrawScreenEvent.NavigateBack -> handleNavigateBack()
            is DrawScreenEvent.SubmitDrawing -> handleSubmitDrawing()
        }
    }

    private fun handleStartStroke(position: Offset) {
        val currentState = _uiState.value

        // Clear redo stack when starting a new stroke
        val newRedoStack = emptyList<DrawingStroke>()

        // Create new stroke starting at the given position
        val newStroke = DrawingStroke().apply {
            path.moveTo(position.x, position.y)
        }

        _uiState.value = currentState.copy(
            currentStroke = newStroke,
            redoStack = newRedoStack
        )
    }

    private fun handleUpdateStroke(position: Offset) {
        val currentState = _uiState.value
        val currentStroke = currentState.currentStroke ?: return

        // Add line to the current stroke
        currentStroke.path.lineTo(position.x, position.y)

        // Create a copy to trigger recomposition
        val updatedStroke = currentStroke.copy()

        _uiState.value = currentState.copy(
            currentStroke = updatedStroke
        )
    }

    private fun handleEndStroke() {
        val currentState = _uiState.value
        val currentStroke = currentState.currentStroke ?: return

        // Add completed stroke to strokes list (maintain FIFO with max 5)
        val newStrokes = (currentState.strokes + currentStroke).takeLast(MAX_UNDO_STROKES)

        _uiState.value = currentState.copy(
            strokes = newStrokes,
            currentStroke = null
        )
    }

    private fun handleUndo() {
        val currentState = _uiState.value
        if (currentState.strokes.isEmpty()) return

        val lastStroke = currentState.strokes.last()
        val newStrokes = currentState.strokes.dropLast(1)

        // Add to redo stack (maintain max 5)
        val newRedoStack = (listOf(lastStroke) + currentState.redoStack).take(MAX_REDO_STROKES)

        _uiState.value = currentState.copy(
            strokes = newStrokes,
            redoStack = newRedoStack
        )
    }

    private fun handleRedo() {
        val currentState = _uiState.value
        if (currentState.redoStack.isEmpty()) return

        val strokeToRestore = currentState.redoStack.first()
        val newStrokes = currentState.strokes + strokeToRestore
        val newRedoStack = currentState.redoStack.drop(1)

        _uiState.value = currentState.copy(
            strokes = newStrokes,
            redoStack = newRedoStack
        )
    }

    private fun handleClearCanvas() {
        val currentState = _uiState.value

        _uiState.value = currentState.copy(
            strokes = emptyList(),
            currentStroke = null,
            redoStack = emptyList()
        )
    }

    private fun handleNavigateBack() {
        // Navigation is typically handled by the UI layer
        // This could trigger cleanup or confirmation dialogs if needed
    }

    private fun handleSubmitDrawing() {
        val currentState = _uiState.value
        if (currentState.strokes.isEmpty() || currentState.isSubmitting) return

        _uiState.value = currentState.copy(isSubmitting = true)

        viewModelScope.launch {
            try {
                // TODO: Implement actual drawing comparison logic
                // For now, simulate submission with mock result
                val accuracy = calculateMockAccuracy(currentState.strokes)
                val result = SubmissionResult(
                    accuracy = accuracy,
                    isSuccess = accuracy >= 0.7f,
                    message = if (accuracy >= 0.7f) "Great job!" else "Try again!"
                )

                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    submissionResult = result
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    error = "Failed to submit drawing: ${e.message}"
                )
            }
        }
    }

    private fun calculateMockAccuracy(strokes: List<DrawingStroke>): Float {
        // Mock calculation based on stroke count and complexity
        // TODO: Replace with actual drawing comparison algorithm
        return when {
            strokes.isEmpty() -> 0f
            strokes.size <= 3 -> 0.9f
            strokes.size <= 6 -> 0.8f
            else -> 0.7f
        }
    }

    /**
     * Clear any error messages
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Clear submission result
     */
    fun clearSubmissionResult() {
        _uiState.value = _uiState.value.copy(submissionResult = null)
    }
}
