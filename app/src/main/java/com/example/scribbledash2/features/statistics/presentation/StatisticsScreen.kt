package com.example.scribbledash2.features.statistics.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.scribbledash2.R
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

/**
 * Simple screen displaying statistics.
 */
@Composable
fun StatisticsScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = stringResource(id = R.string.statistics))
    }
}

@Preview(showBackground = true)
@Composable
private fun StatisticsScreenPreview() {
    ScribbleDash2Theme {
        StatisticsScreen()
    }
}
