package com.example.dossierr.features.splash.intro

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class IntroViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(
        IntroUiState(
            pages = introPages
        )
    )

    val uiState: StateFlow<IntroUiState> =
        _uiState.asStateFlow()

    fun onPageChanged(page: Int) {

        _uiState.update {

            it.copy(
                currentPage = page,
                isLastPage = page == introPages.lastIndex
            )

        }

    }

    companion object {

        val introPages = listOf(

            IntroPageData(

                id = 0,

                title = "Build Your Professional Identity",

                description =
                    "Create a portfolio that grows with your career and showcases your journey.",

                image = android.R.drawable.ic_menu_myplaces

            ),

            IntroPageData(

                id = 1,

                title = "Showcase Your Best Work",

                description =
                    "Projects, certifications, skills, achievements and experiences—all in one place.",

                image = android.R.drawable.ic_menu_gallery

            ),

            IntroPageData(

                id = 2,

                title = "Connect With Professionals",

                description =
                    "Discover developers, designers, creators and companies from around the world.",

                image = android.R.drawable.ic_menu_share

            ),

            IntroPageData(

                id = 3,

                title = "Grow Faster With AI",

                description =
                    "Generate resumes, improve your portfolio and receive AI-powered suggestions.",

                image = android.R.drawable.ic_menu_manage

            )

        )

    }

}