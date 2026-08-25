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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dossierr.features.support.onboarding.steps.basicinfo.BasicInfoStepScreen
import com.example.dossierr.features.support.onboarding.steps.experience.ExperienceStepScreen
import com.example.dossierr.features.support.onboarding.steps.profilephoto.ProfilePhotoStepScreen
import com.example.dossierr.features.support.onboarding.steps.skills.SkillsStepScreen

@Composable
fun OnboardingScreen(
    onProfileCreated: () -> Unit = {},
    onBack: () -> Unit = {},
    viewModel: OnboardingViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Color Palette
    val pureWhite = Color(0xFFFFFFFF)
    val darkText = Color(0xFF101828)
    val mutedText = Color(0xFF667085)
    val primaryAqua = Color(0xFF006494)
    val lightBorder = Color(0xFFEAECF0)

    // Handle Profile Creation Completion
    LaunchedEffect(uiState.isProfileCreated) {
        if (uiState.isProfileCreated) {
            onProfileCreated()
        }
    }

    // Intercept Back Navigation
    BackHandler {
        if (uiState.currentStep > OnboardingUiState.PROFILE_PHOTO_STEP) {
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
                    text = "Create Profile",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = darkText
                )

                Text(
                    text = "Step ${uiState.currentStep} of ${OnboardingUiState.TOTAL_STEPS}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = primaryAqua
                )
            }

            LinearProgressIndicator(
                progress = { uiState.currentStep.toFloat() / OnboardingUiState.TOTAL_STEPS },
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
                    OnboardingUiState.PROFILE_PHOTO_STEP -> {
                        ProfilePhotoStepScreen(
                            profilePhotoUri = uiState.profilePhotoUri,
                            onProfilePhotoChange = viewModel::onProfilePhotoChange,
                            onNext = viewModel::nextStep
                        )
                    }

                    OnboardingUiState.BASIC_INFO_STEP -> {
                        BasicInfoStepScreen(
                            headline = uiState.headline,
                            bio = uiState.bio,
                            location = uiState.location,
                            selectedCategory = uiState.selectedCategory,
                            profession = uiState.profession,
                            availableProfessions = uiState.availableProfessions,
                            headlineError = uiState.headlineError,
                            categoryError = uiState.categoryError,
                            professionError = uiState.professionError,
                            onHeadlineChange = viewModel::onHeadlineChange,
                            onBioChange = viewModel::onBioChange,
                            onLocationChange = viewModel::onLocationChange,
                            onCategoryChange = viewModel::onCategoryChange,
                            onProfessionChange = viewModel::onProfessionChange,
                            onNext = viewModel::nextStep,
                            onBack = viewModel::previousStep
                        )
                    }

                    OnboardingUiState.SKILLS_STEP -> {
                        SkillsStepScreen(
                            skills = uiState.skills,
                            skillsError = uiState.skillsError,
                            onAddSkill = viewModel::addSkill,
                            onRemoveSkill = viewModel::removeSkill,
                            onNext = viewModel::nextStep,
                            onBack = viewModel::previousStep
                        )
                    }

                    OnboardingUiState.EXPERIENCE_STEP -> {
                        ExperienceStepScreen(
                            experienceLevel = uiState.experienceLevel,
                            experienceLevelError = uiState.experienceLevelError,
                            isLoading = uiState.isLoading,
                            onExperienceLevelChange = viewModel::onExperienceLevelChange,
                            onComplete = viewModel::nextStep,
                            onBack = viewModel::previousStep
                        )
                    }
                }
            }
        }

        // =================================================
        // Global Error Message Overlay
        // =================================================
        uiState.errorMessage?.let { errorMessage ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFEE4E2))
                    .padding(12.dp)
            ) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = Color(0xFFD92D20)
                )
            }
        }
    }
}