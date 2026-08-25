package com.example.dossierr.data.remote.services

import com.example.dossierr.data.remote.dto.CreateWorkItemDto
import com.example.dossierr.data.remote.dto.WorkItemDto
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import javax.inject.Inject

/**
 * Handles all remote Supabase operations
 * related to portfolio work items.
 *
 * This class knows about:
 *
 * - Supabase
 * - PostgREST
 * - Database table names
 * - Remote DTOs
 *
 * The domain layer does not depend on this class.
 */
class WorkRemoteService @Inject constructor(
    private val postgrest: Postgrest
) {

    private companion object {

        const val WORK_ITEMS_TABLE = "work_items"
    }


    // =================================================
    // Get Portfolio Work
    // =================================================

    /**
     * Returns all work items belonging to
     * the specified portfolio.
     *
     * Ordering:
     *
     * 1. Pinned work first
     * 2. Then manual display order
     */
    suspend fun getPortfolioWork(
        portfolioId: String
    ): List<WorkItemDto> {

        return postgrest
            .from(WORK_ITEMS_TABLE)
            .select {

                filter {
                    eq(
                        "portfolio_id",
                        portfolioId
                    )
                }

                // -----------------------------------------
                // Pinned work first
                // -----------------------------------------

                order(
                    column = "is_pinned",
                    order = Order.DESCENDING
                )

                // -----------------------------------------
                // Manual display order
                // -----------------------------------------

                order(
                    column = "display_order",
                    order = Order.ASCENDING
                )
            }
            .decodeList<WorkItemDto>()
    }


    // =================================================
    // Get Single Work Item
    // =================================================

    /**
     * Returns a single work item by ID.
     *
     * Returns null when no matching
     * work item exists.
     */
    suspend fun getWorkItem(
        workItemId: String
    ): WorkItemDto? {

        return postgrest
            .from(WORK_ITEMS_TABLE)
            .select {

                filter {
                    eq(
                        "id",
                        workItemId
                    )
                }

                limit(1)
            }
            .decodeSingleOrNull<WorkItemDto>()
    }


    // =================================================
    // Create Work
    // =================================================

    /**
     * Creates a new work item.
     *
     * The database is responsible for
     * generating:
     *
     * - id
     * - created_at
     * - updated_at
     */
    suspend fun createWork(
        workItem: CreateWorkItemDto
    ): WorkItemDto {

        return postgrest
            .from(WORK_ITEMS_TABLE)
            .insert(workItem) {

                select()
            }
            .decodeSingle<WorkItemDto>()
    }


    // =================================================
    // Update Work
    // =================================================

    /**
     * Updates an existing work item.
     *
     * The ID from WorkItemDto is used
     * to identify the database row.
     */
    suspend fun updateWork(
        workItem: WorkItemDto
    ): WorkItemDto {

        return postgrest
            .from(WORK_ITEMS_TABLE)
            .update(workItem) {

                filter {
                    eq(
                        "id",
                        workItem.id
                    )
                }

                select()
            }
            .decodeSingle<WorkItemDto>()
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

        postgrest
            .from(WORK_ITEMS_TABLE)
            .delete {

                filter {
                    eq(
                        "id",
                        workItemId
                    )
                }
            }
    }
}