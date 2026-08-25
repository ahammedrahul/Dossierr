package com.example.dossierr.features.primary.portfolio.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage

@Composable
fun PortfolioHeaderImage(
    coverImageUrl: String?,
    profileImageUrl: String?,
    isOwner: Boolean,
    onEditCoverClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {

        Box {

            CoverImageSection(
                coverImageUrl = coverImageUrl,
                isOwner = isOwner,
                onEditCoverClick = onEditCoverClick
            )

            ProfileImageSection(
                profileImageUrl = profileImageUrl,
                isOwner = isOwner,
                onEditProfileClick = onEditProfileClick,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 48.dp)
            )
        }
    }
}



@Composable
private fun CoverImageSection(
    coverImageUrl: String?,
    isOwner: Boolean,
    onEditCoverClick: () -> Unit
) {

    val coverGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF00BCD4),
            Color(0xFF1976D2),
            Color(0xFF0D47A1)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(coverGradient)
    ) {

        if (!coverImageUrl.isNullOrBlank()) {

            SubcomposeAsyncImage(
                model = coverImageUrl,
                contentDescription = "Portfolio Cover",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,

                loading = {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                },

                error = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(coverGradient)
                    )
                }
            )
        }

        if (isOwner) {

            IconButton(
                modifier = Modifier.align(Alignment.TopEnd),
                onClick = onEditCoverClick
            ) {

                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit Cover Image",
                    tint = Color.White
                )
            }
        }
    }
}



//profile image

@Composable
private fun ProfileImageSection(
    profileImageUrl: String?,
    isOwner: Boolean,
    onEditProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
    ) {

        Surface(
            shape = CircleShape,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
            color = MaterialTheme.colorScheme.surface
        ) {

            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant
                    )
            ) {

                if (!profileImageUrl.isNullOrBlank()) {

                    SubcomposeAsyncImage(
                        model = profileImageUrl,
                        contentDescription = "Profile Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,

                        loading = {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp
                                )
                            }
                        },

                        error = {
                            Image(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    )

                } else {

                    Image(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        if (isOwner) {

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 4.dp
            ) {

                IconButton(
                    onClick = onEditProfileClick,
                    modifier = Modifier.size(36.dp)
                ) {

                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit Profile Image",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}