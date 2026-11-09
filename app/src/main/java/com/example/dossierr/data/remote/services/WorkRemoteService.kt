package com.example.dossierr.data.remote.services

import com.example.dossierr.data.remote.dto.CreateWorkItemDto
import com.example.dossierr.data.remote.dto.WorkItemDto
import com.example.dossierr.data.remote.dto.WorkItemCommentDto
import com.example.dossierr.data.remote.dto.WorkItemInteractionDto
import com.example.dossierr.data.remote.dto.CreateWorkItemCommentDto
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.put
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


    /** Stable keyset pagination for public feed projects. */
    suspend fun getHomeFeed(
        cursorCreatedAt: String?,
        cursorId: String?,
        pageSize: Int,
        excludeUserId: String
    ): List<WorkItemDto> = postgrest
        .from(WORK_ITEMS_TABLE)
        .select {
            filter {
                eq("is_public", true)
                neq("user_id", excludeUserId)
                if (!cursorCreatedAt.isNullOrBlank() && !cursorId.isNullOrBlank()) {
                    or {
                        lt("created_at", cursorCreatedAt)
                        and {
                            eq("created_at", cursorCreatedAt)
                            lt("id", cursorId)
                        }
                    }
                }
            }
            order(column = "created_at", order = Order.DESCENDING)
            order(column = "id", order = Order.DESCENDING)
            limit(pageSize.coerceIn(1, 10).toLong())
        }
        .decodeList<WorkItemDto>()

    suspend fun getWorkItemInteractions(workItemIds: Set<String>): List<WorkItemInteractionDto> {
        if (workItemIds.isEmpty()) return emptyList()
        return postgrest.rpc(
            function = "get_work_item_interactions",
            parameters = buildJsonObject {
                put("target_work_item_ids", buildJsonArray { workItemIds.forEach { add(JsonPrimitive(it)) } })
            }
        ).decodeList()
    }

    suspend fun setWorkLike(workItemId: String, isLiked: Boolean): Int = postgrest.rpc(
        function = "set_work_item_like",
        parameters = buildJsonObject {
            put("target_work_item_id", workItemId)
            put("should_like", isLiked)
        }
    ).decodeAs<Int>()

    suspend fun setWorkBookmark(workItemId: String, isSaved: Boolean) {
        postgrest.rpc(
            function = "set_work_item_bookmark",
            parameters = buildJsonObject {
                put("target_work_item_id", workItemId)
                put("should_save", isSaved)
            }
        )
    }

    suspend fun reportWorkItem(workItemId: String) {
        postgrest.rpc(
            function = "report_work_item",
            parameters = buildJsonObject { put("target_work_item_id", workItemId) }
        )
    }

    suspend fun getWorkItemComments(workItemId: String): List<WorkItemCommentDto> = postgrest
        .from("work_item_comments")
        .select {
            filter { eq("work_item_id", workItemId) }
            order(column = "created_at", order = Order.ASCENDING)
        }
        .decodeList()

    suspend fun createWorkItemComment(workItemId: String, userId: String, body: String): WorkItemCommentDto = postgrest
        .from("work_item_comments")
        .insert(CreateWorkItemCommentDto(workItemId, userId, body)) { select() }
        .decodeSingle()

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