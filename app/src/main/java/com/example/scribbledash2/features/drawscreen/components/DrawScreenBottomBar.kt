package com.example.scribbledash2.features.drawscreen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme

/**
 * Bottom bar component for the DrawScreen with Undo/Redo/Clear or Done controls
 *
 * @param canUndo Whether the undo button should be enabled
 * @param canRedo Whether the redo button should be enabled
 * @param canClear Whether the clear canvas button should be enabled
 * @param onUndoClicked Callback invoked when the Undo button is clicked
 * @param onRedoClicked Callback invoked when the Redo button is clicked
 * @param onClearClicked Callback invoked when the Clear Canvas button is clicked
 * @param onDone Callback invoked when the Done button is clicked
 * @param modifier Modifier for styling the component
 */
@Composable
fun DrawScreenBottomBar(
    canUndo: Boolean,
    canRedo: Boolean,
    canClear: Boolean,
    onUndoClicked: () -> Unit,
    onRedoClicked: () -> Unit,
    onClearClicked: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Undo button
            OutlinedButton(
                onClick = onUndoClicked,
                enabled = canUndo,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Undo,
                    contentDescription = "Undo",
                    modifier = Modifier.padding(end = 4.dp)
                )
                Text(
                    text = "Undo",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            // Redo button
            OutlinedButton(
                onClick = onRedoClicked,
                enabled = canRedo,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Redo,
                    contentDescription = "Redo",
                    modifier = Modifier.padding(end = 4.dp)
                )
                Text(
                    text = "Redo",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            // Done/Clear button
            if (canClear) {
                Button(
                    onClick = onDone,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Done,
                        contentDescription = "Done",
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text(
                        text = "Done",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else {
                Button(
                    onClick = onClearClicked,
                    enabled = canClear,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        disabledContainerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.38f)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Clear Canvas",
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DrawScreenBottomBarPreview() {
    ScribbleDash2Theme {
        DrawScreenBottomBar(
            canUndo = true,
            canRedo = false,
            canClear = true,
            onUndoClicked = {},
            onRedoClicked = {},
            onClearClicked = {},
            onDone = {}
        )
    }
}
