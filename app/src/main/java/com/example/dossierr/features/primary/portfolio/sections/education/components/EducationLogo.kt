package com.example.dossierr.features.primary.portfolio.sections.education.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

private val Aqua = Color(0xFF007C8A)
private val AquaBackground = Color(0xFFE8F7F9)
private val BorderColor = Color(0xFFD8EEF1)

@Composable
fun EducationLogo(
    logoUrl: String?,
    institutionName: String,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(
                RoundedCornerShape(12.dp)
            )
            .background(
                AquaBackground
            )
            .border(
                width = 1.dp,
                color = BorderColor,
                shape = RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {

        if (!logoUrl.isNullOrBlank()) {

            AsyncImage(
                model = logoUrl,

                contentDescription =
                    "$institutionName logo",

                modifier = Modifier
                    .size(32.dp),

                // Don't crop university logos.
                contentScale = ContentScale.Fit
            )

        } else {

            Icon(
                imageVector =
                    Icons.Outlined.School,

                contentDescription =
                    "$institutionName logo",

                modifier = Modifier
                    .size(25.dp),

                tint = Aqua
            )
        }
    }
}