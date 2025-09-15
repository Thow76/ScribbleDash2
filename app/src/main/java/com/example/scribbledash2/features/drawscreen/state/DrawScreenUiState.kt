package com.example.scribbledash2.features.drawscreen.state

import androidx.compose.ui.graphics.ImageBitmap
import com.example.scribbledash2.features.drawscreen.components.DrawingStroke
import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.drawscreen.domain.ComparisonResult

enum class DrawPhase {
    PREVIEW,
    DRAW
}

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
    val phase: DrawPhase = DrawPhase.DRAW,
    val countdown: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSubmitting: Boolean = false,
    val comparisonResult: ComparisonResult? = null,
    val previewBitmap: ImageBitmap? = null
) {
    // Derived properties for button states
    val canUndo: Boolean get() = strokes.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()
    val canClear: Boolean get() = strokes.isNotEmpty() || currentStroke != null
    val canSubmit: Boolean get() = strokes.isNotEmpty() && !isSubmitting
    val isDrawing: Boolean get() = phase == DrawPhase.DRAW

    // All visible strokes (completed + current)
    val allVisibleStrokes: List<DrawingStroke>
        get() = strokes + listOfNotNull(currentStroke)
}
