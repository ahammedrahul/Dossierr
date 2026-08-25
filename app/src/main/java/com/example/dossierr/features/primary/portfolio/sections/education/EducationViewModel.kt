package com.example.dossierr.features.primary.portfolio.sections.education

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.model.Education
import com.example.dossierr.domain.repository.EducationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel responsible for managing the
 * Education section of a portfolio.
 *
 * Responsibilities:
 *
 * - Load portfolio education
 * - Create education
 * - Update education
 * - Delete education
 * - Select education
 * - Manage document viewer state
 * - Expose UI state
 *
 * The UI communicates with this ViewModel
 * instead of directly accessing the repository.
 */
@HiltViewModel
class EducationViewModel @Inject constructor(
    private val educationRepository: EducationRepository
) : ViewModel() {

    // =================================================
    // UI State
    // =================================================

    private val _uiState =
        MutableStateFlow(
            EducationUiState()
        )

    val uiState: StateFlow<EducationUiState> =
        _uiState.asStateFlow()


    // =================================================
    // Load Education
    // =================================================

    /**
     * Loads all education entries belonging
     * to the specified portfolio.
     */
    fun loadEducation(
        portfolioId: String
    ) {

        if (portfolioId.isBlank()) {

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    errorMessage =
                        "Portfolio ID is required."
                )
            }

            return
        }

        viewModelScope.launch {

            _uiState.update { state ->
                state.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            educationRepository
                .getPortfolioEducation(
                    portfolioId = portfolioId
                )
                .onSuccess { educationItems ->

                    _uiState.update { state ->
                        state.copy(
                            educationItems =
                                educationItems,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable ->

                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorMessage =
                                throwable.message
                                    ?: "Unable to load education."
                        )
                    }
                }
        }
    }


    // =================================================
    // Create Education
    // =================================================

    /**
     * Creates a new education entry.
     *
     * The returned education from Supabase is
     * added to the current UI state.
     */
    fun createEducation(
        education: Education
    ) {

        viewModelScope.launch {

            _uiState.update { state ->
                state.copy(
                    isSaving = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            educationRepository
                .createEducation(
                    education = education
                )
                .onSuccess { createdEducation ->

                    _uiState.update { state ->

                        state.copy(
                            educationItems =
                                state.educationItems +
                                        createdEducation,

                            isSaving = false,

                            successMessage =
                                "Education added successfully.",

                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable ->

                    _uiState.update { state ->
                        state.copy(
                            isSaving = false,
                            errorMessage =
                                throwable.message
                                    ?: "Unable to add education."
                        )
                    }
                }
        }
    }


    // =================================================
    // Update Education
    // =================================================

    /**
     * Updates an existing education entry.
     *
     * The updated item replaces the old item
     * in the current UI state.
     */
    fun updateEducation(
        education: Education
    ) {

        viewModelScope.launch {

            _uiState.update { state ->
                state.copy(
                    isSaving = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            educationRepository
                .updateEducation(
                    education = education
                )
                .onSuccess { updatedEducation ->

                    _uiState.update { state ->

                        val updatedItems =
                            state.educationItems
                                .map { currentEducation ->

                                    if (
                                        currentEducation.id ==
                                        updatedEducation.id
                                    ) {
                                        updatedEducation
                                    } else {
                                        currentEducation
                                    }
                                }

                        state.copy(
                            educationItems =
                                updatedItems,

                            isSaving = false,

                            successMessage =
                                "Education updated successfully.",

                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable ->

                    _uiState.update { state ->
                        state.copy(
                            isSaving = false,
                            errorMessage =
                                throwable.message
                                    ?: "Unable to update education."
                        )
                    }
                }
        }
    }


    // =================================================
    // Delete Education
    // =================================================

    /**
     * Deletes an education entry.
     */
    fun deleteEducation(
        educationId: String
    ) {

        if (educationId.isBlank()) {
            return
        }

        viewModelScope.launch {

            _uiState.update { state ->
                state.copy(
                    isDeleting = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            educationRepository
                .deleteEducation(
                    educationId = educationId
                )
                .onSuccess {

                    _uiState.update { state ->

                        state.copy(
                            educationItems =
                                state.educationItems
                                    .filterNot { education ->
                                        education.id ==
                                                educationId
                                    },

                            selectedEducationId =
                                if (
                                    state.selectedEducationId ==
                                    educationId
                                ) {
                                    null
                                } else {
                                    state.selectedEducationId
                                },

                            isDeleting = false,

                            successMessage =
                                "Education deleted successfully.",

                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable ->

                    _uiState.update { state ->
                        state.copy(
                            isDeleting = false,
                            errorMessage =
                                throwable.message
                                    ?: "Unable to delete education."
                        )
                    }
                }
        }
    }


    // =================================================
    // Select Education
    // =================================================

    /**
     * Selects an education entry.
     *
     * This can later be used when opening
     * an edit screen or education details.
     */
    fun selectEducation(
        educationId: String?
    ) {

        _uiState.update { state ->
            state.copy(
                selectedEducationId =
                    educationId
            )
        }
    }


    // =================================================
    // Open Document
    // =================================================

    /**
     * Opens an education document.
     *
     * The actual document is not downloaded here.
     * The document viewer will use the selected
     * document information later.
     */
    fun openDocument(
        documentId: String
    ) {

        if (documentId.isBlank()) {
            return
        }

        _uiState.update { state ->
            state.copy(
                selectedDocumentId =
                    documentId,

                isDocumentViewerVisible =
                    true
            )
        }
    }


    // =================================================
    // Close Document
    // =================================================

    /**
     * Closes the education document viewer.
     */
    fun closeDocument() {

        _uiState.update { state ->
            state.copy(
                selectedDocumentId = null,
                isDocumentViewerVisible = false
            )
        }
    }


    // =================================================
    // Clear Messages
    // =================================================

    /**
     * Clears the current error message.
     */
    fun clearErrorMessage() {

        _uiState.update { state ->
            state.copy(
                errorMessage = null
            )
        }
    }

    /**
     * Clears the current success message.
     */
    fun clearSuccessMessage() {

        _uiState.update { state ->
            state.copy(
                successMessage = null
            )
        }
    }
}