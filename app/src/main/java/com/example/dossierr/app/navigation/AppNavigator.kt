package com.example.dossierr.app.navigation

import androidx.navigation.NavController
import androidx.navigation.NavOptionsBuilder
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class AppNavigator {

    private var navController: NavController? = null

    fun bind(navController: NavController) {
        this.navController = navController
    }

    fun unbind() {
        navController = null
    }

    /**
     * Navigate to destination.
     */
    fun navigate(
        destination: Destination,
        builder: NavOptionsBuilder.() -> Unit = {}
    ) {
        navController?.navigate(destination.route, builder)
    }

    /**
     * Navigate without creating duplicate destinations.
     */
    fun navigateSingleTop(
        destination: Destination
    ) {
        navController?.navigate(destination.route) {
            launchSingleTop = true
        }
    }

    /**
     * Clears back stack and opens destination.
     */
    fun navigateAndClear(
        destination: Destination
    ) {
        navController?.navigate(destination.route) {

            popUpTo(0) {
                inclusive = true
            }

            launchSingleTop = true
        }
    }

    /**
     * Pop current screen.
     */
    fun popBackStack() {
        navController?.popBackStack()
    }

    /**
     * Navigate up.
     */
    fun navigateUp() {
        navController?.navigateUp()
    }

    /**
     * Current route.
     */
    fun currentRoute(): String? {
        return navController?.currentDestination?.route
    }

}