package com.example.scribbledash2.features.difficulty.state

import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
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
        assertSame("Retry should be a singleton object", retry1, retry2)
    }

    @Test
    fun `Retry equals itself`() {
        // Given
        val retry = DifficultySelectionEvent.Retry

        // Then
        assertEquals("Retry should equal itself", retry, retry)
        assertEquals("Retry hashCode should be consistent", retry.hashCode(), retry.hashCode())
    }

    @Test
    fun `DifficultySelected and Retry are different event types`() {
        // Given
        val difficultyEvent = DifficultySelectionEvent.DifficultySelected(DifficultyOption.CHALLENGING)
        val retryEvent = DifficultySelectionEvent.Retry

        // Then
        assertNotEquals("Different event types should not be equal", difficultyEvent, retryEvent)
    }

    @Test
    fun `DifficultySelected events with all difficulty levels work correctly`() {
        // Given
        val beginnerEvent = DifficultySelectionEvent.DifficultySelected(DifficultyOption.BEGINNER)
        val challengingEvent = DifficultySelectionEvent.DifficultySelected(DifficultyOption.CHALLENGING)
        val masterEvent = DifficultySelectionEvent.DifficultySelected(DifficultyOption.MASTER)

        // Then
        assertEquals("BEGINNER event should contain BEGINNER difficulty",
            DifficultyOption.BEGINNER, beginnerEvent.difficulty)
        assertEquals("CHALLENGING event should contain CHALLENGING difficulty",
            DifficultyOption.CHALLENGING, challengingEvent.difficulty)
        assertEquals("MASTER event should contain MASTER difficulty",
            DifficultyOption.MASTER, masterEvent.difficulty)

        // And - All should be different from each other
        assertNotEquals("BEGINNER and CHALLENGING events should be different", beginnerEvent, challengingEvent)
        assertNotEquals("CHALLENGING and MASTER events should be different", challengingEvent, masterEvent)
        assertNotEquals("BEGINNER and MASTER events should be different", beginnerEvent, masterEvent)
    }

    @Test
    fun `DifficultySelected toString provides meaningful output`() {
        // Given
        val event = DifficultySelectionEvent.DifficultySelected(DifficultyOption.CHALLENGING)

        // When
        val toString = event.toString()

        // Then
        assertNotNull("toString should not return null", toString)
        assertTrue("toString should contain class name", toString.contains("DifficultySelected"))
        assertTrue("toString should contain difficulty information", toString.contains("challenging"))
    }

    @Test
    fun `Retry toString provides meaningful output`() {
        // Given
        val event = DifficultySelectionEvent.Retry

        // When
        val toString = event.toString()

        // Then
        assertNotNull("toString should not return null", toString)
        assertTrue("toString should contain Retry information", toString.contains("Retry"))
    }

    @Test
    fun `DifficultySelected hashCode is consistent`() {
        // Given
        val event1 = DifficultySelectionEvent.DifficultySelected(DifficultyOption.BEGINNER)
        val event2 = DifficultySelectionEvent.DifficultySelected(DifficultyOption.BEGINNER)

        // Then
        assertEquals("Equal events should have same hashCode", event1.hashCode(), event2.hashCode())
    }

    @Test
    fun `DifficultySelected hashCode differs for different difficulties`() {
        // Given
        val beginnerEvent = DifficultySelectionEvent.DifficultySelected(DifficultyOption.BEGINNER)
        val masterEvent = DifficultySelectionEvent.DifficultySelected(DifficultyOption.MASTER)

        // Then
        assertNotEquals("Different difficulties should have different hashCodes",
            beginnerEvent.hashCode(), masterEvent.hashCode())
    }

    @Test
    fun `sealed class behavior works correctly`() {
        // Given
        val events: List<DifficultySelectionEvent> = listOf(
            DifficultySelectionEvent.DifficultySelected(DifficultyOption.BEGINNER),
            DifficultySelectionEvent.DifficultySelected(DifficultyOption.CHALLENGING),
            DifficultySelectionEvent.DifficultySelected(DifficultyOption.MASTER),
            DifficultySelectionEvent.Retry
        )

        // Then - Should be able to handle all event types in when expression
        events.forEach { event ->
            val result = when (event) {
                is DifficultySelectionEvent.DifficultySelected -> "Selected: ${event.difficulty.id}"
                is DifficultySelectionEvent.Retry -> "Retry"
            }
            assertNotNull("When expression should handle all event types", result)
        }
    }
}
