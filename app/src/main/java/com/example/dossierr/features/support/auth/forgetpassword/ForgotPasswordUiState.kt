package com.example.dossierr.features.support.auth.forgotpassword

data class ForgotPasswordUiState(

    val email: String = "",

    val isLoading: Boolean = false,

    val emailSent: Boolean = false,

    val emailError: String? = null,

    val errorMessage: String? = null

)