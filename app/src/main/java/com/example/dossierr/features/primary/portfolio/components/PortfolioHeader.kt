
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PeopleAlt
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.dossierr.domain.model.PublicUserSummary
import com.example.dossierr.features.primary.shared.media.ImageAction
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults


// =====================================================
// Shared Palette
// =====================================================

private val ColorCoverPlaceholder = Color(0xFFE8F4F8)
private val ColorAvatarRing = Color.Black
private val ColorAvatarPlaceholder = Color(0xFFE0E0E0)
private val ColorEditBadgeBg = Color(0xFF005B7F)
private val ColorEditBadgeBgSmall = Color(0xFF0083B0)
private val ColorHeadline = Color(0xFF0083B0)
private val ColorStatusOnlineBg = Color(0xFFE8F5E9)
private val ColorStatusOnlineDot = Color(0xFF2E7D32)


// =====================================================
// Aqua Dark Gradient Brush
// =====================================================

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


// =====================================================
// Curved Cover Shape
// =====================================================

/**
 * Custom Shape that draws a smooth curved arch
 * at the bottom of the Cover Image.
 */
private val CurvedCoverShape = GenericShape { size, _ ->

    moveTo(0f, 0f)

    lineTo(
        size.width,
        0f
    )

    lineTo(
        size.width,
        size.height * 0.75f
    )

    quadraticTo(
        size.width / 2f,
        size.height * 1.15f,
        0f,
        size.height * 0.75f
    )

    close()
}


// =====================================================
// Portfolio Header
// =====================================================

