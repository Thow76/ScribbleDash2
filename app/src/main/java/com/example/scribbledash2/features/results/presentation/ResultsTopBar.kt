package com.example.scribbledash2.features.results.presentation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.scribbledash2.R
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

/**
 * Top app bar for the results screen.
 *
 * @param onClose Callback invoked when the close button is clicked.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsTopBar(onClose: () -> Unit) {
    TopAppBar(
        title = { Text(text = stringResource(R.string.results)) },
        actions = {
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.close)
                )
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun ResultsTopBarPreview() {
    ScribbleDash2Theme {
        ResultsTopBar(onClose = {})
    }
}

