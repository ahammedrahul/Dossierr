package com.example.dossierr.features.primary.portfolio.edit

import com.example.dossierr.domain.model.Portfolio

/**
 * UI state for editing an existing portfolio.
 *
 * Portfolio data is loaded from Supabase.
 *
 * Currently this state focuses on the portfolio
 * header information.
 */
data class EditPortfolioUiState(

    // =================================================
    // Screen State
    // =================================================

    /**
     * True while the portfolio is being loaded.
     */
    val isLoading: Boolean = true,

    /**
     * True while changes are being saved.
     */
    val isSaving: Boolean = false,

    /**
     * True after changes have been successfully saved.
     */
    val isSaved: Boolean = false,


    // =================================================
    // Portfolio
    // =================================================

    /**
     * The actual portfolio loaded from Supabase.
     */
    val portfolio: Portfolio? = null,


    // =================================================
    // Header Fields
    // =================================================

    /**
     * Professional headline.
     */
    val headline: String = "",

    /**
     * Company, university, organization, etc.
     */
    val organization: String? = null,

    /**
     * Portfolio about/summary.
     */
    val about: String = "",

    /**
     * Portfolio-specific profile image.
     *
     * This is separate from the user's account avatar.
     */
    val portfolioProfileImageUrl: String? = null,

    /**
     * Portfolio cover/banner image.
     */
    val coverImageUrl: String? = null,

    /**
     * Whether the user is open to work.
     */
    val isOpenToWork: Boolean = false,

    /**
     * Whether the user is available for freelance work.
     */
    val isAvailableForFreelance: Boolean = false,


    // =================================================
    // Error
    // =================================================

    /**
     * Error message displayed by the UI.
     */
    val errorMessage: String? = null
)