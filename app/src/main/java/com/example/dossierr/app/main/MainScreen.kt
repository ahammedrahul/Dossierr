package com.example.dossierr.app.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.dossierr.app.navigation.MainNavGraph
import com.example.dossierr.app.navigation.Routes
import com.example.dossierr.features.primary.portfolio.navigation.PortfolioRoutes
import com.example.dossierr.core.ui.components.AppBottomBar
import com.example.dossierr.core.ui.components.AppTopBar
import com.example.dossierr.features.primary.profile.components.LogoutConfirmationDialog
import com.example.dossierr.features.primary.profile.components.ProfileMenuSheet
import com.example.dossierr.features.primary.profile.ProfileAvatarViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dossierr.features.support.auth.logout.LogoutViewModel
@Composable
fun MainScreen(
    onSearchClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onProfileDetailsClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    isDarkTheme: Boolean = false,
    onThemeChange: (Boolean) -> Unit = {},
    startDestination: String = Routes.HOME
) {

    // =================================================
    // Main Navigation Controller
    // =================================================

    val mainNavController = rememberNavController()
    val context = LocalContext.current

    val logoutViewModel: LogoutViewModel = hiltViewModel()
    val profileAvatarViewModel: ProfileAvatarViewModel = hiltViewModel()
    val profileAvatarUrl by profileAvatarViewModel.avatarUrl.collectAsStateWithLifecycle()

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
    var barsVisible by remember { mutableStateOf(true) }


    // =================================================
    // Current Destination
    // =================================================

    val navBackStackEntry by
    mainNavController.currentBackStackEntryAsState()

    val currentRoute =
        navBackStackEntry?.destination?.route

    val isProfileScreen =
        currentRoute == Routes.PROFILE
    val isPortfolioScreen = currentRoute == Routes.PORTFOLIO
    val isPortfolioFormScreen = currentRoute in setOf(
        PortfolioRoutes.CREATE_EDUCATION,
        PortfolioRoutes.EDIT_EDUCATION,
        PortfolioRoutes.CREATE_WORK,
        PortfolioRoutes.EDIT_WORK,
        PortfolioRoutes.CERTIFICATE_FORM
    )
    val isPublicPortfolio = currentRoute == Routes.PUBLIC_PORTFOLIO || currentRoute?.startsWith("public_portfolio") == true
    val isSearchScreen = currentRoute == Routes.SEARCH

    LaunchedEffect(currentRoute) {
        barsVisible = true
    }

    val onScrollDirectionChange: (Boolean) -> Unit = { isScrollingUp ->
        barsVisible = isScrollingUp
    }

    // =================================================
    // Scaffold
    // =================================================

    Scaffold(

        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant,

        topBar = {
            AnimatedVisibility(
                visible = !isPublicPortfolio && !isSearchScreen && !isPortfolioScreen && !isProfileScreen && !isPortfolioFormScreen,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
            ) {
                AppTopBar(
                    showProfileMenu = isProfileScreen,
                    onNotificationsClick = onNotificationsClick,
                    onProfileMenuClick = {
                        if (isProfileScreen) showProfileMenu = true
                    }
                )
            }
        },

        bottomBar = {
            AnimatedVisibility(
                visible = !isPublicPortfolio && barsVisible,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                AppBottomBar(
                    currentRoute = currentRoute,
                    onSearchClick = {
                        showProfileMenu = false
                        showLogoutDialog = false
                        barsVisible = true
                        if (currentRoute != Routes.SEARCH) {
                            mainNavController.navigate(Routes.SEARCH) {
                                launchSingleTop = true
                                restoreState = true
                                popUpTo(mainNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                            }
                        }
                    },
                    profileAvatarUrl = profileAvatarUrl,
                    onNavigate = { route ->

                        showProfileMenu = false
                        showLogoutDialog = false
                        barsVisible = true

                        if (isPublicPortfolio) {
                            mainNavController.popBackStack()
                        }

                        if (currentRoute != route) {
                            mainNavController.navigate(route) {
                                launchSingleTop = true
                                restoreState = true
                                popUpTo(mainNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                            }
                        }
                    }
                )
            }
        }

    ) { innerPadding ->

        MainNavGraph(

            navController = mainNavController,

            modifier = Modifier.padding(innerPadding),

            startDestination = startDestination,
            onHomeScrollDirectionChange = onScrollDirectionChange,
            onPortfolioScrollDirectionChange = onScrollDirectionChange,
            onProfileAvatarSelected = profileAvatarViewModel::onAvatarSelected,
            onProfileSettingsClick = { showProfileMenu = true }
        )
    }

    // =================================================
    // Profile Menu
    // =================================================

    if (showProfileMenu && isProfileScreen) {

        ProfileMenuSheet(
            isDarkTheme = isDarkTheme,
            onThemeChange = onThemeChange,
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
    // Logout Confirmation Dialog & Loader
    // =================================================

    if (showLogoutDialog || logoutUiState.isLoading) {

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
            android.widget.Toast.makeText(context, "You have logged out successfully.", android.widget.Toast.LENGTH_SHORT).show()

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

        logoutUiState.errorMessage?.let { error ->

            android.widget.Toast.makeText(context, error, android.widget.Toast.LENGTH_LONG).show()

            showLogoutDialog = false

            logoutViewModel.clearError()
        }
    }
}