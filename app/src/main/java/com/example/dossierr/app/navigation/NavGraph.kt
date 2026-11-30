
package com.example.dossierr.app.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.dossierr.app.main.MainScreen
import com.example.dossierr.app.main.NotificationsScreen
import com.example.dossierr.app.main.NotificationsViewModel
import com.example.dossierr.features.primary.profile.details.ProfileDetailsScreen
import com.example.dossierr.features.splash.SplashScreen
import com.example.dossierr.features.splash.SplashViewModel
import com.example.dossierr.features.splash.intro.IntroScreen
import com.example.dossierr.features.support.auth.forgotpassword.ForgotPasswordScreen
import com.example.dossierr.features.support.auth.login.LoginScreen
import com.example.dossierr.features.support.auth.register.RegisterScreen
import com.example.dossierr.features.support.auth.resetpassword.ResetPasswordScreen
import com.example.dossierr.features.support.auth.verifyemail.VerifyEmailScreen
import com.example.dossierr.features.support.onboarding.OnboardingScreen
import com.example.dossierr.features.support.search.SearchScreen
import com.example.dossierr.features.support.search.PublicPortfolioScreen

/**
 * Shared Snackbar state available to screens beneath NavGraph.
 */
val LocalAppSnackbarHostState = staticCompositionLocalOf<SnackbarHostState> {
    error("SnackbarHostState has not been provided.")
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NavGraph(
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    startDestination: String = Routes.SPLASH,
    emailVerificationLinkEvent: Int = 0
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    CompositionLocalProvider(
        LocalAppSnackbarHostState provides snackbarHostState
    ) {
        Box(modifier = Modifier.fillMaxSize()) {

            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(Routes.SPLASH) {
                    val viewModel: SplashViewModel = hiltViewModel()
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                    LaunchedEffect(uiState.destination) {
                        uiState.destination?.let { destination ->
                            navController.navigate(destination.route) {
                                popUpTo(Routes.SPLASH) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        }
                    }

                    SplashScreen(viewModel = viewModel)
                }

                composable(Routes.INTRO) {
                    IntroScreen(
                        onSkip = {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(Routes.INTRO) {
                                    inclusive = true
                                }
                            }
                        },
                        onGetStarted = {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(Routes.INTRO) {
                                    inclusive = true
                                }
                            }
                        }
                    )
                }

                composable(Routes.LOGIN) {
                    LoginScreen(
                        onRegisterClick = {
                            navController.navigate(Routes.REGISTER)
                        },
                        onForgotPasswordClick = {
                            navController.navigate(Routes.FORGOT_PASSWORD)
                        },
                        onNavigateToMain = {
                            navController.navigate(Routes.MAIN) {
                                popUpTo(Routes.LOGIN) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        },
                        onNavigateToOnboarding = {
                            navController.navigate(Routes.ONBOARDING) {
                                popUpTo(Routes.LOGIN) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(Routes.REGISTER) {
                    RegisterScreen(
                        onLoginClick = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(Routes.FORGOT_PASSWORD) {
                    ForgotPasswordScreen(
                        onBackToLogin = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(Routes.RESET_PASSWORD) {
                    ResetPasswordScreen()
                }

                composable(Routes.VERIFY_EMAIL) {
                    VerifyEmailScreen(
                        onContinue = {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(Routes.VERIFY_EMAIL) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        },
                        onBackToLogin = {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(Routes.VERIFY_EMAIL) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        onProfileCreated = {
                            navController.navigate(Routes.MAIN) {
                                popUpTo(Routes.ONBOARDING) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        },
                        onBack = {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(Routes.ONBOARDING) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(Routes.MAIN) {
                    MainScreen(
                        onSearchClick = {
                            navController.navigate(Routes.SEARCH) {
                                launchSingleTop = true
                            }
                        },
                        onNotificationsClick = {
                            navController.navigate(Routes.NOTIFICATIONS)
                        },
                        onProfileDetailsClick = {
                            navController.navigate(Routes.PROFILE_DETAILS)
                        },
                        onLogoutClick = {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(Routes.MAIN) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        },
                        isDarkTheme = isDarkTheme,
                        onThemeChange = onThemeChange,
                        startDestination = Routes.PORTFOLIO
                    )
                }

                composable(Routes.SEARCH) {
                    SearchScreen(
                        onBack = { navController.popBackStack() },
                        onUserSelected = { userId ->
                            navController.navigate(Routes.publicPortfolio(userId))
                        }
                    )
                }

                composable(
                    route = Routes.PUBLIC_PORTFOLIO,
                    arguments = listOf(navArgument("userId") { type = NavType.StringType })
                ) { entry ->
                    val userId = entry.arguments?.getString("userId").orEmpty()
                    PublicPortfolioScreen(
                        userId = userId,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.NOTIFICATIONS) {
                    val viewModel: NotificationsViewModel = hiltViewModel()
                    val notificationState by viewModel.uiState.collectAsStateWithLifecycle()

                    LaunchedEffect(Unit) {
                        viewModel.load()
                    }
                    LaunchedEffect(notificationState.message) {
                        notificationState.message?.let { message ->
                            snackbarHostState.showSnackbar(message)
                            viewModel.clearMessage()
                        }
                    }

                    NotificationsScreen(
                        notifications = notificationState.notifications,
                        incomingRequests = notificationState.requests,
                        busyRequestId = notificationState.busyRequestId,
                        isLoading = notificationState.isLoading,
                        onAcceptRequest = { viewModel.respond(it, accept = true) },
                        onDeclineRequest = { viewModel.respond(it, accept = false) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.PROFILE_DETAILS) {
                    ProfileDetailsScreen(
                        onBackClick = {
                            navController.popBackStack()
                        }
                    )
                }
            }


            LaunchedEffect(emailVerificationLinkEvent) {
                if (emailVerificationLinkEvent > 0) {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(top = 68.dp)
            ) { snackbarData ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.inverseSurface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = snackbarData.visuals.message,
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.inverseOnSurface,
                            fontWeight = FontWeight.Medium
                        )
                        snackbarData.visuals.actionLabel?.let { actionLabel ->
                            androidx.compose.material3.TextButton(onClick = snackbarData::performAction) {
                                Text(actionLabel, color = MaterialTheme.colorScheme.inversePrimary)
                            }
                        }
                        IconButton(onClick = snackbarData::dismiss, modifier = Modifier.size(36.dp)) {
                            Text("×", color = MaterialTheme.colorScheme.inverseOnSurface)
                        }
                    }
                }
            }

        }
    }
}
