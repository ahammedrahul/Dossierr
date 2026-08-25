package com.example.dossierr.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Remote representation of an education document.
 *
 * This DTO represents a row from the
 * `education_documents` table in Supabase.
 *
 * The domain layer uses:
 *
 * EducationDocument
 *
 * instead of this DTO.
 */
@Serializable
data class EducationDocumentDto(

    // =================================================
    // Identity
    // =================================================

    @SerialName("id")
    val id: String,

    /**
     * Education entry to which this document belongs.
     */
    @SerialName("education_id")
    val educationId: String,

    /**
     * User who owns this document.
     */
    @SerialName("user_id")
    val userId: String,


    // =================================================
    // Document Information
    // =================================================

    /**
     * Document type.
     *
     * Expected values:
     *
     * MARKSHEET
     * CERTIFICATE
     * TRANSCRIPT
     * OTHER
     */
    @SerialName("type")
    val type: String,

    /**
     * Display title of the document.
     *
     * Example:
     *
     * 10th Marksheet
     */
    @SerialName("title")
    val title: String,

    /**
     * URL/path of the uploaded document.
     */
    @SerialName("url")
    val url: String,


    // =================================================
    // Visibility
    // =================================================

    @SerialName("is_visible")
    val isVisible: Boolean = true,


    // =================================================
    // Timestamps
    // =================================================

    @SerialName("created_at")
    val createdAt: String = "",

    @SerialName("updated_at")
    val updatedAt: String = ""
)