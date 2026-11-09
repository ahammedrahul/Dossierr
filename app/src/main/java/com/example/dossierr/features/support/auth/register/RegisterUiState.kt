package com.example.dossierr.features.support.auth.register

data class RegisterUiState(

    val fullName: String = "",

    val email: String = "",

    val password: String = "",

    val confirmPassword: String = "",

    val isPasswordVisible: Boolean = false,

    val isConfirmPasswordVisible: Boolean = false,

    val isLoading: Boolean = false,

    val fullNameError: String? = null,

    val emailError: String? = null,

    val passwordError: String? = null,

    val confirmPasswordError: String? = null,

    val successMessage: String? = null,

    val errorMessage: String? = null,

    val isRegistrationSuccessful: Boolean = false
)