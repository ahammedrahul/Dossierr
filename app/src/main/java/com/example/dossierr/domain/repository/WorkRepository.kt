package com.example.dossierr.domain.repository

import com.example.dossierr.domain.model.WorkItem

/**
 * Repository responsible for managing
 * professional work items belonging
 * to a portfolio.
 *
 * The domain layer knows only about WorkItem.
 *
 * It does not know about:
 *
 * - Supabase
 * - DTOs
 * - Remote services
 * - Database implementation
 */
interface WorkRepository {

    // =================================================
    // Get Portfolio Work
    // =================================================

    /**
     * Returns all work items belonging
     * to the specified portfolio.
     *
     * Work items are associated with a
     * specific portfolio through portfolioId.
     */
    suspend fun getPortfolioWork(
        portfolioId: String
    ): Result<List<WorkItem>>


    // =================================================
    // Get Single Work Item
    // =================================================

    /**
     * Returns a single work item by its ID.
     */
    suspend fun getWorkItem(
        workItemId: String
    ): Result<WorkItem?>


    // =================================================
    // Create
    // =================================================

    /**
     * Creates a new work item.
     *
     * The database is responsible for
     * generating the work item's ID.
     */
    suspend fun createWork(
        workItem: WorkItem
    ): Result<WorkItem>


    // =================================================
    // Update
    // =================================================

    /**
     * Updates an existing work item.
     */
    suspend fun updateWork(
        workItem: WorkItem
    ): Result<WorkItem>


    // =================================================
    // Delete
    // =================================================

    /**
     * Deletes a work item by ID.
     */
    suspend fun deleteWork(
        workItemId: String
    ): Result<Unit>
}