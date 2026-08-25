package com.example.dossierr.app.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.dossierr.app.main.MainScreen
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

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NavGraph() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {

        // =================================================
        // Splash
        // =================================================

        composable(Routes.SPLASH) {

            val viewModel: SplashViewModel = hiltViewModel()

            val uiState by
            viewModel.uiState.collectAsStateWithLifecycle()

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

            SplashScreen(
                viewModel = viewModel
            )
        }

        // =================================================
        // Intro
        // =================================================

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

        // =================================================
        // Login
        // =================================================

        composable(Routes.LOGIN) {

            LoginScreen(

                onRegisterClick = {

                    navController.navigate(
                        Routes.REGISTER
                    )
                },

                onForgotPasswordClick = {

                    navController.navigate(
                        Routes.FORGOT_PASSWORD
                    )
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

        // =================================================
        // Register
        // =================================================

        composable(Routes.REGISTER) {

            RegisterScreen(

                onLoginClick = {

                    navController.popBackStack()
                },

                onRegistrationSuccess = {

                    navController.navigate(Routes.VERIFY_EMAIL) {

                        popUpTo(Routes.REGISTER) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }

        // =================================================
        // Forgot Password
        // =================================================

        composable(Routes.FORGOT_PASSWORD) {

            ForgotPasswordScreen(

                onBackToLogin = {

                    navController.popBackStack()
                }
            )
        }

        // =================================================
        // Reset Password
        // =================================================

        composable(Routes.RESET_PASSWORD) {

            ResetPasswordScreen()
        }

        // =================================================
        // Verify Email
        // =================================================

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

        // =================================================
        // Onboarding
        // =================================================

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

        // =================================================
        // Main Application
        // =================================================

        composable(Routes.MAIN) {

            MainScreen(

                onSearchClick = {
                    // TODO
                },

                onNotificationsClick = {
                    // TODOa
                },

                onProfileDetailsClick = {

                    navController.navigate(
                        Routes.PROFILE_DETAILS
                    )
                },

                onLogoutClick = {

                    navController.navigate(
                        Routes.LOGIN
                    ) {

                        // Remove every screen inside
                        // the authenticated flow.

                        popUpTo(Routes.MAIN) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }

        // =================================================
        // Profile Details
        // =================================================

        composable(Routes.PROFILE_DETAILS) {

            ProfileDetailsScreen(

                onBackClick = {

                    navController.popBackStack()
                }
            )
        }
    }
}