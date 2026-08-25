package com.example.dossierr.domain.model

/**
 * Represents the user's specific profession.
 *
 * Category = Broad professional area
 * Profession = Specific professional role
 *
 * Example:
 *
 * Category.ENGINEERING
 *      -> COMPUTER_SCIENCE_ENGINEER
 *      -> CIVIL_ENGINEER
 *      -> MECHANICAL_ENGINEER
 *
 * The profession is used to recommend the correct
 * portfolio sections, work item types, and skills.
 */
enum class Profession(
    val displayName: String,
    val category: Category
) {

    // =========================
    // Technology
    // =========================

    SOFTWARE_ENGINEER(
        displayName = "Software Engineer",
        category = Category.TECHNOLOGY
    ),

    ANDROID_DEVELOPER(
        displayName = "Android Developer",
        category = Category.TECHNOLOGY
    ),

    IOS_DEVELOPER(
        displayName = "iOS Developer",
        category = Category.TECHNOLOGY
    ),

    WEB_DEVELOPER(
        displayName = "Web Developer",
        category = Category.TECHNOLOGY
    ),

    DATA_SCIENTIST(
        displayName = "Data Scientist",
        category = Category.TECHNOLOGY
    ),

    MACHINE_LEARNING_ENGINEER(
        displayName = "Machine Learning Engineer",
        category = Category.TECHNOLOGY
    ),

    CYBER_SECURITY_SPECIALIST(
        displayName = "Cyber Security Specialist",
        category = Category.TECHNOLOGY
    ),

    DEVOPS_ENGINEER(
        displayName = "DevOps Engineer",
        category = Category.TECHNOLOGY
    ),

    // =========================
    // Engineering
    // =========================

    COMPUTER_SCIENCE_ENGINEER(
        displayName = "Computer Science Engineer",
        category = Category.ENGINEERING
    ),

    CIVIL_ENGINEER(
        displayName = "Civil Engineer",
        category = Category.ENGINEERING
    ),

    MECHANICAL_ENGINEER(
        displayName = "Mechanical Engineer",
        category = Category.ENGINEERING
    ),

    ELECTRICAL_ENGINEER(
        displayName = "Electrical Engineer",
        category = Category.ENGINEERING
    ),

    ELECTRONICS_ENGINEER(
        displayName = "Electronics Engineer",
        category = Category.ENGINEERING
    ),

    CHEMICAL_ENGINEER(
        displayName = "Chemical Engineer",
        category = Category.ENGINEERING
    ),

    // =========================
    // Healthcare
    // =========================

    DOCTOR(
        displayName = "Doctor",
        category = Category.HEALTHCARE
    ),

    NURSE(
        displayName = "Nurse",
        category = Category.HEALTHCARE
    ),

    DENTIST(
        displayName = "Dentist",
        category = Category.HEALTHCARE
    ),

    PHARMACIST(
        displayName = "Pharmacist",
        category = Category.HEALTHCARE
    ),

    PHYSIOTHERAPIST(
        displayName = "Physiotherapist",
        category = Category.HEALTHCARE
    ),

    // =========================
    // Education
    // =========================

    TEACHER(
        displayName = "Teacher",
        category = Category.EDUCATION
    ),

    PROFESSOR(
        displayName = "Professor",
        category = Category.EDUCATION
    ),

    LECTURER(
        displayName = "Lecturer",
        category = Category.EDUCATION
    ),

    TUTOR(
        displayName = "Tutor",
        category = Category.EDUCATION
    ),

    // =========================
    // Design
    // =========================

    UI_UX_DESIGNER(
        displayName = "UI/UX Designer",
        category = Category.DESIGN
    ),

    GRAPHIC_DESIGNER(
        displayName = "Graphic Designer",
        category = Category.DESIGN
    ),

    PRODUCT_DESIGNER(
        displayName = "Product Designer",
        category = Category.DESIGN
    ),

    FASHION_DESIGNER(
        displayName = "Fashion Designer",
        category = Category.DESIGN
    ),

    // =========================
    // Business
    // =========================

    ENTREPRENEUR(
        displayName = "Entrepreneur",
        category = Category.BUSINESS
    ),

    BUSINESS_ANALYST(
        displayName = "Business Analyst",
        category = Category.BUSINESS
    ),

    PRODUCT_MANAGER(
        displayName = "Product Manager",
        category = Category.BUSINESS
    ),

    MARKETING_SPECIALIST(
        displayName = "Marketing Specialist",
        category = Category.BUSINESS
    ),

    // =========================
    // Finance
    // =========================

    ACCOUNTANT(
        displayName = "Accountant",
        category = Category.FINANCE
    ),

    FINANCIAL_ANALYST(
        displayName = "Financial Analyst",
        category = Category.FINANCE
    ),

    INVESTMENT_ANALYST(
        displayName = "Investment Analyst",
        category = Category.FINANCE
    ),

    // =========================
    // Law
    // =========================

    LAWYER(
        displayName = "Lawyer",
        category = Category.LAW
    ),

    LEGAL_ADVISOR(
        displayName = "Legal Advisor",
        category = Category.LAW
    ),

    // =========================
    // Research & Science
    // =========================

    RESEARCHER(
        displayName = "Researcher",
        category = Category.RESEARCH
    ),

    SCIENTIST(
        displayName = "Scientist",
        category = Category.SCIENCE
    ),

    // =========================
    // Architecture
    // =========================

    ARCHITECT(
        displayName = "Architect",
        category = Category.ARCHITECTURE
    ),

    INTERIOR_DESIGNER(
        displayName = "Interior Designer",
        category = Category.ARCHITECTURE
    ),

    // =========================
    // Media & Creative
    // =========================

    PHOTOGRAPHER(
        displayName = "Photographer",
        category = Category.MEDIA
    ),

    VIDEOGRAPHER(
        displayName = "Videographer",
        category = Category.MEDIA
    ),

    CONTENT_CREATOR(
        displayName = "Content Creator",
        category = Category.MEDIA
    ),

    JOURNALIST(
        displayName = "Journalist",
        category = Category.MEDIA
    ),

    WRITER(
        displayName = "Writer",
        category = Category.MEDIA
    ),

    // =========================
    // Sports
    // =========================

    ATHLETE(
        displayName = "Athlete",
        category = Category.SPORTS
    ),

    FITNESS_TRAINER(
        displayName = "Fitness Trainer",
        category = Category.SPORTS
    ),

    SPORTS_COACH(
        displayName = "Sports Coach",
        category = Category.SPORTS
    ),

    // =========================
    // Other
    // =========================

    OTHER(
        displayName = "Other",
        category = Category.OTHER
    );

    companion object {

        /**
         * Returns all professions belonging
         * to a specific broad category.
         *
         * Example:
         *
         * Profession.getByCategory(Category.ENGINEERING)
         */
        fun getByCategory(
            category: Category
        ): List<Profession> {

            return entries.filter { profession ->
                profession.category == category
            }
        }

        /**
         * Safely converts a stored database value
         * into a Profession.
         *
         * Supports both enum names:
         *
         * COMPUTER_SCIENCE_ENGINEER
         *
         * and display names:
         *
         * Computer Science Engineer
         */
        fun fromValue(
            value: String?
        ): Profession {

            if (value.isNullOrBlank()) {
                return OTHER
            }

            return entries.firstOrNull { profession ->

                profession.name.equals(
                    value,
                    ignoreCase = true
                ) ||
                        profession.displayName.equals(
                            value,
                            ignoreCase = true
                        )

            } ?: OTHER
        }
    }
}