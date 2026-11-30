package com.example.dossierr.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PortfolioDto(

    // =================================================
    // Identity
    // =================================================

    @SerialName("id")
    val id: String,

    @SerialName("user_id")
    val userId: String,

    // =================================================
    // Professional Classification
    // =================================================

    @SerialName("category")
    val category: String,

    @SerialName("profession")
    val profession: String,

    // =================================================
    // Basic Portfolio Information
    // =================================================

    @SerialName("headline")
    val headline: String,

    @SerialName("organization")
    val organization: String? = null,

    @SerialName("about")
    val about: String = "",

// =================================================
// Portfolio Images
// =================================================

    /**
     * Portfolio-specific profile image.
     *
     * This is NOT the user's account avatar.
     */
    @SerialName("portfolio_profile_image_url")
    val portfolioProfileImageUrl: String? = null,

    /**
     * Cloudinary public ID for the portfolio profile image.
     *
     * Used when replacing or deleting the image.
     */
    @SerialName("portfolio_profile_image_public_id")
    val portfolioProfileImagePublicId: String? = null,

    /**
     * Portfolio cover/banner image.
     */
    @SerialName("cover_image_url")
    val coverImageUrl: String? = null,

    /**
     * Cloudinary public ID for the portfolio cover image.
     *
     * Used when replacing or deleting the image.
     */
    @SerialName("cover_image_public_id")
    val coverImagePublicId: String? = null,

    // =================================================
    // Portfolio Status
    // =================================================

    @SerialName("portfolio_level")
    val portfolioLevel: String,

    @SerialName("is_open_to_work")
    val isOpenToWork: Boolean = false,

    @SerialName("is_available_for_freelance")
    val isAvailableForFreelance: Boolean = false,

    // =================================================
    // Analytics
    // =================================================

    @SerialName("total_views")
    val totalViews: Int = 0,

    @SerialName("total_likes")
    val totalLikes: Int = 0,

    // =================================================
    // Portfolio Configuration
    // =================================================

    @SerialName("skills")
    val skills: List<String>? = emptyList(),

    @SerialName("enabled_sections")
    val enabledSections: List<String>? = emptyList(),

    @SerialName("section_order")
    val sectionOrder: List<String>? = emptyList(),

    // =================================================
    // Portfolio Completion
    // =================================================

    @SerialName("portfolio_score")
    val portfolioScore: Int = 0,

    @SerialName("is_public")
    val isPublic: Boolean = true,

    @SerialName("is_completed")
    val isCompleted: Boolean = false,

    // =================================================
    // Timestamps
    // =================================================

    @SerialName("created_at")
    val createdAt: String = "",

    @SerialName("updated_at")
    val updatedAt: String = ""
)