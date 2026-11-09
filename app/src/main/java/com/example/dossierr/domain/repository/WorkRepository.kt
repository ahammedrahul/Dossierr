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

    /** Loads public work in stable newest-first keyset pages. */
    suspend fun getHomeFeed(
        cursorCreatedAt: String?,
        cursorId: String?,
        pageSize: Int = 10,
        excludeUserId: String
    ): Result<List<WorkItem>>

    suspend fun setWorkLike(workItemId: String, isLiked: Boolean): Result<Int>
    suspend fun setWorkBookmark(workItemId: String, isSaved: Boolean): Result<Unit>
    suspend fun reportWorkItem(workItemId: String): Result<Unit>
    suspend fun getWorkItemInteractions(workItemIds: Set<String>): Result<List<com.example.dossierr.domain.model.WorkItemInteraction>>
    suspend fun getWorkItemComments(workItemId: String): Result<List<com.example.dossierr.domain.model.WorkItemComment>>
    suspend fun createWorkItemComment(workItemId: String, body: String): Result<com.example.dossierr.domain.model.WorkItemComment>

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