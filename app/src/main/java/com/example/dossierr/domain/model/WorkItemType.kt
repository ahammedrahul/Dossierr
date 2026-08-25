package com.example.dossierr.domain.model

/**
 * Represents the type of professional work
 * that can be displayed inside a user's portfolio.
 *
 * We use WorkItemType instead of forcing every
 * profession to use "Project".
 *
 * Examples:
 *
 * Software Engineer -> Project
 * Designer          -> Case Study
 * Researcher        -> Research
 * Teacher           -> Teaching Material
 * Photographer      -> Gallery
 * Writer            -> Article
 */
enum class WorkItemType(
    val displayName: String
) {

    // =========================
    // General
    // =========================

    PROJECT(
        displayName = "Project"
    ),

    CASE_STUDY(
        displayName = "Case Study"
    ),

    PROFESSIONAL_WORK(
        displayName = "Professional Work"
    ),

    // =========================
    // Technology & Engineering
    // =========================

    SOFTWARE_PROJECT(
        displayName = "Software Project"
    ),

    ENGINEERING_PROJECT(
        displayName = "Engineering Project"
    ),

    TECHNICAL_PROJECT(
        displayName = "Technical Project"
    ),

    DESIGN_PROJECT(
        displayName = "Design Project"
    ),

    // =========================
    // Education
    // =========================

    TEACHING_MATERIAL(
        displayName = "Teaching Material"
    ),

    LESSON_PLAN(
        displayName = "Lesson Plan"
    ),

    COURSE(
        displayName = "Course"
    ),

    EDUCATIONAL_RESOURCE(
        displayName = "Educational Resource"
    ),

    // =========================
    // Research & Science
    // =========================

    RESEARCH(
        displayName = "Research"
    ),

    PUBLICATION(
        displayName = "Publication"
    ),

    RESEARCH_PAPER(
        displayName = "Research Paper"
    ),

    EXPERIMENT(
        displayName = "Experiment"
    ),

    // =========================
    // Healthcare
    // =========================

    MEDICAL_RESEARCH(
        displayName = "Medical Research"
    ),

    CLINICAL_WORK(
        displayName = "Clinical Work"
    ),

    HEALTHCARE_PROJECT(
        displayName = "Healthcare Project"
    ),

    // =========================
    // Design & Creative
    // =========================

    DESIGN(
        displayName = "Design"
    ),

    CREATIVE_WORK(
        displayName = "Creative Work"
    ),

    GALLERY(
        displayName = "Gallery"
    ),

    PHOTOGRAPHY(
        displayName = "Photography"
    ),

    VIDEO_PROJECT(
        displayName = "Video Project"
    ),

    // =========================
    // Writing & Media
    // =========================

    ARTICLE(
        displayName = "Article"
    ),

    BLOG(
        displayName = "Blog"
    ),

    STORY(
        displayName = "Story"
    ),

    JOURNALISM_WORK(
        displayName = "Journalism Work"
    ),

    // =========================
    // Business
    // =========================

    BUSINESS_CASE(
        displayName = "Business Case"
    ),

    CAMPAIGN(
        displayName = "Campaign"
    ),

    PRODUCT(
        displayName = "Product"
    ),

    // =========================
    // Law
    // =========================

    LEGAL_RESEARCH(
        displayName = "Legal Research"
    ),

    LEGAL_PUBLICATION(
        displayName = "Legal Publication"
    ),

    // =========================
    // Architecture
    // =========================

    ARCHITECTURAL_PROJECT(
        displayName = "Architectural Project"
    ),

    INTERIOR_PROJECT(
        displayName = "Interior Project"
    ),

    // =========================
    // Sports
    // =========================

    TRAINING_PROGRAM(
        displayName = "Training Program"
    ),

    COACHING_PROGRAM(
        displayName = "Coaching Program"
    ),

    SPORTS_ACHIEVEMENT(
        displayName = "Sports Achievement"
    ),

    // =========================
    // Custom
    // =========================

    CUSTOM(
        displayName = "Custom Work"
    );

    companion object {

        /**
         * Safely converts a database value
         * into a WorkItemType.
         */
        fun fromValue(
            value: String?
        ): WorkItemType {

            if (value.isNullOrBlank()) {
                return CUSTOM
            }

            return entries.firstOrNull { type ->

                type.name.equals(
                    value,
                    ignoreCase = true
                ) ||
                        type.displayName.equals(
                            value,
                            ignoreCase = true
                        )

            } ?: CUSTOM
        }
    }
}