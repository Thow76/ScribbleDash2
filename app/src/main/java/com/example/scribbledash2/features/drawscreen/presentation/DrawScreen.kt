package com.example.scribbledash2.features.drawscreen.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.scribbledash2.features.drawscreen.components.DrawScreenBottomBar
import com.example.scribbledash2.features.drawscreen.components.DrawScreenContent
import com.example.scribbledash2.features.drawscreen.components.DrawScreenTopBar
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

/**
 * DrawScreen composable that provides the drawing interface for users
 *
 * @param difficulty The selected difficulty level (beginner, challenging, master)
 * @param navController Navigation controller for handling navigation actions
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawScreen(
    difficulty: String,
    navController: NavController
) {
    Scaffold(
        topBar = {
            DrawScreenTopBar(
                difficulty = difficulty,
                onBackClicked = {
                    navController.popBackStack()
                }
            )
        },
        bottomBar = {
            DrawScreenBottomBar(
                onClearClicked = {
                    // TODO: Handle clear action
                },
                onSubmitClicked = {
                    // TODO: Handle submit action
                }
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
                difficulty = difficulty,
                onDrawingChanged = {
                    // TODO: Handle drawing changes
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DrawScreenPreview() {
    ScribbleDash2Theme {
        DrawScreen(
            difficulty = "beginner",
            navController = rememberNavController()
        )
    }
}
