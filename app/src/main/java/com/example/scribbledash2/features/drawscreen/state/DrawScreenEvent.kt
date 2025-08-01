package com.example.scribbledash2.features.drawscreen.state

import androidx.compose.ui.geometry.Offset

/**
 * Events that can be triggered from the DrawScreen
 */
sealed class DrawScreenEvent {
    data class StartStroke(val position: Offset) : DrawScreenEvent()
    data class UpdateStroke(val position: Offset) : DrawScreenEvent()
    object EndStroke : DrawScreenEvent()
    object UndoStroke : DrawScreenEvent()
    object RedoStroke : DrawScreenEvent()
    object ClearCanvas : DrawScreenEvent()
    object NavigateBack : DrawScreenEvent()
    object SubmitDrawing : DrawScreenEvent()
}
