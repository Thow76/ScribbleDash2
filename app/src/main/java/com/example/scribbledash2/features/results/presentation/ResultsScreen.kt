package com.example.scribbledash2.features.results.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.scribbledash2.features.drawscreen.domain.ComparisonResult
import com.example.scribbledash2.features.results.components.ResultsContent
import com.example.scribbledash2.features.results.state.ResultsNavigationEvent
import com.example.scribbledash2.features.results.viewmodel.ResultsViewModel
import com.example.scribbledash2.navigation.NavRoutes
import com.example.scribbledash2.navigation.navigateToHome
import kotlinx.coroutines.flow.collect

/**
 * Results screen that shows the drawing comparison result. Navigates back to the difficulty
 * selection screen when the user taps Try Again.
 */
@Composable
fun ResultsScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    viewModel: ResultsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    BackHandler {
        navController.popBackStack(NavRoutes.Difficulty.route, inclusive = false)
    }

    LaunchedEffect(Unit) {
        viewModel.navigation.collect { event ->
            when (event) {
                is ResultsNavigationEvent.NavigateToDifficultySelection -> {
                    navController.popBackStack(NavRoutes.Difficulty.route, inclusive = false)
                }
            }
        }
    }

    val userBitmap = uiState.userBitmap?.asImageBitmap() ?: ImageBitmap(1, 1)
    val referenceBitmap = uiState.referenceBitmap?.asImageBitmap() ?: ImageBitmap(1, 1)

    Scaffold(
        topBar = {
            ResultsTopBar { navController.navigateToHome() }
        },
        modifier = modifier
    ) { innerPadding ->
        ResultsContent(
            userBitmap = userBitmap,
            referenceBitmap = referenceBitmap,
            result = ComparisonResult(uiState.score, uiState.rating),
            onTryAgain = viewModel::onTryAgain,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

