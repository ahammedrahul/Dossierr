package com.example.dossierr

import android.app.Application
import com.cloudinary.android.MediaManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class DossierrApp : Application() {

    override fun onCreate() {
        super.onCreate()

        val config =
            mapOf(
                "cloud_name" to com.example.dossierr.BuildConfig.CLOUDINARY_CLOUD_NAME,
                "secure" to true
            )

        MediaManager.init(
            this,
            config
        )
    }
}