package com.example.dossierr.features.primary.profile.details

data class ProfileDetailsUiState(
    val isLoading: Boolean = false,
    val fullName: String = "",
    val email: String = "",
    val createdAt: String? = null,
    val errorMessage: String? = null
)