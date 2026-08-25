package com.example.dossierr.app.navigation

sealed class Destination(
    val route: String
) {

    // Splash
    data object Splash : Destination(Routes.SPLASH)

    // Intro
    data object Intro : Destination(Routes.INTRO)

    // Onboarding
    data object Onboarding : Destination(Routes.ONBOARDING)

    // Authentication
    data object Login : Destination(Routes.LOGIN)
    data object Register : Destination(Routes.REGISTER)
    data object ForgotPassword : Destination(Routes.FORGOT_PASSWORD)
    data object ResetPassword : Destination(Routes.RESET_PASSWORD)
    data object VerifyEmail : Destination(Routes.VERIFY_EMAIL)

    // Main (Bottom Navigation)
    data object Home : Destination(Routes.HOME)
    data object Discover : Destination(Routes.DISCOVER)
    data object Portfolio : Destination(Routes.PORTFOLIO)
    data object Messages : Destination(Routes.MESSAGES)
    data object Profile : Destination(Routes.PROFILE)

    // Secondary Features
    data object Search : Destination(Routes.SEARCH)
    data object Notifications : Destination(Routes.NOTIFICATIONS)
    data object Ai : Destination(Routes.AI)
    data object Analytics : Destination(Routes.ANALYTICS)
    data object Integrations : Destination(Routes.INTEGRATIONS)
    data object Settings : Destination(Routes.SETTINGS)

    // Media
    data object MediaPicker : Destination(Routes.MEDIA_PICKER)
    data object MediaViewer : Destination(Routes.MEDIA_VIEWER)


    //main
    data object Main : Destination(Routes.MAIN)
}