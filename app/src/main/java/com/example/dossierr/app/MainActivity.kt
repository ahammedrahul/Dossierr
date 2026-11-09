package com.example.dossierr.app

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.annotation.RequiresApi
import android.content.Intent
import com.example.dossierr.app.navigation.NavGraph
import com.example.dossierr.app.navigation.Routes
import com.example.dossierr.core.network.SupabaseClientProvider
import io.github.jan.supabase.auth.handleDeeplinks


import com.example.dossierr.ui.theme.DossierrTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var emailVerificationLinkEvent by mutableIntStateOf(0)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SupabaseClientProvider.client.handleDeeplinks(intent)

        enableEdgeToEdge()

        val initialDestination = if (isEmailVerificationLink(intent)) {
            Routes.LOGIN
        } else {
            Routes.SPLASH
        }

        val preferences = getSharedPreferences("app_settings", MODE_PRIVATE)
        val darkMode = androidx.compose.runtime.mutableStateOf(
            preferences.getBoolean("dark_mode", false)
        )

        setContent {
            DossierrTheme(darkTheme = darkMode.value) {
                NavGraph(
                    isDarkTheme = darkMode.value,
                    onThemeChange = { enabled ->
                        darkMode.value = enabled
                        preferences.edit().putBoolean("dark_mode", enabled).apply()
                    },
                    startDestination = initialDestination,
                    emailVerificationLinkEvent = emailVerificationLinkEvent
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        SupabaseClientProvider.client.handleDeeplinks(intent)
        if (isEmailVerificationLink(intent)) {
            emailVerificationLinkEvent += 1
        }
    }

    private fun isEmailVerificationLink(intent: Intent): Boolean {
        val uri = intent.data ?: return false
        return uri.scheme == "dossierr" &&
            uri.host == "auth" &&
            uri.path?.startsWith("/callback") == true
    }
}