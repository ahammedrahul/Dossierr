package com.example.dossierr.features.primary.portfolio.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.dossierr.domain.model.portfolio.PortfolioLevel

// Aqua Dark Gradient Brush
private val AquaDarkGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFF00B4DB),
        Color(0xFF0083B0)
    )
)

private fun Modifier.aquaGradientFilter() = this
    .graphicsLayer(alpha = 0.99f)
    .drawWithCache {
        onDrawWithContent {
            drawContent()
            drawRect(
                brush = AquaDarkGradient,
                blendMode = BlendMode.SrcAtop
            )
        }
    }

/**
 * Custom Shape that draws a smooth curved arch at the bottom of the Cover Image
 */
private val CurvedCoverShape = GenericShape { size, _ ->
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height * 0.75f)
    // Smooth quadratic bezier curve for bottom edge arc
    quadraticTo(
        size.width / 2f, size.height * 1.15f,
        0f, size.height * 0.75f
    )
    close()
}

@Composable
fun PortfolioHeader(
    uiState: PortfolioHeaderUiState,
    onEditCoverClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onPortfolioLevelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Edge-to-edge layout container without outer Card margins or borders
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // =================================================
        // Curved Cover Image & Overlapping Profile Avatar
        // =================================================
        HeaderImageStack(
            coverImageUrl = uiState.coverImageUrl,
            profileImageUrl = uiState.profileImageUrl,
            isOwner = uiState.isOwner,
            onEditCoverClick = onEditCoverClick,
            onEditProfileClick = onEditProfileClick
        )



        // =================================================
        // Identity (Full Name + Aligned Bronze Badge)
        // =================================================
        IdentitySection(
            fullName = uiState.fullName,
            portfolioLevel = uiState.portfolioLevel,
            professionalHeadline = uiState.professionalHeadline,
            organization = uiState.organization,
            location = uiState.location,
            onPortfolioLevelClick = onPortfolioLevelClick
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Section Separator Line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(1.dp)
                .background(Color(0xFFF2F4F7))
        )

        Spacer(modifier = Modifier.height(16.dp))

        // =================================================
        // About Section
        // =================================================
        AboutSection(
            about = uiState.about
        )

        if (uiState.about.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
        }

        // =================================================
        // Availability Status Chips
        // =================================================
        StatusSection(
            isOpenToWork = uiState.isOpenToWork,
            isAvailableForFreelance = uiState.isAvailableForFreelance
        )

        if (uiState.isOpenToWork || uiState.isAvailableForFreelance) {
            Spacer(modifier = Modifier.height(16.dp))
        }

        // =================================================
        // Statistics Cards (Views / Likes)
        // =================================================
        StatisticsSection(
            totalViews = uiState.totalViews,
            totalLikes = uiState.totalLikes
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// =====================================================
// Header Images Stack with Curved Bottom Cover
// =====================================================

@Composable
private fun HeaderImageStack(
    coverImageUrl: String?,
    profileImageUrl: String?,
    isOwner: Boolean,
    onEditCoverClick: () -> Unit,
    onEditProfileClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(165.dp)
    ) {
        // Curved Cover Banner Background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(125.dp)
                .clip(CurvedCoverShape)
                .background(Color(0xFFE8F4F8))
        ) {
            if (!coverImageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = coverImageUrl,
                    contentDescription = "Cover Image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            if (isOwner) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF005B7F),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp)
                        .size(32.dp)
                        .clickable { onEditCoverClick() }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit Cover",
                        tint = Color.White,
                        modifier = Modifier
                            .padding(7.dp)
                            .size(14.dp)
                    )
                }
            }
        }

        // Circular Profile Picture Overlapping bottom center
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(92.dp)
                .background(Color.White, CircleShape)
                .padding(3.dp)
        ) {
            AsyncImage(
                model = profileImageUrl,
                contentDescription = "Profile Picture",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color(0xFFE0E0E0)),
                contentScale = ContentScale.Crop
            )

            if (isOwner) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0083B0),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(26.dp)
                        .border(2.dp, Color.White, CircleShape)
                        .clickable { onEditProfileClick() }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit Profile",
                        tint = Color.White,
                        modifier = Modifier
                            .padding(5.dp)
                            .size(12.dp)
                    )
                }
            }
        }
    }
}

// =====================================================
// Identity Section (Full Name + Level Tag)
// =====================================================

@Composable
private fun IdentitySection(
    fullName: String,
    portfolioLevel: PortfolioLevel,
    professionalHeadline: String,
    organization: String?,
    location: String?,
    onPortfolioLevelClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Name and Bronze Badge aligned horizontally on the same line
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = fullName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E1E1E)
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Bronze / Silver Portfolio Level Tag
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = Color(0xFFE0F7FA),
                modifier = Modifier.clickable { onPortfolioLevelClick() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = levelEmoji(portfolioLevel),
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = portfolioLevel.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF006064)
                    )
                }
            }
        }

        if (professionalHeadline.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = professionalHeadline,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF0083B0),
                textAlign = TextAlign.Center
            )
        }

        if (!organization.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = organization,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF616161),
                textAlign = TextAlign.Center
            )
        }

        if (!location.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    modifier = Modifier
                        .size(15.dp)
                        .aquaGradientFilter()
                )

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = location,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF757575)
                )
            }
        }
    }
}

private fun levelEmoji(level: PortfolioLevel): String {
    return when (level) {
        PortfolioLevel.BRONZE -> "🥉"
        PortfolioLevel.SILVER -> "🥈"
        PortfolioLevel.GOLD -> "🥇"
        PortfolioLevel.PLATINUM -> "💎"
        PortfolioLevel.DIAMOND -> "💠"
    }
}

// =====================================================
// About Section
// =====================================================

@Composable
private fun AboutSection(about: String) {
    if (about.isBlank()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = "About",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E1E1E)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = about,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF616161),
            lineHeight = 20.sp
        )
    }
}

// =====================================================
// Status Section
// =====================================================

@Composable
private fun StatusSection(
    isOpenToWork: Boolean,
    isAvailableForFreelance: Boolean
) {
    if (!isOpenToWork && !isAvailableForFreelance) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isOpenToWork) {
            StatusChip(text = "Open to Work")
        }

        if (isOpenToWork && isAvailableForFreelance) {
            Spacer(modifier = Modifier.width(8.dp))
        }

        if (isAvailableForFreelance) {
            StatusChip(text = "Available for Freelance")
        }
    }
}

@Composable
private fun StatusChip(text: String) {
    Surface(
        shape = RoundedCornerShape(50.dp),
        color = Color(0xFFE8F5E9)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(Color(0xFF2E7D32), CircleShape)
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF2E7D32)
            )
        }
    }
}

// =====================================================
// Statistics Section
// =====================================================

@Composable
private fun StatisticsSection(
    totalViews: Int,
    totalLikes: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatisticCard(
            modifier = Modifier.weight(1f),
            icon = Icons.Outlined.Visibility,
            value = totalViews,
            label = "Views"
        )

        StatisticCard(
            modifier = Modifier.weight(1f),
            icon = Icons.Outlined.FavoriteBorder,
            value = totalLikes,
            label = "Likes"
        )
    }
}

@Composable
private fun StatisticCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    value: Int,
    label: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF7FAFC)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEDF2F7))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(Color(0xFFE0F7FA), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier
                        .size(20.dp)
                        .aquaGradientFilter()
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E1E1E)
                )

                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF757575)
                )
            }
        }
    }
}