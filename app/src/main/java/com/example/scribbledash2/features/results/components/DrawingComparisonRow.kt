package com.example.scribbledash2.features.results.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp

@Composable
fun DrawingComparisonRow(
    user: ImageBitmap,
    reference: ImageBitmap,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DrawingImage(
            bitmap = user,
            rotationDeg = -8f,
            contentDescription = "User Drawing",
        )
        DrawingImage(
            bitmap = reference,
            rotationDeg = 8f,
            contentDescription = "Reference Drawing",
        )
    }
}

