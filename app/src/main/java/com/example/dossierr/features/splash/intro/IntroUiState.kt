package com.example.dossierr.features.splash.intro

data class IntroUiState(

    val currentPage: Int = 0,

    val isLastPage: Boolean = false,

    val pages: List<IntroPageData> = emptyList()

)