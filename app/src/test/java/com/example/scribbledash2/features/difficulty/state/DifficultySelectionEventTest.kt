package com.example.scribbledash2.features.difficulty.state

import org.junit.Test
import org.junit.Assert.*

class DifficultySelectionEventTest {

    @Test
    fun `DifficultySelected event contains the provided difficulty option`() {
        // Given
        val difficultyOption = DifficultyOption.BEGINNER

        // When
        val event = DifficultySelectionEvent.DifficultySelected(difficultyOption)

        // Then
        assertSame("Event should contain the exact difficulty option that was provided",
            difficultyOption, event.difficulty)
    }

    @Test
    fun `DifficultySelected equality works correctly`() {
        // Given
        val event1 = DifficultySelectionEvent.DifficultySelected(DifficultyOption.BEGINNER)
        val event2 = DifficultySelectionEvent.DifficultySelected(DifficultyOption.BEGINNER)
        val event3 = DifficultySelectionEvent.DifficultySelected(DifficultyOption.MASTER)

        // Then
        assertEquals("Events with the same difficulty should be equal", event1, event2)
        assertNotEquals("Events with different difficulties should not be equal", event1, event3)
    }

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
        // Given
        val selected: DifficultySelectionEvent = DifficultySelectionEvent.DifficultySelected(DifficultyOption.MASTER)
        val retry: DifficultySelectionEvent = DifficultySelectionEvent.Retry

        // When & Then
        assertTrue("selected should be instance of DifficultySelected",
            selected is DifficultySelectionEvent.DifficultySelected)
        assertFalse("selected should not be instance of Retry",
            selected is DifficultySelectionEvent.Retry)

        assertTrue("retry should be instance of Retry",
            retry is DifficultySelectionEvent.Retry)
        assertFalse("retry should not be instance of DifficultySelected",
            retry is DifficultySelectionEvent.DifficultySelected)
    }

    @Test
    fun `DifficultySelected event allows access to difficulty properties`() {
        // Given
        val event = DifficultySelectionEvent.DifficultySelected(DifficultyOption.CHALLENGING)

        // When - We attempt to access properties through the difficulty reference
        val id = event.difficulty.id
        val name = event.difficulty.name
        val multiplier = event.difficulty.multiplier

        // Then
        assertEquals("Should be able to access difficulty id", "challenging", id)
        assertEquals("Should be able to access difficulty name", "Challenging", name)
        assertEquals("Should be able to access difficulty multiplier", 7, multiplier)
    }
}
