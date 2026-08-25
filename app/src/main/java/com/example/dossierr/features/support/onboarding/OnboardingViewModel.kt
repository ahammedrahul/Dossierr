package com.example.dossierr.features.support.onboarding

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.repository.AuthRepository
import com.example.dossierr.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    companion object {
        private const val TAG = "ONBOARDING_DEBUG"
    }

    private val _uiState =
        MutableStateFlow(OnboardingUiState())

    val uiState: StateFlow<OnboardingUiState> =
        _uiState.asStateFlow()

    // =================================================
    // Profile Photo
    // =================================================

    fun onProfilePhotoChange(
        uri: String?
    ) {
        _uiState.update { currentState ->
            currentState.copy(
                profilePhotoUri = uri,
                errorMessage = null
            )
        }
    }

    // =================================================
    // Basic Information
    // =================================================

    fun onHeadlineChange(
        value: String
    ) {
        _uiState.update { currentState ->
            currentState.copy(
                headline = value,
                headlineError = null,
                errorMessage = null
            )
        }
    }

    fun onBioChange(
        value: String
    ) {
        _uiState.update { currentState ->
            currentState.copy(
                bio = value,
                errorMessage = null
            )
        }
    }

    fun onLocationChange(
        value: String
    ) {
        _uiState.update { currentState ->
            currentState.copy(
                location = value,
                errorMessage = null
            )
        }
    }

    // =================================================
    // Professional Category
    // =================================================

    fun onCategoryChange(
        category: Category
    ) {
        _uiState.update { currentState ->
            currentState.copy(
                selectedCategory = category,

                // Clear profession whenever
                // the category changes.
                profession = null,

                categoryError = null,
                professionError = null,
                errorMessage = null
            )
        }
    }

    // =================================================
    // Profession
    // =================================================

    fun onProfessionChange(
        profession: Profession
    ) {

        val selectedCategory =
            _uiState.value.selectedCategory

        // Prevent selecting a profession
        // belonging to another category.
        if (
            selectedCategory == null ||
            profession.category != selectedCategory
        ) {

            Log.e(
                TAG,
                "Invalid profession/category combination."
            )

            return
        }

        _uiState.update { currentState ->
            currentState.copy(
                profession = profession,
                professionError = null,
                errorMessage = null
            )
        }
    }

    // =================================================
    // Skills
    // =================================================

    fun addSkill(
        skill: String
    ) {

        val cleanSkill =
            skill.trim()

        if (cleanSkill.isBlank()) {
            return
        }

        val alreadyExists =
            _uiState.value.skills.any { existingSkill ->

                existingSkill.equals(
                    cleanSkill,
                    ignoreCase = true
                )
            }

        if (alreadyExists) {
            return
        }

        _uiState.update { currentState ->
            currentState.copy(
                skills =
                    currentState.skills +
                            cleanSkill,
                skillsError = null,
                errorMessage = null
            )
        }
    }

    fun removeSkill(
        skill: String
    ) {

        _uiState.update { currentState ->
            currentState.copy(
                skills =
                    currentState.skills.filterNot { existingSkill ->

                        existingSkill.equals(
                            skill,
                            ignoreCase = true
                        )
                    },
                errorMessage = null
            )
        }
    }

    // =================================================
    // Experience
    // =================================================

    fun onExperienceLevelChange(
        value: String
    ) {

        _uiState.update { currentState ->
            currentState.copy(
                experienceLevel = value,
                experienceLevelError = null,
                errorMessage = null
            )
        }
    }

    // =================================================
    // Step Navigation
    // =================================================

    fun nextStep() {

        Log.d(
            TAG,
            "nextStep() called. Current step: ${_uiState.value.currentStep}"
        )

        if (!validateCurrentStep()) {

            Log.e(
                TAG,
                "Current step validation failed."
            )

            return
        }

        val currentStep =
            _uiState.value.currentStep

        if (
            currentStep <
            OnboardingUiState.EXPERIENCE_STEP
        ) {

            _uiState.update { currentState ->
                currentState.copy(
                    currentStep =
                        currentStep + 1,
                    errorMessage = null
                )
            }

        } else {

            Log.d(
                TAG,
                "Final step reached. Calling completeProfile()."
            )

            completeProfile()
        }
    }

    fun previousStep() {

        val currentStep =
            _uiState.value.currentStep

        if (
            currentStep >
            OnboardingUiState.PROFILE_PHOTO_STEP
        ) {

            _uiState.update { currentState ->
                currentState.copy(
                    currentStep =
                        currentStep - 1,
                    errorMessage = null
                )
            }
        }
    }

    // =================================================
    // Validation
    // =================================================

    private fun validateCurrentStep(): Boolean {

        return when (
            _uiState.value.currentStep
        ) {

            OnboardingUiState.PROFILE_PHOTO_STEP ->
                true

            OnboardingUiState.BASIC_INFO_STEP ->
                validateBasicInfo()

            OnboardingUiState.SKILLS_STEP ->
                validateSkills()

            OnboardingUiState.EXPERIENCE_STEP ->
                validateExperience()

            else ->
                false
        }
    }

    // =================================================
    // Basic Information Validation
    // =================================================

    private fun validateBasicInfo(): Boolean {

        val state =
            _uiState.value

        val headlineError =
            if (state.headline.trim().isBlank()) {

                "Add a professional headline"

            } else {

                null
            }

        val categoryError =
            if (state.selectedCategory == null) {

                "Select your professional field"

            } else {

                null
            }

        val professionError =
            if (state.profession == null) {

                "Select your profession"

            } else {

                null
            }

        _uiState.update { currentState ->
            currentState.copy(
                headlineError = headlineError,
                categoryError = categoryError,
                professionError = professionError
            )
        }

        return headlineError == null &&
                categoryError == null &&
                professionError == null
    }

    // =================================================
    // Skills Validation
    // =================================================

    private fun validateSkills(): Boolean {

        if (
            _uiState.value.skills.isEmpty()
        ) {

            _uiState.update { currentState ->
                currentState.copy(
                    skillsError =
                        "Add at least one skill"
                )
            }

            return false
        }

        return true
    }

    // =================================================
    // Experience Validation
    // =================================================

    private fun validateExperience(): Boolean {

        if (
            _uiState.value
                .experienceLevel
                .isBlank()
        ) {

            _uiState.update { currentState ->
                currentState.copy(
                    experienceLevelError =
                        "Select your experience level"
                )
            }

            return false
        }

        return true
    }

    // =================================================
    // Complete Profile
    // =================================================

    private fun completeProfile() {

        Log.d(
            TAG,
            "completeProfile() called."
        )

        val state =
            _uiState.value

        // =================================================
        // Check Profession
        // =================================================

        val selectedProfession =
            state.profession

        if (selectedProfession == null) {

            Log.e(
                TAG,
                "Cannot complete profile: profession is null."
            )

            _uiState.update { currentState ->
                currentState.copy(
                    errorMessage =
                        "Please select your profession."
                )
            }

            return
        }

        viewModelScope.launch {

            // =================================================
            // Start Loading
            // =================================================

            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    isProfileCreated = false,
                    errorMessage = null
                )
            }

            Log.d(
                TAG,
                "Profile creation started."
            )

            // =================================================
            // Get Authenticated User
            // =================================================

            val authenticatedUser =
                authRepository.getCurrentUser()

            if (authenticatedUser == null) {

                Log.e(
                    TAG,
                    "Authenticated user is null."
                )

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage =
                            "No authenticated user found. Please sign in again."
                    )
                }

                return@launch
            }

            Log.d(
                TAG,
                "Authenticated user found. ID: ${authenticatedUser.id}"
            )

            Log.d(
                TAG,
                "Authenticated user email: ${authenticatedUser.email}"
            )

            Log.d(
                TAG,
                "Authenticated user full name: '${authenticatedUser.fullName}'"
            )

            // =================================================
            // Check Registered Full Name
            // =================================================

            if (
                authenticatedUser.fullName
                    .isBlank()
            ) {

                Log.e(
                    TAG,
                    "Profile creation stopped because fullName is empty."
                )

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage =
                            "Your registered full name could not be found."
                    )
                }

                return@launch
            }

            // =================================================
            // Check Existing Profile
            // =================================================

            Log.d(
                TAG,
                "Checking whether profile already exists..."
            )

            val existingUserResult =
                userRepository.getUserById(
                    userId =
                        authenticatedUser.id
                )

            val existingUser =
                existingUserResult
                    .getOrElse { throwable ->

                        Log.e(
                            TAG,
                            "Failed to check existing profile.",
                            throwable
                        )

                        _uiState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                errorMessage =
                                    throwable.message
                                        ?: "Unable to check your profile."
                            )
                        }

                        return@launch
                    }

            Log.d(
                TAG,
                "Existing profile found: ${existingUser != null}"
            )

            // =================================================
            // Build User Profile
            // =================================================

            val userProfile =
                if (
                    existingUser != null
                ) {

                    Log.d(
                        TAG,
                        "Preparing existing profile for update."
                    )

                    existingUser.copy(

                        // Keep the existing registered name.
                        // If somehow empty, use Auth metadata.
                        fullName =
                            existingUser
                                .fullName
                                .ifBlank {
                                    authenticatedUser
                                        .fullName
                                },

                        headline =
                            state.headline
                                .trim(),

                        bio =
                            state.bio
                                .trim()
                                .takeIf {
                                    it.isNotBlank()
                                },

                        location =
                            state.location
                                .trim(),

                        profession =
                            selectedProfession,

                        skills =
                            state.skills,

                        experienceLevel =
                            state.experienceLevel
                                .trim()
                    )

                } else {

                    Log.d(
                        TAG,
                        "Preparing new profile for creation."
                    )

                    authenticatedUser.copy(

                        headline =
                            state.headline
                                .trim(),

                        bio =
                            state.bio
                                .trim()
                                .takeIf {
                                    it.isNotBlank()
                                },

                        location =
                            state.location
                                .trim(),

                        profession =
                            selectedProfession,

                        skills =
                            state.skills,

                        experienceLevel =
                            state.experienceLevel
                                .trim()
                    )
                }

            Log.d(
                TAG,
                "Profile data prepared."
            )

            Log.d(
                TAG,
                "Name: ${userProfile.fullName}"
            )

            Log.d(
                TAG,
                "Headline: ${userProfile.headline}"
            )

            Log.d(
                TAG,
                "Profession: ${userProfile.profession}"
            )

            Log.d(
                TAG,
                "Skills count: ${userProfile.skills.size}"
            )

            Log.d(
                TAG,
                "Experience: ${userProfile.experienceLevel}"
            )

            // =================================================
            // Create Or Update Profile
            // =================================================

            val saveResult =
                if (
                    existingUser == null
                ) {

                    Log.d(
                        TAG,
                        "Creating new profile in Supabase..."
                    )

                    userRepository.createUser(
                        user =
                            userProfile
                    )

                } else {

                    Log.d(
                        TAG,
                        "Updating existing profile in Supabase..."
                    )

                    userRepository.updateUser(
                        user =
                            userProfile
                    )
                }

            // =================================================
            // Handle Save Result
            // =================================================

            saveResult.fold(

                onSuccess = { savedUser ->

                    Log.d(
                        TAG,
                        "SUCCESS: Profile saved."
                    )

                    Log.d(
                        TAG,
                        "Saved user ID: ${savedUser.id}"
                    )

                    /*
                     * This is the state that triggers:
                     *
                     * OnboardingScreen
                     *      ↓
                     * LaunchedEffect
                     *      ↓
                     * onProfileCreated()
                     *      ↓
                     * NavGraph
                     *      ↓
                     * Routes.MAIN
                     */

                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            isProfileCreated = true,
                            errorMessage = null
                        )
                    }

                    Log.d(
                        TAG,
                        "isProfileCreated changed to TRUE."
                    )
                },

                onFailure = { throwable ->

                    Log.e(
                        TAG,
                        "PROFILE SAVE FAILED.",
                        throwable
                    )

                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            isProfileCreated = false,
                            errorMessage =
                                throwable.message
                                    ?: "Unable to save your profile."
                        )
                    }
                }
            )
        }
    }
}