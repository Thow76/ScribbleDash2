package com.example.scribbledash2.features.results.viewmodel

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scribbledash2.features.results.state.ResultsNavigationEvent
import com.example.scribbledash2.features.results.state.ResultsUiState
import com.example.scribbledash2.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for the Results screen that exposes score, rating, and drawing bitmaps.
 */
@HiltViewModel
class ResultsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResultsUiState())
    val uiState: StateFlow<ResultsUiState> = _uiState.asStateFlow()

    private val _navigation = MutableSharedFlow<ResultsNavigationEvent>()
    val navigation: SharedFlow<ResultsNavigationEvent> = _navigation.asSharedFlow()

    init {
        val score: Int = savedStateHandle[Screen.Results.SCORE] ?: 0
        val rating: String = savedStateHandle[Screen.Results.RATING] ?: ""
        val userBitmapPath: String? = savedStateHandle[Screen.Results.USER_BITMAP_PATH]
        val referenceBitmapPath: String? = savedStateHandle[Screen.Results.REFERENCE_BITMAP_PATH]

        val userBitmap = loadImageBitmap(userBitmapPath)
        val referenceBitmap = loadImageBitmap(referenceBitmapPath)

        _uiState.value = ResultsUiState(
            score = score,
            rating = rating,
            userBitmap = userBitmap,
            referenceBitmap = referenceBitmap
        )
    }

    private fun loadImageBitmap(path: String?): ImageBitmap? {
        if (path.isNullOrBlank()) return null

        return BitmapFactory.decodeFile(path)?.asImageBitmap()
    }

    /**
     * Trigger navigation back to the difficulty selection screen.
     */
    fun onTryAgain() {
        viewModelScope.launch {
            _navigation.emit(ResultsNavigationEvent.NavigateToDifficultySelection)
        }
    }
}
