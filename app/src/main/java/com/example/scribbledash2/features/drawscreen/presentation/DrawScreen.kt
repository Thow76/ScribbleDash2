package com.example.scribbledash2.features.drawscreen.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.scribbledash2.features.drawscreen.components.DrawScreenBottomBar
import com.example.scribbledash2.features.drawscreen.components.DrawScreenContent
import com.example.scribbledash2.features.drawscreen.components.DrawScreenTopBar
import com.example.scribbledash2.features.drawscreen.components.DrawingStroke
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
    // State for drawing strokes and undo/redo functionality
    var strokes by remember { mutableStateOf(listOf<DrawingStroke>()) }
    var currentStroke by remember { mutableStateOf<DrawingStroke?>(null) }
    var undoStack by remember { mutableStateOf(listOf<DrawingStroke>()) }
    var redoStack by remember { mutableStateOf(listOf<DrawingStroke>()) }

    // Calculate button states
    val canUndo = strokes.isNotEmpty()
    val canRedo = redoStack.isNotEmpty()
    val canClear = strokes.isNotEmpty()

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
                canUndo = canUndo,
                canRedo = canRedo,
                canClear = canClear,
                onUndoClicked = {
                    if (strokes.isNotEmpty()) {
                        val lastStroke = strokes.last()
                        redoStack = listOf(lastStroke) + redoStack.take(4) // Max 5 redo items
                        strokes = strokes.dropLast(1)
                    }
                },
                onRedoClicked = {
                    if (redoStack.isNotEmpty()) {
                        val strokeToRestore = redoStack.first()
                        strokes = strokes + strokeToRestore
                        redoStack = redoStack.drop(1)
                    }
                },
                onClearClicked = {
                    strokes = emptyList()
                    redoStack = emptyList()
                    currentStroke = null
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
                strokes = strokes + listOfNotNull(currentStroke),
                onStartStroke = { offset ->
                    // Clear redo stack when starting a new stroke
                    redoStack = emptyList()
                    currentStroke = DrawingStroke().apply {
                        path.moveTo(offset.x, offset.y)
                    }
                },
                onUpdateStroke = { offset ->
                    currentStroke?.let { stroke ->
                        stroke.path.lineTo(offset.x, offset.y)
                        currentStroke = stroke.copy() // Trigger recomposition
                    }
                },
                onEndStroke = {
                    currentStroke?.let { stroke ->
                        strokes = (strokes + stroke).takeLast(5) // Max 5 strokes for undo (FIFO)
                        currentStroke = null
                    }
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
