package com.example.dossierr.domain.model

/**
 * Represents the broad professional category of a Dossierr user.
 *
 * Category should remain broad.
 * Specific roles such as Software Engineer, Doctor,
 * Teacher, UI Designer, etc. will be handled separately
 * through Profession/Specialization.
 */
enum class Category(
    val displayName: String
) {

    ENGINEERING(
        displayName = "Engineering"
    ),

    HEALTHCARE(
        displayName = "Healthcare"
    ),

    EDUCATION(
        displayName = "Education"
    ),

    DESIGN(
        displayName = "Design"
    ),

    BUSINESS(
        displayName = "Business"
    ),

    FINANCE(
        displayName = "Finance"
    ),

    LAW(
        displayName = "Law"
    ),

    RESEARCH(
        displayName = "Research"
    ),

    MEDIA(
        displayName = "Media & Creative"
    ),

    TECHNOLOGY(
        displayName = "Technology"
    ),

    SCIENCE(
        displayName = "Science"
    ),

    ARCHITECTURE(
        displayName = "Architecture"
    ),

    GOVERNMENT(
        displayName = "Government & Public Service"
    ),

    SPORTS(
        displayName = "Sports & Fitness"
    ),

    HOSPITALITY(
        displayName = "Hospitality & Tourism"
    ),

    OTHER(
        displayName = "Other"
    );

    companion object {

        /**
         * Safely converts a stored database value
         * back into a Category.
         *
         * Supports both:
         * ENGINEERING
         * Engineering
         */
        fun fromValue(
            value: String?
        ): Category {

            if (value.isNullOrBlank()) {
                return OTHER
            }

            return entries.firstOrNull { category ->

                category.name.equals(
                    value,
                    ignoreCase = true
                ) ||
                        category.displayName.equals(
                            value,
                            ignoreCase = true
                        )

            } ?: OTHER
        }
    }
}