@Composable
fun PortfolioHeader(
    uiState: PortfolioHeaderUiState,

    onCoverAction: (ImageAction) -> Unit,

    onProfileAction: (ImageAction) -> Unit,

    isDeletingProfileImage: Boolean = false,

    isDeletingCoverImage: Boolean = false,

    onLikeClick: () -> Unit = {},

    onLinkedPeopleClick: () -> Unit = {},

    onShareClick: () -> Unit = {},

    modifier: Modifier = Modifier
) {

    // Edge-to-edge layout container
    // without outer Card margins or borders.
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(if (isDarkTheme) Color.Transparent else Color.White),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        // =================================================
        // Curved Cover Image & Overlapping Profile Avatar
        // =================================================

        HeaderImageStack(

            coverImageUrl =
                uiState.coverImageUrl,

            profileImageUrl =
                uiState.profileImageUrl,

            isOwner =
                uiState.isOwner,

            onCoverAction =
                onCoverAction,

            onProfileAction =
                onProfileAction,

            isDeletingProfileImage =
                isDeletingProfileImage,

            isDeletingCoverImage =
                isDeletingCoverImage,

            onShareClick =
                onShareClick
        )


        Spacer(
            modifier =
                Modifier.height(6.dp)
        )


        // =================================================
        // Identity
        // =================================================

        IdentitySection(
            fullName = uiState.fullName,
            professionalHeadline = uiState.professionalHeadline,
            organization = uiState.organization,
            location = uiState.location,
        )

        Spacer(modifier = Modifier.height(12.dp))

        // =================================================
        // Availability Status Chips
        // =================================================

        if (uiState.isOpenToWork || uiState.isAvailableForFreelance) {
            StatusSection(
                isOpenToWork = uiState.isOpenToWork,
                isAvailableForFreelance = uiState.isAvailableForFreelance
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // =================================================
        // Portfolio Summary Card (About + Stats + Linked With)
        // =================================================

        PortfolioSummaryCard(
            about = uiState.about,
            totalViews = uiState.totalViews,
            totalLikes = uiState.totalLikes,
            isLiked = uiState.isLiked,
            linkedPeopleCount = uiState.linkedPeopleCount,
            linkedPeopleAvatars = uiState.linkedPeopleAvatars,
            recentLinkedUsers = uiState.recentLinkedUsers,
            onLikeClick = onLikeClick,
            onLinkedPeopleClick = onLinkedPeopleClick
        )

        Spacer(
            modifier =
                Modifier.height(12.dp)
        )
    }
}


// =====================================================
// Header Images Stack
// =====================================================

@Composable
private fun HeaderImageStack(
    coverImageUrl: String?,
    profileImageUrl: String?,
    isOwner: Boolean,
    onCoverAction: (ImageAction) -> Unit,
    onProfileAction: (ImageAction) -> Unit,
    isDeletingProfileImage: Boolean,
    isDeletingCoverImage: Boolean,
    onShareClick: () -> Unit
) {
    // Colors for the upgraded UI components
    val AquaAccent = Color(0xFF00BCD4)
    val RedDestructive = Color(0xFFE53935)
    val TextPrimary = MaterialTheme.colorScheme.onSurface
    val TextSecondary = MaterialTheme.colorScheme.onSurfaceVariant

    // =====================================================
    // Menu State
    // =====================================================
    var showCoverMenu by remember { mutableStateOf(false) }
    var showProfileMenu by remember { mutableStateOf(false) }

    // =====================================================
    // Remove Confirmation State
    // =====================================================
    var showRemoveCoverConfirmation by remember { mutableStateOf(false) }
    var showRemoveProfileConfirmation by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp)
    ) {
        // =================================================
        // Cover Banner
        // =================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .clip(CurvedCoverShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ColorCoverPlaceholder,
                            Color(0xFFDCEEF4)
                        )
                    )
                )
        ) {
            // Cover Image
            if (!coverImageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = coverImageUrl,
                    contentDescription = "Cover Image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Soft scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.10f),
                                    Color.Transparent,
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            // =================================================
            // Cover Delete Loader
            // =================================================
            if (isDeletingCoverImage) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Color.Black.copy(alpha = 0.38f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        color = Color.White,
                        strokeWidth = 3.dp
                    )
                }
            }

            // Top Right Action Buttons (Share + Cover Edit)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Share Button
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.5f),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { onShareClick() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Cover Edit Button + Menu
                if (isOwner && !isDeletingCoverImage) {
                    Box {
                        Surface(
                            shape = CircleShape,
                            color = ColorEditBadgeBg,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .size(32.dp)
                                .clickable { showCoverMenu = true }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Edit Cover",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        // =================================================
                        // Cover Dropdown Menu
                        // =================================================
                        MaterialTheme(
                            colorScheme = MaterialTheme.colorScheme.copy(
                                surface = MaterialTheme.colorScheme.surface,
                                onSurface = MaterialTheme.colorScheme.onSurface
                            ),
                            shapes = MaterialTheme.shapes.copy(
                                extraSmall = RoundedCornerShape(16.dp)
                            )
                        ) {
                            DropdownMenu(
                                expanded = showCoverMenu,
                                onDismissRequest = { showCoverMenu = false },
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.surface)
                                    .width(180.dp)
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Change image",
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = null,
                                            tint = AquaAccent
                                        )
                                    },
                                    onClick = {
                                        showCoverMenu = false
                                        onCoverAction(ImageAction.CHANGE)
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Remove image",
                                            color = RedDestructive,
                                            fontWeight = FontWeight.Medium
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = null,
                                            tint = RedDestructive
                                        )
                                    },
                                    onClick = {
                                        showCoverMenu = false
                                        if (!coverImageUrl.isNullOrBlank()) {
                                            showRemoveCoverConfirmation = true
                                        } else {
                                            onCoverAction(ImageAction.REMOVE)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // =================================================
        // Profile Picture
        // =================================================
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    clip = false
                )
                .size(92.dp)
                .background(
                    ColorAvatarRing,
                    CircleShape
                )
                .padding(3.dp)
        ) {
            if (profileImageUrl.isNullOrBlank()) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(ColorAvatarPlaceholder)
                )

            } else {

                AsyncImage(
                    model = profileImageUrl,
                    contentDescription = "Profile Picture",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            // =================================================
            // Profile Delete Loader
            // =================================================
            if (isDeletingProfileImage) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            Color.Black.copy(alpha = 0.38f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(26.dp),
                        color = Color.White,
                        strokeWidth = 3.dp
                    )
                }
            }

            // Profile Edit Button + Menu
            if (isOwner && !isDeletingProfileImage) {
                Box(
                    modifier = Modifier.align(Alignment.BottomEnd)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ColorEditBadgeBgSmall,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(26.dp)
                            .border(2.dp, Color.White, CircleShape)
                            .clickable { showProfileMenu = true }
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

                    // =================================================
                    // Profile Dropdown Menu
                    // =================================================
                    MaterialTheme(
                        colorScheme = MaterialTheme.colorScheme.copy(
                            surface = MaterialTheme.colorScheme.surface,
                            onSurface = MaterialTheme.colorScheme.onSurface
                        ),
                        shapes = MaterialTheme.shapes.copy(
                            extraSmall = RoundedCornerShape(16.dp)
                        )
                    ) {
                        DropdownMenu(
                            expanded = showProfileMenu,
                            onDismissRequest = { showProfileMenu = false },
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surface)
                                .width(180.dp)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Change image",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Medium
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = null,
                                        tint = AquaAccent
                                    )
                                },
                                onClick = {
                                    showProfileMenu = false
                                    onProfileAction(ImageAction.CHANGE)
                                }
                            )

                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Remove image",
                                        color = RedDestructive,
                                        fontWeight = FontWeight.Medium
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = null,
                                        tint = RedDestructive
                                    )
                                },
                                onClick = {
                                    showProfileMenu = false
                                    if (!profileImageUrl.isNullOrBlank()) {
                                        showRemoveProfileConfirmation = true
                                    } else {
                                        onProfileAction(ImageAction.REMOVE)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // =====================================================
    // Cover Remove Confirmation Dialog
    // =====================================================
    if (showRemoveCoverConfirmation) {
        AlertDialog(
            onDismissRequest = { showRemoveCoverConfirmation = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(RedDestructive.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = RedDestructive,
                        modifier = Modifier.size(24.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Remove Cover Image?",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "The cover image will be removed from your portfolio.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRemoveCoverConfirmation = false
                        onCoverAction(ImageAction.REMOVE)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RedDestructive,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = "Remove")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showRemoveCoverConfirmation = false }
                ) {
                    Text(
                        text = "Cancel",
                        color = TextSecondary
                    )
                }
            }
        )
    }

    // =====================================================
    // Profile Remove Confirmation Dialog
    // =====================================================
    if (showRemoveProfileConfirmation) {
        AlertDialog(
            onDismissRequest = { showRemoveProfileConfirmation = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(RedDestructive.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = RedDestructive,
                        modifier = Modifier.size(24.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Remove Profile Image?",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "The profile image will be removed from your portfolio.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRemoveProfileConfirmation = false
                        onProfileAction(ImageAction.REMOVE)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RedDestructive,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = "Remove")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showRemoveProfileConfirmation = false }
                ) {
                    Text(
                        text = "Cancel",
                        color = TextSecondary
                    )
                }
            }
        )
    }
}
// =====================================================
// Identity Section
// =====================================================

