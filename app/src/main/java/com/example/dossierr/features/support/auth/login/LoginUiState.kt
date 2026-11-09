package com.example.dossierr.features.support.auth.login

/**
 * Determines where the user should go
 * after successful authentication.
 *
 * MAIN:
 * The user already has a profile
 * in the public.users table.
 *
 * ONBOARDING:
 * The user is authenticated but has
 * not created their profile yet.
 */
enum class LoginDestination {

    MAIN,

    ONBOARDING
}

data class LoginUiState(

    // =================================================
    // Login Form
    // =================================================

    val email: String = "",

    val password: String = "",

    // =================================================
    // UI State
    // =================================================

    val isPasswordVisible: Boolean = false,

    val isLoading: Boolean = false,

    // =================================================
    // Validation
    // =================================================

    val emailError: String? = null,

    val passwordError: String? = null,

    // =================================================
    // Error
    // =================================================

    val errorMessage: String? = null,

    val successMessage: String? = null,

    // =================================================
    // Navigation
    // =================================================

    /**
     * null:
     * Login has not completed yet.
     *
     * MAIN:
     * User already has a completed profile.
     *
     * ONBOARDING:
     * User does not have a profile yet.
     */
    val loginDestination: LoginDestination? = null
)