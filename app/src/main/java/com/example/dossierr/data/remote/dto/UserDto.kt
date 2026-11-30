package com.example.dossierr.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(

    // =================================================
    // Identity
    // =================================================

    @SerialName("id")
    val id: String,

    @SerialName("email")
    val email: String,

    // Nullable because Supabase may return null
    // until the user creates a username.
    @SerialName("username")
    val username: String? = null,

    @SerialName("full_name")
    val fullName: String = "",

    @SerialName("avatar_url")
    val avatarUrl: String? = null,

    // =================================================
    // Profile Information
    // =================================================

    @SerialName("headline")
    val headline: String = "",

    @SerialName("bio")
    val bio: String? = null,

    @SerialName("location")
    val location: String? = null,

    // =================================================
    // Professional Information
    // =================================================

    /**
     * Stored using the Profession enum name.
     *
     * Examples:
     *
     * ANDROID_DEVELOPER
     * SOFTWARE_ENGINEER
     * COMPUTER_SCIENCE_ENGINEER
     */
    @SerialName("profession")
    val profession: String? = null,

    /**
     * General profile skills selected during onboarding.
     */
    @SerialName("skills")
    val skills: List<String>? = emptyList(),

    /**
     * General experience level.
     *
     * Examples:
     *
     * Student
     * Beginner
     * Intermediate
     * Experienced
     * Expert
     */
    @SerialName("experience_level")
    val experienceLevel: String = "",

    // =================================================
    // Account Information
    // =================================================

    @SerialName("is_email_verified")
    val isEmailVerified: Boolean = false,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null
)