package com.example.dossierr.features.support.onboarding

import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.Profession

data class OnboardingUiState(

    // =================================================
    // Navigation
    // =================================================

    val currentStep: Int = 0,

    // =================================================
    // Profile Photo
    // =================================================

    val profilePhotoUri: String? = null,

    // =================================================
    // Basic Profile Information
    // =================================================

    val headline: String = "",

    val bio: String = "",

    val location: String = "",

    // =================================================
    // Professional Information
    // =================================================

    /**
     * Broad professional field selected first.
     *
     * Examples:
     * Engineering
     * Healthcare
     * Education
     */
    val selectedCategory: Category? = null,

    /**
     * Specific profession selected after choosing
     * a professional category.
     *
     * Example:
     *
     * Engineering
     *      -> Civil Engineer
     *      -> Mechanical Engineer
     *
     * Healthcare
     *      -> Doctor
     *      -> Nurse
     */
    val profession: Profession? = null,

    val skills: List<String> = emptyList(),

    val experienceLevel: String = "",

    // =================================================
    // Validation
    // =================================================

    val headlineError: String? = null,

    val categoryError: String? = null,

    val professionError: String? = null,

    val skillsError: String? = null,

    val experienceLevelError: String? = null,

    // =================================================
    // Profile Creation State
    // =================================================

    val isLoading: Boolean = false,

    val isProfileCreated: Boolean = false,

    val errorMessage: String? = null

) {

    companion object {

        const val PROFILE_PHOTO_STEP = 0

        const val BASIC_INFO_STEP = 1

        const val SKILLS_STEP = 2

        const val EXPERIENCE_STEP = 3

        const val TOTAL_STEPS = 4
    }

    // =================================================
    // Progress
    // =================================================

    val progress: Float
        get() =
            (currentStep + 1).toFloat() /
                    TOTAL_STEPS

    // =================================================
    // Available Professions
    // =================================================

    /**
     * Only returns professions belonging to the
     * currently selected category.
     *
     * Nothing is returned until a category is selected.
     */
    val availableProfessions: List<Profession>
        get() =
            selectedCategory
                ?.let { category ->
                    Profession.getByCategory(category)
                }
                .orEmpty()

    // =================================================
    // Display Values
    // =================================================

    val professionDisplayName: String
        get() =
            profession
                ?.displayName
                .orEmpty()

    val categoryDisplayName: String
        get() =
            selectedCategory
                ?.displayName
                .orEmpty()
}