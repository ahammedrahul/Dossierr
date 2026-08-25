package com.example.dossierr.features.primary.portfolio.sections.work.create

import com.example.dossierr.domain.model.WorkItemType

/**
 * Complete UI state for creating a WorkItem.
 *
 * This state matches the current work_items
 * database structure.
 */
data class CreateWorkUiState(

    // =================================================
    // Basic Information
    // =================================================

    val workType: WorkItemType =
        WorkItemType.PROJECT,

    val title: String = "",

    val subtitle: String? = null,

    val shortDescription: String? = null,

    val detailedDescription: String? = null,


    // =================================================
    // Technologies
    // =================================================

    /**
     * Multiple technologies can be added.
     *
     * Example:
     *
     * Kotlin
     * Jetpack Compose
     * Supabase
     * Firebase
     */
    val technologies: List<String> =
        emptyList(),


    // =================================================
    // Image
    // =================================================

    val workImage: String? = null,


    // =================================================
    // Link
    // =================================================

    val workLinkTitle: String? = null,

    val workLink: String? = null,


    // =================================================
    // Additional Details
    // =================================================

    /**
     * Flexible additional information.
     *
     * This will eventually be stored
     * inside the Supabase jsonb column.
     */
    val additionalDetails: Map<String, String> =
        emptyMap(),


    // =================================================
    // Status
    // =================================================

    val status: String? = null,


    // =================================================
    // Portfolio State
    // =================================================

    val isPinned: Boolean = false,

    val isPublic: Boolean = true,


    // =================================================
    // UI State
    // =================================================

    val isSaving: Boolean = false,

    val errorMessage: String? = null,

    val isCreated: Boolean = false
)