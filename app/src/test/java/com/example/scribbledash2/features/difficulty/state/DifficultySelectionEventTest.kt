package com.example.scribbledash2.features.difficulty.state

import org.junit.Test
import org.junit.Assert.*

import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption

class DifficultySelectionEventTest {

    @Test
    fun `Retry is a singleton`() {
        // Given & When
        val retry1 = DifficultySelectionEvent.Retry
        val retry2 = DifficultySelectionEvent.Retry

        // Then
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
    }

    @Test
    fun `DifficultySelected and Retry events are different types`() {
        // Given
        val selected = DifficultySelectionEvent.DifficultySelected(DifficultyOption.CHALLENGING)
        val retry = DifficultySelectionEvent.Retry

        // When & Then
        assertNotEquals("Selected and Retry events should not be equal", selected, retry)
    }

    @Test
    fun `is instance checks work correctly for event types`() {
        // Given - use a non-specific type so instance checks are meaningful at runtime
        val selected: Any = DifficultySelectionEvent.DifficultySelected(DifficultyOption.MASTER)

        // When & Then
        assertTrue("selected should be instance of DifficultySelected",
            DifficultySelectionEvent.DifficultySelected::class.isInstance(selected))
        assertFalse("selected should not be instance of Retry",
            DifficultySelectionEvent.Retry::class.isInstance(selected))
    }
}
