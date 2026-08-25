package com.example.dossierr.domain.repository

import com.example.dossierr.domain.model.Education

/**
 * Repository responsible for managing
 * education entries belonging to a portfolio.
 *
 * The domain layer knows only about:
 *
 * - Education
 *
 * It does not know about:
 *
 * - Supabase
 * - DTOs
 * - PostgREST
 * - Remote services
 * - Database implementation
 */
interface EducationRepository {

    // =================================================
    // Get Portfolio Education
    // =================================================

    /**
     * Returns all education entries belonging
     * to the specified portfolio.
     */
    suspend fun getPortfolioEducation(
        portfolioId: String
    ): Result<List<Education>>


    // =================================================
    // Get Single Education
    // =================================================

    /**
     * Returns a single education entry by ID.
     *
     * Returns null when the education entry
     * does not exist.
     */
    suspend fun getEducation(
        educationId: String
    ): Result<Education?>


    // =================================================
    // Create
    // =================================================

    /**
     * Creates a new education entry.
     *
     * The database is responsible for generating
     * the education ID and timestamps.
     */
    suspend fun createEducation(
        education: Education
    ): Result<Education>


    // =================================================
    // Update
    // =================================================

    /**
     * Updates an existing education entry.
     */
    suspend fun updateEducation(
        education: Education
    ): Result<Education>


    // =================================================
    // Delete
    // =================================================

    /**
     * Deletes an education entry by ID.
     */
    suspend fun deleteEducation(
        educationId: String
    ): Result<Unit>
}