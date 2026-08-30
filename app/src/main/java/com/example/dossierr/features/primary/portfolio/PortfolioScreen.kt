package com.example.dossierr.features.primary.portfolio

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dossierr.domain.model.Education
import com.example.dossierr.domain.model.Portfolio
import com.example.dossierr.domain.model.PortfolioSectionType
import com.example.dossierr.domain.model.User
import com.example.dossierr.domain.model.WorkItem
import com.example.dossierr.features.primary.portfolio.components.PortfolioHeader
import com.example.dossierr.features.primary.portfolio.components.PortfolioHeaderUiState
import com.example.dossierr.features.primary.portfolio.components.PortfolioScoreCard
import com.example.dossierr.features.primary.portfolio.sections.education.EducationSection
import com.example.dossierr.features.primary.portfolio.sections.work.WorkSection
import com.example.dossierr.features.primary.shared.media.ImageAction
import com.example.dossierr.features.primary.shared.media.ImageCropType
import com.example.dossierr.features.primary.shared.media.rememberImageCropper
import com.example.dossierr.features.primary.shared.media.rememberImagePicker

// =====================================================
// Portfolio Screen
// =====================================================
private val DarkAquaPrimary = Color(0xFF0083B0)
private val DarkAquaSecondary = Color(0xFF00B4DB)
private val DarkAquaGradient = Brush.horizontalGradient(
    colors = listOf(
        DarkAquaPrimary,
        DarkAquaSecondary
    )
)
@Composable
fun PortfolioScreen(
    modifier: Modifier = Modifier,

    viewModel: PortfolioViewModel =
        hiltViewModel(),

    // =================================================
    // Navigation
    // =================================================

    onAddWorkClick: (String) -> Unit = {},

    onAddEducationClick: (String) -> Unit = {},

    onWorkItemClick: (WorkItem) -> Unit = {},

    onUpdateWorkClick: (WorkItem) -> Unit = {},

    onDeleteWorkClick: (WorkItem) -> Unit = {},

// =================================================
// Education
// =================================================

    onDocumentClick: (String) -> Unit = {},

    onUpdateEducationClick: (Education) -> Unit = {},

    onDeleteEducationClick: (Education) -> Unit = {},

// =================================================
// Portfolio Score
// =================================================

    onPortfolioScoreClick: () -> Unit = {},
    onEditPortfolioClick: () -> Unit = {},

    onCreatePortfolioClick: () -> Unit = {}
) {

    // =================================================
    // Lifecycle
    // =================================================




    // =================================================
    // Initial Load
    // =================================================

    LaunchedEffect(Unit) {

        viewModel.loadCurrentUser()
    }


    // =================================================
    // Reload When Returning To Screen
    // =================================================


    // =================================================
    // UI State
    // =================================================

    val uiState by viewModel
        .uiState
        .collectAsStateWithLifecycle()

// =================================================
// Education Delete Confirmation
// =================================================



    // =================================================
    // Context
    // =================================================

    val context =
        LocalContext.current

    // =================================================
// Image Crop State
// =================================================


    var pendingImageType by remember {
        mutableStateOf<ImageCropType?>(null)
    }




    // =================================================
// Image Cropper
// =================================================

    val imageCropper =
        rememberImageCropper(
            context = context,

            onCropCompleted = { croppedUri ->

                when (pendingImageType) {

                    ImageCropType.COVER -> {

                        viewModel.uploadCoverImage(
                            croppedUri
                        )
                    }

                    ImageCropType.PROFILE -> {

                        viewModel.uploadProfileImage(
                            croppedUri
                        )
                    }

                    null -> {
                        // No active crop operation.
                    }
                }

                pendingImageType = null
            },

            onCropCancelled = {

                pendingImageType = null
            },

            onCropError = { error ->

                pendingImageType = null

                println(
                    "PORTFOLIO_IMAGE_DEBUG: ${error.message}"
                )
            }
        )
//img picker

    val imagePicker =
        rememberImagePicker { selectedUri ->

            val cropType =
                pendingImageType

            if (cropType != null) {

                imageCropper(
                    selectedUri,
                    cropType
                )
            }
        }
    // =================================================
    // Screen State
    // =================================================

    when {

        // =================================================
        // Loading
        // =================================================

        uiState.isLoading -> {

            PortfolioLoadingContent(
                modifier = modifier
            )
        }


        // =================================================
        // No Portfolio
        // =================================================

        !uiState.hasPortfolio -> {

            PortfolioEmptyContent(

                modifier =
                    modifier,

                onCreatePortfolioClick =
                    onCreatePortfolioClick
            )
        }


        // =================================================
        // Portfolio Exists
        // =================================================

        else -> {

            val portfolio =
                uiState.portfolio
                    ?: return

            val user =
                uiState.user
                    ?: return


            PortfolioContent(

                user =
                    user,

                portfolio =
                    portfolio,
                isOwner =
                    user.id == portfolio.userId,

                visibleSections =
                    uiState.visibleSections,

                workItems =
                    uiState.filteredWorkItems,
                educationItems = uiState.visibleEducationItems,

                portfolioScore =
                    uiState.portfolioScore,

                modifier =
                    modifier,


                // =========================================
                // Edit Portfolio
                // =========================================

                onEditPortfolioClick =
                    onEditPortfolioClick,


                // =========================================
                // Edit Cover Image
                // =========================================
                onEditCoverClick = {

                    pendingImageType =
                        ImageCropType.COVER

                    imagePicker()
                },


                // =========================================
                // Edit Profile Image
                // =========================================

                onEditProfileClick = {

                    pendingImageType =
                        ImageCropType.PROFILE

                    imagePicker()
                },


                // =========================================
                // Portfolio Score
                // =========================================

                onPortfolioScoreClick =
                    onPortfolioScoreClick,


                // =========================================
                // Add Work
                // =========================================

                onAddWorkClick =
                    onAddWorkClick,

                //education
                onAddEducationClick =
                    onAddEducationClick,


                // =========================================
// Education Documents
// =========================================

                onDocumentClick =
                    onDocumentClick,

// =========================================
// Update Education
// =========================================

                onUpdateEducationClick =
                    onUpdateEducationClick,

// =========================================
// Delete Education
// =========================================

                onDeleteEducationClick = { education ->

                    viewModel.deleteEducation(
                        educationId = education.id
                    )
                },


                // =========================================
                // Work Item
                // =========================================

                onWorkItemClick =
                    onWorkItemClick,


                // =========================================
                // Like
                // =========================================

                onLikeClick = {
                    // Connected later
                },


                // =========================================
                // Repository
                // =========================================

                onRepositoryClick = { workItem ->

                    openExternalUrl(
                        url = workItem.workLink,
                        onOpen = { uri ->

                            context.startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    uri
                                )
                            )
                        }
                    )
                },



                    // =================================================
                    // Existing External Link
                    // =================================================

                    onExternalLinkClick = { workItem ->

                        openExternalUrl(
                            url = workItem.workLink,

                            onOpen = { uri ->

                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        uri
                                    )
                                )
                            }
                        )
                    },

                    // =================================================
                    // Update Work / Project
                    // =================================================

                onUpdateWorkClick = { workItem ->

                    onUpdateWorkClick(
                        workItem
                    )
                },

                    // =================================================
                    // Delete Work / Project
                    // =================================================

                onDeleteWorkClick = { workItem ->

                    viewModel.deleteWork(
                        workItemId = workItem.id
                    )
                }
            )

        }
    }
}


