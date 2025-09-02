package com.example.scribbledash2.features.difficulty.state

import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import com.example.scribbledash2.features.difficulty.state.DifficultyOptionUi
import org.junit.Assert.*
import org.junit.Test

class DifficultySelectionEventTest {
    @Test
    fun `DifficultySelected holds DifficultyOptionUi`() {
        val ui = DifficultyOptionUi.fromDomain(DifficultyOption.BEGINNER)
        val event = DifficultySelectionEvent.DifficultySelected(ui)
        assertSame(ui, event.difficulty)
    }

    @Test
    fun `DifficultySelected holds id string`() {
        val id = "beginner"
        val event = DifficultySelectionEvent.DifficultySelected(id)
        assertEquals(id, event.difficulty)
    }

    @Test
    fun `Retry is singleton`() {
        assertSame(DifficultySelectionEvent.Retry, DifficultySelectionEvent.Retry)
    }
}
