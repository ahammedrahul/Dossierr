package com.example.dossierr.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Remote representation of an Education entry.
 *
 * This DTO represents the `educations` table
 * in Supabase.
 *
 * The domain layer uses:
 *
 * Education
 *
 * instead of this DTO.
 */
@Serializable
data class EducationDto(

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
    // Education Information
    // =================================================

    @SerialName("degree")
    val degree: String,

    @SerialName("institution")
    val institution: String,

    @SerialName("field_of_study")
    val fieldOfStudy: String? = null,

    @SerialName("location")
    val location: String? = null,


    // =================================================
    // Academic Period
    // =================================================

    @SerialName("start_date")
    val startDate: String? = null,

    @SerialName("end_date")
    val endDate: String? = null,

    @SerialName("is_ongoing")
    val isOngoing: Boolean = false,


    // =================================================
    // Academic Result
    // =================================================

    @SerialName("grade")
    val grade: String? = null,

    @SerialName("grade_type")
    val gradeType: String? = null,


    // =================================================
    // Institution Branding
    // =================================================

    @SerialName("logo_url")
    val logoUrl: String? = null,


    // =================================================
    // Visibility / Ordering
    // =================================================

    @SerialName("is_visible")
    val isVisible: Boolean = true,

    @SerialName("display_order")
    val displayOrder: Int = 0,


    // =================================================
    // Timestamps
    // =================================================

    @SerialName("created_at")
    val createdAt: String = "",

    @SerialName("updated_at")
    val updatedAt: String = ""
)