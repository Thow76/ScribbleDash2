package com.example.scribbledash2.features.drawscreen.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.scribbledash2.R
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

/**
 * Preview content displaying the reference image and countdown timer.
 *
 * @param reference ImageBitmap for the reference image
 * @param countdown Remaining seconds before the drawing begins
 * @param modifier Modifier for styling the component
 */
@Composable
fun PreviewContent(
    reference: ImageBitmap?,
    countdown: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Ready, set…",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "Example",
            style = MaterialTheme.typography.bodyMedium
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            reference?.let {
                Image(
                    bitmap = it,
                    contentDescription = "Reference image",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }
        Text(
            text = pluralStringResource(
                id = R.plurals.preview_countdown_seconds,
                count = countdown,
                countdown
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewContentPreview() {
    ScribbleDash2Theme {
        PreviewContent(
            reference = ImageBitmap.imageResource(id = R.drawable.ic_launcher_foreground),
            countdown = 3
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewContentSingleSecondPreview() {
    ScribbleDash2Theme {
        PreviewContent(
            reference = ImageBitmap.imageResource(id = R.drawable.ic_launcher_foreground),
            countdown = 1
        )
    }
}

