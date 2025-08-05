package com.example.scribbledash2.features.common.domain.usecase

import com.example.scribbledash2.features.common.domain.model.DrawingResource
import com.example.scribbledash2.features.difficulty.domain.model.DifficultyOption
import com.example.scribbledash2.features.common.domain.repository.DrawingResourceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * Use case for loading SVG resources with business logic
 * Handles filtering, sorting, and validation of drawing resources
 */
class LoadSvgResourcesUseCase(
    private val repository: DrawingResourceRepository
) {

    /**
     * Load resources by difficulty with additional business logic
     * @param difficulty The difficulty level to load
     * @param sortByName Whether to sort results by name
     * @return Flow of filtered and sorted drawing resources
     */
    suspend fun execute(
        difficulty: DifficultyOption,
        sortByName: Boolean = true
    ): Flow<Result<List<DrawingResource>>> {
        return repository.loadResourcesByDifficulty(difficulty)
            .map { resources ->
                val processedResources = if (sortByName) {
                    resources.sortedBy { it.name }
                } else {
                    resources
                }
                Result.success(processedResources)
            }
            .catch { exception ->
                emit(Result.failure(exception))
            }
    }

    /**
     * Load all resources with filtering options
     * @param category Optional category filter
     * @param searchQuery Optional search term
     * @return Flow of filtered drawing resources
     */
    suspend fun executeAll(
        category: String? = null,
        searchQuery: String? = null
    ): Flow<Result<List<DrawingResource>>> {
        return repository.loadAllResources()
            .map { resources ->
                var filteredResources = resources

                // Apply category filter if provided
                category?.let { cat ->
                    filteredResources = filteredResources.filter {
                        it.category?.equals(cat, ignoreCase = true) == true
                    }
                }

                // Apply search filter if provided
                searchQuery?.let { query ->
                    if (query.isNotBlank()) {
                        filteredResources = filteredResources.filter { resource ->
                            resource.name.contains(query, ignoreCase = true) ||
                            resource.category?.contains(query, ignoreCase = true) == true
                        }
                    }
                }

                Result.success(filteredResources.sortedBy { it.name })
            }
            .catch { exception ->
                emit(Result.failure(exception))
            }
    }

    /**
     * Load a specific resource by ID with validation
     * @param resourceId The unique identifier for the resource
     * @return The drawing resource wrapped in Result
     */
    suspend fun executeById(resourceId: String): Result<DrawingResource?> {
        return try {
            if (resourceId.isBlank()) {
                Result.failure(IllegalArgumentException("Resource ID cannot be blank"))
            } else {
                val resource = repository.getResourceById(resourceId)
                Result.success(resource)
            }
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    /**
     * Load resources by category with validation
     * @param category The category to filter by
     * @return Flow of drawing resources in the category
     */
    suspend fun executeByCategory(category: String): Flow<Result<List<DrawingResource>>> {
        return if (category.isBlank()) {
            kotlinx.coroutines.flow.flowOf(
                Result.failure(IllegalArgumentException("Category cannot be blank"))
            )
        } else {
            repository.getResourcesByCategory(category)
                .map { resources ->
                    Result.success(resources.sortedBy { it.name })
                }
                .catch { exception ->
                    emit(Result.failure(exception))
                }
        }
    }

    /**
     * Search resources with validation and minimum query length
     * @param searchQuery The search term (minimum 2 characters)
     * @return Flow of matching drawing resources
     */
    suspend fun executeSearch(searchQuery: String): Flow<Result<List<DrawingResource>>> {
        return if (searchQuery.length < 2) {
            kotlinx.coroutines.flow.flowOf(
                Result.failure(IllegalArgumentException("Search query must be at least 2 characters"))
            )
        } else {
            repository.searchResources(searchQuery)
                .map { resources ->
                    Result.success(resources.sortedBy { it.name })
                }
                .catch { exception ->
                    emit(Result.failure(exception))
                }
        }
    }
}
