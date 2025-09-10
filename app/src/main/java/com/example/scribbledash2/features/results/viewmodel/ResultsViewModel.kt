package com.example.scribbledash2.features.results.viewmodel

import android.graphics.BitmapFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scribbledash2.features.drawscreen.domain.ComparisonResult
import com.example.scribbledash2.features.results.state.ResultsNavigationEvent
import com.example.scribbledash2.features.results.state.ResultsUiState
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
        val result: ComparisonResult? = savedStateHandle["comparisonResult"]
        val userPath: String? = savedStateHandle["userBitmapPath"]
        val referencePath: String? = savedStateHandle["referenceBitmapPath"]

        val userBitmap = userPath?.let { BitmapFactory.decodeFile(it) }
        val referenceBitmap = referencePath?.let { BitmapFactory.decodeFile(it) }

        _uiState.value = ResultsUiState(
            score = result?.score ?: 0,
            rating = result?.rating ?: "",
            userBitmap = userBitmap,
            referenceBitmap = referenceBitmap
        )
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
