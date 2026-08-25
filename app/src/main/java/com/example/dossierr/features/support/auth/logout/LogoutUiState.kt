package com.example.dossierr.features.support.auth.logout

data class LogoutUiState(

    // =================================================
    // Loading
    // =================================================

    /**
     * True while the logout request is being
     * processed by the server.
     */
    val isLoading: Boolean = false,

    // =================================================
    // Success
    // =================================================

    /**
     * True when logout has completed successfully.
     *
     * MainScreen observes this state and:
     * 1. Shows "Logout successful"
     * 2. Navigates to Login
     */
    val isSuccess: Boolean = false,

    // =================================================
    // Error
    // =================================================

    /**
     * Contains the server error message if
     * logout fails.
     */
    val errorMessage: String? = null
)