package com.example.dossierr.features.primary.portfolio.sections.education.create

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.model.Education
import com.example.dossierr.domain.model.EducationDocumentType
import com.example.dossierr.domain.repository.EducationRepository
import com.example.dossierr.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class CreateEducationViewModel @Inject constructor(
    private val educationRepository: EducationRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    // =================================================
    // Edit Mode
    // =================================================

    private var editingEducationId: String? = null

    // =================================================
    // UI State
    // =================================================

    private val _uiState =
        MutableStateFlow(
            CreateEducationUiState()
        )

    val uiState: StateFlow<CreateEducationUiState> =
        _uiState.asStateFlow()

    // =================================================
    // Initialize Create
    // =================================================

    fun initialize(
        portfolioId: String
    ) {

        editingEducationId = null

        _uiState.update {

            CreateEducationUiState(
                portfolioId = portfolioId
            )
        }
    }

    // =================================================
    // Initialize Edit
    // =================================================

    fun initializeEdit(
        portfolioId: String,
        educationId: String
    ) {

        if (
            editingEducationId == educationId &&
            _uiState.value.educationId == educationId
        ) {
            return
        }

        viewModelScope.launch {

            _uiState.update { state ->
                state.copy(
                    isSaving = true,
                    errorMessage = null,
                    isCreated = false
                )
            }

            educationRepository
                .getEducation(
                    educationId = educationId
                )
                .onSuccess { education ->

                    if (education == null) {

                        _uiState.update { state ->
                            state.copy(
                                isSaving = false,
                                errorMessage =
                                    "Education not found."
                            )
                        }

                        return@onSuccess
                    }

                    editingEducationId = education.id

                    _uiState.update {

                        it.copy(

                            // Identity

                            portfolioId =
                                portfolioId,

                            educationId =
                                education.id,

                            userId =
                                education.userId,

                            // Basic

                            degree =
                                education.degree,

                            institution =
                                education.institution,

                            fieldOfStudy =
                                education.fieldOfStudy.orEmpty(),

                            description =
                                education.description.orEmpty(),

                            location =
                                education.location.orEmpty(),

                            // Dates

                            startDate =
                                education.startDate.orEmpty(),

                            endDate =
                                education.endDate.orEmpty(),

                            isOngoing =
                                education.isOngoing,

                            // Grade

                            grade =
                                education.grade.orEmpty(),

                            gradeType =
                                education.gradeType.orEmpty(),

                            // Branding

                            logoUrl =
                                education.logoUrl.orEmpty(),

                            // Visibility

                            isVisible =
                                education.isVisible,

                            displayOrder =
                                education.displayOrder,

                            // UI

                            isSaving = false,

                            isCreated = false,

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
                                    ?: "Unable to load education."
                        )
                    }
                }
        }
    }

    // =================================================
    // Field Updates
    // =================================================

    fun updateDegree(value: String) {

        _uiState.update {
            it.copy(degree = value)
        }
    }

    fun updateInstitution(value: String) {

        _uiState.update {
            it.copy(institution = value)
        }
    }

    fun updateFieldOfStudy(value: String) {

        _uiState.update {
            it.copy(fieldOfStudy = value)
        }
    }

    fun updateDescription(value: String) {

        _uiState.update {
            it.copy(description = value)
        }
    }

    fun updateLocation(value: String) {

        _uiState.update {
            it.copy(location = value)
        }
    }

    fun updateStartDate(value: String) {

        _uiState.update {
            it.copy(startDate = value)
        }
    }

    fun updateEndDate(value: String) {

        _uiState.update {
            it.copy(endDate = value)
        }
    }

    fun updateIsOngoing(value: Boolean) {

        _uiState.update { state ->

            state.copy(
                isOngoing = value,
                endDate =
                    if (value) ""
                    else state.endDate
            )
        }
    }

    fun updateGrade(value: String) {

        _uiState.update {
            it.copy(grade = value)
        }
    }

    fun updateGradeType(value: String) {

        _uiState.update {
            it.copy(gradeType = value)
        }
    }

    fun updateLogoUrl(value: String) {

        _uiState.update {
            it.copy(logoUrl = value)
        }
    }

    fun updateIsVisible(value: Boolean) {

        _uiState.update {
            it.copy(isVisible = value)
        }
    }

    fun updateDisplayOrder(value: Int) {

        _uiState.update {
            it.copy(displayOrder = value)
        }
    }

    // =================================================
    // Documents
    // =================================================

    fun addDocument(
        uri: Uri,
        type: EducationDocumentType,
        title: String
    ) {

        val document =
            SelectedEducationDocument(
                uri = uri,
                type = type,
                title =
                    title.ifBlank {
                        type.displayName
                    }
            )

        _uiState.update { state ->
            state.copy(
                selectedDocuments =
                    state.selectedDocuments + document
            )
        }
    }

    fun removeDocument(
        index: Int
    ) {

        _uiState.update { state ->

            if (
                index !in state.selectedDocuments.indices
            ) {
                return@update state
            }

            state.copy(
                selectedDocuments =
                    state.selectedDocuments
                        .toMutableList()
                        .apply {
                            removeAt(index)
                        }
            )
        }
    }

    fun clearDocuments() {

        _uiState.update {
            it.copy(
                selectedDocuments = emptyList()
            )
        }
    }

    // =================================================
    // Validation
    // =================================================

    private fun validate(
        state: CreateEducationUiState,
        userId: String
    ): String? {

        if (state.portfolioId.isBlank()) {
            return "Portfolio ID is required."
        }

        if (userId.isBlank()) {
            return "User ID is required."
        }

        if (state.degree.isBlank()) {
            return "Education level is required."
        }

        if (state.institution.isBlank()) {
            return "Institution is required."
        }

        if (
            !state.isOngoing &&
            state.endDate.isBlank()
        ) {
            return "End year is required."
        }

        return null
    }

    // =================================================
    // Create Education
    // =================================================

    fun createEducation() {

        viewModelScope.launch {

            val currentState =
                _uiState.value

            val userResult =
                userRepository.getCurrentUser()

            val user =
                userResult.getOrNull()

            if (user == null) {

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isCreated = false,
                        errorMessage =
                            userResult.exceptionOrNull()
                                ?.message
                                ?: "Unable to get current user."
                    )
                }

                return@launch
            }

            val validationError =
                validate(
                    state = currentState,
                    userId = user.id
                )

            if (validationError != null) {

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = validationError
                    )
                }

                return@launch
            }

            _uiState.update {
                it.copy(
                    isSaving = true,
                    errorMessage = null,
                    isCreated = false,
                    userId = user.id
                )
            }

            val education =
                Education(

                    portfolioId =
                        currentState.portfolioId,

                    userId =
                        user.id,

                    degree =
                        currentState.degree.trim(),

                    institution =
                        currentState.institution.trim(),

                    fieldOfStudy =
                        currentState.fieldOfStudy
                            .trim()
                            .ifBlank { null },

                    description =
                        currentState.description
                            .trim()
                            .ifBlank { null },

                    location =
                        currentState.location
                            .trim()
                            .ifBlank { null },

                    startDate =
                        currentState.startDate
                            .trim()
                            .ifBlank { null },

                    endDate =
                        if (currentState.isOngoing) {
                            null
                        } else {
                            currentState.endDate
                                .trim()
                                .ifBlank { null }
                        },

                    isOngoing =
                        currentState.isOngoing,

                    grade =
                        currentState.grade
                            .trim()
                            .ifBlank { null },

                    gradeType =
                        currentState.gradeType
                            .trim()
                            .ifBlank { null },

                    logoUrl =
                        currentState.logoUrl
                            .trim()
                            .ifBlank { null },

                    isVisible =
                        currentState.isVisible,

                    displayOrder =
                        currentState.displayOrder
                )

            educationRepository
                .createEducation(
                    education = education
                )
                .onSuccess {

                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isCreated = true,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable ->

                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isCreated = false,
                            errorMessage =
                                throwable.message
                                    ?: "Unable to create education."
                        )
                    }
                }
        }
    }

    // =================================================
    // Update Education
    // =================================================

    fun updateEducation() {

        val educationId =
            editingEducationId

        if (educationId.isNullOrBlank()) {

            _uiState.update {
                it.copy(
                    errorMessage =
                        "Education ID is missing."
                )
            }

            return
        }

        viewModelScope.launch {

            val currentState =
                _uiState.value

            val userResult =
                userRepository.getCurrentUser()

            val user =
                userResult.getOrNull()

            if (user == null) {

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage =
                            userResult.exceptionOrNull()
                                ?.message
                                ?: "Unable to get current user."
                    )
                }

                return@launch
            }

            val validationError =
                validate(
                    state = currentState,
                    userId = user.id
                )

            if (validationError != null) {

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = validationError
                    )
                }

                return@launch
            }

            _uiState.update {
                it.copy(
                    isSaving = true,
                    errorMessage = null,
                    isCreated = false
                )
            }

            val education =
                Education(

                    id =
                        educationId,

                    portfolioId =
                        currentState.portfolioId,

                    userId =
                        currentState.userId,

                    degree =
                        currentState.degree.trim(),

                    institution =
                        currentState.institution.trim(),

                    fieldOfStudy =
                        currentState.fieldOfStudy
                            .trim()
                            .ifBlank { null },

                    description =
                        currentState.description
                            .trim()
                            .ifBlank { null },

                    location =
                        currentState.location
                            .trim()
                            .ifBlank { null },

                    startDate =
                        currentState.startDate
                            .trim()
                            .ifBlank { null },

                    endDate =
                        if (currentState.isOngoing) {
                            null
                        } else {
                            currentState.endDate
                                .trim()
                                .ifBlank { null }
                        },

                    isOngoing =
                        currentState.isOngoing,

                    grade =
                        currentState.grade
                            .trim()
                            .ifBlank { null },

                    gradeType =
                        currentState.gradeType
                            .trim()
                            .ifBlank { null },

                    logoUrl =
                        currentState.logoUrl
                            .trim()
                            .ifBlank { null },

                    isVisible =
                        currentState.isVisible,

                    displayOrder =
                        currentState.displayOrder
                )

            educationRepository
                .updateEducation(
                    education = education
                )
                .onSuccess {

                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isCreated = true,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable ->

                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isCreated = false,
                            errorMessage =
                                throwable.message
                                    ?: "Unable to update education."
                        )
                    }
                }
        }
    }

    // =================================================
    // Clear Error
    // =================================================

    fun clearError() {

        _uiState.update {
            it.copy(
                errorMessage = null
            )
        }
    }
}