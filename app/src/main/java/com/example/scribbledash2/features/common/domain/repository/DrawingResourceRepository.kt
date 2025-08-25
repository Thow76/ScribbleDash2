package com.example.scribbledash2.features.common.domain.repository

import com.example.scribbledash2.features.common.domain.model.DrawingResource

/**
 * Repository interface for managing drawing resources
 * Abstracts data source operations for SVG resources
 */
interface DrawingResourceRepository {

    /**
     * Load all drawing resources from assets
     * Resources are not filtered by difficulty - difficulty only affects comparison algorithm
     * @return List of all available drawing resources
     */
    suspend fun loadAllResources(): List<DrawingResource>

    /**
     * Get a random drawing resource for the game
     * @return A randomly selected drawing resource
     */
    suspend fun getRandomResource(): DrawingResource?

    /**
     * Get a specific drawing resource by ID
     * @param resourceId The unique identifier for the resource
     * @return The drawing resource if found, null otherwise
     */
    suspend fun getResourceById(resourceId: String): DrawingResource?
}
