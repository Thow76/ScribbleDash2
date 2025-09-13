package com.example.scribbledash2.features.results.presentation

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.scribbledash2.features.drawscreen.domain.ComparisonResult
import com.example.scribbledash2.features.results.state.ResultsNavigationEvent
import com.example.scribbledash2.features.results.viewmodel.ResultsViewModel
import com.example.scribbledash2.navigation.NavRoutes
import com.example.scribbledash2.navigation.navigateToHome
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme
import kotlinx.coroutines.flow.collect

/**
 * Results screen that shows the drawing comparison result. Navigates back to the difficulty
 * selection screen when the user taps Try Again.
 */
@OptIn(ExperimentalMaterial3Api::class)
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
            TopAppBar(
                title = { Text("Results") },
                actions = {
                    IconButton(onClick = { navController.navigateToHome() }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close"
                        )
                    }
                }
            )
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

/**
 * Displays the results of the drawing comparison.
 *
 * @param userBitmap The user's drawing as an [ImageBitmap].
 * @param referenceBitmap The reference drawing as an [ImageBitmap].
 * @param result The [ComparisonResult] containing score and rating text.
 * @param onTryAgain Callback invoked when the user taps the Try Again button.
 */
@Composable
private fun ResultsContent(
    userBitmap: ImageBitmap,
    referenceBitmap: ImageBitmap,
    result: ComparisonResult,
    onTryAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                bitmap = userBitmap,
                contentDescription = "User Drawing",
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, MaterialTheme.colorScheme.primary)
                    .graphicsLayer { rotationZ = -8f },
            )
            Image(
                bitmap = referenceBitmap,
                contentDescription = "Reference Drawing",
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, MaterialTheme.colorScheme.primary)
                    .graphicsLayer { rotationZ = 8f },
            )
        }

        Text(
            text = "Score: ${result.score}",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = result.rating,
            style = MaterialTheme.typography.bodyLarge
        )
        Button(onClick = onTryAgain) {
            Text(text = "Try Again")
        }
    }
}

/**
 * Convenience overload that allows optional bitmap paths in addition to score and rating.
 * If bitmap paths are not provided, placeholder images are used.
 */
@Composable
fun ResultsScreen(
    score: Int,
    rating: String,
    userBitmapPath: String? = null,
    referenceBitmapPath: String? = null,
) {
    val userBitmap = remember(userBitmapPath) {
        userBitmapPath?.let { BitmapFactory.decodeFile(it)?.asImageBitmap() } ?: ImageBitmap(1, 1)
    }
    val referenceBitmap = remember(referenceBitmapPath) {
        referenceBitmapPath?.let { BitmapFactory.decodeFile(it)?.asImageBitmap() } ?: ImageBitmap(1, 1)
    }

    ResultsContent(
        userBitmap = userBitmap,
        referenceBitmap = referenceBitmap,
        result = ComparisonResult(score, rating),
        onTryAgain = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun ResultsScreenPreview() {
    val userBitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888).apply {
        eraseColor(AndroidColor.RED)
    }.asImageBitmap()
    val referenceBitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888).apply {
        eraseColor(AndroidColor.BLUE)
    }.asImageBitmap()

    ScribbleDash2Theme {
        ResultsContent(
            userBitmap = userBitmap,
            referenceBitmap = referenceBitmap,
            result = ComparisonResult(85, "Great job!"),
            onTryAgain = {}
        )
    }
}

