package com.example.scribbledash2.features.results.components

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.scribbledash2.R
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

@Composable
fun TryAgainButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier
    ) {
        Text(text = stringResource(R.string.retry))
    }
}

@Preview(showBackground = true)
@Composable
private fun TryAgainButtonPreview() {
    ScribbleDash2Theme {
        TryAgainButton(onClick = {})
    }
}
