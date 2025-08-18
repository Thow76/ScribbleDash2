package com.example.scribbledash2.features.difficulty.domain.usecase

import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import javax.inject.Inject

/**
 * Use case for managing difficulty selection business logic
 * Encapsulates all difficulty-related operations and rules
 */
class GetDifficultyOptionsUseCase @Inject constructor() {

    /**
     * Get all available difficulty options in the correct order
     * @return List of difficulty options from easiest to hardest
     */
    fun execute(): List<DifficultyOption> {
        return DifficultyOption.getAllOptions()
    }

    /**
     * Get default difficulty option for new users
     * @return The recommended starting difficulty
     */
    fun getDefaultOption(): DifficultyOption {
        return DifficultyOption.BEGINNER
    }

    /**
     * Validate if a difficulty option ID is valid
     * @param difficultyId The ID to validate
     * @return True if the ID corresponds to a valid difficulty option
     */
    fun isValidDifficultyId(difficultyId: String): Boolean {
        return DifficultyOption.getAllOptions().any { it.id == difficultyId }
    }

    /**
     * Get difficulty option by ID
     * @param difficultyId The ID to search for
     * @return The difficulty option if found, default option for invalid inputs
     */
    fun getDifficultyById(difficultyId: String): DifficultyOption? {
        // Handle invalid inputs by returning default option
        if (difficultyId.isBlank()) {
            return getDefaultOption()
        }

        // Try to find exact match
        val found = DifficultyOption.getAllOptions().find { it.id == difficultyId }

        // Return found option or default if not found
        return found ?: getDefaultOption()
    }
}
