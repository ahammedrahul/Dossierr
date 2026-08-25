package com.example.dossierr.domain.model

/**
 * Represents the different sections that can appear
 * inside a user's professional portfolio.
 *
 * Dossierr supports multiple professions, so portfolio
 * sections must be flexible instead of being designed
 * only for software developers.
 *
 * Examples:
 *
 * Software Engineer:
 * Projects, Skills, Experience, Certifications
 *
 * Teacher:
 * Teaching Work, Experience, Education, Achievements
 *
 * Researcher:
 * Research, Publications, Education, Conferences
 *
 * Designer:
 * Case Studies, Gallery, Skills, Client Work
 */
enum class PortfolioSectionType(
    val displayName: String
) {

    // =========================
    // Core Sections
    // =========================

    ABOUT(
        displayName = "About"
    ),

    WORK(
        displayName = "Work"
    ),

    PROJECTS(
        displayName = "Projects"
    ),

    SKILLS(
        displayName = "Skills"
    ),

    EXPERIENCE(
        displayName = "Experience"
    ),

    EDUCATION(
        displayName = "Education"
    ),

    // =========================
    // Professional Credentials
    // =========================

    CERTIFICATIONS(
        displayName = "Certifications"
    ),

    LICENSES(
        displayName = "Licenses"
    ),

    ACHIEVEMENTS(
        displayName = "Achievements"
    ),

    AWARDS(
        displayName = "Awards"
    ),

    // =========================
    // Research & Academic
    // =========================

    RESEARCH(
        displayName = "Research"
    ),

    PUBLICATIONS(
        displayName = "Publications"
    ),

    CONFERENCES(
        displayName = "Conferences"
    ),

    // =========================
    // Education & Teaching
    // =========================

    TEACHING_WORK(
        displayName = "Teaching Work"
    ),

    COURSES(
        displayName = "Courses"
    ),

    EDUCATIONAL_RESOURCES(
        displayName = "Educational Resources"
    ),

    // =========================
    // Creative & Design
    // =========================

    CASE_STUDIES(
        displayName = "Case Studies"
    ),

    GALLERY(
        displayName = "Gallery"
    ),

    CREATIVE_WORK(
        displayName = "Creative Work"
    ),

    CLIENT_WORK(
        displayName = "Client Work"
    ),

    // =========================
    // Healthcare
    // =========================

    CLINICAL_EXPERIENCE(
        displayName = "Clinical Experience"
    ),

    MEDICAL_RESEARCH(
        displayName = "Medical Research"
    ),

    SPECIALIZATIONS(
        displayName = "Specializations"
    ),

    // =========================
    // Business
    // =========================

    BUSINESS_CASES(
        displayName = "Business Cases"
    ),

    CAMPAIGNS(
        displayName = "Campaigns"
    ),

    PRODUCTS(
        displayName = "Products"
    ),

    // =========================
    // Professional Information
    // =========================

    SERVICES(
        displayName = "Services"
    ),

    LANGUAGES(
        displayName = "Languages"
    ),

    VOLUNTEERING(
        displayName = "Volunteering"
    ),

    // =========================
    // External Platforms
    // =========================

    INTEGRATIONS(
        displayName = "Connected Platforms"
    ),

    // =========================
    // Custom
    // =========================

    CUSTOM(
        displayName = "Custom Section"
    );

    companion object {

        /**
         * Safely converts a stored database value
         * back into a PortfolioSectionType.
         */
        fun fromValue(
            value: String?
        ): PortfolioSectionType {

            if (value.isNullOrBlank()) {
                return CUSTOM
            }

            return entries.firstOrNull { section ->

                section.name.equals(
                    value,
                    ignoreCase = true
                ) ||
                        section.displayName.equals(
                            value,
                            ignoreCase = true
                        )

            } ?: CUSTOM
        }
    }
}