// =====================================================
// Portfolio Content
// =====================================================

@Composable
private fun PortfolioContent(

    user: User,

    portfolio: Portfolio,
    isOwner: Boolean,

    visibleSections:
    List<PortfolioSectionType>,

    workItems:
    List<WorkItem>,
    educationItems: List<Education>,

    portfolioScore: Int,

    onEditPortfolioClick: () -> Unit,

    onEditCoverClick: () -> Unit,

    onEditProfileClick: () -> Unit,

    onPortfolioScoreClick: () -> Unit,

    onAddWorkClick: (String) -> Unit,

    onAddEducationClick: (String) -> Unit,

// =================================================
// Education
// =================================================

    onDocumentClick: (String) -> Unit,

    onUpdateEducationClick:
        (Education) -> Unit,

    onDeleteEducationClick:
        (Education) -> Unit,

// =================================================
// Work
// =================================================

    onWorkItemClick:
        (WorkItem) -> Unit,

    onUpdateWorkClick:
        (WorkItem) -> Unit,

    onDeleteWorkClick:
        (WorkItem) -> Unit,

    onLikeClick:
        (WorkItem) -> Unit,

    onRepositoryClick:
        (WorkItem) -> Unit,

    onExternalLinkClick:
        (WorkItem) -> Unit,

    modifier: Modifier = Modifier
) {

    // =================================================
    // Header UI State
    // =================================================

    val headerUiState =
        PortfolioHeaderUiState(

            // =================================================
            // User Information
            // =================================================

            fullName =
                user.fullName,

            location =
                user.location.takeIf {
                    it.isNotBlank()
                },


            // =================================================
            // Portfolio Information
            // =================================================

            professionalHeadline =
                portfolio.headline,

            organization =
                portfolio.organization,

            about =
                portfolio.about,

            portfolioLevel =
                portfolio.portfolioLevel,

            isOpenToWork =
                portfolio.isOpenToWork,

            isAvailableForFreelance =
                portfolio.isAvailableForFreelance,


            // =================================================
            // Analytics
            // =================================================

            totalViews =
                portfolio.totalViews,

            totalLikes =
                portfolio.totalLikes,


            // =================================================
            // Portfolio Images
            // =================================================

            coverImageUrl =
                portfolio.coverImageUrl,

            profileImageUrl =
                portfolio.portfolioProfileImageUrl,


            // =================================================
            // Ownership
            // =================================================

            isOwner =
                user.id == portfolio.userId
        )


    // =================================================
    // Portfolio UI
    // =================================================

    LazyColumn(

        modifier =
            modifier.fillMaxSize(),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        // =================================================
        // Portfolio Header
        // =================================================

        item(
            key = "portfolio_header"
        ) {

            PortfolioHeader(

                uiState =
                    headerUiState,

                // -----------------------------------------
// Cover Image
// -----------------------------------------

                onCoverAction = { action ->

                    when (action) {

                        ImageAction.CHANGE -> {
                            onEditCoverClick()
                        }

                        ImageAction.REMOVE -> {
                            // Remove functionality will be added later.
                        }
                    }
                },

// -----------------------------------------
// Profile Image
// -----------------------------------------

                onProfileAction = { action ->

                    when (action) {

                        ImageAction.CHANGE -> {
                            onEditProfileClick()
                        }

                        ImageAction.REMOVE -> {
                            // Remove functionality will be added later.
                        }
                    }
                },

// -----------------------------------------
// Portfolio Level
// -----------------------------------------

                onPortfolioLevelClick =
                    onPortfolioScoreClick)
        }


        // =================================================
        // Portfolio Strength
        // =================================================

        item(
            key = "portfolio_score"
        ) {

            Box(
                modifier =
                    Modifier.padding(
                        horizontal = 16.dp
                    )
            ) {

                PortfolioScoreCard(

                    score =
                        portfolioScore,

                    onClick =
                        onPortfolioScoreClick
                )
            }
        }


        // =================================================
        // Dynamic Portfolio Sections
        // =================================================

        visibleSections.forEach { sectionType ->

            when (sectionType) {

                // =========================================
                // Work
                // =========================================

                PortfolioSectionType.WORK -> {

                    item(
                        key = "work"
                    ) {

                        Box(
                            modifier =
                                Modifier.padding(
                                    horizontal = 16.dp
                                )
                        ) {
                            WorkSection(

                                title =
                                    sectionType.displayName,

                                workItems =
                                    workItems,
                                isOwner =
                                    isOwner,

                                onAddWorkClick = {

                                    onAddWorkClick(
                                        portfolio.id
                                    )
                                },

                                onWorkItemClick =
                                    onWorkItemClick,

                                onLikeClick =
                                    onLikeClick,

                                onRepositoryClick =
                                    onRepositoryClick,
                                onUpdateWorkClick =
                                    onUpdateWorkClick,

                                onDeleteWorkClick =
                                    onDeleteWorkClick,

                                onExternalLinkClick =
                                    onExternalLinkClick

                            )
                        }
                    }
                }


                // =========================================
                // Projects
                // =========================================

                PortfolioSectionType.PROJECTS -> {
                    item(
                        key = "projects"
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            WorkSection(
                                title = sectionType.displayName,
                                workItems = workItems,
                                isOwner =
                                    isOwner,

                                onAddWorkClick = {
                                    onAddWorkClick(
                                        portfolio.id
                                    )
                                },

                                onWorkItemClick = onWorkItemClick,
                                onLikeClick = onLikeClick,
                                onRepositoryClick = onRepositoryClick,

                                onExternalLinkClick = onExternalLinkClick,

// =================================================
// Update Work
// =================================================

                                onUpdateWorkClick = { workItem ->

                                    onUpdateWorkClick(
                                        workItem
                                    )
                                },



// =================================================
// Delete Work
// =================================================

                                onDeleteWorkClick = { workItem ->

                                    onDeleteWorkClick(
                                        workItem
                                    )
                                }




                            )
                        }
                    }
                }


                // =========================================
                // About
                // =========================================

                PortfolioSectionType.ABOUT -> {
                    // Connected later
                }


                // =========================================
                // Skills
                // =========================================

                PortfolioSectionType.SKILLS -> {
                    // Connected later
                }


                // =========================================
                // Experience
                // =========================================

                PortfolioSectionType.EXPERIENCE -> {
                    // Connected later
                }


                // =========================================
                // Education
                // =========================================
                PortfolioSectionType.EDUCATION -> {

                    item(
                        key = "education"
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp)
                        ) {

                            EducationSection(
                                educationItems = educationItems,

                                onAddEducationClick = {

                                    onAddEducationClick(
                                        portfolio.id
                                    )
                                },

                                onEducationClick = { education ->

                                    // Keep empty for now
                                },

                                onDocumentClick = { documentId ->

                                    onDocumentClick(
                                        documentId
                                    )
                                },

                                onUpdateEducationClick = { education ->

                                    onUpdateEducationClick(
                                        education
                                    )
                                },

                                onDeleteEducationClick = { education ->

                                    onDeleteEducationClick(
                                        education
                                    )
                                }
                            )
                        }
                    }
                }



                // =========================================
                // Certifications
                // =========================================

                PortfolioSectionType.CERTIFICATIONS -> {
                    // Connected later
                }


                // =========================================
                // Achievements
                // =========================================

                PortfolioSectionType.ACHIEVEMENTS -> {
                    // Connected later
                }


                // =========================================
                // Future Sections
                // =========================================

                else -> {
                    // Connected later
                }
            }
        }
    }
}


