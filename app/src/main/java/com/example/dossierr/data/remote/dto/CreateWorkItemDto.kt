package com.example.dossierr.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/**
 * DTO used when creating a new WorkItem.
 *
 * This DTO matches the current Supabase
 * public.work_items table.
 *
 * Database-generated fields are intentionally
 * excluded:
 *
 * - id
 * - created_at
 * - updated_at
 * - total_views
 * - total_likes
 */
@Serializable
data class CreateWorkItemDto(

    // =================================================
    // Identity
    // =================================================

    @SerialName("portfolio_id")
    val portfolioId: String,

    @SerialName("user_id")
    val userId: String,


    // =================================================
    // Basic Information
    // =================================================

    @SerialName("title")
    val title: String,

    @SerialName("subtitle")
    val subtitle: String? = null,

    @SerialName("short_description")
    val shortDescription: String? = null,

    @SerialName("detailed_description")
    val detailedDescription: String? = null,


    // =================================================
    // Work Type
    // =================================================

    @SerialName("work_type")
    val workType: String,


    // =================================================
    // Image
    // =================================================

    @SerialName("work_image")
    val workImage: String? = null,


    // =================================================
    // Link
    // =================================================

    @SerialName("work_link_title")
    val workLinkTitle: String? = null,

    @SerialName("work_link")
    val workLink: String? = null,


    // =================================================
    // Technologies
    // =================================================

    /**
     * Multiple technologies, frameworks,
     * libraries, or tools used by the work.
     *
     * Supabase type:
     *
     * text[]
     */
    @SerialName("technologies")
    val technologies: List<String>? = emptyList(),


    // =================================================
    // Additional Details
    // =================================================

    /**
     * Flexible additional information.
     *
     * Supabase type:
     *
     * jsonb
     */
    @SerialName("additional_details")
    val additionalDetails: JsonObject? = null,


    // =================================================
    // Status
    // =================================================

    @SerialName("status")
    val status: String? = null,


    // =================================================
    // Ordering
    // =================================================

    @SerialName("display_order")
    val displayOrder: Int = 0,


    // =================================================
    // Portfolio State
    // =================================================

    @SerialName("is_pinned")
    val isPinned: Boolean = false,

    @SerialName("is_public")
    val isPublic: Boolean = true
)