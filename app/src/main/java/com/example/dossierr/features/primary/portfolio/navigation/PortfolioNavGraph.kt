package com.example.dossierr.features.primary.portfolio.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.dossierr.features.primary.portfolio.PortfolioScreen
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
                        portfolioId = education.portfolioId,
                        educationId = education.id
                    )
                )
            },

            // =================================================
            // Delete Education
            // =================================================

            onDeleteEducationClick = { education ->

                // Delete will be connected next.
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
                        portfolioId = portfolio.id
                    )
                )
            }
        )
    }


    // =================================================
    // Edit Portfolio
    // =================================================

    composable(
        route = PortfolioRoutes.EDIT,

        arguments = listOf(

            navArgument(
                "portfolioId"
            ) {

                type = NavType.StringType
            }
        )
    ) { backStackEntry ->

        val portfolioId =
            backStackEntry
                .arguments
                ?.getString(
                    "portfolioId"
                )
                .orEmpty()

        EditPortfolioScreen(

            portfolioId = portfolioId,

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
        route = PortfolioRoutes.CREATE_WORK,

        arguments = listOf(

            navArgument(
                "portfolioId"
            ) {

                type = NavType.StringType
            }
        )
    ) { backStackEntry ->

        val portfolioId =
            backStackEntry
                .arguments
                ?.getString(
                    "portfolioId"
                )
                .orEmpty()

        CreateWorkScreen(

            portfolioId = portfolioId,

            onBackClick = {

                navController.popBackStack()
            },

            onWorkCreated = {

                navController.popBackStack()
            }
        )
    }


    // =================================================
    // Create Education
    // =================================================

    composable(
        route = PortfolioRoutes.CREATE_EDUCATION,

        arguments = listOf(

            navArgument(
                "portfolioId"
            ) {

                type = NavType.StringType
            }
        )
    ) { backStackEntry ->

        val portfolioId =
            backStackEntry
                .arguments
                ?.getString(
                    "portfolioId"
                )
                .orEmpty()

        CreateEducationScreen(

            portfolioId = portfolioId,

            // Create mode
            educationId = null,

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
        route = PortfolioRoutes.EDIT_EDUCATION,

        arguments = listOf(

            navArgument(
                "portfolioId"
            ) {

                type = NavType.StringType
            },

            navArgument(
                "educationId"
            ) {

                type = NavType.StringType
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
        // SAME Create Education Screen
        //
        // educationId != null
        // = UPDATE MODE
        // ---------------------------------------------

        CreateEducationScreen(

            portfolioId = portfolioId,

            educationId = educationId,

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

    // Keep your existing Document Preview destination
    // here when the preview screen is connected.
}