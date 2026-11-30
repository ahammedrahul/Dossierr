package com.example.dossierr.features.primary.portfolio

import com.example.dossierr.domain.model.CategoryPreference
import com.example.dossierr.domain.model.Education
import com.example.dossierr.domain.model.Portfolio
import com.example.dossierr.domain.model.PortfolioSectionType
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.model.ProfileLinkStatus
import com.example.dossierr.domain.model.PublicUserSummary
import com.example.dossierr.domain.model.User
import com.example.dossierr.domain.model.WorkItem
import com.example.dossierr.domain.model.WorkItemType

/**
 * Represents the complete UI state of the Portfolio screen.
 *
 * It contains:
 *
 * - Current user's profile data
 * - User's actual portfolio data
 * - User's education data
 * - User's professional work/project data
 * - Current user's profession
 * - Profession-based recommendations
 * - Selected portfolio section
 * - Work item filtering
 * - Loading and saving states
 * - Error and success messages
 */
data class PortfolioUiState(

    // =================================================
    // Screen State
    // =================================================

    val isLoading: Boolean = true,

    val isRefreshing: Boolean = false,

    val isSaving: Boolean = false,

    val isCreatingPortfolio: Boolean = false,


    // =================================================
    // User Data
    // =================================================

    /**
     * Currently authenticated user's profile data.
     *
     * Used by the portfolio screen for information
     * that belongs to the user rather than the
     * portfolio itself.
     */
    val user: User? = null,


    // =================================================
    // Portfolio Data
    // =================================================

    /**
     * User's actual portfolio.
     */
    val portfolio: Portfolio? = null,


    // =================================================
    // Education Data
    // =================================================

    /**
     * Education entries belonging to the
     * current user's portfolio.
     *
     * Education is kept separately from Portfolio
     * because it has its own repository and
     * database records.
     */
    val educationItems: List<Education> =
        emptyList(),


    // =================================================
    // Work / Project Data
    // =================================================

    /**
     * Work and project entries belonging to the
     * current user's portfolio.
     *
     * Work is kept separately from Portfolio because
     * it has its own repository and database records.
     *
     * This is the UI source of truth for:
     *
     * - Projects
     * - Engineering work
     * - Software projects
     * - Other professional work
     */
    val workItems: List<WorkItem> =
        emptyList(),


    // =================================================
    // Current Profession
    // =================================================

    val currentProfession: Profession? = null,


    // =================================================
    // Profession Recommendation
    // =================================================

    val categoryPreference: CategoryPreference? = null,


    // =================================================
    // Selected Section
    // =================================================

    val selectedSection:
    PortfolioSectionType? = null,


    // =================================================
    // Work Item Filter
    // =================================================

    val selectedWorkItemType:
    WorkItemType? = null,


    // =================================================
    // Messages
    // =================================================

    val errorMessage: String? = null,

    val successMessage: String? = null,

    val linkedPeopleCount: Int = 0,

    val linkedPeopleAvatars: List<String> = emptyList(),

    val recentLinkedUsers: List<PublicUserSummary> = emptyList(),

    val isSendingLinkRequest: Boolean = false,

    val linkRequestSent: Boolean = false,

    val linkStatus: ProfileLinkStatus = ProfileLinkStatus.NOT_LINKED,

    val linkRequestMessage: String? = null,

    val isPortfolioLiked: Boolean = false

) {


    // =================================================
    // Portfolio Sections
    // =================================================

    /**
     * Returns the sections that should currently
     * be displayed in the portfolio.
     *
     * Priority:
     *
     * 1. User's actual customized enabled sections.
     * 2. Profession template recommendations.
     */
    val visibleSections:
            List<PortfolioSectionType>
        get() {

            val currentPortfolio =
                portfolio


            if (
                currentPortfolio != null &&
                currentPortfolio.enabledSections.isNotEmpty()
            ) {

                return currentPortfolio
                    .getOrderedSections()
            }


            return categoryPreference
                ?.recommendedSections
                .orEmpty()
        }


    // =================================================
    // Work Items
    // =================================================

    /**
     * Returns all visible work items belonging
     * to the current portfolio.
     *
     * Work items are taken from the UI state
     * because WorkRepository is responsible for
     * loading and managing them separately from
     * the Portfolio entity.
     */
    val visibleWorkItems:
            List<WorkItem>
        get() {

            return workItems
                .filter { workItem ->

                    workItem.isPublic
                }
                .sortedWith(

                    compareByDescending<WorkItem> {

                        it.isPinned

                    }.thenBy {

                        it.displayOrder
                    }
                )
        }


    /**
     * Returns work items filtered by the currently
     * selected work item type.
     *
     * When no work type is selected,
     * all visible work items are returned.
     */
    val filteredWorkItems:
            List<WorkItem>
        get() {

            val selectedType =
                selectedWorkItemType


            if (
                selectedType == null
            ) {

                return visibleWorkItems
            }


            return visibleWorkItems
                .filter { workItem ->

                    workItem.workType ==
                            selectedType
                }
        }


    // =================================================
    // Education
    // =================================================

    /**
     * Returns only education entries that should
     * currently be visible on the portfolio.
     */
    val visibleEducationItems:
            List<Education>
        get() {

            return educationItems
                .filter { education ->

                    education.isVisible
                }
                .sortedBy { education ->

                    education.displayOrder
                }
        }


    /**
     * Returns true when the portfolio has
     * no visible education entries.
     */
    val hasNoEducation: Boolean
        get() {

            return visibleEducationItems
                .isEmpty()
        }


    // =================================================
    // Recommended Work Types
    // =================================================

    /**
     * Returns work item types recommended for
     * the current user's profession.
     */
    val recommendedWorkItemTypes:
            List<WorkItemType>
        get() {

            return categoryPreference
                ?.recommendedWorkItemTypes
                .orEmpty()
        }


    // =================================================
    // Suggested Skills
    // =================================================

    /**
     * Returns skills suggested by the
     * profession template.
     *
     * These are recommendations only.
     */
    val suggestedSkills:
            List<String>
        get() {

            return categoryPreference
                ?.suggestedSkills
                .orEmpty()
        }


    // =================================================
    // Portfolio Status
    // =================================================

    /**
     * Returns true when the user has an
     * actual portfolio loaded.
     */
    val hasPortfolio: Boolean
        get() {

            return portfolio != null
        }


    /**
     * Returns true when the current portfolio
     * contains no visible work items.
     */
    val hasNoWorkItems: Boolean
        get() {

            return visibleWorkItems
                .isEmpty()
        }


    /**
     * Returns the normalized portfolio score.
     *
     * Returns 0 when no portfolio exists.
     */
    val portfolioScore: Int
        get() {

            return portfolio
                ?.getNormalizedScore()
                ?: 0
        }


    // =================================================
    // Profession Status
    // =================================================

    /**
     * Returns true when the current user's
     * profession has successfully been loaded.
     */
    val hasProfession: Boolean
        get() {

            return currentProfession != null
        }


    /**
     * Returns true when profession-based
     * recommendations are available.
     */
    val hasRecommendations: Boolean
        get() {

            return categoryPreference != null
        }
}