package com.example.dossierr.features.support.auth.verifyemail

data class VerifyEmailUiState(

    val email: String = "",

    val isLoading: Boolean = false,

    val isVerified: Boolean = false,

    val successMessage: String? = null,

    val errorMessage: String? = null

)