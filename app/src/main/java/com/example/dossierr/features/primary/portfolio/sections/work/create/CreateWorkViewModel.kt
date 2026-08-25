package com.example.dossierr.features.primary.portfolio.sections.work.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.model.WorkItem
import com.example.dossierr.domain.model.WorkItemType
import com.example.dossierr.domain.repository.UserRepository
import com.example.dossierr.domain.repository.WorkRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel responsible for creating a new WorkItem.
 *
 * Responsibilities:
 *
 * - Holds CreateWorkUiState.
 * - Handles form changes.
 * - Validates the form.
 * - Gets the current authenticated user.
 * - Builds the domain WorkItem.
 * - Creates the work through WorkRepository.
 * - Exposes success/error state to the UI.
 *
 * This ViewModel contains no Compose UI code.
 */
@HiltViewModel
class CreateWorkViewModel @Inject constructor(
    private val workRepository: WorkRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    // =================================================
    // UI State
    // =================================================

    private val _uiState =
        MutableStateFlow(
            CreateWorkUiState()
        )

    val uiState: StateFlow<CreateWorkUiState> =
        _uiState.asStateFlow()


    // =================================================
    // Work Type
    // =================================================

    fun onWorkTypeChanged(
        workType: WorkItemType
    ) {

        _uiState.update { currentState ->

            currentState.copy(
                workType = workType,
                errorMessage = null
            )
        }
    }


    // =================================================
    // Title
    // =================================================

    fun onTitleChanged(
        title: String
    ) {

        _uiState.update { currentState ->

            currentState.copy(
                title = title,
                errorMessage = null
            )
        }
    }


    // =================================================
    // Subtitle
    // =================================================

    fun onSubtitleChanged(
        subtitle: String
    ) {

        _uiState.update { currentState ->

            currentState.copy(
                subtitle = subtitle,
                errorMessage = null
            )
        }
    }


    // =================================================
    // Short Description
    // =================================================

    fun onShortDescriptionChanged(
        shortDescription: String
    ) {

        _uiState.update { currentState ->

            currentState.copy(
                shortDescription = shortDescription,
                errorMessage = null
            )
        }
    }


    // =================================================
    // Detailed Description
    // =================================================

    fun onDetailedDescriptionChanged(
        detailedDescription: String
    ) {

        _uiState.update { currentState ->

            currentState.copy(
                detailedDescription = detailedDescription,
                errorMessage = null
            )
        }
    }


    // =================================================
    // Technologies
    // =================================================

    fun onTechnologiesChanged(
        technologies: List<String>
    ) {

        _uiState.update { currentState ->

            currentState.copy(
                technologies = technologies,
                errorMessage = null
            )
        }
    }


    /**
     * Adds a single technology.
     *
     * Duplicate technologies are ignored
     * case-insensitively.
     */
    fun addTechnology(
        technology: String
    ) {

        val normalizedTechnology =
            technology.trim()

        if (normalizedTechnology.isBlank()) {
            return
        }

        _uiState.update { currentState ->

            if (
                currentState.technologies.any { existingTechnology ->

                    existingTechnology.equals(
                        normalizedTechnology,
                        ignoreCase = true
                    )
                }
            ) {

                currentState

            } else {

                currentState.copy(
                    technologies =
                        currentState.technologies +
                                normalizedTechnology,

                    errorMessage = null
                )
            }
        }
    }


    /**
     * Removes a technology.
     */
    fun removeTechnology(
        technology: String
    ) {

        _uiState.update { currentState ->

            currentState.copy(
                technologies =
                    currentState.technologies.filterNot { existingTechnology ->

                        existingTechnology.equals(
                            technology,
                            ignoreCase = true
                        )
                    },

                errorMessage = null
            )
        }
    }


    // =================================================
    // Work Image
    // =================================================

    fun onWorkImageChanged(
        workImage: String?
    ) {

        _uiState.update { currentState ->

            currentState.copy(
                workImage = workImage,
                errorMessage = null
            )
        }
    }


    // =================================================
    // Work Link Title
    // =================================================

    fun onWorkLinkTitleChanged(
        workLinkTitle: String?
    ) {

        _uiState.update { currentState ->

            currentState.copy(
                workLinkTitle = workLinkTitle,
                errorMessage = null
            )
        }
    }


    // =================================================
    // Work Link
    // =================================================

    fun onWorkLinkChanged(
        workLink: String?
    ) {

        _uiState.update { currentState ->

            currentState.copy(
                workLink = workLink,
                errorMessage = null
            )
        }
    }


    // =================================================
    // Additional Details
    // =================================================

    fun onAdditionalDetailsChanged(
        additionalDetails: Map<String, String>
    ) {

        _uiState.update { currentState ->

            currentState.copy(
                additionalDetails = additionalDetails,
                errorMessage = null
            )
        }
    }


    // =================================================
    // Status
    // =================================================

    fun onStatusChanged(
        status: String?
    ) {

        _uiState.update { currentState ->

            currentState.copy(
                status = status,
                errorMessage = null
            )
        }
    }


    // =================================================
    // Pinned
    // =================================================

    fun onPinnedChanged(
        isPinned: Boolean
    ) {

        _uiState.update { currentState ->

            currentState.copy(
                isPinned = isPinned,
                errorMessage = null
            )
        }
    }


    // =================================================
    // Public
    // =================================================

    fun onPublicChanged(
        isPublic: Boolean
    ) {

        _uiState.update { currentState ->

            currentState.copy(
                isPublic = isPublic,
                errorMessage = null
            )
        }
    }


    // =================================================
    // Clear Error
    // =================================================

    fun clearError() {

        _uiState.update { currentState ->

            currentState.copy(
                errorMessage = null
            )
        }
    }


    // =================================================
    // Create Work
    // =================================================

    fun createWork(
        portfolioId: String
    ) {

        if (_uiState.value.isSaving) {
            return
        }

        val state =
            _uiState.value

        // ---------------------------------------------
        // Validate
        // ---------------------------------------------

        val validationError =
            validate(state)

        if (validationError != null) {

            _uiState.update { currentState ->

                currentState.copy(
                    errorMessage = validationError
                )
            }

            return
        }

        viewModelScope.launch {

            _uiState.update { currentState ->

                currentState.copy(
                    isSaving = true,
                    errorMessage = null,
                    isCreated = false
                )
            }

            try {

                // -----------------------------------------
                // Get Current User
                // -----------------------------------------

                val user =
                    userRepository
                        .getCurrentUser()
                        .getOrElse { error ->

                            throw error
                        }

                if (user == null) {

                    throw IllegalStateException(
                        "Unable to find the current user."
                    )
                }


                // -----------------------------------------
                // Build WorkItem
                // -----------------------------------------

                val workItem =
                    WorkItem(

                        // ---------------------------------
                        // Identity
                        // ---------------------------------

                        id = "",

                        portfolioId =
                            portfolioId.trim(),

                        userId =
                            user.id,


                        // ---------------------------------
                        // Basic Information
                        // ---------------------------------

                        title =
                            state.title.trim(),

                        subtitle =
                            state.subtitle
                                ?.trim()
                                ?.takeIf {
                                    it.isNotBlank()
                                },

                        shortDescription =
                            state.shortDescription
                                ?.trim()
                                ?.takeIf {
                                    it.isNotBlank()
                                },

                        detailedDescription =
                            state.detailedDescription
                                ?.trim()
                                ?.takeIf {
                                    it.isNotBlank()
                                },


                        // ---------------------------------
                        // Work Type
                        // ---------------------------------

                        workType =
                            state.workType,


                        // ---------------------------------
                        // Image
                        // ---------------------------------

                        workImage =
                            state.workImage
                                ?.trim()
                                ?.takeIf {
                                    it.isNotBlank()
                                },


                        // ---------------------------------
                        // Link
                        // ---------------------------------

                        workLinkTitle =
                            state.workLinkTitle
                                ?.trim()
                                ?.takeIf {
                                    it.isNotBlank()
                                },

                        workLink =
                            state.workLink
                                ?.trim()
                                ?.takeIf {
                                    it.isNotBlank()
                                },


                        // ---------------------------------
                        // Technologies
                        // ---------------------------------

                        technologies =
                            state.technologies
                                .map {
                                    it.trim()
                                }
                                .filter {
                                    it.isNotBlank()
                                },


                        // ---------------------------------
                        // Additional Details
                        // ---------------------------------

                        additionalDetails =
                            state.additionalDetails
                                .mapKeys { (key, _) ->
                                    key.trim()
                                }
                                .mapValues { (_, value) ->
                                    value.trim()
                                }
                                .filterKeys {
                                    it.isNotBlank()
                                },


                        // ---------------------------------
                        // Status
                        // ---------------------------------

                        status =
                            state.status
                                ?.trim()
                                ?.takeIf {
                                    it.isNotBlank()
                                },


                        // ---------------------------------
                        // Ordering
                        // ---------------------------------

                        displayOrder = 0,


                        // ---------------------------------
                        // Portfolio State
                        // ---------------------------------

                        isPinned =
                            state.isPinned,

                        isPublic =
                            state.isPublic,


                        // ---------------------------------
                        // Engagement
                        // ---------------------------------

                        isLiked = false,

                        totalViews = 0,

                        totalLikes = 0,


                        // ---------------------------------
                        // Timestamps
                        // ---------------------------------

                        createdAt = "",

                        updatedAt = ""
                    )


                // -----------------------------------------
                // Create Through Repository
                // -----------------------------------------

                val result =
                    workRepository
                        .createWork(
                            workItem = workItem
                        )


                // -----------------------------------------
                // Result
                // -----------------------------------------

                result
                    .onSuccess {

                        _uiState.update { currentState ->

                            currentState.copy(
                                isSaving = false,
                                isCreated = true,
                                errorMessage = null
                            )
                        }
                    }
                    .onFailure { error ->

                        _uiState.update { currentState ->

                            currentState.copy(
                                isSaving = false,
                                isCreated = false,
                                errorMessage =
                                    error.message
                                        ?: "Unable to create work."
                            )
                        }
                    }

            } catch (error: Throwable) {

                _uiState.update { currentState ->

                    currentState.copy(
                        isSaving = false,
                        isCreated = false,
                        errorMessage =
                            error.message
                                ?: "Unable to create work."
                    )
                }
            }
        }
    }


    // =================================================
    // Validation
    // =================================================

    private fun validate(
        state: CreateWorkUiState
    ): String? {

        if (state.title.isBlank()) {

            return "Please enter a title."
        }

        if (
            state.detailedDescription
                .isNullOrBlank()
        ) {

            return "Please enter a description."
        }

        return null
    }
}