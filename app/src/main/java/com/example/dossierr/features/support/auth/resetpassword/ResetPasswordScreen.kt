package com.example.dossierr.features.support.auth.resetpassword

data class ResetPasswordUiState(

    val password: String = "",

    val confirmPassword: String = "",

    val isPasswordVisible: Boolean = false,

    val isConfirmPasswordVisible: Boolean = false,

    val isLoading: Boolean = false,

    val passwordError: String? = null,

    val confirmPasswordError: String? = null,

    val successMessage: String? = null,

    val errorMessage: String? = null

)