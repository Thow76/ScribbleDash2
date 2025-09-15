package com.example.scribbledash2.features.drawscreen.viewmodel

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scribbledash2.features.drawscreen.components.DrawingStroke
import com.example.scribbledash2.features.drawscreen.state.DrawPhase
import com.example.scribbledash2.features.drawscreen.state.DrawScreenEvent
import com.example.scribbledash2.features.drawscreen.state.DrawScreenUiState
import com.example.scribbledash2.features.drawscreen.state.DrawScreenNavigationEvent
import com.example.scribbledash2.features.common.domain.usecase.LoadSvgResourcesUseCase
import com.example.scribbledash2.features.drawscreen.domain.DrawingComparer
import com.example.scribbledash2.features.drawscreen.domain.toImageBitmap
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for the DrawScreen that manages drawing state and operations
 */
@HiltViewModel
class DrawScreenViewModel @Inject constructor(
    private val loadSvgResourcesUseCase: LoadSvgResourcesUseCase,
    private val comparer: DrawingComparer
) : ViewModel() {

    // Private mutable state flow
    private val _uiState = MutableStateFlow(DrawScreenUiState())

    // Public immutable state flow exposed to the UI
    val uiState: StateFlow<DrawScreenUiState> = _uiState.asStateFlow()

    private val _navigation = MutableSharedFlow<DrawScreenNavigationEvent>()
    val navigation: SharedFlow<DrawScreenNavigationEvent> = _navigation.asSharedFlow()

    companion object {
        private const val MAX_UNDO_STROKES = 5
        private const val MAX_REDO_STROKES = 5
        private const val DEFAULT_CANVAS_SIZE = 100f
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
                if (resource != null) {
                    val generatedBitmap = resource.toImageBitmap(DEFAULT_CANVAS_SIZE)
                    _uiState.value = _uiState.value.copy(
                        targetResource = resource,
                        previewBitmap = generatedBitmap,
                        isLoading = false,
                        phase = DrawPhase.PREVIEW,
                        countdown = 3
                    )
                    startPreviewCountdown()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Failed to load drawing resources"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load drawing resources: ${e.message}"
                )
            }
        }
    }

    private fun startPreviewCountdown() {
        viewModelScope.launch {
            for (i in 3 downTo 1) {
                delay(1_000L)
                _uiState.value = _uiState.value.copy(countdown = i - 1)
            }
            _uiState.value = _uiState.value.copy(phase = DrawPhase.DRAW)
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

    fun handleSubmitDrawing() {
        val currentState = _uiState.value
        if (currentState.strokes.isEmpty() || currentState.isSubmitting) return

        _uiState.value = currentState.copy(isSubmitting = true)

        viewModelScope.launch {
            try {
                val resource = currentState.targetResource ?: return@launch
                val difficultyOption = DifficultyOption.findById(currentState.difficulty)
                    ?: DifficultyOption.BEGINNER
                val comparison = comparer.compare(
                    currentState.strokes,
                    resource,
                    difficultyOption,
                    DEFAULT_CANVAS_SIZE
                )
                _navigation.emit(
                    DrawScreenNavigationEvent.NavigateToResults(comparison)
                )
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    error = "Failed to submit drawing: ${e.message}"
                )
            }
        }
    }

    /**
     * Clear any error messages
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Clear comparison result
     */
    fun clearComparisonResult() {
        _uiState.value = _uiState.value.copy(comparisonResult = null)
    }
}
