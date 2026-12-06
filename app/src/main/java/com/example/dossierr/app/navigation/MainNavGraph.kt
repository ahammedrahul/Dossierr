package com.example.dossierr.app.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavDestination
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.NavDestination.Companion.hierarchy
import com.example.dossierr.features.primary.discover.DiscoverScreen
import com.example.dossierr.features.primary.home.HomeScreen
import com.example.dossierr.features.primary.messages.MessagesScreen
import com.example.dossierr.features.primary.portfolio.navigation.portfolioNavGraph
import com.example.dossierr.features.primary.profile.ProfileScreen
import com.example.dossierr.features.support.search.SearchScreen
import com.example.dossierr.features.support.search.PublicPortfolioScreen
import kotlin.math.abs


@Composable
fun MainNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Routes.HOME,
    onHomeScrollDirectionChange: (Boolean) -> Unit = {},
    onPortfolioScrollDirectionChange: (Boolean) -> Unit = {},
    onProfileAvatarSelected: (String) -> Unit = {},
    onProfileSettingsClick: () -> Unit = {}
) {

    // =========================================================
    // BOTTOM NAVIGATION ORDER
    // =========================================================

    val bottomNavRoutes = remember {

        listOf(
            Routes.HOME,
            Routes.PORTFOLIO,
            Routes.PROFILE
        )
    }


    // =========================================================
    // FIND CURRENT BOTTOM NAV INDEX
    // =========================================================

    fun getCurrentBottomIndex(): Int {

        val destination = navController.currentDestination
            ?: return -1

        return when {

            destination.hierarchy.any {
                it.route == Routes.HOME
            } -> {
                0
            }

            destination.hierarchy.any {
                it.route == Routes.PORTFOLIO
            } -> {
                1
            }

            destination.hierarchy.any {
                it.route == Routes.PROFILE
            } -> {
                2
            }

            else -> {
                -1
            }
        }
    }


    // =========================================================
    // NAVIGATE TO BOTTOM TAB
    // =========================================================

    fun navigateToBottomTab(index: Int) {

        if (index !in bottomNavRoutes.indices) {
            return
        }

        val route = bottomNavRoutes[index]

        navController.navigate(route) {

            /*
             * Keep the bottom navigation destinations
             * in the back stack.
             */
            popUpTo(navController.graph.startDestinationId) {

                saveState = true
            }

            /*
             * Don't create duplicate destinations.
             */
            launchSingleTop = true

            /*
             * Restore the previous state of the screen.
             */
            restoreState = true
        }
    }


    // =========================================================
    // SWIPE NAVIGATION
    // =========================================================

    val swipeModifier = Modifier
        .fillMaxSize()
        .pointerInput(Unit) {

            var totalDrag = 0f

            detectHorizontalDragGestures(

                onHorizontalDrag = { _, dragAmount ->

                    totalDrag += dragAmount
                },

                onDragEnd = {

                    val swipeThreshold = 80f

                    // Small movement = ignore
                    if (abs(totalDrag) < swipeThreshold) {

                        totalDrag = 0f
                        return@detectHorizontalDragGestures
                    }

                    val currentIndex =
                        getCurrentBottomIndex()

                    if (currentIndex == -1) {

                        totalDrag = 0f
                        return@detectHorizontalDragGestures
                    }


                    // =================================================
                    // SWIPE LEFT
                    // =================================================

                    if (totalDrag < 0) {

                        val nextIndex =
                            currentIndex + 1

                        if (nextIndex < bottomNavRoutes.size) {

                            navigateToBottomTab(
                                nextIndex
                            )
                        }
                    }


                    // =================================================
                    // SWIPE RIGHT
                    // =================================================

                    else {

                        val previousIndex =
                            currentIndex - 1

                        if (previousIndex >= 0) {

                            navigateToBottomTab(
                                previousIndex
                            )
                        }
                    }

                    totalDrag = 0f
                },

                onDragCancel = {

                    totalDrag = 0f
                }
            )
        }


    // =========================================================
    // NAV HOST
    // =========================================================

    Box(
        modifier = modifier
    ) {

        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = swipeModifier,


            // =================================================
            // ENTER
            // =================================================

            enterTransition = {

                val fromIndex =
                    getRouteIndex(
                        initialState.destination,
                        bottomNavRoutes
                    )

                val toIndex =
                    getRouteIndex(
                        targetState.destination,
                        bottomNavRoutes
                    )

                if (toIndex > fromIndex) {

                    slideIntoContainer(
                        towards =
                            AnimatedContentTransitionScope
                                .SlideDirection
                                .Left
                    ) + fadeIn()

                } else {

                    slideIntoContainer(
                        towards =
                            AnimatedContentTransitionScope
                                .SlideDirection
                                .Right
                    ) + fadeIn()
                }
            },


            // =================================================
            // EXIT
            // =================================================

            exitTransition = {

                val fromIndex =
                    getRouteIndex(
                        initialState.destination,
                        bottomNavRoutes
                    )

                val toIndex =
                    getRouteIndex(
                        targetState.destination,
                        bottomNavRoutes
                    )

                if (toIndex > fromIndex) {

                    slideOutOfContainer(
                        towards =
                            AnimatedContentTransitionScope
                                .SlideDirection
                                .Left
                    ) + fadeOut()

                } else {

                    slideOutOfContainer(
                        towards =
                            AnimatedContentTransitionScope
                                .SlideDirection
                                .Right
                    ) + fadeOut()
                }
            },


            // =================================================
            // POP ENTER
            // =================================================

            popEnterTransition = {

                slideIntoContainer(
                    towards =
                        AnimatedContentTransitionScope
                            .SlideDirection
                            .Right
                ) + fadeIn()
            },


            // =================================================
            // POP EXIT
            // =================================================

            popExitTransition = {

                slideOutOfContainer(
                    towards =
                        AnimatedContentTransitionScope
                            .SlideDirection
                            .Right
                ) + fadeOut()
            }

        ) {

            // =================================================
            // HOME
            // =================================================

            composable(
                route = Routes.HOME
            ) {

                HomeScreen(onScrollDirectionChange = onHomeScrollDirectionChange)
            }


            // =================================================
            // DISCOVER
            // =================================================

            composable(route = Routes.MESSAGES) {
                MessagesScreen(onBack = { navController.popBackStack() })
            }

            composable(
                route = Routes.DISCOVER
            ) {

                DiscoverScreen()
            }


            // =================================================
            // PORTFOLIO
            // =================================================

            portfolioNavGraph(
                navController = navController,
                onScrollDirectionChange = onPortfolioScrollDirectionChange,
                onUserSelected = { userId ->
                    navController.navigate(Routes.publicPortfolio(userId))
                }
            )


            composable(route = Routes.SEARCH) {
                SearchScreen(
                    onBack = { navController.popBackStack() },
                    onUserSelected = { userId -> navController.navigate(Routes.publicPortfolio(userId)) }
                )
            }

            composable(
                route = Routes.PUBLIC_PORTFOLIO,
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { entry ->
                PublicPortfolioScreen(
                    userId = entry.arguments?.getString("userId").orEmpty(),
                    onBack = { navController.popBackStack() }
                )
            }

            // =================================================
          // PROFILE
            // =================================================

            composable(
                route = Routes.PROFILE
            ) {

                ProfileScreen(
                    onSettingsClick = onProfileSettingsClick,
                    onProfileAvatarSelected = onProfileAvatarSelected
                )
            }
        }
    }
}


// =============================================================
// FIND BOTTOM NAV INDEX
// =============================================================

private fun getRouteIndex(
    destination: NavDestination,
    routes: List<String>
): Int {

    return routes.indexOfFirst { route ->
        destination.hierarchy.any { it.route == route }
    }
}