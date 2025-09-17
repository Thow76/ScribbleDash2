package com.example.scribbledash2.features.results.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.scribbledash2.R
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

@Composable
fun ScoreText(score: Int, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.results_accuracy, score),
        style = MaterialTheme.typography.headlineSmall,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun ScoreTextPreview() {
    ScribbleDash2Theme {
        ScoreText(score = 85)
    }
}

