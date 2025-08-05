package com.example.scribbledash2.features.difficulty.domain.usecase

import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption

/**
 * Use case for managing difficulty selection business logic
 * Encapsulates all difficulty-related operations and rules
 */
class GetDifficultyOptionsUseCase {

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
        return DifficultyOption.findById(difficultyId) != null
    }

    /**
     * Get difficulty option by ID with fallback to default
     * @param difficultyId The ID to look up
     * @return The difficulty option or default if not found
     */
    fun getDifficultyOptionById(difficultyId: String): DifficultyOption {
        return DifficultyOption.findById(difficultyId) ?: getDefaultOption()
    }

    /**
     * Recommend next difficulty based on user performance
     * @param currentDifficulty Current difficulty level
     * @param performanceScore Score indicating user performance (0.0 to 1.0)
     * @return Recommended difficulty option
     */
    fun recommendNextDifficulty(
        currentDifficulty: DifficultyOption,
        performanceScore: Double
    ): DifficultyOption {
        return when {
            performanceScore >= 0.8 -> {
                // High performance - suggest harder difficulty
                currentDifficulty.getNextHarder() ?: currentDifficulty
            }
            performanceScore < 0.3 -> {
                // Low performance - suggest easier difficulty
                currentDifficulty.getNextEasier() ?: currentDifficulty
            }
            else -> {
                // Medium performance - keep current difficulty
                currentDifficulty
            }
        }
    }
}
