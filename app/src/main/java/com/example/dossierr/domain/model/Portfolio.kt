package com.example.dossierr.domain.model

import com.example.dossierr.domain.model.portfolio.PortfolioLevel

/**
 * Represents a user's complete professional portfolio.
 *
 * The portfolio is profession-aware and supports
 * different types of professionals through:
 *
 * - Category
 * - Profession
 * - Recommended portfolio sections
 * - Work items
 *
 * The actual recommendation logic remains inside
 * the template layer and should not be placed here.
 */
data class Portfolio(

    /**
     * Unique portfolio ID.
     */
    val id: String = "",

    /**
     * ID of the user who owns this portfolio.
     */
    val userId: String = "",

    /**
     * Broad professional category.
     */
    val category: Category = Category.OTHER,

    /**
     * Specific profession.
     */
    val profession: Profession = Profession.OTHER,

    /**
     * Professional headline shown at the
     * top of the portfolio.
     */
    val headline: String = "",

    /**
     * Optional organization associated
     * with this portfolio.
     */
    val organization: String? = null,

    /**
     * Portfolio-specific profile image.
     *
     * This is intentionally separate from
     * User.avatarUrl.
     */
    val portfolioProfileImageUrl: String? = null,

    /**
     * Cloudinary public ID for the portfolio profile image.
     *
     * Used when replacing or deleting the image.
     */
    val portfolioProfileImagePublicId: String? = null,

    /**
     * Portfolio cover/banner image.
     */
    val coverImageUrl: String? = null,

    /**
     * Cloudinary public ID for the portfolio cover image.
     *
     * Used when replacing or deleting the image.
     */
    val coverImagePublicId: String? = null,

    /**
     * Portfolio achievement/level.
     */
    val portfolioLevel: PortfolioLevel =
        PortfolioLevel.BRONZE,

    /**
     * Whether the portfolio owner is
     * open to work.
     */
    val isOpenToWork: Boolean = false,

    /**
     * Whether the portfolio owner is
     * available for freelance work.
     */
    val isAvailableForFreelance: Boolean = false,

    /**
     * Total number of portfolio views.
     */
    val totalViews: Int = 0,

    /**
     * Total number of likes received
     * by the portfolio.
     */
    val totalLikes: Int = 0,

    /**
     * Professional summary or introduction.
     */
    val about: String = "",

    /**
     * Actual professional work added
     * by the user.
     */
    val workItems: List<WorkItem> =
        emptyList(),

    /**
     * Skills selected or added by the user.
     */
    val skills: List<String> =
        emptyList(),

    /**
     * Sections currently enabled
     * in the portfolio.
     */
    val enabledSections:
    List<PortfolioSectionType> =
        emptyList(),

    /**
     * Custom order selected by the user
     * for displaying portfolio sections.
     */
    val sectionOrder:
    List<PortfolioSectionType> =
        emptyList(),

    /**
     * Portfolio completion score.
     *
     * Expected range:
     * 0 - 100
     */
    val portfolioScore: Int = 0,

    /**
     * Whether the portfolio is publicly visible.
     */
    val isPublic: Boolean = true,

    /**
     * Whether the portfolio setup
     * has been completed.
     */
    val isCompleted: Boolean = false,

    /**
     * Timestamp when the portfolio was created.
     */
    val createdAt: String = "",

    /**
     * Timestamp when the portfolio
     * was last updated.
     */
    val updatedAt: String = ""

) {

    // =================================================
    // Visible Work
    // =================================================

    /**
     * Returns only work items that should
     * currently be visible in the portfolio.
     *
     * Public work is shown first according
     * to the user's manual display order.
     *
     * Pinned work is placed before normal work.
     */
    fun getVisibleWorkItems(): List<WorkItem> {

        return workItems
            .filter { workItem ->

                workItem.isPublic
            }
            .sortedWith(

                compareByDescending<WorkItem> { workItem ->

                    workItem.isPinned

                }.thenBy { workItem ->

                    workItem.displayOrder
                }
            )
    }


    // =================================================
    // Work By Type
    // =================================================

    /**
     * Returns work items belonging to
     * a particular work type.
     */
    fun getWorkItemsByType(
        workItemType: WorkItemType
    ): List<WorkItem> {

        return getVisibleWorkItems()
            .filter { workItem ->

                workItem.workType ==
                        workItemType
            }
    }


    // =================================================
    // Section Enabled
    // =================================================

    /**
     * Checks whether a particular section
     * is enabled in the portfolio.
     */
    fun isSectionEnabled(
        sectionType: PortfolioSectionType
    ): Boolean {

        return sectionType in
                enabledSections
    }


    // =================================================
    // Ordered Sections
    // =================================================

    /**
     * Returns the sections in the order
     * they should appear in the UI.
     *
     * If the user has not customized the order,
     * enabledSections is used instead.
     */
    // =================================================
// Ordered Sections
// =================================================

    /**
     * Returns the sections in the order
     * they should appear in the UI.
     *
     * Default order:
     *
     * Education
     * Skills
     * Projects
     * Certificates
     * Achievements
     * Other
     *
     * If the user has explicitly customized
     * the section order, that custom order
     * is respected.
     */
    fun getOrderedSections():
            List<PortfolioSectionType> {

        // =================================================
        // User has NOT customized the order
        // =================================================

        if (sectionOrder.isEmpty()) {

            val defaultOrder = listOf(

                PortfolioSectionType.EDUCATION,

                PortfolioSectionType.SKILLS,

                PortfolioSectionType.PROJECTS,

                PortfolioSectionType.CERTIFICATIONS,

                PortfolioSectionType.ACHIEVEMENTS,


            )

            return defaultOrder.filter { section ->

                section in enabledSections
            } +
                    enabledSections.filter { section ->

                        section !in defaultOrder
                    }
        }


        // =================================================
        // User HAS customized the order
        // =================================================

        val orderedEnabledSections =
            sectionOrder.filter { section ->

                section in enabledSections
            }


        // =================================================
        // Sections not present in custom order
        // =================================================

        val remainingSections =
            enabledSections.filter { section ->

                section !in orderedEnabledSections
            }


        return orderedEnabledSections +
                remainingSections
    }


    // =================================================
    // Basic Information
    // =================================================

    /**
     * Returns true when the portfolio contains
     * the minimum basic information.
     */
    fun hasBasicInformation(): Boolean {

        return headline.isNotBlank() ||
                about.isNotBlank()
    }


    // =================================================
    // Normalized Score
    // =================================================

    /**
     * Returns the portfolio score safely
     * within the expected 0-100 range.
     */
    fun getNormalizedScore(): Int {

        return portfolioScore.coerceIn(
            minimumValue = 0,
            maximumValue = 100
        )
    }
}