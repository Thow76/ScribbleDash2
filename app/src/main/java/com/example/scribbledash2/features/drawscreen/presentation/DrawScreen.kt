package com.example.scribbledash2.features.drawscreen.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.scribbledash2.navigation.navigateToResults
import com.example.scribbledash2.features.drawscreen.components.DrawScreenBottomBar
import com.example.scribbledash2.features.drawscreen.components.DrawScreenContent
import com.example.scribbledash2.features.drawscreen.components.DrawScreenTopBar
import com.example.scribbledash2.features.drawscreen.state.DrawScreenEvent
import com.example.scribbledash2.features.drawscreen.viewmodel.DrawScreenViewModel

/**
 * DrawScreen composable that provides the drawing interface for users
 *
 * @param difficulty The selected difficulty level (beginner, challenging, master)
 * @param navController Navigation controller for handling navigation actions
 * @param viewModel ViewModel for managing DrawScreen state and events
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawScreen(
    difficulty: String,
    navController: NavHostController,
    viewModel: DrawScreenViewModel = hiltViewModel()
) {
    // Initialize ViewModel with difficulty
    LaunchedEffect(difficulty) {
        viewModel.initialize(difficulty)
    }

    // Collect UI state from ViewModel
    val uiState by viewModel.uiState.collectAsState()

    // Navigate to the Results screen when a comparison result is ready
    LaunchedEffect(uiState.comparisonResult) {
        uiState.comparisonResult?.let { result ->
            navController.navigateToResults(result.score, result.rating)
            viewModel.clearComparisonResult()
        }
    }

    Scaffold(
        topBar = {
            DrawScreenTopBar(
                difficulty = uiState.difficulty,
                onBackClicked = {
                    viewModel.onEvent(DrawScreenEvent.NavigateBack)
                    navController.popBackStack()
                }
            )
        },
        bottomBar = {
            DrawScreenBottomBar(
                canUndo = uiState.canUndo,
                canRedo = uiState.canRedo,
                canClear = uiState.canClear,
                onUndoClicked = {
                    viewModel.onEvent(DrawScreenEvent.UndoStroke)
                },
                onRedoClicked = {
                    viewModel.onEvent(DrawScreenEvent.RedoStroke)
                },
                onClearClicked = {
                    viewModel.onEvent(DrawScreenEvent.ClearCanvas)
                },
                onDone = viewModel::handleSubmitDrawing
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            DrawScreenContent(
                strokes = uiState.allVisibleStrokes,
                onStartStroke = { offset ->
                    viewModel.onEvent(DrawScreenEvent.StartStroke(offset))
                },
                onUpdateStroke = { offset ->
                    viewModel.onEvent(DrawScreenEvent.UpdateStroke(offset))
                },
                onEndStroke = {
                    viewModel.onEvent(DrawScreenEvent.EndStroke)
                }
            )
        }
    }
}

//@Preview(showBackground = true)
//@Composable
//fun DrawScreenPreview() {
//    val fakeRepository = object : DrawingResourceRepository {
//        override suspend fun loadAllResources(): List<DrawingResource> = emptyList()
//        override suspend fun getRandomResource(): DrawingResource? = null
//        override suspend fun getResourceById(resourceId: String): DrawingResource? = null
//    }
//    val viewModel = DrawScreenViewModel(LoadSvgResourcesUseCase(fakeRepository))
//
//    ScribbleDash2Theme {
//        DrawScreen(
//            difficulty = "beginner",
//            navController = rememberNavController(),
//            viewModel = viewModel
//        )
//    }
//}
