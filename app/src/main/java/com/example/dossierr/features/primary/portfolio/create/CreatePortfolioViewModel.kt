package com.example.dossierr.features.primary.portfolio.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.Portfolio
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.repository.PortfolioRepository
import com.example.dossierr.domain.repository.UserRepository
import com.example.dossierr.domain.template.engineering.EngineeringTemplate
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel responsible for the portfolio creation flow.
 *
 * It handles:
 *
 * - Selected creation method
 * - Current user data
 * - Engineering profession templates
 * - Portfolio creation
 * - Loading state
 * - Creation errors
 * - Creation success
 */
@HiltViewModel
class CreatePortfolioViewModel @Inject constructor(
    private val portfolioRepository: PortfolioRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    // =================================================
    // UI State
    // =================================================

    private val _uiState =
        MutableStateFlow(
            CreatePortfolioUiState()
        )

    val uiState: StateFlow<CreatePortfolioUiState> =
        _uiState.asStateFlow()


    // =================================================
    // Select Creation Option
    // =================================================

    fun selectOption(
        option: PortfolioCreationOption
    ) {

        _uiState.value =
            _uiState.value.copy(
                selectedOption = option,
                errorMessage = null
            )
    }


    // =================================================
    // Create Portfolio
    // =================================================

    fun createPortfolio() {

        val currentState =
            _uiState.value

        val selectedOption =
            currentState.selectedOption

        // -------------------------------------------------
        // Validate Selected Option
        // -------------------------------------------------

        if (selectedOption == null) {

            _uiState.value =
                currentState.copy(
                    errorMessage =
                        "Please select a portfolio setup option."
                )

            return
        }

        viewModelScope.launch {

            _uiState.value =
                _uiState.value.copy(
                    isCreating = true,
                    errorMessage = null
                )

            try {

                // =========================================
                // Get Current User
                // =========================================

                val user =
                    userRepository
                        .getCurrentUser()
                        .getOrThrow()

                if (user == null) {

                    _uiState.value =
                        _uiState.value.copy(
                            isCreating = false,
                            errorMessage =
                                "Unable to find the current user."
                        )

                    return@launch
                }


                // =========================================
                // Get User Profession
                // =========================================

                val profession =
                    user.profession

                if (profession == null) {

                    _uiState.value =
                        _uiState.value.copy(
                            isCreating = false,
                            errorMessage =
                                "Please select your profession before creating a portfolio."
                        )

                    return@launch
                }


                // =========================================
                // Verify Engineering Profession
                // =========================================
                //
                // At this stage of Dossierr development,
                // we are implementing the Engineering
                // template system.
                //
                // Other categories will be added later.
                // =========================================

                if (profession.category != Category.ENGINEERING) {

                    _uiState.value =
                        _uiState.value.copy(
                            isCreating = false,
                            errorMessage =
                                "Portfolio recommendations for ${profession.displayName} are not available yet."
                        )

                    return@launch
                }


                // =========================================
                // Recommendation Data
                // =========================================

                val categoryPreference =
                    when (selectedOption) {

                        PortfolioCreationOption.RECOMMENDED -> {

                            EngineeringTemplate
                                .getPreference(
                                    profession = profession
                                )
                        }

                        PortfolioCreationOption.CUSTOM -> {

                            null
                        }
                    }


                // =========================================
                // Portfolio Sections
                // =========================================
                //
                // Recommended:
                // Use the profession template.
                //
                // Custom:
                // Start empty because the user has
                // not selected sections yet.
                // =========================================

                val enabledSections =
                    categoryPreference
                        ?.recommendedSections
                        .orEmpty()


                // =========================================
                // Create Portfolio
                // =========================================
                //
                // User-owned information comes from User.
                //
                // Recommendation information comes
                // from the template.
                //
                // We intentionally do NOT copy
                // suggestedSkills into portfolio.skills
                // because suggested skills are only
                // recommendations.
                // =========================================

                val portfolio =
                    Portfolio(

                        userId =
                            user.id,

                        category =
                            profession.category,

                        profession =
                            profession,

                        headline =
                            user.headline,

                        about =
                            user.bio ?: "",

                        skills =
                            user.skills,

                        enabledSections =
                            enabledSections,

                        // No custom ordering has been
                        // selected yet.
                        sectionOrder =
                            emptyList()
                    )


                // =========================================
                // Save Portfolio
                // =========================================

                val result =
                    portfolioRepository
                        .createPortfolio(
                            portfolio = portfolio
                        )


                // =========================================
                // Handle Result
                // =========================================

                result.fold(

                    onSuccess = { createdPortfolio ->

                        _uiState.value =
                            _uiState.value.copy(
                                isCreating = false,
                                isSuccess = true,
                                createdPortfolio =
                                    createdPortfolio,
                                errorMessage = null
                            )
                    },

                    onFailure = { error ->

                        _uiState.value =
                            _uiState.value.copy(
                                isCreating = false,
                                errorMessage =
                                    error.message
                                        ?: "Unable to create portfolio."
                            )
                    }
                )

            } catch (exception: Exception) {

                // =========================================
                // Unexpected Error
                // =========================================

                _uiState.value =
                    _uiState.value.copy(
                        isCreating = false,
                        errorMessage =
                            exception.message
                                ?: "Something went wrong while creating your portfolio."
                    )
            }
        }
    }


    // =================================================
    // Clear Error
    // =================================================

    fun clearError() {

        _uiState.value =
            _uiState.value.copy(
                errorMessage = null
            )
    }


    // =================================================
    // Clear Success
    // =================================================

    fun clearSuccess() {

        _uiState.value =
            _uiState.value.copy(
                isSuccess = false
            )
    }
}


// =====================================================
// Portfolio Creation Option
// =====================================================

enum class PortfolioCreationOption {

    /**
     * Portfolio sections are automatically
     * selected using the profession template.
     */
    RECOMMENDED,

    /**
     * Portfolio starts without selected sections.
     * The user will configure them manually.
     */
    CUSTOM
}


// =====================================================
// UI State
// =====================================================

data class CreatePortfolioUiState(

    /**
     * Currently selected portfolio setup method.
     */
    val selectedOption:
    PortfolioCreationOption? = null,

    /**
     * Indicates whether portfolio creation
     * is currently in progress.
     */
    val isCreating: Boolean = false,

    /**
     * Indicates that portfolio creation
     * completed successfully.
     */
    val isSuccess: Boolean = false,

    /**
     * Portfolio returned after successful
     * creation.
     */
    val createdPortfolio: Portfolio? = null,

    /**
     * Error message displayed by the UI.
     */
    val errorMessage: String? = null
)