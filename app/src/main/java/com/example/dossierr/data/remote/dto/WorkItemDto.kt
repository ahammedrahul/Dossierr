package com.example.dossierr.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/**
 * Remote representation of a WorkItem.
 *
 * This DTO matches the current Supabase
 * public.work_items table.
 *
 * Domain code should use WorkItem instead.
 */
@Serializable
data class WorkItemDto(

    // =================================================
    // Identity
    // =================================================

    @SerialName("id")
    val id: String,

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
     * Multiple technologies/tools/frameworks
     * used by this work item.
     *
     * Supabase type:
     *
     * text[]
     *
     * Example:
     *
     * [
     *     "Kotlin",
     *     "Jetpack Compose",
     *     "Firebase",
     *     "Supabase"
     * ]
     */
    @SerialName("technologies")
    val technologies: List<String>? = emptyList(),


    // =================================================
    // Additional Details
    // =================================================

    /**
     * Additional flexible information.
     *
     * Supabase type:
     *
     * jsonb
     *
     * Example:
     *
     * {
     *     "teamSize": 4,
     *     "role": "Android Developer"
     * }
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
    val isPublic: Boolean = true,


    // =================================================
    // Statistics
    // =================================================

    @SerialName("total_views")
    val totalViews: Int = 0,

    @SerialName("total_likes")
    val totalLikes: Int = 0,

    @SerialName("total_comments")
    val totalComments: Int = 0,


    // =================================================
    // Timestamps
    // =================================================

    @SerialName("created_at")
    val createdAt: String,

    @SerialName("updated_at")
    val updatedAt: String
)