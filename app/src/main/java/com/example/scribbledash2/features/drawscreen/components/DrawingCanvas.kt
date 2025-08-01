package com.example.scribbledash2.features.drawscreen.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

/**
 * Data class representing a drawing stroke with its path and properties
 */
data class DrawingStroke(
    val path: Path = Path(),
    val color: Color = Color.Black,
    val strokeWidth: Float = 5f
)

/**
 * A reusable drawing canvas component that captures touch input and converts it to drawing strokes
 *
 * @param strokes List of drawing strokes to render
 * @param onStartStroke Callback invoked when a new stroke begins
 * @param onUpdateStroke Callback invoked when the current stroke is updated with a new point
 * @param onEndStroke Callback invoked when the current stroke ends
 * @param strokeColor Color of the drawing strokes
 * @param strokeWidth Width of the drawing strokes
 * @param modifier Modifier for styling the canvas
 */
@Composable
fun DrawingCanvas(
    strokes: List<DrawingStroke>,
    onStartStroke: (Offset) -> Unit,
    onUpdateStroke: (Offset) -> Unit,
    onEndStroke: () -> Unit,
    strokeColor: Color = Color.Black,
    strokeWidth: Float = 5f,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset: Offset ->
                        onStartStroke(offset)
                    },
                    onDragEnd = {
                        onEndStroke()
                    }
                ) { change, _ ->
                    onUpdateStroke(change.position)
                }
            }
    ) {
        drawStrokes(strokes)
    }
}

/**
 * Extension function to draw all strokes on the canvas
 */
private fun DrawScope.drawStrokes(strokes: List<DrawingStroke>) {
    strokes.forEach { stroke ->
        drawPath(
            path = stroke.path,
            color = stroke.color,
            style = Stroke(
                width = stroke.strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

/**
 * Preview for the DrawingCanvas component
 */
@Preview(showBackground = true)
@Composable
fun DrawingCanvasPreview() {
    ScribbleDash2Theme {
        var strokes by remember { mutableStateOf(listOf<DrawingStroke>()) }
        var currentStroke by remember { mutableStateOf<DrawingStroke?>(null) }

        DrawingCanvas(
            strokes = strokes + listOfNotNull(currentStroke),
            onStartStroke = { offset ->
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
                    strokes = strokes + stroke
                    currentStroke = null
                }
            }
        )
    }
}
