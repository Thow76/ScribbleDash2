package com.example.scribbledash2.features.drawscreen.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

/**
 * Main content area for the DrawScreen containing the drawing canvas
 *
 * @param strokes List of drawing strokes to display
 * @param onStartStroke Callback when a new stroke begins
 * @param onUpdateStroke Callback when current stroke is updated
 * @param onEndStroke Callback when current stroke ends
 * @param modifier Modifier for styling the component
 */
@Composable
fun DrawScreenContent(
    strokes: List<DrawingStroke>,
    onStartStroke: (Offset) -> Unit,
    onUpdateStroke: (Offset) -> Unit,
    onEndStroke: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Drawing Canvas with 1:1 aspect ratio, rounded corners, and 3x3 grid
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                // Drawing canvas with grid overlay
                DrawingCanvasWithGrid(
                    strokes = strokes,
                    onStartStroke = onStartStroke,
                    onUpdateStroke = onUpdateStroke,
                    onEndStroke = onEndStroke,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

/**
 * Drawing canvas composable with 3x3 grid overlay
 */
@Composable
private fun DrawingCanvasWithGrid(
    strokes: List<DrawingStroke>,
    onStartStroke: (Offset) -> Unit,
    onUpdateStroke: (Offset) -> Unit,
    onEndStroke: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        // Grid overlay
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            drawGrid()
        }

        // Drawing canvas
        DrawingCanvas(
            strokes = strokes,
            onStartStroke = onStartStroke,
            onUpdateStroke = onUpdateStroke,
            onEndStroke = onEndStroke,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Extension function to draw 3x3 grid lines
 */
private fun DrawScope.drawGrid() {
    val gridColor = Color.Gray.copy(alpha = 0.3f)
    val strokeWidth = 1.dp.toPx()

    // Vertical lines
    val verticalSpacing = size.width / 3f
    for (i in 1..2) {
        val x = verticalSpacing * i
        drawLine(
            color = gridColor,
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = strokeWidth
        )
    }

    // Horizontal lines
    val horizontalSpacing = size.height / 3f
    for (i in 1..2) {
        val y = horizontalSpacing * i
        drawLine(
            color = gridColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = strokeWidth
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DrawScreenContentPreview() {
    ScribbleDash2Theme {
        var strokes by remember { mutableStateOf(listOf<DrawingStroke>()) }
        var currentStroke by remember { mutableStateOf<DrawingStroke?>(null) }

        DrawScreenContent(
            strokes = strokes + listOfNotNull(currentStroke),
            onStartStroke = { offset ->
                currentStroke = DrawingStroke().apply {
                    path.moveTo(offset.x, offset.y)
                }
            },
            onUpdateStroke = { offset ->
                currentStroke?.let { stroke ->
                    stroke.path.lineTo(offset.x, offset.y)
                    currentStroke = stroke.copy()
                }
            },
            onEndStroke = {
                currentStroke?.let { stroke ->
                    strokes = strokes + stroke
                    currentStroke = null
                }
            }
        )
    }
}
