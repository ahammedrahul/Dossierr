package com.example.dossierr.app.navigation

object Routes {

    // =========================
    // Main Navigation Container
    // =========================

    const val MAIN = "main"


    // =========================
    // Splash
    // =========================

    const val SPLASH = "splash"


    // =========================
    // Intro
    // =========================

    const val INTRO = "intro"


    // =========================
    // Onboarding
    // =========================

    const val ONBOARDING = "onboarding"


    // =========================
    // Authentication
    // =========================

    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
    const val RESET_PASSWORD = "reset_password"
    const val VERIFY_EMAIL = "verify_email"


    // =========================
    // Main / Bottom Navigation
    // =========================

    const val HOME = "home"
    const val DISCOVER = "discover"
    const val PORTFOLIO = "portfolio"
    const val MESSAGES = "messages"
    const val PROFILE = "profile"


    // =========================
    // Profile
    // =========================

    const val PROFILE_DETAILS = "profile_details"


    // =========================
    // Secondary Features
    // =========================

    const val SEARCH = "search"
    const val PUBLIC_PORTFOLIO = "public_portfolio/{userId}"
    fun publicPortfolio(userId: String): String = "public_portfolio/$userId"
    const val NOTIFICATIONS = "notifications"
    const val AI = "ai"
    const val SETTINGS = "settings"
    const val ANALYTICS = "analytics"
    const val INTEGRATIONS = "integrations"


    // =========================
    // Media
    // =========================

    const val MEDIA_PICKER = "media_picker"
    const val MEDIA_VIEWER = "media_viewer"
}