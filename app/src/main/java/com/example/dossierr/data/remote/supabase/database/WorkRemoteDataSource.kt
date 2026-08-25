package com.example.dossierr.data.remote.supabase.database

import com.example.dossierr.data.remote.dto.CreateWorkItemDto
import com.example.dossierr.data.remote.dto.WorkItemDto
import com.example.dossierr.data.remote.services.WorkRemoteService
import javax.inject.Inject

/**
 * Data source responsible for remote operations
 * related to portfolio work items.
 *
 * This class acts as a boundary between the
 * repository layer and the Supabase service layer.
 */
class WorkRemoteDataSource @Inject constructor(
    private val workRemoteService: WorkRemoteService
) {

    // =================================================
    // Get Portfolio Work
    // =================================================

    /**
     * Returns all work items belonging to
     * the specified portfolio.
     */
    suspend fun getPortfolioWork(
        portfolioId: String
    ): List<WorkItemDto> {

        return workRemoteService
            .getPortfolioWork(
                portfolioId = portfolioId
            )
    }


    // =================================================
    // Get Single Work Item
    // =================================================

    /**
     * Returns a single work item by ID.
     *
     * Returns null when the work item
     * does not exist.
     */
    suspend fun getWorkItem(
        workItemId: String
    ): WorkItemDto? {

        return workRemoteService
            .getWorkItem(
                workItemId = workItemId
            )
    }


    // =================================================
    // Create Work
    // =================================================

    /**
     * Creates a new work item.
     *
     * Supabase generates:
     *
     * - id
     * - created_at
     * - updated_at
     */
    suspend fun createWork(
        workItem: CreateWorkItemDto
    ): WorkItemDto {

        return workRemoteService
            .createWork(
                workItem = workItem
            )
    }


    // =================================================
    // Update Work
    // =================================================

    /**
     * Updates an existing work item.
     */
    suspend fun updateWork(
        workItem: WorkItemDto
    ): WorkItemDto {

        return workRemoteService
            .updateWork(
                workItem = workItem
            )
    }


    // =================================================
    // Delete Work
    // =================================================

    /**
     * Deletes a work item by ID.
     */
    suspend fun deleteWork(
        workItemId: String
    ) {

        workRemoteService
            .deleteWork(
                workItemId = workItemId
            )
    }
}