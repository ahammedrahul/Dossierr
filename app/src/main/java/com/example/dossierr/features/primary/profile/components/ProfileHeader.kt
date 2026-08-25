package com.example.dossierr.features.primary.profile.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.dossierr.domain.model.Profession

@Composable
fun ProfileHeader(
    fullName: String,
    headline: String,
    profession: Profession?,
    profileImageUrl: String?,
    modifier: Modifier = Modifier
) {

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        // =================================================
        // Profile Photo
        // =================================================

        ProfileAvatar(
            profileImageUrl = profileImageUrl
        )

        // =================================================
        // Profile Information
        // =================================================

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {

            // =============================================
            // Full Name
            // =============================================

            Text(
                text = fullName.ifBlank {
                    "Dossierr User"
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // =============================================
            // Professional Headline
            // =============================================

            if (headline.isNotBlank()) {

                Spacer(
                    modifier = Modifier.height(5.dp)
                )

                Text(
                    text = headline,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // =============================================
            // Profession
            // =============================================

            profession?.let { selectedProfession ->

                Spacer(
                    modifier = Modifier.height(5.dp)
                )

                Text(
                    text = selectedProfession.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black.copy(
                        alpha = 0.70f
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// =====================================================
// Profile Avatar
// =====================================================

@Composable
private fun ProfileAvatar(
    profileImageUrl: String?,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .size(96.dp)
            .clip(
                RoundedCornerShape(18.dp)
            )
            .background(
                Color.Black.copy(
                    alpha = 0.06f
                )
            ),
        contentAlignment = Alignment.Center
    ) {

        if (profileImageUrl.isNullOrBlank()) {

            Image(
                imageVector = Icons.Outlined.Person,
                contentDescription = "Profile photo",
                modifier = Modifier.size(48.dp),
                colorFilter = ColorFilter.tint(
                    Color.Black
                )
            )

        } else {

            /*
             * Later, when Coil is connected:
             *
             * AsyncImage(
             *     model = profileImageUrl,
             *     contentDescription = "Profile photo",
             *     modifier = Modifier.fillMaxSize(),
             *     contentScale = ContentScale.Crop
             * )
             */
        }
    }
}