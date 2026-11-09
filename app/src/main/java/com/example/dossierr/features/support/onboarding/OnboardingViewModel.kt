package com.example.dossierr.features.support.onboarding

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.repository.AuthRepository
import com.example.dossierr.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    companion object {
        private const val TAG = "ONBOARDING_DEBUG"
        private const val USERNAME_ERROR =
            "Username must contain 3–20 characters and use only letters, numbers and underscores."
        private const val USERNAME_TAKEN_ERROR =
            "This username is already taken. Try another one."
        private const val USERNAME_NETWORK_ERROR =
            "Unable to check username availability. Please try again."
        private val USERNAME_PATTERN = Regex("^[a-z0-9_]{3,20}$")
    }

    private var usernameCheckJob: Job? = null
    private var usernameCheckGeneration = 0

    private val _uiState =
        MutableStateFlow(OnboardingUiState())

    val uiState: StateFlow<OnboardingUiState> =
        _uiState.asStateFlow()

    // =================================================
    // Username
    // =================================================

    fun onUsernameChange(value: String) {
        val username = value.lowercase(Locale.ROOT)
        val generation = ++usernameCheckGeneration
        usernameCheckJob?.cancel()

        val isValid = USERNAME_PATTERN.matches(username)
        _uiState.update { currentState ->
            currentState.copy(
                username = username,
                usernameAvailability = when {
                    username.isEmpty() -> UsernameAvailability.IDLE
                    !isValid -> UsernameAvailability.INVALID
                    else -> UsernameAvailability.CHECKING
                },
                usernameError = when {
                    username.isEmpty() -> null
                    !isValid -> USERNAME_ERROR
                    else -> null
                },
                errorMessage = null
            )
        }

        if (isValid) {
            usernameCheckJob = viewModelScope.launch {
                delay(500)
                checkUsernameAvailability(username, generation)
            }
        }
    }

    private suspend fun checkUsernameAvailability(
        username: String,
        generation: Int
    ): Boolean {
        val result = userRepository.isUsernameAvailable(username)
        if (generation != usernameCheckGeneration || _uiState.value.username != username) {
            return false
        }

        result.fold(
            onSuccess = { available ->
                _uiState.update { currentState ->
                    currentState.copy(
                        usernameAvailability = if (available) {
                            UsernameAvailability.AVAILABLE
                        } else {
                            UsernameAvailability.TAKEN
                        },
                        usernameError = if (available) null else USERNAME_TAKEN_ERROR
                    )
                }
            },
            onFailure = {
                _uiState.update { currentState ->
                    currentState.copy(
                        usernameAvailability = UsernameAvailability.NETWORK_ERROR,
                        usernameError = USERNAME_NETWORK_ERROR
                    )
                }
            }
        )
        return result.getOrDefault(false)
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
        Log.d(TAG, "nextStep() called. Current step: ${_uiState.value.currentStep}")

        if (_uiState.value.currentStep == OnboardingUiState.BASIC_INFO_STEP) {
            continueFromBasicInfo()
            return
        }

        if (!validateCurrentStep()) {
            Log.e(TAG, "Current step validation failed.")
            return
        }

        moveToNextStepOrComplete()
    }

    private fun continueFromBasicInfo() {
        val username = _uiState.value.username
        if (!USERNAME_PATTERN.matches(username)) {
            usernameCheckJob?.cancel()
            usernameCheckGeneration++
            _uiState.update { currentState ->
                currentState.copy(
                    usernameAvailability = UsernameAvailability.INVALID,
                    usernameError = USERNAME_ERROR
                )
            }
            return
        }

        if (_uiState.value.usernameAvailability == UsernameAvailability.AVAILABLE) {
            if (validateBasicInfo()) moveToNextStepOrComplete()
            return
        }

        usernameCheckJob?.cancel()
        val generation = ++usernameCheckGeneration
        _uiState.update { currentState ->
            currentState.copy(
                usernameAvailability = UsernameAvailability.CHECKING,
                usernameError = null
            )
        }
        usernameCheckJob = viewModelScope.launch {
            if (checkUsernameAvailability(username, generation) && validateBasicInfo()) {
                moveToNextStepOrComplete()
            }
        }
    }

    private fun moveToNextStepOrComplete() {
        Log.d(TAG, "Basic profile details validated. Creating profile.")
        completeProfile()
    }

    fun previousStep() {

        val currentStep =
            _uiState.value.currentStep

        if (
            currentStep >
            OnboardingUiState.BASIC_INFO_STEP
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

        val usernameError = if (USERNAME_PATTERN.matches(state.username)) {
            null
        } else {
            USERNAME_ERROR
        }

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
                usernameError = usernameError,
                headlineError = headlineError,
                categoryError = categoryError,
                professionError = professionError
            )
        }

        return usernameError == null &&
                headlineError == null &&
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
                                errorMessage = userFacingProfileError(throwable)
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
                        username = state.username.lowercase(Locale.ROOT),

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
                            state.skills.ifEmpty { existingUser.skills },

                        experienceLevel =
                            existingUser.experienceLevel.ifBlank {
                                state.experienceLevel.trim()
                            }
                    )

                } else {

                    Log.d(
                        TAG,
                        "Preparing new profile for creation."
                    )

                    authenticatedUser.copy(

                        username = state.username.lowercase(Locale.ROOT),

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
                            errorMessage = userFacingProfileError(throwable)
                        )
                    }
                }
            )
        }
    }

    private fun userFacingProfileError(throwable: Throwable): String {
        val message = throwable.message.orEmpty().lowercase()
        return when {
            ("username" in message || "users_username" in message) &&
                ("unique" in message || "duplicate" in message || "23505" in message) ->
                "That username is already in use. Try another one."
            "network" in message || "timeout" in message || "connect" in message ->
                "We couldn't reach the server. Check your connection and try again."
            else ->
                "We couldn't save your profile. Please try again."
        }
    }
}