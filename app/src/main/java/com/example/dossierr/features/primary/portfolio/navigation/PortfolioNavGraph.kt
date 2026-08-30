package com.example.dossierr.features.primary.portfolio.navigation

import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

import com.example.dossierr.features.primary.portfolio.PortfolioScreen
import com.example.dossierr.features.primary.portfolio.PortfolioViewModel
import com.example.dossierr.features.primary.portfolio.create.CreatePortfolioScreen
import com.example.dossierr.features.primary.portfolio.edit.EditPortfolioScreen
import com.example.dossierr.features.primary.portfolio.sections.education.create.CreateEducationScreen
import com.example.dossierr.features.primary.portfolio.sections.work.create.CreateWorkScreen


fun NavGraphBuilder.portfolioNavGraph(
    navController: NavHostController
) {

    // =================================================
    // Portfolio Main
    // =================================================

    composable(
        route = PortfolioRoutes.MAIN
    ) {

        PortfolioScreen(

            // =================================================
            // Create Portfolio
            // =================================================

            onCreatePortfolioClick = {

                navController.navigate(
                    PortfolioRoutes.CREATE
                )
            },


            // =================================================
            // Add Work
            // =================================================

            onAddWorkClick = { portfolioId ->

                navController.navigate(

                    PortfolioRoutes.createWork(
                        portfolioId = portfolioId
                    )
                )
            },


            // =================================================
            // Update Work / Project
            // =================================================

            onUpdateWorkClick = { workItem ->

                navController.navigate(

                    PortfolioRoutes.editWork(

                        portfolioId =
                            workItem.portfolioId,

                        workItemId =
                            workItem.id
                    )
                )
            },


            // =================================================
            // Add Education
            // =================================================

            onAddEducationClick = { portfolioId ->

                navController.navigate(

                    PortfolioRoutes.createEducation(
                        portfolioId = portfolioId
                    )
                )
            },


            // =================================================
            // Document Preview
            // =================================================

            onDocumentClick = { documentId ->

                navController.navigate(

                    PortfolioRoutes.documentPreview(
                        documentId = documentId
                    )
                )
            },


            // =================================================
            // Update Education
            // =================================================

            onUpdateEducationClick = { education ->

                navController.navigate(

                    PortfolioRoutes.editEducation(

                        portfolioId =
                            education.portfolioId,

                        educationId =
                            education.id
                    )
                )
            },


            // =================================================
            // Delete Education
            // =================================================

            onDeleteEducationClick = { education ->

                /*
                 * Education deletion is handled
                 * through the existing global delete
                 * confirmation flow.
                 *
                 * No navigation is required here.
                 */
            }
        )
    }


    // =================================================
    // Create Portfolio
    // =================================================

    composable(
        route = PortfolioRoutes.CREATE
    ) {

        CreatePortfolioScreen(

            onBackClick = {

                navController.popBackStack()
            },

            onPortfolioCreated = { portfolio ->

                navController.navigate(

                    PortfolioRoutes.edit(
                        portfolioId =
                            portfolio.id
                    )
                )
            }
        )
    }


    // =================================================
    // Edit Portfolio
    // =================================================

    composable(

        route =
            PortfolioRoutes.EDIT,

        arguments =
            listOf(

                navArgument(
                    "portfolioId"
                ) {

                    type =
                        NavType.StringType
                }
            )

    ) { backStackEntry ->

        // ---------------------------------------------
        // Portfolio ID
        // ---------------------------------------------

        val portfolioId =

            backStackEntry
                .arguments
                ?.getString(
                    "portfolioId"
                )
                .orEmpty()


        // ---------------------------------------------
        // Edit Portfolio Screen
        // ---------------------------------------------

        EditPortfolioScreen(

            portfolioId =
                portfolioId,

            onBackClick = {

                navController.popBackStack()
            },

            onPortfolioUpdated = {

                navController.popBackStack()
            }
        )
    }



    // =================================================
// Create Work
// =================================================

    composable(

        route =
            PortfolioRoutes.CREATE_WORK,

        arguments =
            listOf(

                navArgument(
                    "portfolioId"
                ) {

                    type =
                        NavType.StringType
                }
            )

    ) { backStackEntry ->


        // ---------------------------------------------
        // Portfolio ID
        // ---------------------------------------------

        val portfolioId =

            backStackEntry
                .arguments
                ?.getString(
                    "portfolioId"
                )
                .orEmpty()


        // ---------------------------------------------
        // Existing Portfolio ViewModel
        //
        // IMPORTANT:
        // We get the ViewModel belonging to the
        // Portfolio MAIN destination.
        //
        // We do NOT create a new PortfolioViewModel.
        // ---------------------------------------------

        val portfolioBackStackEntry = remember(
            backStackEntry
        ) {
            navController.getBackStackEntry(
                route = PortfolioRoutes.MAIN
            )

        }


        val portfolioViewModel:
                PortfolioViewModel =

            hiltViewModel(
                portfolioBackStackEntry
            )


        // ---------------------------------------------
        // Create Work Screen
        // ---------------------------------------------

        CreateWorkScreen(

            portfolioId =
                portfolioId,

            // CREATE MODE
            workItem =
                null,

            workItemId =
                null,


            // -----------------------------------------
            // Back
            // -----------------------------------------

            onBackClick = {

                navController.popBackStack()
            },


            // -----------------------------------------
            // Work Saved
            // -----------------------------------------

            onWorkSaved = {

                // Refresh ONLY the work/project list.
                portfolioViewModel.refreshWork(
                    portfolioId =
                        portfolioId
                )

                // Return to Portfolio.
                navController.popBackStack()
            }
        )
    }


    // =================================================
// Edit Work / Project
// =================================================

    composable(

        route =
            PortfolioRoutes.EDIT_WORK,

        arguments =
            listOf(

                // -----------------------------------------
                // Portfolio ID
                // -----------------------------------------

                navArgument(
                    "portfolioId"
                ) {

                    type =
                        NavType.StringType
                },


                // -----------------------------------------
                // Work Item ID
                // -----------------------------------------

                navArgument(
                    "workItemId"
                ) {

                    type =
                        NavType.StringType
                }
            )

    ) { backStackEntry ->


        // ---------------------------------------------
        // Portfolio ID
        // ---------------------------------------------

        val portfolioId =

            backStackEntry
                .arguments
                ?.getString(
                    "portfolioId"
                )
                .orEmpty()


        // ---------------------------------------------
        // Work Item ID
        // ---------------------------------------------

        val workItemId =

            backStackEntry
                .arguments
                ?.getString(
                    "workItemId"
                )
                .orEmpty()


        // ---------------------------------------------
        // Existing Portfolio ViewModel
        // ---------------------------------------------

        val portfolioBackStackEntry = remember {
            navController.getBackStackEntry(
                PortfolioRoutes.MAIN
            )
        }


        val portfolioViewModel:
                PortfolioViewModel =

            hiltViewModel(
                portfolioBackStackEntry
            )


        // ---------------------------------------------
        // Create Work Screen
        //
        // SAME SCREEN
        //
        // workItemId != null
        // = EDIT MODE
        // ---------------------------------------------

        CreateWorkScreen(

            portfolioId =
                portfolioId,

            // WorkItem itself is loaded by
            // CreateWorkViewModel using workItemId.
            workItem =
                null,

            workItemId =
                workItemId,


            // -----------------------------------------
            // Back
            // -----------------------------------------

            onBackClick = {

                navController.popBackStack()
            },


            // -----------------------------------------
            // Work Updated
            // -----------------------------------------

            onWorkSaved = {

                // Refresh ONLY projects.
                portfolioViewModel.refreshWork(
                    portfolioId =
                        portfolioId
                )

                // Return to Portfolio.
                navController.popBackStack()
            }
        )
    }

    // =================================================
    // Create Education
    // =================================================

    composable(

        route =
            PortfolioRoutes.CREATE_EDUCATION,

        arguments =
            listOf(

                navArgument(
                    "portfolioId"
                ) {

                    type =
                        NavType.StringType
                }
            )

    ) { backStackEntry ->


        // ---------------------------------------------
        // Portfolio ID
        // ---------------------------------------------

        val portfolioId =

            backStackEntry
                .arguments
                ?.getString(
                    "portfolioId"
                )
                .orEmpty()


        // ---------------------------------------------
        // SAME CREATE EDUCATION SCREEN
        //
        // CREATE MODE
        //
        // educationId = null
        // ---------------------------------------------

        CreateEducationScreen(

            portfolioId =
                portfolioId,

            educationId =
                null,

            onBackClick = {

                navController.popBackStack()
            },

            onEducationCreated = {

                navController.popBackStack()
            }
        )
    }


    // =================================================
    // Edit Education
    // =================================================

    composable(

        route =
            PortfolioRoutes.EDIT_EDUCATION,

        arguments =
            listOf(

                // -----------------------------------------
                // Portfolio ID
                // -----------------------------------------

                navArgument(
                    "portfolioId"
                ) {

                    type =
                        NavType.StringType
                },


                // -----------------------------------------
                // Education ID
                // -----------------------------------------

                navArgument(
                    "educationId"
                ) {

                    type =
                        NavType.StringType
                }
            )

    ) { backStackEntry ->


        // ---------------------------------------------
        // Portfolio ID
        // ---------------------------------------------

        val portfolioId =

            backStackEntry
                .arguments
                ?.getString(
                    "portfolioId"
                )
                .orEmpty()


        // ---------------------------------------------
        // Education ID
        // ---------------------------------------------

        val educationId =

            backStackEntry
                .arguments
                ?.getString(
                    "educationId"
                )
                .orEmpty()


        // ---------------------------------------------
        // SAME CREATE EDUCATION SCREEN
        //
        // EDIT MODE
        //
        // educationId contains the existing
        // Education record ID.
        // ---------------------------------------------

        CreateEducationScreen(

            portfolioId =
                portfolioId,

            educationId =
                educationId,

            onBackClick = {

                navController.popBackStack()
            },

            onEducationCreated = {

                navController.popBackStack()
            }
        )
    }


    // =================================================
    // Document Preview
    // =================================================

    /*
     * Keep your existing Document Preview
     * destination here when the preview screen
     * is connected.
     *
     * Example:
     *
     * composable(
     *
     *     route =
     *         PortfolioRoutes.DOCUMENT_PREVIEW,
     *
     *     arguments =
     *         listOf(
     *
     *             navArgument(
     *                 "documentId"
     *             ) {
     *
     *                 type =
     *                     NavType.StringType
     *             }
     *         )
     *
     * ) { backStackEntry ->
     *
     *     val documentId =
     *         backStackEntry
     *             .arguments
     *             ?.getString(
     *                 "documentId"
     *             )
     *             .orEmpty()
     *
     *     // DocumentPreviewScreen(
     *     //     documentId = documentId
     *     // )
     * }
     */
}