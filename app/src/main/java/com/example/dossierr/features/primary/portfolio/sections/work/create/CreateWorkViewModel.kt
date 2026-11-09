package com.example.dossierr.features.primary.portfolio.sections.work.create

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.Profession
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
 * ViewModel responsible for creating and updating
 * WorkItems.
 *
 * The SAME ViewModel is used for:
 *
 * CREATE MODE
 *      -> empty form
 *      -> createWork()
 *
 * EDIT MODE
 *      -> existing WorkItem is loaded
 *      -> form is populated
 *      -> updateWork()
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

                workType =
                    workType,

                errorMessage =
                    null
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

                title =
                    title,

                errorMessage =
                    null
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

                subtitle =
                    subtitle,

                errorMessage =
                    null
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

                shortDescription =
                    shortDescription,

                errorMessage =
                    null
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

                detailedDescription =
                    detailedDescription,

                errorMessage =
                    null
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

                technologies =
                    technologies,

                errorMessage =
                    null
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


        if (
            normalizedTechnology.isBlank()
        ) {

            return
        }


        _uiState.update { currentState ->

            if (
                currentState
                    .technologies
                    .any { existingTechnology ->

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
                        currentState
                            .technologies +
                                normalizedTechnology,

                    errorMessage =
                        null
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
                    currentState
                        .technologies
                        .filterNot { existingTechnology ->

                            existingTechnology.equals(
                                technology,
                                ignoreCase = true
                            )
                        },

                errorMessage =
                    null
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

                workImage =
                    workImage,

                errorMessage =
                    null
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

                workLinkTitle =
                    workLinkTitle,

                errorMessage =
                    null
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

                workLink =
                    workLink,

                errorMessage =
                    null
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

                additionalDetails =
                    additionalDetails,

                errorMessage =
                    null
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

                status =
                    status,

                errorMessage =
                    null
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

                isPinned =
                    isPinned,

                errorMessage =
                    null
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

                isPublic =
                    isPublic,

                errorMessage =
                    null
            )
        }
    }


    // =================================================
    // Load Work Item For Edit
    // =================================================

    /**
     * Loads an existing WorkItem from the repository
     * using its ID.
     *
     * After the WorkItem is loaded, the same form
     * is initialized in EDIT mode.
     */
    fun loadWorkItemForEdit(
        workItemId: String
    ) {

        // ---------------------------------------------
        // Validate ID
        // ---------------------------------------------

        if (
            workItemId.isBlank()
        ) {

            _uiState.update { currentState ->

                currentState.copy(

                    isSaving =
                        false,

                    errorMessage =
                        "Unable to edit work: work ID is missing."
                )
            }

            return
        }


        // ---------------------------------------------
        // Load Existing Work
        // ---------------------------------------------

        viewModelScope.launch {

            _uiState.update { currentState ->

                currentState.copy(

                    isSaving =
                        true,

                    errorMessage =
                        null,

                    isCreated =
                        false,

                    isUpdated =
                        false
                )
            }


            try {

                // -----------------------------------------
                // Get WorkItem
                // -----------------------------------------

                val result =
                    workRepository
                        .getWorkItem(
                            workItemId =
                                workItemId
                        )


                // -----------------------------------------
                // Extract WorkItem
                // -----------------------------------------

                val workItem =
                    result.getOrElse { error ->

                        throw error
                    }


                // -----------------------------------------
                // Verify WorkItem Exists
                // -----------------------------------------

                if (
                    workItem == null
                ) {

                    _uiState.update { currentState ->

                        currentState.copy(

                            isSaving =
                                false,

                            errorMessage =
                                "Unable to find the work item."
                        )
                    }

                    return@launch
                }


                // -----------------------------------------
                // Populate Edit Form
                // -----------------------------------------

                initializeEditMode(
                    workItem =
                        workItem
                )
            }

            catch (
                _: Throwable
            ) {

                _uiState.update { currentState ->

                    currentState.copy(

                        isSaving =
                            false,

                        errorMessage =
                            "Unable to load work item."
                    )
                }
            }
        }
    }


    // =================================================
    // Initialize CREATE Mode
    // =================================================

    /**
     * Initializes the form for creating
     * a completely new WorkItem.
     */
    fun initializeCreateMode() {
        _uiState.value = CreateWorkUiState(
            isEditMode = false,
            isInitializing = true,
            editingWorkItemId = null,
            editingWorkItem = null
        )

        viewModelScope.launch {
            val profession = userRepository.getCurrentUser()
                .getOrNull()
                ?.profession
            val isJournalist = profession == Profession.JOURNALIST ||
                profession?.category == Category.MEDIA

            _uiState.value = CreateWorkUiState(
                isEditMode = false,
                isInitializing = false,
                workType = if (isJournalist) WorkItemType.JOURNALISM_WORK else WorkItemType.PROJECT
            )
        }
    }


    // =================================================
    // Initialize EDIT Mode
    // =================================================

    /**
     * Initializes the same form using an
     * existing WorkItem.
     */
    fun initializeEditMode(
        workItem: WorkItem
    ) {

        _uiState.value =
            CreateWorkUiState(

                // -----------------------------------------
                // Mode
                // -----------------------------------------

                isEditMode =
                    true,

                editingWorkItemId =
                    workItem.id,

                // IMPORTANT:
                // Keep the complete existing WorkItem
                // inside the UI state.
                editingWorkItem =
                    workItem,


                // -----------------------------------------
                // Basic Information
                // -----------------------------------------

                workType =
                    workItem.workType,

                title =
                    workItem.title,

                subtitle =
                    workItem.subtitle,

                shortDescription =
                    workItem.shortDescription,

                detailedDescription =
                    workItem.detailedDescription,


                // -----------------------------------------
                // Technologies
                // -----------------------------------------

                technologies =
                    workItem.technologies,


                // -----------------------------------------
                // Image
                // -----------------------------------------

                workImage =
                    workItem.workImage,


                // -----------------------------------------
                // Link
                // -----------------------------------------

                workLinkTitle =
                    workItem.workLinkTitle,

                workLink =
                    workItem.workLink,


                // -----------------------------------------
                // Additional Details
                // -----------------------------------------

                additionalDetails =
                    workItem.additionalDetails,


                // -----------------------------------------
                // Status
                // -----------------------------------------

                status =
                    workItem.status,


                // -----------------------------------------
                // Portfolio State
                // -----------------------------------------

                isPinned =
                    workItem.isPinned,

                isPublic =
                    workItem.isPublic,


                // -----------------------------------------
                // UI State
                // -----------------------------------------

                isSaving =
                    false,

                errorMessage =
                    null,

                isCreated =
                    false,

                isUpdated =
                    false
            )
    }


    // =================================================
    // Clear Error
    // =================================================

    fun clearError() {

        _uiState.update { currentState ->

            currentState.copy(

                errorMessage =
                    null
            )
        }
    }


    // =================================================
    // Clear Success State
    // =================================================

    fun clearSuccessState() {

        _uiState.update { currentState ->

            currentState.copy(

                isCreated =
                    false,

                isUpdated =
                    false,

                errorMessage =
                    null
            )
        }
    }


    // =================================================
    // Save Work
    // =================================================

    /**
     * Automatically chooses CREATE or UPDATE
     * depending on the current mode.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun saveWork(
        portfolioId: String
    ) {

        if (
            _uiState.value.isEditMode
        ) {

            updateWork()

        } else {

            createWork(
                portfolioId =
                    portfolioId
            )
        }
    }


    // =================================================
    // Create Work
    // =================================================

    @RequiresApi(Build.VERSION_CODES.O)
    fun createWork(
        portfolioId: String
    ) {

        if (
            _uiState.value.isSaving
        ) {

            return
        }


        val state =
            _uiState.value


        // ---------------------------------------------
        // Validate
        // ---------------------------------------------

        val validationError =
            validate(
                state
            )


        if (
            validationError != null
        ) {

            _uiState.update { currentState ->

                currentState.copy(

                    errorMessage =
                        validationError
                )
            }

            return
        }


        // ---------------------------------------------
        // Validate Portfolio ID
        // ---------------------------------------------

        if (
            portfolioId.isBlank()
        ) {

            _uiState.update { currentState ->

                currentState.copy(

                    errorMessage =
                        "Unable to create work: portfolio ID is missing."
                )
            }

            return
        }


        viewModelScope.launch {

            _uiState.update { currentState ->

                currentState.copy(

                    isSaving =
                        true,

                    errorMessage =
                        null,

                    isCreated =
                        false,

                    isUpdated =
                        false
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


                if (
                    user == null
                ) {

                    throw IllegalStateException(
                        "Unable to find the current user."
                    )
                }


                // -----------------------------------------
                // Build WorkItem
                // -----------------------------------------

                val workItem =
                    buildWorkItem(

                        state =
                            state,

                        id =
                            "",

                        portfolioId =
                            portfolioId,

                        userId =
                            user.id,

                        originalWorkItem =
                            null
                    )


                // -----------------------------------------
                // Create
                // -----------------------------------------

                val result =
                    workRepository
                        .createWork(
                            workItem =
                                workItem
                        )


                // -----------------------------------------
                // Result
                // -----------------------------------------

                result
                    .onSuccess { createdWork ->

                        _uiState.update { currentState ->

                            currentState.copy(

                                isSaving =
                                    false,

                                isCreated =
                                    true,

                                isUpdated =
                                    false,

                                editingWorkItemId =
                                    createdWork.id,

                                editingWorkItem =
                                    createdWork,

                                errorMessage =
                                    null
                            )
                        }
                    }

                    .onFailure { error ->

                        _uiState.update { currentState ->

                            currentState.copy(

                                isSaving =
                                    false,

                                isCreated =
                                    false,

                                errorMessage =
                                    "Unable to create work."
                            )
                        }
                    }

            }

            catch (
                error: Throwable
            ) {

                _uiState.update { currentState ->

                    currentState.copy(

                        isSaving =
                            false,

                        isCreated =
                            false,

                        errorMessage =
                            "Unable to create work."
                    )
                }
            }
        }
    }


    // =================================================
    // Update Work
    // =================================================

    /**
     * Updates the WorkItem currently being edited.
     *
     * The existing WorkItem ID is preserved.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun updateWork() {

        if (
            _uiState.value.isSaving
        ) {

            return
        }


        val state =
            _uiState.value


        // ---------------------------------------------
        // Verify Edit Mode
        // ---------------------------------------------

        if (
            !state.isEditMode
        ) {

            _uiState.update { currentState ->

                currentState.copy(

                    errorMessage =
                        "Unable to update work: form is not in edit mode."
                )
            }

            return
        }


        // ---------------------------------------------
        // Get Existing ID
        // ---------------------------------------------

        val workItemId =
            state.editingWorkItemId


        if (
            workItemId.isNullOrBlank()
        ) {

            _uiState.update { currentState ->

                currentState.copy(

                    errorMessage =
                        "Unable to update work: work ID is missing."
                )
            }

            return
        }


        // ---------------------------------------------
        // Validate
        // ---------------------------------------------

        val validationError =
            validate(
                state
            )


        if (
            validationError != null
        ) {

            _uiState.update { currentState ->

                currentState.copy(

                    errorMessage =
                        validationError
                )
            }

            return
        }


        viewModelScope.launch {

            _uiState.update { currentState ->

                currentState.copy(

                    isSaving =
                        true,

                    errorMessage =
                        null,

                    isCreated =
                        false,

                    isUpdated =
                        false
                )
            }


            try {

                // -----------------------------------------
                // Get Existing WorkItem
                // -----------------------------------------

                val existingWorkResult =
                    workRepository
                        .getWorkItem(
                            workItemId =
                                workItemId
                        )


                val existingWork =
                    existingWorkResult
                        .getOrElse { error ->

                            throw error
                        }


                if (
                    existingWork == null
                ) {

                    throw IllegalStateException(
                        "Unable to find the work item being edited."
                    )
                }


                // -----------------------------------------
                // Build Updated WorkItem
                // -----------------------------------------

                val updatedWork =
                    buildWorkItem(

                        state =
                            state,

                        id =
                            existingWork.id,

                        portfolioId =
                            existingWork.portfolioId,

                        userId =
                            existingWork.userId,

                        originalWorkItem =
                            existingWork
                    )


                // -----------------------------------------
                // Update
                // -----------------------------------------

                val result =
                    workRepository
                        .updateWork(
                            workItem =
                                updatedWork
                        )


                // -----------------------------------------
                // Result
                // -----------------------------------------

                result
                    .onSuccess { savedWork ->

                        _uiState.update { currentState ->

                            currentState.copy(

                                isSaving =
                                    false,

                                isUpdated =
                                    true,

                                isCreated =
                                    false,

                                editingWorkItemId =
                                    savedWork.id,

                                editingWorkItem =
                                    savedWork,

                                errorMessage =
                                    null
                            )
                        }
                    }

                    .onFailure { error ->

                        _uiState.update { currentState ->

                            currentState.copy(

                                isSaving =
                                    false,

                                isUpdated =
                                    false,

                                errorMessage =
                                    "Unable to update work."
                            )
                        }
                    }

            }

            catch (
                error: Throwable
            ) {

                _uiState.update { currentState ->

                    currentState.copy(

                        isSaving =
                            false,

                        isUpdated =
                            false,

                        errorMessage =
                            "Unable to update work."
                    )
                }
            }
        }
    }


    // =================================================
    // Build WorkItem
    // =================================================

    @RequiresApi(Build.VERSION_CODES.O)
    private fun buildWorkItem(

        state: CreateWorkUiState,

        id: String,

        portfolioId: String,

        userId: String,

        originalWorkItem: WorkItem?

    ): WorkItem {

        return WorkItem(

            // ---------------------------------------------
            // Identity
            // ---------------------------------------------

            id =
                id,

            portfolioId =
                portfolioId.trim(),

            userId =
                userId,


            // ---------------------------------------------
            // Basic Information
            // ---------------------------------------------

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


            // ---------------------------------------------
            // Work Type
            // ---------------------------------------------

            workType =
                state.workType,


            // ---------------------------------------------
            // Image
            // ---------------------------------------------

            workImage =
                state.workImage
                    ?.trim()
                    ?.takeIf {
                        it.isNotBlank()
                    },


            // ---------------------------------------------
            // Link
            // ---------------------------------------------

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


            // ---------------------------------------------
            // Technologies
            // ---------------------------------------------

            technologies =
                state.technologies
                    .map {
                        it.trim()
                    }
                    .filter {
                        it.isNotBlank()
                    },


            // ---------------------------------------------
            // Additional Details
            // ---------------------------------------------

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


            // ---------------------------------------------
            // Status
            // ---------------------------------------------

            status =
                originalWorkItem?.status
                    ?: "completed",


            // ---------------------------------------------
            // Ordering
            // ---------------------------------------------

            displayOrder =
                originalWorkItem
                    ?.displayOrder
                    ?: 0,


            // ---------------------------------------------
            // Portfolio State
            // ---------------------------------------------

            isPinned =
                state.isPinned,

            isPublic =
                state.isPublic,


            // ---------------------------------------------
            // Engagement
            // ---------------------------------------------

            isLiked =
                originalWorkItem
                    ?.isLiked
                    ?: false,

            totalViews =
                originalWorkItem
                    ?.totalViews
                    ?: 0,

            totalLikes =
                originalWorkItem
                    ?.totalLikes
                    ?: 0,


            // ---------------------------------------------
            // Timestamps
            // ---------------------------------------------

            // ---------------------------------------------
// Timestamps
// ---------------------------------------------



            createdAt =
                originalWorkItem
                    ?.createdAt
                    ?: java.time.Instant
                        .now()
                        .toString(),

            updatedAt =
                java.time.Instant
                    .now()
                    .toString()
        )
    }


    // =================================================
    // Validation
    // =================================================

    private fun validate(
        state: CreateWorkUiState
    ): String? {

        if (
            state.title.isBlank()
        ) {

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