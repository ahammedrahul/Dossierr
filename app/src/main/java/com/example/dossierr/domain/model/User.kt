package com.example.dossierr.domain.model

data class User(

    // =================================================
    // Identity
    // =================================================

    val id: String,

    val email: String,

    val username: String = "",

    val fullName: String = "",

    val avatarUrl: String? = null,

    // =================================================
    // Profile Information
    // =================================================

    val headline: String = "",

    val bio: String? = null,

    val location: String = "",

    // =================================================
    // Professional Information
    // =================================================

    /**
     * User's primary profession.
     *
     * This determines profession-based portfolio
     * recommendations and templates.
     */
    val profession: Profession? = null,

    /**
     * User's general professional skills.
     *
     * These belong to the profile and can also
     * help recommend portfolio content.
     */
    val skills: List<String> = emptyList(),

    /**
     * General experience level selected
     * during onboarding.
     */
    val experienceLevel: String = "",

    // =================================================
    // Account Information
    // =================================================

    val isEmailVerified: Boolean = false,

    val createdAt: String? = null,

    val updatedAt: String? = null
)