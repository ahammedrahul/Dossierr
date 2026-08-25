package com.example.dossierr.domain.model

/**
 * Represents portfolio recommendations and preferences
 * for a specific profession.
 *
 * This model does NOT store the user's actual portfolio data.
 * It defines what Dossierr should recommend to the user
 * based on their profession.
 */
data class CategoryPreference(

    /**
     * Broad professional category.
     */
    val category: Category,

    /**
     * Specific profession inside the category.
     */
    val profession: Profession,

    /**
     * Work item types recommended for this profession.
     *
     * The first item should normally be the most
     * important/recommended work type.
     */
    val recommendedWorkItemTypes: List<WorkItemType> = emptyList(),

    /**
     * Default work item type selected when the user
     * creates their first portfolio work item.
     */
    val defaultWorkItemType: WorkItemType = WorkItemType.PROJECT,

    /**
     * Recommended portfolio sections for this profession.
     */
    val recommendedSections: List<PortfolioSectionType> = emptyList(),

    /**
     * Suggested skills for the profession.
     *
     * These are recommendations only.
     * Users can still add their own skills.
     */
    val suggestedSkills: List<String> = emptyList(),

    /**
     * Whether professional experience should
     * be recommended for this profession.
     */
    val recommendExperience: Boolean = true,

    /**
     * Whether education should be prominently
     * displayed in the portfolio.
     */
    val recommendEducation: Boolean = true,

    /**
     * Whether certifications should be recommended.
     */
    val recommendCertifications: Boolean = true,

    /**
     * Whether external professional platforms
     * should be recommended for integration.
     */
    val recommendIntegrations: Boolean = false
) {

    /**
     * Checks whether a particular work item type
     * is recommended for this profession.
     */
    fun isWorkItemTypeRecommended(
        workItemType: WorkItemType
    ): Boolean {
        return workItemType in recommendedWorkItemTypes
    }

    /**
     * Checks whether a portfolio section
     * is recommended for this profession.
     */
    fun isSectionRecommended(
        sectionType: PortfolioSectionType
    ): Boolean {
        return sectionType in recommendedSections
    }

    /**
     * Returns the primary recommended work type.
     *
     * Falls back to defaultWorkItemType when
     * no recommended work types are available.
     */
    fun getPrimaryWorkItemType(): WorkItemType {
        return recommendedWorkItemTypes.firstOrNull()
            ?: defaultWorkItemType
    }
}