// =====================================================
// Empty Portfolio
// =====================================================

@Composable
fun PortfolioEmptyContent(
    onCreatePortfolioClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // =========================================================
            // 1. Portfolio Illustration Graphic
            // =========================================================
            PortfolioIllustrationGraphic()

            Spacer(modifier = Modifier.height(32.dp))

            // =========================================================
            // 2. Title & Description Body
            // =========================================================
            Text(
                text = "Create your portfolio",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Build your professional portfolio based on your needs and showcase your work, skills, experience, and achievements.",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // =========================================================
            // 3. Decorative Sparkle Divider
            // =========================================================
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(1.dp)
                        .background(Color(0xFFE2E8F0))
                )

                Text(
                    text = "✦",
                    fontSize = 12.sp,
                    color = DarkAquaSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )

                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(1.dp)
                        .background(Color(0xFFE2E8F0))
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // =========================================================
            // 4. Gradient Action CTA Button
            // =========================================================
            Box(
                modifier = Modifier
                    .shadow(
                        elevation = 12.dp,
                        shape = RoundedCornerShape(50.dp),
                        ambientColor = DarkAquaPrimary.copy(alpha = 0.4f),
                        spotColor = DarkAquaSecondary.copy(alpha = 0.5f)
                    )
                    .clip(RoundedCornerShape(50.dp))
                    .background(DarkAquaGradient)
                    .clickable { onCreatePortfolioClick() }
                    .padding(horizontal = 28.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Create Portfolio Icon",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )

                    // Vertical Divider Line inside Pill
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 14.dp)
                            .width(1.dp)
                            .height(16.dp)
                            .background(Color.White.copy(alpha = 0.35f))
                    )

                    Text(
                        text = "Create Portfolio",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// =========================================================
// Custom Vector Illustration Composable
// =========================================================

@Composable
private fun PortfolioIllustrationGraphic(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(200.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer soft cyan glow backdrop
        Box(
            modifier = Modifier
                .size(170.dp)
                .background(Color(0xFFE0F7FA).copy(alpha = 0.6f), CircleShape)
        )

        // Decorative background sparkle icons
        Text(
            text = "✦",
            fontSize = 16.sp,
            color = DarkAquaSecondary,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 24.dp, top = 20.dp)
        )

        Text(
            text = "✦",
            fontSize = 14.sp,
            color = DarkAquaSecondary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 40.dp)
        )

        // Stacked Paper Cards Representation
        Box(
            modifier = Modifier
                .size(width = 110.dp, height = 135.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(18.dp),
                    ambientColor = Color.Black.copy(alpha = 0.05f)
                )
                .background(Color.White, RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header avatar & mock line
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(Color(0xFF80DEEA), CircleShape)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(4.dp)
                                .background(Color(0xFFE2E8F0), RoundedCornerShape(2.dp))
                        )
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height(4.dp)
                                .background(Color(0xFFE2E8F0), RoundedCornerShape(2.dp))
                        )
                    }
                }

                // Mock Content Card Block
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(Color(0xFFE0F7FA), RoundedCornerShape(10.dp))
                )
            }
        }

        // Floating Action Plus Badge
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 36.dp, bottom = 12.dp)
                .size(44.dp)
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    spotColor = DarkAquaPrimary.copy(alpha = 0.4f)
                )
                .background(DarkAquaGradient, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}


// =====================================================
// Loading
// =====================================================

@Composable
private fun PortfolioLoadingContent(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = DarkAquaSecondary,
            strokeWidth = 4.dp
        )
    }
}


// =====================================================
// External URL Helper
// =====================================================

private fun openExternalUrl(

    url: String?,

    onOpen: (Uri) -> Unit
) {

    if (url.isNullOrBlank()) {
        return
    }

    runCatching {

        Uri.parse(url)

    }.getOrNull()
        ?.let(onOpen)
}