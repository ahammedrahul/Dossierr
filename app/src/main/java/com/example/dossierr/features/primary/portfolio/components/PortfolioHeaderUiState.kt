package com.example.dossierr.features.primary.portfolio.components

import com.example.dossierr.domain.model.PublicUserSummary
import com.example.dossierr.domain.model.portfolio.PortfolioLevel

/**
 * Represents the UI state required by the
 * Portfolio Header.
 *
 * This keeps header-specific presentation data
 * separate from the complete PortfolioUiState.
 *
 * All portfolio information comes from the
 * actual Portfolio/User domain models.
 */
data class PortfolioHeaderUiState(

    // =================================================
    // User Information
    // =================================================

    /**
     * User's full name.
     */
    val fullName: String,

    val username: String = "",

    /**
     * Professional headline displayed
     * below the user's name.
     */
    val professionalHeadline: String,

    /**
     * Organization or company associated
     * with the portfolio.
     */
    val organization: String?,

    /**
     * User's location.
     */
    val location: String?,

    // =================================================
    // About
    // =================================================

    /**
     * Portfolio owner's professional introduction.
     *
     * This comes from Portfolio.about.
     */
    val about: String,

    // =================================================
    // Portfolio Status
    // =================================================

    /**
     * Current level of the portfolio.
     */
    val portfolioLevel: PortfolioLevel,

    /**
     * Whether the user is currently
     * open to employment opportunities.
     */
    val isOpenToWork: Boolean,

    /**
     * Whether the user is currently
     * available for freelance work.
     */
    val isAvailableForFreelance: Boolean,

    // =================================================
    // Portfolio Statistics
    // =================================================

    /**
     * Total number of portfolio views.
     */
    val totalViews: Int,

    /**
     * Total number of likes received
     * by the portfolio.
     */
    val totalLikes: Int,

    val isLiked: Boolean = false,

    val linkedPeopleCount: Int = 0,

    val linkedPeopleAvatars: List<String> = emptyList(),

    val recentLinkedUsers: List<PublicUserSummary> = emptyList(),

    // =================================================
    // Images
    // =================================================

    /**
     * Portfolio-specific cover/banner image.
     *
     * This is independent from the user's
     * account/profile avatar.
     */
    val coverImageUrl: String?,

    /**
     * Portfolio-specific profile image.
     */
    val profileImageUrl: String?,

    // =================================================
    // Ownership
    // =================================================

    /**
     * True when the currently authenticated
     * user owns this portfolio.
     *
     * Used to determine whether edit actions
     * should be displayed.
     */
    val isOwner: Boolean
)