package com.example.dossierr.features.splash

import com.example.dossierr.app.navigation.Destination

data class SplashUiState(

    val isLoading: Boolean = true,

    val destination: Destination? = null,

    val error: String? = null

)