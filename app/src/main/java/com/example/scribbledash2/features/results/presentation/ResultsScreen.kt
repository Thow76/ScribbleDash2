package com.example.scribbledash2.features.results.presentation

import android.graphics.Bitmap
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
 * @param userBitmap The user's drawing as an [ImageBitmap].
 * @param referenceBitmap The reference drawing as an [ImageBitmap].
 * @param result The [ComparisonResult] containing score and rating text.
 * @param onTryAgain Callback invoked when the user taps the Try Again button.
 */
@Composable
fun ResultsScreen(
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
            )
            Image(
                bitmap = referenceBitmap,
                contentDescription = "Reference Drawing",
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, MaterialTheme.colorScheme.primary)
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
 * Convenience overload used by existing navigation that only provides score and rating.
 * Uses placeholder bitmaps and a no-op callback.
 */
@Composable
fun ResultsScreen(score: Int, rating: String) {
    val placeholder = ImageBitmap(1, 1)
    ResultsScreen(
        userBitmap = placeholder,
        referenceBitmap = placeholder,
        result = ComparisonResult(score, rating),
        onTryAgain = {}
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
        ResultsScreen(
            userBitmap = userBitmap,
            referenceBitmap = referenceBitmap,
            result = ComparisonResult(85, "Great job!"),
            onTryAgain = {}
        )
    }
}
