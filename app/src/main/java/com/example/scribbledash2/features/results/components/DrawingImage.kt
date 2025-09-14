package com.example.scribbledash2.features.results.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

@Composable
fun DrawingImage(
    bitmap: ImageBitmap,
    rotationDeg: Float,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Image(
        bitmap = bitmap,
        contentDescription = contentDescription,
        modifier = modifier
            .weight(1f)
            .border(1.dp, MaterialTheme.colorScheme.primary)
            .graphicsLayer { rotationZ = rotationDeg }
    )
}

@Preview(showBackground = true)
@Composable
private fun DrawingImagePreview() {
    val sampleBitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888).apply {
        eraseColor(AndroidColor.RED)
    }.asImageBitmap()
    ScribbleDash2Theme {
        DrawingImage(
            bitmap = sampleBitmap,
            rotationDeg = 8f,
            contentDescription = "Sample"
        )
    }
}

