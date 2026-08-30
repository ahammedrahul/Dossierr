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
 * Owner-only actions:
 *
 * - Update
 * - Delete
 *
 * are available only when isOwner == true.
 *
 * The actual visibility of the 3-dot menu
 * is handled by the individual card.
 *
 * Supabase RLS must still protect the
 * actual update/delete operations.
 */
@Composable
fun WorkCardRenderer(

    // =================================================
    // Work Item
    // =================================================

    workItem: WorkItem,


    // =================================================
    // Ownership
    // =================================================

    /**
     * True when the currently authenticated user
     * owns the portfolio containing this work item.
     *
     * Owner:
     *      -> 3-dot menu can be displayed
     *      -> Update available
     *      -> Delete available
     *
     * Visitor:
     *      -> 3-dot menu hidden
     *      -> Update unavailable
     *      -> Delete unavailable
     */
    isOwner: Boolean,


    // =================================================
    // Card Click
    // =================================================

    onWorkItemClick: (WorkItem) -> Unit,


    // =================================================
    // Like
    // =================================================

    onLikeClick: (WorkItem) -> Unit,


    // =================================================
    // Repository
    // =================================================

    onRepositoryClick: (WorkItem) -> Unit,


    // =================================================
    // External Link
    // =================================================

    onExternalLinkClick: (WorkItem) -> Unit,


    // =================================================
    // Update
    // =================================================

    onUpdateClick: (WorkItem) -> Unit,


    // =================================================
    // Delete
    // =================================================

    onDeleteClick: (WorkItem) -> Unit,


    // =================================================
    // Modifier
    // =================================================

    modifier: Modifier = Modifier

) {

    when (workItem.workType) {


        // =================================================
        // Software Project
        // =================================================

        WorkItemType.SOFTWARE_PROJECT -> {

            SoftwareProjectCard(

                workItem =
                    workItem,


                // -------------------------------------------------
                // Ownership
                // -------------------------------------------------

                isOwner =
                    isOwner,


                // -------------------------------------------------
                // Card Click
                // -------------------------------------------------

                onClick = {

                    onWorkItemClick(
                        workItem
                    )
                },


                // -------------------------------------------------
                // Like
                // -------------------------------------------------

                onLikeClick = {

                    onLikeClick(
                        workItem
                    )
                },


                // -------------------------------------------------
                // Repository
                // -------------------------------------------------

                onRepositoryClick = {

                    onRepositoryClick(
                        workItem
                    )
                },


                // -------------------------------------------------
                // External Link
                // -------------------------------------------------

                onExternalLinkClick = {

                    onExternalLinkClick(
                        workItem
                    )
                },


                // -------------------------------------------------
                // Update
                // -------------------------------------------------

                onUpdateClick = {

                    onUpdateClick(
                        workItem
                    )
                },


                // -------------------------------------------------
                // Delete
                // -------------------------------------------------

                onDeleteClick = {

                    onDeleteClick(
                        workItem
                    )
                },


                // -------------------------------------------------
                // Modifier
                // -------------------------------------------------

                modifier =
                    modifier
            )
        }


        // =================================================
        // Engineering Project
        // =================================================

        WorkItemType.ENGINEERING_PROJECT -> {

            EngineeringProjectCard(

                workItem =
                    workItem,


                // -------------------------------------------------
                // Ownership
                // -------------------------------------------------

                isOwner =
                    isOwner,


                // -------------------------------------------------
                // Card Click
                // -------------------------------------------------

                onClick = {

                    onWorkItemClick(
                        workItem
                    )
                },


                // -------------------------------------------------
                // Like
                // -------------------------------------------------

                onLikeClick = {

                    onLikeClick(
                        workItem
                    )
                },


                // -------------------------------------------------
                // Repository
                // -------------------------------------------------

                onRepositoryClick = {

                    onRepositoryClick(
                        workItem
                    )
                },


                // -------------------------------------------------
                // External Link
                // -------------------------------------------------

                onExternalLinkClick = {

                    onExternalLinkClick(
                        workItem
                    )
                },


                // -------------------------------------------------
                // Update
                // -------------------------------------------------

                onUpdateClick = {

                    onUpdateClick(
                        workItem
                    )
                },


                // -------------------------------------------------
                // Delete
                // -------------------------------------------------

                onDeleteClick = {

                    onDeleteClick(
                        workItem
                    )
                },


                // -------------------------------------------------
                // Modifier
                // -------------------------------------------------

                modifier =
                    modifier
            )
        }


        // =================================================
        // Default Work
        // =================================================

        else -> {

            DefaultWorkCard(

                workItem =
                    workItem,


                // -------------------------------------------------
                // Ownership
                // -------------------------------------------------

                isOwner =
                    isOwner,


                // -------------------------------------------------
                // Card Click
                // -------------------------------------------------

                onClick = {

                    onWorkItemClick(
                        workItem
                    )
                },


                // -------------------------------------------------
                // Like
                // -------------------------------------------------

                onLikeClick = {

                    onLikeClick(
                        workItem
                    )
                },


                // -------------------------------------------------
                // Update
                // -------------------------------------------------

                onUpdateClick = {

                    onUpdateClick(
                        workItem
                    )
                },


                // -------------------------------------------------
                // Delete
                // -------------------------------------------------

                onDeleteClick = {

                    onDeleteClick(
                        workItem
                    )
                },


                // -------------------------------------------------
                // Modifier
                // -------------------------------------------------

                modifier =
                    modifier
            )
        }
    }
}