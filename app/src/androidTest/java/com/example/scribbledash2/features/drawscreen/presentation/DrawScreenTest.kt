package com.example.scribbledash2.features.drawscreen.presentation

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
import com.example.scribbledash2.features.drawscreen.components.DrawingStroke
import com.example.scribbledash2.features.drawscreen.state.DrawScreenUiState
import com.example.scribbledash2.features.drawscreen.state.DrawScreenNavigationEvent
import com.example.scribbledash2.features.drawscreen.viewmodel.DrawScreenViewModel
import com.example.scribbledash2.ui.theme.ScribbleDash2Theme
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doNothing
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class DrawScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun drawScreen_doneButtonCallsHandleSubmitDrawing() {
        val viewModel: DrawScreenViewModel = mock()
        val uiState = DrawScreenUiState(
            strokes = listOf(DrawingStroke())
        )
        assertTrue(uiState.canSubmit)
        val uiStateFlow = MutableStateFlow(uiState)
        val navigationFlow = MutableSharedFlow<DrawScreenNavigationEvent>()
        whenever(viewModel.uiState).thenReturn(uiStateFlow)
        whenever(viewModel.navigation).thenReturn(navigationFlow)
        doNothing().whenever(viewModel).initialize(any())

        composeTestRule.setContent {
            ScribbleDash2Theme {
                DrawScreen(
                    difficulty = "beginner",
                    navController = rememberNavController(),
                    viewModel = viewModel
                )
            }
        }

        composeTestRule.onNodeWithText("Done").performClick()

        verify(viewModel).handleSubmitDrawing()
    }

    @Test
    fun drawScreen_doneButtonDisabledWhenNoStrokes() {
        val viewModel: DrawScreenViewModel = mock()
        val uiState = DrawScreenUiState()
        val uiStateFlow = MutableStateFlow(uiState)
        val navigationFlow = MutableSharedFlow<DrawScreenNavigationEvent>()
        whenever(viewModel.uiState).thenReturn(uiStateFlow)
        whenever(viewModel.navigation).thenReturn(navigationFlow)
        doNothing().whenever(viewModel).initialize(any())

        composeTestRule.setContent {
            ScribbleDash2Theme {
                DrawScreen(
                    difficulty = "beginner",
                    navController = rememberNavController(),
                    viewModel = viewModel
                )
            }
        }

        composeTestRule.onNodeWithText("Done").assertIsNotEnabled()
    }
}
