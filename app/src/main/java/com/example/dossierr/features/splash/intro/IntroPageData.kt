package com.example.dossierr.features.splash.intro

import androidx.annotation.DrawableRes

data class IntroPageData(

    val id: Int,

    val title: String,

    val description: String,

    @DrawableRes
    val image: Int

)