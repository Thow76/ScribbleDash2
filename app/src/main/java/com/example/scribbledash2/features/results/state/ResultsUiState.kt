package com.example.scribbledash2.features.results.state

import androidx.compose.ui.graphics.ImageBitmap

/**
 * Represents the UI state for the Results screen
 */
data class ResultsUiState(
    val score: Int = 0,
    val rating: String = "",
    val userBitmap: ImageBitmap? = null,
    val referenceBitmap: ImageBitmap? = null
)
