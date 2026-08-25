package com.example.dossierr.features.primary.portfolio.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.repository.PortfolioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for editing an existing portfolio.
 *
 * Currently this ViewModel focuses on the portfolio
 * header information.
 *
 * The portfolio itself is loaded from Supabase.
 * No portfolio information is hardcoded here.
 */
@HiltViewModel
class EditPortfolioViewModel @Inject constructor(
    private val portfolioRepository: PortfolioRepository
) : ViewModel() {

    // =================================================
    // UI State
    // =================================================

    private val _uiState =
        MutableStateFlow(
            EditPortfolioUiState()
        )

    val uiState: StateFlow<EditPortfolioUiState> =
        _uiState.asStateFlow()


    // =================================================
    // Load Portfolio
    // =================================================

    /**
     * Loads the portfolio belonging to the current user.
     *
     * The portfolioId comes from the navigation route.
     *
     * We verify that the loaded portfolio has the same
     * ID before using it.
     */
    fun loadPortfolio(
        portfolioId: String
    ) {

        if (portfolioId.isBlank()) {

            _uiState.value =
                _uiState.value.copy(
                    isLoading = false,
                    errorMessage =
                        "Portfolio ID is missing."
                )

            return
        }

        viewModelScope.launch {

            _uiState.value =
                _uiState.value.copy(
                    isLoading = true,
                    errorMessage = null
                )

            try {

                val result =
                    portfolioRepository
                        .getCurrentUserPortfolio()

                result.fold(

                    // =================================
                    // Success
                    // =================================

                    onSuccess = { portfolio ->

                        if (portfolio == null) {

                            _uiState.value =
                                _uiState.value.copy(
                                    isLoading = false,
                                    errorMessage =
                                        "Portfolio not found."
                                )

                            return@fold
                        }

                        /*
                         * Make sure the portfolio returned
                         * from Supabase is the portfolio that
                         * navigation asked us to edit.
                         */

                        if (portfolio.id != portfolioId) {

                            _uiState.value =
                                _uiState.value.copy(
                                    isLoading = false,
                                    errorMessage =
                                        "The requested portfolio could not be found."
                                )

                            return@fold
                        }

                        _uiState.value =
                            _uiState.value.copy(

                                isLoading = false,

                                portfolio =
                                    portfolio,

                                headline =
                                    portfolio.headline,

                                organization =
                                    portfolio.organization,

                                about =
                                    portfolio.about,

                                errorMessage =
                                    null
                            )
                    },

                    // =================================
                    // Failure
                    // =================================

                    onFailure = { error ->

                        _uiState.value =
                            _uiState.value.copy(

                                isLoading = false,

                                errorMessage =
                                    error.message
                                        ?: "Unable to load portfolio."
                            )
                    }
                )

            } catch (exception: Exception) {

                _uiState.value =
                    _uiState.value.copy(

                        isLoading = false,

                        errorMessage =
                            exception.message
                                ?: "Unable to load portfolio."
                    )
            }
        }
    }


    // =================================================
    // Headline
    // =================================================

    /**
     * Updates the headline currently being edited.
     *
     * This only changes local UI state.
     * Supabase is updated when saveChanges() is called.
     */
    fun updateHeadline(
        value: String
    ) {

        _uiState.value =
            _uiState.value.copy(
                headline = value,
                errorMessage = null,
                isSaved = false
            )
    }


    // =================================================
    // Organization
    // =================================================

    /**
     * Updates the organization currently being edited.
     *
     * This is included in the header state so the
     * header form can use it later.
     */
    fun updateOrganization(
        value: String
    ) {

        _uiState.value =
            _uiState.value.copy(
                organization = value,
                errorMessage = null,
                isSaved = false
            )
    }


    // =================================================
    // About
    // =================================================

    /**
     * Updates the portfolio about/summary.
     *
     * The actual About UI can be added later.
     */
    fun updateAbout(
        value: String
    ) {

        _uiState.value =
            _uiState.value.copy(
                about = value,
                errorMessage = null,
                isSaved = false
            )
    }


    // =================================================
    // Save Changes
    // =================================================

    /**
     * Saves the currently edited portfolio information.
     *
     * Only the fields changed through this ViewModel
     * are replaced.
     *
     * All other existing portfolio information is
     * preserved using Portfolio.copy().
     */
    fun saveChanges() {

        val currentState =
            _uiState.value

        val currentPortfolio =
            currentState.portfolio

        if (currentPortfolio == null) {

            _uiState.value =
                currentState.copy(
                    errorMessage =
                        "Portfolio has not been loaded."
                )

            return
        }

        // =============================================
        // Validate Header
        // =============================================

        val headline =
            currentState.headline.trim()

        if (headline.isBlank()) {

            _uiState.value =
                currentState.copy(
                    errorMessage =
                        "Headline cannot be empty."
                )

            return
        }

        viewModelScope.launch {

            _uiState.value =
                _uiState.value.copy(
                    isSaving = true,
                    errorMessage = null,
                    isSaved = false
                )

            try {

                /*
                 * Keep every existing portfolio field.
                 *
                 * Only the editable header fields are
                 * replaced with the latest UI values.
                 */

                val updatedPortfolio =
                    currentPortfolio.copy(

                        headline =
                            headline,

                        organization =
                            currentState.organization
                                ?.trim()
                                ?.ifBlank {
                                    null
                                },

                        about =
                            currentState.about
                    )

                val result =
                    portfolioRepository
                        .updatePortfolio(
                            portfolio =
                                updatedPortfolio
                        )

                result.fold(

                    // =================================
                    // Success
                    // =================================

                    onSuccess = { savedPortfolio ->

                        _uiState.value =
                            _uiState.value.copy(

                                isSaving = false,

                                portfolio =
                                    savedPortfolio,

                                headline =
                                    savedPortfolio.headline,

                                organization =
                                    savedPortfolio.organization,

                                about =
                                    savedPortfolio.about,

                                isSaved = true,

                                errorMessage = null
                            )
                    },

                    // =================================
                    // Failure
                    // =================================

                    onFailure = { error ->

                        _uiState.value =
                            _uiState.value.copy(

                                isSaving = false,

                                isSaved = false,

                                errorMessage =
                                    error.message
                                        ?: "Unable to save portfolio."
                            )
                    }
                )

            } catch (exception: Exception) {

                _uiState.value =
                    _uiState.value.copy(

                        isSaving = false,

                        isSaved = false,

                        errorMessage =
                            exception.message
                                ?: "Unable to save portfolio."
                    )
            }
        }
    }


}


