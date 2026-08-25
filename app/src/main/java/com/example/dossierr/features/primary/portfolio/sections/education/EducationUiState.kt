package com.example.dossierr.features.primary.portfolio.sections.education

import com.example.dossierr.domain.model.Education

/**
 * Represents the complete UI state of the
 * Education section.
 *
 * The state is responsible only for information
 * required by the Education UI.
 */
data class EducationUiState(

    // =================================================
    // Education Data
    // =================================================

    /**
     * All education entries belonging to
     * the current portfolio.
     */
    val educationItems: List<Education> = emptyList(),

    // =================================================
    // Loading State
    // =================================================

    /**
     * Indicates whether education data is
     * currently being loaded.
     */
    val isLoading: Boolean = false,

    /**
     * Indicates whether an education entry
     * is currently being saved.
     */
    val isSaving: Boolean = false,

    /**
     * Indicates whether an education entry
     * is currently being deleted.
     */
    val isDeleting: Boolean = false,

    // =================================================
    // UI Interaction
    // =================================================

    /**
     * ID of the education entry currently
     * selected by the user.
     *
     * Null means no education entry is selected.
     */
    val selectedEducationId: String? = null,

    /**
     * ID of the education document currently
     * being viewed.
     *
     * Null means no document viewer is open.
     */
    val selectedDocumentId: String? = null,

    /**
     * Controls whether the education document
     * viewer is currently visible.
     */
    val isDocumentViewerVisible: Boolean = false,

    // =================================================
    // Messages
    // =================================================

    /**
     * Error message intended for the UI.
     */
    val errorMessage: String? = null,

    /**
     * Success message intended for the UI.
     */
    val successMessage: String? = null
) {

    // =================================================
    // Derived State
    // =================================================

    /**
     * Returns true when at least one education
     * entry exists.
     */
    val hasEducation: Boolean
        get() = educationItems.isNotEmpty()

    /**
     * Returns true when there are no education
     * entries available.
     */
    val hasNoEducation: Boolean
        get() = educationItems.isEmpty()

    /**
     * Returns the education entries that should
     * currently be displayed.
     *
     * Hidden education entries are excluded and
     * the user's manual display order is respected.
     */
    val visibleEducationItems: List<Education>
        get() {

            return educationItems
                .filter { education ->
                    education.isVisible
                }
                .sortedBy { education ->
                    education.displayOrder
                }
        }

    /**
     * Returns the currently selected education
     * entry, if one exists.
     */
    val selectedEducation: Education?
        get() {

            val id =
                selectedEducationId
                    ?: return null

            return educationItems.firstOrNull { education ->
                education.id == id
            }
        }
}