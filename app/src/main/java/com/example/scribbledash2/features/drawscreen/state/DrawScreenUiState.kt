package com.example.scribbledash2.features.drawscreen.state

import com.example.scribbledash2.features.drawscreen.components.DrawingStroke
import com.example.scribbledash2.features.common.domain.model.DrawingResource

/**
 * Represents the UI state for the DrawScreen
 */
data class DrawScreenUiState(
    val difficulty: String = "",
    val strokes: List<DrawingStroke> = emptyList(),
    val currentStroke: DrawingStroke? = null,
    val undoStack: List<DrawingStroke> = emptyList(),
    val redoStack: List<DrawingStroke> = emptyList(),
    val targetResource: DrawingResource? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSubmitting: Boolean = false,
    val submissionResult: SubmissionResult? = null
) {
    // Derived properties for button states
    val canUndo: Boolean get() = strokes.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()
    val canClear: Boolean get() = strokes.isNotEmpty() || currentStroke != null
    val canSubmit: Boolean get() = strokes.isNotEmpty() && !isSubmitting

    // All visible strokes (completed + current)
    val allVisibleStrokes: List<DrawingStroke>
        get() = strokes + listOfNotNull(currentStroke)
}

/**
 * Represents the result of submitting a drawing
 */
data class SubmissionResult(
    val accuracy: Float,
    val isSuccess: Boolean,
    val message: String
)
