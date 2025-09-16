package com.example.scribbledash2.features.drawscreen.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.scribbledash2.R
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

/**
 * Top app bar for the DrawScreen with navigation and title
 *
 * @param difficulty The selected difficulty level to display in the title
 * @param onBackClicked Callback invoked when the close button is clicked
 * @param modifier Modifier for styling the component
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawScreenTopBar(
    difficulty: String,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = "Draw - ${difficulty.replaceFirstChar { it.uppercase() }}",
                style = MaterialTheme.typography.titleLarge
            )
        },
        navigationIcon = {
            IconButton(
                onClick = onBackClicked
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.close)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

@Preview(showBackground = true)
@Composable
fun DrawScreenTopBarPreview() {
    ScribbleDash2Theme {
        DrawScreenTopBar(
            difficulty = "beginner",
            onBackClicked = {}
        )
    }
}
