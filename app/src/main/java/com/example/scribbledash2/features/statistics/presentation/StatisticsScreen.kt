package com.example.scribbledash2.features.statistics.presentation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.scribbledash2.R
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

/**
 * Simple placeholder screen displaying statistics.
 */
@Composable
fun StatisticsScreen(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(id = R.string.statistics),
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun StatisticsScreenPreview() {
    ScribbleDash2Theme {
        StatisticsScreen()
    }
}
