package com.example.scribbledash2.features.difficulty.state

    fun `Retry is a singleton`() {
        // Given & When
        val retry1 = DifficultySelectionEvent.Retry
        val retry2 = DifficultySelectionEvent.Retry

        // Then
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
        assertSame("Multiple references to Retry should be the same instance", retry1, retry2)
    fun `DifficultySelected and Retry events are different types`() {
    fun `DifficultySelected and Retry events are different types`() {
    fun `DifficultySelected and Retry events are different types`() {
    fun `DifficultySelected and Retry events are different types`() {
        val selected = DifficultySelectionEvent.DifficultySelected(DifficultyOption.CHALLENGING)
        val selected = DifficultySelectionEvent.DifficultySelected(DifficultyOption.CHALLENGING)
        val retry = DifficultySelectionEvent.Retry

        // When & Then
        assertNotEquals("Selected and Retry events should not be equal", selected, retry)
    fun `is instance checks work correctly for event types`() {
    fun `is instance checks work correctly for event types`() {
    fun `is instance checks work correctly for event types`() {
    fun `is instance checks work correctly for event types`() {
        val selected: DifficultySelectionEvent = DifficultySelectionEvent.DifficultySelected(DifficultyOption.MASTER)
        val selected: DifficultySelectionEvent = DifficultySelectionEvent.DifficultySelected(DifficultyOption.MASTER)
        val retry: DifficultySelectionEvent = DifficultySelectionEvent.Retry
            selected is DifficultySelectionEvent.Retry)
        // When & Then
        assertTrue("selected should be instance of DifficultySelected",
            selected is DifficultySelectionEvent.DifficultySelected)
        assertFalse("selected should not be instance of Retry",
            selected is DifficultySelectionEvent.Retry)
