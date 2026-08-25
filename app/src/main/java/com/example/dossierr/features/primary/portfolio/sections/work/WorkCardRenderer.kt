package com.example.dossierr.features.primary.portfolio.sections.work

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.dossierr.domain.model.WorkItem
import com.example.dossierr.domain.model.WorkItemType
import com.example.dossierr.features.primary.portfolio.sections.work.cards.DefaultWorkCard
import com.example.dossierr.features.primary.portfolio.sections.work.cards.EngineeringProjectCard
import com.example.dossierr.features.primary.portfolio.sections.work.cards.SoftwareProjectCard

/**
 * Selects the correct card design based on
 * the type of professional work.
 *
 * WorkItemType controls the presentation.
 *
 * Current specialized cards:
 *
 * SOFTWARE_PROJECT
 *      -> SoftwareProjectCard
 *
 * ENGINEERING_PROJECT
 *      -> EngineeringProjectCard
 *
 * Everything else
 *      -> DefaultWorkCard
 *
 * More specialized cards can be added later
 * without changing WorkSection or PortfolioScreen.
 */
@Composable
fun WorkCardRenderer(
    workItem: WorkItem,
    onWorkItemClick: (WorkItem) -> Unit,
    onLikeClick: (WorkItem) -> Unit,
    onRepositoryClick: (WorkItem) -> Unit,
    onExternalLinkClick: (WorkItem) -> Unit,
    modifier: Modifier = Modifier
) {

    when (workItem.workType) {

        // =============================================
        // Software Project
        // =============================================

        WorkItemType.SOFTWARE_PROJECT -> {

            SoftwareProjectCard(
                workItem = workItem,

                onClick = {
                    onWorkItemClick(workItem)
                },

                onLikeClick = {
                    onLikeClick(workItem)
                },

                onRepositoryClick = {
                    onRepositoryClick(workItem)
                },

                onExternalLinkClick = {
                    onExternalLinkClick(workItem)
                },

                modifier = modifier
            )
        }

        // =============================================
        // Engineering Project
        // =============================================

        WorkItemType.ENGINEERING_PROJECT -> {

            EngineeringProjectCard(
                workItem = workItem,

                onClick = {
                    onWorkItemClick(workItem)
                },

                onLikeClick = {
                    onLikeClick(workItem)
                },

                onRepositoryClick = {
                    onRepositoryClick(workItem)
                },

                onExternalLinkClick = {
                    onExternalLinkClick(workItem)
                },

                modifier = modifier
            )
        }

        // =============================================
        // Default
        // =============================================

        else -> {

            DefaultWorkCard(
                workItem = workItem,

                onClick = {
                    onWorkItemClick(workItem)
                },

                onLikeClick = {
                    onLikeClick(workItem)
                },

                modifier = modifier
            )
        }
    }
}