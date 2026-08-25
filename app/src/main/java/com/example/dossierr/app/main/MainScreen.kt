package com.example.dossierr.app.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.dossierr.app.navigation.MainNavGraph
import com.example.dossierr.app.navigation.Routes
import com.example.dossierr.core.ui.components.AppBottomBar
import com.example.dossierr.core.ui.components.AppTopBar
import com.example.dossierr.features.primary.profile.components.LogoutConfirmationDialog
import com.example.dossierr.features.primary.profile.components.ProfileMenuSheet
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import com.example.dossierr.features.support.auth.logout.LogoutViewModel
@Composable
fun MainScreen(
    onSearchClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onProfileDetailsClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {

    // =================================================
    // Main Navigation Controller
    // =================================================

    val mainNavController = rememberNavController()

    val logoutViewModel: LogoutViewModel = hiltViewModel()

    val logoutUiState by logoutViewModel
        .uiState
        .collectAsStateWithLifecycle()

    // =================================================
    // UI States
    // =================================================

    var showProfileMenu by remember {
        mutableStateOf(false)
    }

    var showLogoutDialog by remember {
        mutableStateOf(false)
    }


    // =================================================
    // Current Destination
    // =================================================

    val navBackStackEntry by
    mainNavController.currentBackStackEntryAsState()

    val currentRoute =
        navBackStackEntry?.destination?.route

    val isProfileScreen =
        currentRoute == Routes.PROFILE

    // =================================================
    // Scaffold
    // =================================================

    Scaffold(

        containerColor = Color.White,

        topBar = {

            AppTopBar(

                showProfileMenu = isProfileScreen,

                onSearchClick = onSearchClick,

                onNotificationsClick = onNotificationsClick,

                onProfileMenuClick = {

                    if (isProfileScreen) {
                        showProfileMenu = true
                    }
                }
            )
        },

        bottomBar = {

            AppBottomBar(

                currentRoute = currentRoute,

                onNavigate = { route ->

                    showProfileMenu = false
                    showLogoutDialog = false

                    mainNavController.navigate(route) {

                        launchSingleTop = true

                        restoreState = true

                        popUpTo(
                            mainNavController.graph
                                .findStartDestination()
                                .id
                        ) {
                            saveState = true
                        }
                    }
                }
            )
        }

    ) { innerPadding ->

        MainNavGraph(

            navController = mainNavController,

            modifier = Modifier.padding(innerPadding)
        )
    }

    // =================================================
    // Profile Menu
    // =================================================

    if (showProfileMenu && isProfileScreen) {

        ProfileMenuSheet(

            onDismiss = {

                showProfileMenu = false
            },

            onProfileDetailsClick = {

                showProfileMenu = false

                onProfileDetailsClick()
            },

            onLogoutClick = {

                showProfileMenu = false

                showLogoutDialog = true
            }
        )
    }

    // =================================================
    // Logout Confirmation Dialog
    // =================================================

    if (showLogoutDialog) {

        LogoutConfirmationDialog(

            isLoading = logoutUiState.isLoading,

            onDismiss = {

                if (!logoutUiState.isLoading) {
                    showLogoutDialog = false
                }
            },

            onLogout = {
                logoutViewModel.logout()
            }


        )
    }


    // =================================================
// Logout Success
// =================================================

    LaunchedEffect(logoutUiState.isSuccess) {

        if (logoutUiState.isSuccess) {

            // Show success message for half a second
            delay(50)

            // Close dialog
            showLogoutDialog = false

            // Reset state
            logoutViewModel.clearSuccess()

            // Navigate to Login
            onLogoutClick()
        }
    }

// =================================================
// Logout Error
// =================================================

    LaunchedEffect(logoutUiState.errorMessage) {

        logoutUiState.errorMessage?.let {

            showLogoutDialog = false

            logoutViewModel.clearError()

            // Snackbar will be added later
        }
    }
}