@Composable
private fun IdentitySection(

    fullName: String,

    professionalHeadline: String,

    organization: String?,

    location: String?

) {

    Column(

        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {


        // =================================================
        // Full Name with Verified Badge
        // =================================================

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = fullName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = Icons.Default.Verified,
                contentDescription = "Verified",
                tint = Color(0xFF0083B0),
                modifier = Modifier.size(18.dp)
            )
        }


        // =================================================
        // Headline
        // =================================================

        if (professionalHeadline.isNotBlank()) {

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            Text(
                text = professionalHeadline,
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF00B4D8),
                textAlign = TextAlign.Center
            )
        }


        // =================================================
        // Organization
        // =================================================

        if (!organization.isNullOrBlank()) {

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            Text(
                text = organization,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }


        // =================================================
        // Location
        // =================================================

        if (!location.isNullOrBlank()) {

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {

                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = Color(0xFF0083B0)
                )

                Spacer(
                    modifier = Modifier.width(4.dp)
                )

                Text(
                    text = location,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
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
        color = ColorStatusOnlineBg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(ColorStatusOnlineDot, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = ColorStatusOnlineDot
            )
        }
    }
}

// =====================================================
// Portfolio Summary Card (About + Stats + Linked With)
// =====================================================

@Composable
private fun PortfolioSummaryCard(
    about: String,
    totalViews: Int,
    totalLikes: Int,
    isLiked: Boolean,
    linkedPeopleCount: Int,
    linkedPeopleAvatars: List<String>,
    recentLinkedUsers: List<PublicUserSummary>,
    onLikeClick: (() -> Unit)?,
    onLinkedPeopleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val primaryAqua = Color(0xFF0083B0)
    val cardFill = if (isDarkTheme) {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
    } else {
        Color.White
    }
    val dividerColor = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color(0xFFEFF4F8)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardFill),
        border = BorderStroke(
            1.dp,
            if (isDarkTheme) Color.White.copy(alpha = 0.12f) else Color(0xFFE2E8F0)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // =================================================
            // 1. ABOUT SECTION
            // =================================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(primaryAqua.copy(alpha = 0.10f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Article,
                            contentDescription = null,
                            tint = primaryAqua,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "ABOUT",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = about.ifBlank { "love to coding..." },
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(start = 42.dp)
                )
            }

            // Horizontal Divider 1
            HorizontalDivider(
                color = dividerColor,
                thickness = 1.dp
            )

            // =================================================
            // 2. STATS SECTION (Views & Likes)
            // =================================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Views (Left Half)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(primaryAqua.copy(alpha = 0.10f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = "Views",
                                modifier = Modifier.size(18.dp),
                                tint = primaryAqua
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = totalViews.toString(),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Views",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Center Vertical Divider
                VerticalDivider(
                    modifier = Modifier.height(32.dp),
                    color = dividerColor,
                    thickness = 1.dp
                )

                // Likes (Right Half)
                val likeClickableModifier = if (onLikeClick != null) {
                    Modifier.clickable { onLikeClick() }
                } else {
                    Modifier
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .then(likeClickableModifier)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isLiked) Color(0xFFE53935).copy(alpha = 0.10f)
                                    else primaryAqua.copy(alpha = 0.10f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Likes",
                                modifier = Modifier.size(18.dp),
                                tint = if (isLiked) Color(0xFFE53935) else primaryAqua
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = totalLikes.toString(),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Likes",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Horizontal Divider 2
            HorizontalDivider(
                color = dividerColor,
                thickness = 1.dp
            )

            // =================================================
            // 3. LINKED WITH SECTION
            // =================================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLinkedPeopleClick() }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(primaryAqua.copy(alpha = 0.10f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PeopleAlt,
                            contentDescription = null,
                            tint = primaryAqua,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Linked with",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (linkedPeopleCount > 0) {
                    val countToDisplay = minOf(linkedPeopleCount, 2)
                    val firstUser = recentLinkedUsers.firstOrNull()

                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = primaryAqua.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, primaryAqua.copy(alpha = 0.18f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Initial / Avatar Circle
                            val avatarUrl = firstUser?.avatarUrl ?: linkedPeopleAvatars.firstOrNull()
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(primaryAqua),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!avatarUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = avatarUrl,
                                        contentDescription = "Linked User",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    val initial = firstUser?.fullName?.ifBlank { firstUser.username }?.take(1)?.uppercase() ?: "R"
                                    Text(
                                        text = initial,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            val nameToDisplay = if (linkedPeopleCount > 2) {
                                "${firstUser?.fullName?.ifBlank { "@${firstUser.username}" } ?: "User"} +${linkedPeopleCount - 1} more"
                            } else {
                                recentLinkedUsers.take(countToDisplay).map { user ->
                                    user.fullName.ifBlank { "@${user.username}" }
                                }.filter { it.isNotBlank() }.joinToString(", ").ifBlank { "$linkedPeopleCount" }
                            }

                            Text(
                                text = nameToDisplay,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryAqua,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = null,
                                tint = primaryAqua,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        text = "0",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
