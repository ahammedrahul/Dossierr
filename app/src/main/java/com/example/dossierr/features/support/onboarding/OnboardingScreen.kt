package com.example.dossierr.features.support.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dossierr.app.navigation.LocalAppSnackbarHostState
import com.example.dossierr.features.support.onboarding.steps.basicinfo.BasicInfoStepScreen

@Composable
fun OnboardingScreen(
    onProfileCreated: () -> Unit = {},
    onBack: () -> Unit = {},
    viewModel: OnboardingViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = LocalAppSnackbarHostState.current

    // Color Palette
    val pureWhite = MaterialTheme.colorScheme.background
    val darkText = MaterialTheme.colorScheme.onBackground
    val mutedText = MaterialTheme.colorScheme.onSurfaceVariant
    val primaryAqua = MaterialTheme.colorScheme.primary
    val lightBorder = MaterialTheme.colorScheme.outline

    // Show success in the shared card-style message host before navigating away.
    LaunchedEffect(uiState.isProfileCreated) {
        if (uiState.isProfileCreated) {
            snackbarHostState.showSnackbar("Profile completed successfully")
            onProfileCreated()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Intercept Back Navigation
    BackHandler {
        if (uiState.currentStep > OnboardingUiState.BASIC_INFO_STEP) {
            viewModel.previousStep()
        } else {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pureWhite)
            .statusBarsPadding()
    ) {

        // =================================================
        // Header Section (Progress & Steps Indicator)
        // =================================================
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Build your profile",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = darkText
                )

                Text(
                    text = "Step ${uiState.currentStep + 1} of ${OnboardingUiState.TOTAL_STEPS}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = primaryAqua
                )
            }

            LinearProgressIndicator(
                progress = { uiState.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = primaryAqua,
                trackColor = lightBorder
            )
        }

        // =================================================
        // Step Content Switcher
        // =================================================
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            AnimatedContent(
                targetState = uiState.currentStep,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "OnboardingStepTransition"
            ) { step ->
                when (step) {
                    OnboardingUiState.BASIC_INFO_STEP -> {
                        BasicInfoStepScreen(
                            username = uiState.username,
                            headline = uiState.headline,
                            bio = uiState.bio,
                            location = uiState.location,
                            selectedCategory = uiState.selectedCategory,
                            profession = uiState.profession,
                            availableProfessions = uiState.availableProfessions,
                            usernameError = uiState.usernameError,
                            usernameAvailability = uiState.usernameAvailability,
                            headlineError = uiState.headlineError,
                            categoryError = uiState.categoryError,
                            professionError = uiState.professionError,
                            onUsernameChange = viewModel::onUsernameChange,
                            onHeadlineChange = viewModel::onHeadlineChange,
                            onBioChange = viewModel::onBioChange,
                            onLocationChange = viewModel::onLocationChange,
                            onCategoryChange = viewModel::onCategoryChange,
                            onProfessionChange = viewModel::onProfessionChange,
                            onNext = viewModel::nextStep,
                            onBack = {
                                if (uiState.currentStep > OnboardingUiState.BASIC_INFO_STEP) {
                                    viewModel.previousStep()
                                } else {
                                    onBack()
                                }
                            }
                        )
                    }

                    else -> {
                        BasicInfoStepScreen(
                            username = uiState.username,
                            headline = uiState.headline,
                            bio = uiState.bio,
                            location = uiState.location,
                            selectedCategory = uiState.selectedCategory,
                            profession = uiState.profession,
                            availableProfessions = uiState.availableProfessions,
                            usernameError = uiState.usernameError,
                            usernameAvailability = uiState.usernameAvailability,
                            headlineError = uiState.headlineError,
                            categoryError = uiState.categoryError,
                            professionError = uiState.professionError,
                            onUsernameChange = viewModel::onUsernameChange,
                            onHeadlineChange = viewModel::onHeadlineChange,
                            onBioChange = viewModel::onBioChange,
                            onLocationChange = viewModel::onLocationChange,
                            onCategoryChange = viewModel::onCategoryChange,
                            onProfessionChange = viewModel::onProfessionChange,
                            onNext = viewModel::nextStep,
                            onBack = onBack
                        )
                    }
                }
            }
        }

    }
}