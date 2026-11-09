package com.example.dossierr.features.primary.portfolio.sections.work.create

import com.example.dossierr.domain.model.WorkItem
import com.example.dossierr.domain.model.WorkItemType

/**
 * Complete UI state for creating OR updating a WorkItem.
 *
 * CREATE MODE
 *      isEditMode = false
 *      editingWorkItemId = null
 *      editingWorkItem = null
 *
 * EDIT MODE
 *      isEditMode = true
 *      editingWorkItemId = existing ID
 *      editingWorkItem = existing WorkItem
 *
 * The same CreateWorkScreen is used for both modes.
 */
data class CreateWorkUiState(

    // =================================================
    // Mode
    // =================================================

    val isEditMode: Boolean = false,

    val isInitializing: Boolean = false,

    val editingWorkItemId: String? = null,

    /**
     * Complete existing WorkItem being edited.
     *
     * Null in create mode.
     */
    val editingWorkItem: WorkItem? = null,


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

    /**
     * True while loading, creating, or updating.
     */
    val isSaving: Boolean = false,

    /**
     * Error generated while loading,
     * creating, or updating.
     */
    val errorMessage: String? = null,

    /**
     * True after successful creation.
     */
    val isCreated: Boolean = false,

    /**
     * True after successful update.
     */
    val isUpdated: Boolean = false
)