package com.example.dossierr.features.primary.portfolio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.net.Uri

import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.CategoryPreference
import com.example.dossierr.domain.model.Portfolio
import com.example.dossierr.domain.model.PortfolioSectionType
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.model.WorkItemType

import com.example.dossierr.domain.repository.EducationRepository
import com.example.dossierr.domain.repository.MediaRepository
import com.example.dossierr.domain.repository.PortfolioRepository
import com.example.dossierr.domain.repository.UserRepository
import com.example.dossierr.domain.repository.WorkRepository

import com.example.dossierr.domain.template.engineering.EngineeringTemplate

import dagger.hilt.android.lifecycle.HiltViewModel

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

import kotlinx.coroutines.launch

import javax.inject.Inject


@HiltViewModel
class PortfolioViewModel @Inject constructor(

    // =================================================
    // User Repository
    // =================================================

    private val userRepository: UserRepository,

    // =================================================
    // Portfolio Repository
    // =================================================

    private val portfolioRepository: PortfolioRepository,

    // =================================================
    // Education Repository
    // =================================================

    private val educationRepository: EducationRepository,

    // =================================================
    // Work Repository
    // =================================================



    private val workRepository: WorkRepository,
    private val mediaRepository: MediaRepository

) : ViewModel() {


    // =================================================
    // UI State
    // =================================================

    private val _uiState =
        MutableStateFlow(
            PortfolioUiState(
                isLoading = true
            )
        )


    val uiState: StateFlow<PortfolioUiState> =
        _uiState.asStateFlow()


    // =================================================
    // Loading Job
    // =================================================

    private var loadJob: Job? = null
    private var hasLoadedOnce = false


    // =================================================
    // Load Current User + Portfolio
    // + Education + Work
    // =================================================

    fun loadCurrentUser(
        forceRefresh: Boolean = false
    ) {

        // =================================================
        // Already Loaded
        // =================================================

        if (
            hasLoadedOnce &&
            !forceRefresh
        ) {
            return
        }


        // =================================================
        // Prevent Duplicate Requests
        // =================================================

        if (
            loadJob?.isActive == true
        ) {
            return
        }


        // =================================================
        // Start Loading
        // =================================================

        loadJob =
            viewModelScope.launch {

                _uiState.update { currentState ->

                    currentState.copy(

                        isLoading = true,

                        errorMessage = null
                    )
                }


                try {

                    // -----------------------------------------
                    // 1. Load Current User
                    // -----------------------------------------

                    val user =
                        userRepository
                            .getCurrentUser()
                            .getOrThrow()


                    // -----------------------------------------
                    // User Not Found
                    // -----------------------------------------

                    if (
                        user == null
                    ) {

                        _uiState.update { currentState ->

                            currentState.copy(

                                isLoading = false,

                                user = null,

                                portfolio = null,

                                educationItems =
                                    emptyList(),




                                workItems =
                                    emptyList(),

                                currentProfession = null,

                                categoryPreference = null,

                                selectedSection = null,

                                errorMessage =
                                    "User profile not found."
                            )
                        }

                        // The request completed,
                        // but there is no usable portfolio.
                        hasLoadedOnce = true

                        return@launch
                    }


                    // -----------------------------------------
                    // 2. Get Profession
                    // -----------------------------------------

                    val profession =
                        user.profession


                    // -----------------------------------------
                    // 3. Get Portfolio
                    // -----------------------------------------

                    val portfolio =
                        portfolioRepository
                            .getCurrentUserPortfolio()
                            .getOrThrow()


                    // -----------------------------------------
                    // 4. Portfolio Exists
                    // -----------------------------------------

                    if (
                        portfolio != null
                    ) {

                        // -------------------------------------
                        // Profession Preference
                        // -------------------------------------

                        val preference =
                            getPreferenceForProfession(
                                profession =
                                    portfolio.profession
                            )


                        // -------------------------------------
                        // Education
                        // -------------------------------------

                        val educationItems =
                            educationRepository
                                .getPortfolioEducation(
                                    portfolioId =
                                        portfolio.id
                                )
                                .getOrElse {
                                    emptyList()
                                }

                        // -------------------------------------
// Work / Projects
// -------------------------------------

                        val workItems =
                            workRepository
                                .getPortfolioWork(
                                    portfolioId =
                                        portfolio.id
                                )
                                .getOrElse {
                                    emptyList()
                                }


                        // -------------------------------------
                        // Update State
                        // -------------------------------------

                        _uiState.update { currentState ->

                            currentState.copy(

                                isLoading = false,

                                user = user,

                                portfolio = portfolio,

                                educationItems =
                                    educationItems,
                                workItems =
                                    workItems,


                                currentProfession =
                                    portfolio.profession,

                                categoryPreference =
                                    preference,

                                selectedSection =
                                    getInitialSection(
                                        portfolio =
                                            portfolio,

                                        preference =
                                            preference
                                    ),

                                errorMessage = null
                            )
                        }


                        // -------------------------------------
                        // Mark Initial Load Complete
                        // -------------------------------------

                        hasLoadedOnce = true
                    }


                    // -----------------------------------------
                    // 5. Portfolio Does Not Exist
                    // -----------------------------------------

                    else {

                        val preference =
                            profession?.let {

                                getPreferenceForProfession(
                                    profession = it
                                )
                            }


                        _uiState.update { currentState ->

                            currentState.copy(

                                isLoading = false,

                                user = user,

                                portfolio = null,

                                educationItems =
                                    emptyList(),

                                workItems =
                                    emptyList(),

                                currentProfession =
                                    profession,

                                categoryPreference =
                                    preference,

                                selectedSection = null,

                                errorMessage = null
                            )
                        }


                        // -------------------------------------
                        // Data was successfully checked.
                        // -------------------------------------

                        hasLoadedOnce = true
                    }
                }

                catch (
                    exception: CancellationException
                ) {

                    throw exception
                }

                catch (
                    exception: Exception
                ) {

                    // IMPORTANT:
                    // Do NOT set hasLoadedOnce = true.
                    //
                    // This allows the user to retry after
                    // a failed network/database request.

                    _uiState.update { currentState ->

                        currentState.copy(

                            isLoading = false,

                            errorMessage =
                                exception.message
                                    ?: "Unable to load your portfolio."
                        )
                    }
                }
            }

    }


    // =================================================
    // Start Portfolio Creation
    // =================================================

    fun startPortfolioCreation() {

        viewModelScope.launch {

            _uiState.update { currentState ->

                currentState.copy(

                    isLoading = true,

                    errorMessage = null,

                    successMessage = null
                )
            }


            try {

                // =================================================
                // Get Current User
                // =================================================

                val user =
                    userRepository
                        .getCurrentUser()
                        .getOrThrow()


                // =================================================
                // User Not Found
                // =================================================

                if (user == null) {

                    _uiState.update { currentState ->

                        currentState.copy(

                            isLoading = false,

                            isCreatingPortfolio = false,

                            errorMessage =
                                "User profile not found."
                        )
                    }


                    return@launch
                }


                // =================================================
                // Get Profession
                // =================================================

                val profession =
                    user.profession


                // =================================================
                // Profession Not Selected
                // =================================================

                if (profession == null) {

                    _uiState.update { currentState ->

                        currentState.copy(

                            isLoading = false,

                            isCreatingPortfolio = false,

                            user = user,

                            errorMessage =
                                "Please select your profession before creating a portfolio."
                        )
                    }


                    return@launch
                }


                // =================================================
                // Get Profession Recommendation
                // =================================================

                val preference =
                    getPreferenceForProfession(
                        profession =
                            profession
                    )


                // =================================================
                // Enable Creation Flow
                // =================================================

                _uiState.update { currentState ->

                    currentState.copy(

                        isLoading = false,

                        isCreatingPortfolio = true,

                        user = user,

                        currentProfession =
                            profession,

                        categoryPreference =
                            preference,

                        errorMessage = null
                    )
                }


            } catch (
                exception: Exception
            ) {

                _uiState.update { currentState ->

                    currentState.copy(

                        isLoading = false,

                        isCreatingPortfolio = false,

                        errorMessage =
                            exception.message
                                ?: "Unable to load your profile."
                    )
                }
            }
        }
    }


    // =================================================
    // Cancel Portfolio Creation
    // =================================================

    fun cancelPortfolioCreation() {

        _uiState.update { currentState ->

            currentState.copy(

                isCreatingPortfolio = false
            )
        }
    }


    // =================================================
    // Set Portfolio
    // =================================================

    fun setPortfolio(
        portfolio: Portfolio
    ) {

        val preference =
            getPreferenceForProfession(
                profession =
                    portfolio.profession
            )


        _uiState.update { currentState ->

            currentState.copy(

                isLoading = false,

                isCreatingPortfolio = false,

                portfolio = portfolio,

                currentProfession =
                    portfolio.profession,

                categoryPreference =
                    preference,

                selectedSection =
                    getInitialSection(
                        portfolio =
                            portfolio,

                        preference =
                            preference
                    ),

                errorMessage = null
            )
        }


        /*
         * Education is loaded separately because
         * this method may be called immediately
         * after portfolio creation.
         */

        loadEducation(
            portfolioId =
                portfolio.id
        )


        /*
         * Work is loaded separately because
         * this method may be called immediately
         * after portfolio creation.
         */

        refreshWork(
            portfolioId =
                portfolio.id
        )
    }


    // =================================================
    // Load Education
    // =================================================

    private fun loadEducation(
        portfolioId: String
    ) {

        if (portfolioId.isBlank()) {

            _uiState.update { currentState ->

                currentState.copy(

                    educationItems =
                        emptyList()
                )
            }


            return
        }



        viewModelScope.launch {

            educationRepository
                .getPortfolioEducation(
                    portfolioId =
                        portfolioId
                )
                .onSuccess { educationItems ->

                    _uiState.update { currentState ->

                        currentState.copy(

                            educationItems =
                                educationItems
                        )
                    }
                }
                .onFailure {

                    /*
                     * Education failure should not
                     * make the entire portfolio
                     * disappear.
                     *
                     * The portfolio itself has
                     * already loaded successfully.
                     */

                    _uiState.update { currentState ->

                        currentState.copy(

                            educationItems =
                                emptyList()
                        )
                    }
                }
        }
    }

// =================================================
// Refresh Work / Projects
// =================================================

    // =================================================
// Refresh Work / Projects
// =================================================

    fun refreshWork(
        portfolioId: String
    ) {

        // ---------------------------------------------
        // Validate Portfolio ID
        // ---------------------------------------------

        if (portfolioId.isBlank()) {

            _uiState.update { currentState ->

                currentState.copy(

                    errorMessage =
                        "Portfolio ID is missing."
                )
            }

            return
        }


        // ---------------------------------------------
        // Load Work
        // ---------------------------------------------

        viewModelScope.launch {

            workRepository
                .getPortfolioWork(
                    portfolioId =
                        portfolioId
                )

                // -----------------------------------------
                // Success
                // -----------------------------------------

                .onSuccess { workItems ->

                    _uiState.update { currentState ->

                        currentState.copy(

                            workItems =
                                workItems,

                            errorMessage =
                                null
                        )
                    }
                }


                // -----------------------------------------
                // Failure
                // -----------------------------------------

                .onFailure { exception ->

                    _uiState.update { currentState ->

                        currentState.copy(

                            errorMessage =
                                exception.message
                                    ?: "Unable to load projects."
                        )
                    }
                }
        }
    }

    // =================================================
    // Delete Education
    // =================================================

    fun deleteEducation(
        educationId: String
    ) {

        if (educationId.isBlank()) {

            _uiState.update { currentState ->

                currentState.copy(

                    errorMessage =
                        "Education ID is missing."
                )
            }


            return
        }


        viewModelScope.launch {

            // -----------------------------------------
            // Start deleting
            // -----------------------------------------

            _uiState.update { currentState ->

                currentState.copy(

                    isSaving = true,

                    errorMessage = null,

                    successMessage = null
                )
            }


            try {

                // -----------------------------------------
                // Delete from repository
                // -----------------------------------------

                educationRepository
                    .deleteEducation(
                        educationId =
                            educationId
                    )
                    .onSuccess {

                        // ---------------------------------
                        // Remove immediately from UI
                        // ---------------------------------

                        _uiState.update { currentState ->

                            currentState.copy(

                                educationItems =
                                    currentState
                                        .educationItems
                                        .filter {

                                            it.id != educationId
                                        },

                                isSaving = false,

                                successMessage =
                                    "Education deleted successfully.",

                                errorMessage = null
                            )
                        }
                    }
                    .onFailure { exception ->

                        _uiState.update { currentState ->

                            currentState.copy(

                                isSaving = false,

                                errorMessage =
                                    exception.message
                                        ?: "Unable to delete education."
                            )
                        }
                    }


            } catch (
                exception: CancellationException
            ) {

                throw exception

            } catch (
                exception: Exception
            ) {

                _uiState.update { currentState ->

                    currentState.copy(

                        isSaving = false,

                        errorMessage =
                            exception.message
                                ?: "Unable to delete education."
                    )
                }
            }
        }
    }


    // =================================================
    // Delete Work / Project
    // =================================================

    fun deleteWork(
        workItemId: String
    ) {

        if (workItemId.isBlank()) {

            _uiState.update { currentState ->

                currentState.copy(

                    errorMessage =
                        "Work item ID is missing."
                )
            }


            return
        }


        viewModelScope.launch {

            // -----------------------------------------
            // Start deleting
            // -----------------------------------------

            _uiState.update { currentState ->

                currentState.copy(

                    isSaving = true,

                    errorMessage = null,

                    successMessage = null
                )
            }


            try {

                // -----------------------------------------
                // Delete from repository
                // -----------------------------------------

                workRepository
                    .deleteWork(
                        workItemId =
                            workItemId
                    )
                    .onSuccess {

                        // ---------------------------------
                        // Remove immediately from UI
                        // ---------------------------------

                        _uiState.update { currentState ->

                            currentState.copy(

                                workItems =
                                    currentState
                                        .workItems
                                        .filter {

                                            it.id != workItemId
                                        },

                                isSaving = false,

                                successMessage =
                                    "Work deleted successfully.",

                                errorMessage = null
                            )
                        }
                    }
                    .onFailure { exception ->

                        _uiState.update { currentState ->

                            currentState.copy(

                                isSaving = false,

                                errorMessage =
                                    exception.message
                                        ?: "Unable to delete work."
                            )
                        }
                    }


            } catch (
                exception: CancellationException
            ) {

                throw exception

            } catch (
                exception: Exception
            ) {

                _uiState.update { currentState ->

                    currentState.copy(

                        isSaving = false,

                        errorMessage =
                            exception.message
                                ?: "Unable to delete work."
                    )
                }
            }
        }
    }







    // =================================================
    // Profession Preference
    // =================================================

    private fun getPreferenceForProfession(
        profession: Profession
    ): CategoryPreference? {

        return when (
            profession.category
        ) {

            Category.ENGINEERING,
            Category.TECHNOLOGY -> {

                EngineeringTemplate.getPreference(
                    profession =
                        profession
                )
            }


            else -> {

                null
            }
        }
    }









    // =================================================
    // Initial Section
    // =================================================

    private fun getInitialSection(
        portfolio: Portfolio,
        preference: CategoryPreference?
    ): PortfolioSectionType? {

        portfolio
            .getOrderedSections()
            .firstOrNull()
            ?.let { section ->

                return section
            }


        return preference
            ?.recommendedSections
            ?.firstOrNull()
    }


    // =================================================
    // Select Portfolio Section
    // =================================================

    fun selectSection(
        sectionType: PortfolioSectionType
    ) {

        _uiState.update { currentState ->

            currentState.copy(

                selectedSection =
                    sectionType
            )
        }
    }


    // =================================================
    // Select Work Item Type
    // =================================================

    fun selectWorkItemType(
        workItemType: WorkItemType?
    ) {

        _uiState.update { currentState ->

            currentState.copy(

                selectedWorkItemType =
                    workItemType
            )
        }
    }






    // =================================================
    // Update Portfolio
    // =================================================


    fun updatePortfolio(
        portfolio: Portfolio
    ) {

        val preference =
            getPreferenceForProfession(
                profession =
                    portfolio.profession
            )


        _uiState.update { currentState ->

            currentState.copy(

                portfolio =
                    portfolio,

                currentProfession =
                    portfolio.profession,

                categoryPreference =
                    preference,

                selectedSection =
                    getInitialSection(
                        portfolio =
                            portfolio,

                        preference =
                            preference
                    ),

                errorMessage = null
            )
        }
    }





    // =================================================
// Upload Portfolio Cover Image
// =================================================

    fun uploadCoverImage(
        uri: Uri
    ) {

        viewModelScope.launch {

            _uiState.update { currentState ->

                currentState.copy(
                    isSaving = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {

                val currentPortfolio =
                    _uiState.value.portfolio
                        ?: throw IllegalStateException(
                            "Portfolio not found."
                        )

                mediaRepository
                    .uploadImage(uri)
                    .onSuccess { result ->


                        val updatedPortfolio =
                            currentPortfolio.copy(
                                coverImageUrl =
                                    result.secureUrl,

                                coverImagePublicId =
                                    result.publicId
                            )

                        portfolioRepository
                            .updatePortfolio(
                                updatedPortfolio
                            )
                            .onSuccess { savedPortfolio ->

                                updatePortfolio(
                                    savedPortfolio
                                )

                                _uiState.update { currentState ->

                                    currentState.copy(
                                        isSaving = false,
                                        successMessage =
                                            "Cover image updated successfully.",
                                        errorMessage = null
                                    )
                                }
                            }
                            .onFailure { exception ->

                                _uiState.update { currentState ->

                                    currentState.copy(
                                        isSaving = false,
                                        errorMessage =
                                            exception.message
                                                ?: "Unable to save cover image."
                                    )
                                }
                            }
                    }
                    .onFailure { exception ->

                        _uiState.update { currentState ->

                            currentState.copy(
                                isSaving = false,
                                errorMessage =
                                    exception.message
                                        ?: "Unable to upload cover image."
                            )
                        }
                    }

            } catch (exception: CancellationException) {

                throw exception

            } catch (exception: Exception) {

                _uiState.update { currentState ->

                    currentState.copy(
                        isSaving = false,
                        errorMessage =
                            exception.message
                                ?: "Unable to update cover image."
                    )
                }
            }
        }
    }


// =================================================
// Upload Portfolio Profile Image
// =================================================

    fun uploadProfileImage(
        uri: Uri
    ) {

        viewModelScope.launch {

            _uiState.update { currentState ->

                currentState.copy(
                    isSaving = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {

                val currentPortfolio =
                    _uiState.value.portfolio
                        ?: throw IllegalStateException(
                            "Portfolio not found."
                        )

                mediaRepository
                    .uploadImage(uri)
                    .onSuccess { result ->


                        val updatedPortfolio =
                            currentPortfolio.copy(
                                portfolioProfileImageUrl =
                                    result.secureUrl,

                                portfolioProfileImagePublicId =
                                    result.publicId
                            )
                        portfolioRepository
                            .updatePortfolio(
                                updatedPortfolio
                            )
                            .onSuccess { savedPortfolio ->

                                updatePortfolio(
                                    savedPortfolio
                                )

                                _uiState.update { currentState ->

                                    currentState.copy(
                                        isSaving = false,
                                        successMessage =
                                            "Profile image updated successfully.",
                                        errorMessage = null
                                    )
                                }
                            }
                            .onFailure { exception ->

                                _uiState.update { currentState ->

                                    currentState.copy(
                                        isSaving = false,
                                        errorMessage =
                                            exception.message
                                                ?: "Unable to save profile image."
                                    )
                                }
                            }
                    }
                    .onFailure { exception ->

                        _uiState.update { currentState ->

                            currentState.copy(
                                isSaving = false,
                                errorMessage =
                                    exception.message
                                        ?: "Unable to upload profile image."
                            )
                        }
                    }

            } catch (exception: CancellationException) {

                throw exception

            } catch (exception: Exception) {

                _uiState.update { currentState ->

                    currentState.copy(
                        isSaving = false,
                        errorMessage =
                            exception.message
                                ?: "Unable to update profile image."
                    )
                }
            }
        }
    }


    // =================================================
    // Toggle Portfolio Section
    // =================================================

    fun toggleSection(
        sectionType: PortfolioSectionType
    ) {

        val currentPortfolio =
            _uiState.value
                .portfolio
                ?: return


        val updatedSections =
            currentPortfolio
                .enabledSections
                .toMutableList()


        if (
            sectionType in updatedSections
        ) {

            updatedSections.remove(
                sectionType
            )

        } else {

            updatedSections.add(
                sectionType
            )
        }


        updatePortfolio(

            portfolio =
                currentPortfolio.copy(

                    enabledSections =
                        updatedSections
                )
        )
    }






    // =================================================
    // Loading State
    // =================================================

    fun setLoading(
        isLoading: Boolean
    ) {

        _uiState.update { currentState ->

            currentState.copy(

                isLoading =
                    isLoading
            )
        }
    }





    // =================================================
    // Saving State
    // =================================================

    fun setSaving(
        isSaving: Boolean
    ) {

        _uiState.update { currentState ->

            currentState.copy(

                isSaving =
                    isSaving
            )
        }
    }





    // =================================================
    // Error State
    // =================================================

    fun setError(
        message: String
    ) {

        _uiState.update { currentState ->

            currentState.copy(

                isLoading = false,

                isSaving = false,

                errorMessage =
                    message
            )
        }
    }


    // =================================================
    // Clear Error Message
    // =================================================

    fun clearErrorMessage() {

        _uiState.update { currentState ->

            currentState.copy(

                errorMessage = null
            )
        }
    }






    // =================================================
    // Success Message
    // =================================================

    fun setSuccessMessage(
        message: String
    ) {

        _uiState.update { currentState ->

            currentState.copy(

                successMessage =
                    message,

                errorMessage = null
            )
        }
    }








    // =================================================
    // Clear Success Message
    // =================================================

    fun clearSuccessMessage() {

        _uiState.update { currentState ->

            currentState.copy(

                successMessage = null
            )
        }
    }










    // =================================================
    // Work Item Filter
    // =================================================

    fun clearWorkItemFilter() {

        _uiState.update { currentState ->

            currentState.copy(

                selectedWorkItemType =
                    null
            )
        }
    }







    // =================================================
    // ViewModel Cleanup
    // =================================================

    override fun onCleared() {

        loadJob?.cancel()

        loadJob = null

        super.onCleared()
    }
}