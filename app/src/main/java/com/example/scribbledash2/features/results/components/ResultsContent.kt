package com.example.scribbledash2.features.results.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.scribbledash2.features.drawscreen.domain.ComparisonResult
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

/**
 * Displays the results of the drawing comparison.
 *
 * @param userBitmap The user's drawing as an [ImageBitmap], if available.
 * @param referenceBitmap The reference drawing as an [ImageBitmap], if available.
 * @param result The [ComparisonResult] containing score and rating text.
 * @param onTryAgain Callback invoked when the user taps the Try Again button.
 */
@Composable
fun ResultsContent(
    userBitmap: ImageBitmap?,
    referenceBitmap: ImageBitmap?,
    result: ComparisonResult,
    onTryAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        if (userBitmap != null || referenceBitmap != null) {
            DrawingComparisonRow(
                user = userBitmap,
                reference = referenceBitmap,
            )
        }

        ScoreText(score = result.score.coerceIn(0, 100))
        Text(
            text = result.rating,
            style = MaterialTheme.typography.bodyLarge,
        )
        TryAgainButton(onTryAgain)
    }
}

@Preview(showBackground = true)
@Composable
private fun ResultsContentPreview() {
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
            onTryAgain = {},
        )
    }
}

