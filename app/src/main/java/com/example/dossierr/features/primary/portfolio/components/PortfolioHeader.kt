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
import androidx.compose.material.icons.outlined.Delete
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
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
import com.example.dossierr.features.primary.shared.media.ImageAction
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue


// =====================================================
// Shared Palette
// =====================================================

private val ColorInk = Color(0xFF1E1E1E)
private val ColorSubtext = Color(0xFF616161)
private val ColorMuted = Color(0xFF757575)
private val ColorDivider = Color(0xFFF2F4F7)
private val ColorCoverPlaceholder = Color(0xFFE8F4F8)
private val ColorAvatarRing = Color.White
private val ColorAvatarPlaceholder = Color(0xFFE0E0E0)
private val ColorEditBadgeBg = Color(0xFF005B7F)
private val ColorEditBadgeBgSmall = Color(0xFF0083B0)
private val ColorHeadline = Color(0xFF0083B0)
private val ColorStatusOnlineBg = Color(0xFFE8F5E9)
private val ColorStatusOnlineDot = Color(0xFF2E7D32)
private val ColorStatCardBg = Color(0xFFF7FAFC)
private val ColorStatCardBorder = Color(0xFFEDF2F7)
private val ColorIconChipBg = Color(0xFFE0F7FA)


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

    onPortfolioLevelClick: () -> Unit,

    modifier: Modifier = Modifier
) {

    // Edge-to-edge layout container
    // without outer Card margins or borders.

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White),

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
                onProfileAction
        )


        Spacer(
            modifier =
                Modifier.height(14.dp)
        )


        // =================================================
        // Identity
        // =================================================

        IdentitySection(

            fullName =
                uiState.fullName,

            portfolioLevel =
                uiState.portfolioLevel,

            professionalHeadline =
                uiState.professionalHeadline,

            organization =
                uiState.organization,

            location =
                uiState.location,

            onPortfolioLevelClick =
                onPortfolioLevelClick
        )


        Spacer(
            modifier =
                Modifier.height(16.dp)
        )


        // =================================================
        // Section Separator Line
        // =================================================

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(1.dp)
                .background(ColorDivider)
        )


        Spacer(
            modifier =
                Modifier.height(16.dp)
        )


        // =================================================
        // About Section
        // =================================================

        AboutSection(
            about =
                uiState.about
        )


        if (uiState.about.isNotBlank()) {

            Spacer(
                modifier =
                    Modifier.height(16.dp)
            )
        }


        // =================================================
        // Availability Status Chips
        // =================================================

        StatusSection(

            isOpenToWork =
                uiState.isOpenToWork,

            isAvailableForFreelance =
                uiState.isAvailableForFreelance
        )


        if (
            uiState.isOpenToWork ||
            uiState.isAvailableForFreelance
        ) {

            Spacer(
                modifier =
                    Modifier.height(16.dp)
            )
        }


        // =================================================
        // Statistics Cards
        // =================================================

        StatisticsSection(

            totalViews =
                uiState.totalViews,

            totalLikes =
                uiState.totalLikes
        )


        Spacer(
            modifier =
                Modifier.height(16.dp)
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
    onProfileAction: (ImageAction) -> Unit
) {
    // Colors for the upgraded UI components
    val AquaAccent = Color(0xFF00BCD4)
    val RedDestructive = Color(0xFFE53935)
    val TextPrimary = Color(0xFF1F2937)
    val TextSecondary = Color(0xFF6B7280)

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

            // Cover Edit Button + Menu
            if (isOwner) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ColorEditBadgeBg,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .size(32.dp)
                            .clickable { showCoverMenu = true }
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

                    // =================================================
                    // Cover Dropdown Menu
                    // =================================================
                    MaterialTheme(
                        colorScheme = MaterialTheme.colorScheme.copy(
                            surface = Color.White,
                            onSurface = TextPrimary
                        ),
                        shapes = MaterialTheme.shapes.copy(
                            extraSmall = RoundedCornerShape(16.dp)
                        )
                    ) {
                        DropdownMenu(
                            expanded = showCoverMenu,
                            onDismissRequest = { showCoverMenu = false },
                            modifier = Modifier
                                .background(Color.White)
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
            AsyncImage(
                model = profileImageUrl,
                contentDescription = "Profile Picture",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(ColorAvatarPlaceholder),
                contentScale = ContentScale.Crop
            )

            // Profile Edit Button + Menu
            if (isOwner) {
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
                            surface = Color.White,
                            onSurface = TextPrimary
                        ),
                        shapes = MaterialTheme.shapes.copy(
                            extraSmall = RoundedCornerShape(16.dp)
                        )
                    ) {
                        DropdownMenu(
                            expanded = showProfileMenu,
                            onDismissRequest = { showProfileMenu = false },
                            modifier = Modifier
                                .background(Color.White)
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
            containerColor = Color.White,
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
            containerColor = Color.White,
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

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {


        // =================================================
        // Full Name
        // =================================================

        Text(

            text =
                fullName,

            style =
                MaterialTheme.typography.titleLarge,

            fontWeight =
                FontWeight.Bold,

            color =
                ColorInk,

            textAlign =
                TextAlign.Center
        )


        // =================================================
        // Headline
        // =================================================

        if (
            professionalHeadline.isNotBlank()
        ) {

            Spacer(
                modifier =
                    Modifier.height(4.dp)
            )

            Text(

                text =
                    professionalHeadline,

                style =
                    MaterialTheme.typography.bodyMedium,

                fontWeight =
                    FontWeight.Medium,

                color =
                    ColorHeadline,

                textAlign =
                    TextAlign.Center
            )
        }


        // =================================================
        // Organization
        // =================================================

        if (!organization.isNullOrBlank()) {

            Spacer(
                modifier =
                    Modifier.height(2.dp)
            )

            Text(

                text =
                    organization,

                style =
                    MaterialTheme.typography.bodySmall,

                color =
                    ColorSubtext,

                textAlign =
                    TextAlign.Center
            )
        }


        // =================================================
        // Location
        // =================================================

        if (!location.isNullOrBlank()) {

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Row(

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.Center
            ) {

                Icon(

                    imageVector =
                        Icons.Outlined.LocationOn,

                    contentDescription =
                        null,

                    modifier = Modifier
                        .size(15.dp)
                        .aquaGradientFilter()
                )


                Spacer(
                    modifier =
                        Modifier.width(4.dp)
                )


                Text(

                    text =
                        location,

                    style =
                        MaterialTheme.typography.labelMedium,

                    color =
                        ColorMuted
                )
            }
        }
    }
}


// =====================================================
// About Section
// =====================================================

@Composable
private fun AboutSection(
    about: String
) {

    if (about.isBlank()) return


    Column(

        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {

        Text(

            text =
                "About",

            style =
                MaterialTheme.typography.titleMedium,

            fontWeight =
                FontWeight.Bold,

            color =
                ColorInk
        )


        Spacer(
            modifier =
                Modifier.height(6.dp)
        )


        Text(

            text =
                about,

            style =
                MaterialTheme.typography.bodyMedium,

            color =
                ColorSubtext,

            lineHeight =
                20.sp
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

    if (
        !isOpenToWork &&
        !isAvailableForFreelance
    ) {
        return
    }


    Row(

        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),

        horizontalArrangement =
            Arrangement.Center,

        verticalAlignment =
            Alignment.CenterVertically
    ) {


        if (isOpenToWork) {

            StatusChip(
                text = "Open to Work"
            )
        }


        if (
            isOpenToWork &&
            isAvailableForFreelance
        ) {

            Spacer(
                modifier =
                    Modifier.width(8.dp)
            )
        }


        if (isAvailableForFreelance) {

            StatusChip(
                text =
                    "Available for Freelance"
            )
        }
    }
}


// =====================================================
// Status Chip
// =====================================================

@Composable
private fun StatusChip(
    text: String
) {

    Surface(

        shape =
            RoundedCornerShape(50.dp),

        color =
            ColorStatusOnlineBg
    ) {

        Row(

            modifier =
                Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 6.dp
                ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(

                modifier = Modifier
                    .size(6.dp)
                    .background(
                        ColorStatusOnlineDot,
                        CircleShape
                    )
            )


            Spacer(
                modifier =
                    Modifier.width(6.dp)
            )


            Text(

                text =
                    text,

                style =
                    MaterialTheme.typography.labelSmall,

                fontWeight =
                    FontWeight.Medium,

                color =
                    ColorStatusOnlineDot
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

        horizontalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {


        StatisticCard(

            modifier =
                Modifier.weight(1f),

            icon =
                Icons.Outlined.Visibility,

            value =
                totalViews,

            label =
                "Views"
        )


        StatisticCard(

            modifier =
                Modifier.weight(1f),

            icon =
                Icons.Outlined.FavoriteBorder,

            value =
                totalLikes,

            label =
                "Likes"
        )
    }
}


// =====================================================
// Statistic Card
// =====================================================

@Composable
private fun StatisticCard(

    modifier: Modifier = Modifier,

    icon: ImageVector,

    value: Int,

    label: String

) {

    Card(

        modifier =
            modifier,

        shape =
            RoundedCornerShape(16.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    ColorStatCardBg
            ),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 0.dp
            ),

        border =
            androidx.compose.foundation.BorderStroke(
                1.dp,
                ColorStatCardBorder
            )
    ) {

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 14.dp
                ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(

                modifier = Modifier
                    .size(38.dp)
                    .background(
                        ColorIconChipBg,
                        CircleShape
                    ),

                contentAlignment =
                    Alignment.Center
            ) {

                Icon(

                    imageVector =
                        icon,

                    contentDescription =
                        label,

                    modifier = Modifier
                        .size(20.dp)
                        .aquaGradientFilter()
                )
            }


            Spacer(
                modifier =
                    Modifier.width(12.dp)
            )


            Column {

                Text(

                    text =
                        value.toString(),

                    style =
                        MaterialTheme.typography.titleMedium,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        ColorInk
                )


                Text(

                    text =
                        label,

                    style =
                        MaterialTheme.typography.labelSmall,

                    color =
                        ColorMuted
                )
            }
        }
    }
}