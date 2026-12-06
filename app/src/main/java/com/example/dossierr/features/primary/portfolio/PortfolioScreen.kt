package com.example.dossierr.features.primary.portfolio

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import com.example.dossierr.domain.model.Certificate
import com.example.dossierr.domain.model.Education
import com.example.dossierr.domain.model.Portfolio
import com.example.dossierr.domain.model.PortfolioSectionType
import com.example.dossierr.domain.model.ProfileLinkStatus
import com.example.dossierr.domain.model.PublicUserSummary
import com.example.dossierr.domain.model.User
import com.example.dossierr.domain.model.WorkItem
import com.example.dossierr.app.navigation.LocalAppSnackbarHostState
import com.example.dossierr.features.primary.portfolio.components.PortfolioHeader
import com.example.dossierr.features.primary.portfolio.components.PortfolioLinkCard
import com.example.dossierr.features.primary.portfolio.components.PortfolioHeaderUiState
import com.example.dossierr.features.primary.portfolio.sections.certificates.CertificatesSection
import com.example.dossierr.features.primary.portfolio.sections.education.EducationSection
import com.example.dossierr.features.primary.portfolio.sections.work.WorkSection
import com.example.dossierr.features.primary.shared.media.ImageAction
import com.example.dossierr.features.primary.shared.media.ImageCropType
import com.example.dossierr.features.shared.media.PortfolioImageViewModel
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
        DarkAquaPrimary
    )
)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioScreen(
    modifier: Modifier = Modifier,
    targetUserId: String? = null,
    isPublicView: Boolean = false,
    onUserSelected: (String) -> Unit = {},

    viewModel: PortfolioViewModel =
        hiltViewModel(),

    imageViewModel: PortfolioImageViewModel =
        hiltViewModel(),

    // =================================================
    // Navigation
    // =================================================

    onAddWorkClick: (String) -> Unit = {},

    onAddEducationClick: (String) -> Unit = {},

    onAddCertificateClick: (String) -> Unit = {},

    onEditCertificateClick: (Certificate) -> Unit = {},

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

    onScrollDirectionChange: (Boolean) -> Unit = {}
) {

    // =================================================
    // Lifecycle
    // =================================================




    // =================================================
    // Initial Load
    // =================================================

    LaunchedEffect(targetUserId) {
        viewModel.loadCurrentUser(targetUserId = targetUserId)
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
    val snackbarHostState = LocalAppSnackbarHostState.current
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(targetUserId, isPublicView, uiState.isLoading, uiState.hasPortfolio, lifecycleOwner) {
        if (isPublicView && !targetUserId.isNullOrBlank() && !uiState.isLoading && uiState.hasPortfolio) {
            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                delay(40_000L)
                viewModel.recordPortfolioVisit(targetUserId)
            }
        }
    }

    LaunchedEffect(uiState.linkRequestMessage) {
        uiState.linkRequestMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearLinkRequestMessage()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearErrorMessage()
        }
    }

    //mdeia

    val imageUiState by imageViewModel
        .uiState
        .collectAsStateWithLifecycle()

    var currentPortfolio by remember {
        mutableStateOf<Portfolio?>(null)
    }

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

//                        currentPortfolio?.let { portfolio ->
                        uiState.portfolio?.let { portfolio ->

                            imageViewModel.uploadCoverImage(
                                portfolio = portfolio,
                                imageUri = croppedUri,
                                onPortfolioUpdated = { updatedPortfolio ->

                                    viewModel.updatePortfolio(
                                        updatedPortfolio
                                    )
                                }
                            )
                        }

                    }

                    ImageCropType.PROFILE -> {

//                        currentPortfolio?.let { portfolio ->
                        uiState.portfolio?.let { portfolio ->

                            imageViewModel.uploadProfileImage(
                                portfolio = portfolio,
                                imageUri = croppedUri,
                                onPortfolioUpdated = { updatedPortfolio ->

                                    viewModel.updatePortfolio(
                                        updatedPortfolio
                                    )
                                }
                            )
                        }
                    }

                    null -> {
                        // No image operation is pending.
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

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = {
            viewModel.loadCurrentUser(
                forceRefresh = true,
                targetUserId = targetUserId
            )
        },
        modifier = Modifier.fillMaxSize()
    ) {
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
                modifier = modifier,
                message = if (isPublicView) {
                    "This user hasn't added a portfolio yet."
                } else {
                    uiState.errorMessage ?: "Your portfolio couldn't be prepared. Pull down to try again."
                }
            )
        }


        // =================================================
        // Portfolio Exists
        // =================================================

        else -> {

            val portfolio =
                uiState.portfolio
                    ?: return@PullToRefreshBox

//            currentPortfolio = portfolio

            val user =
                uiState.user
                    ?: return@PullToRefreshBox


            Box(
                modifier = Modifier.fillMaxSize()
            ) {

                PortfolioContent(

                    user =
                        user,

                    portfolio =
                        portfolio,
                    isOwner =
                        !isPublicView && user.id == portfolio.userId,
                    isPublicView =
                        isPublicView,
                    linkedPeopleCount = uiState.linkedPeopleCount,
                    linkedPeopleAvatars = uiState.linkedPeopleAvatars,
                    recentLinkedUsers = uiState.recentLinkedUsers,
                    linkStatus = uiState.linkStatus,
                    requestSent = uiState.linkRequestSent,
                    isSendingLinkRequest = uiState.isSendingLinkRequest,
                    onSendLinkRequest = { viewModel.sendPortfolioLinkRequest(portfolio.userId) },
                    onUnlinkProfile = { viewModel.unlinkPortfolioUser(portfolio.userId) },
                    onLinkedPeopleClick = {
                        val firstUser = uiState.recentLinkedUsers.firstOrNull()
                        if (firstUser != null) {
                            onUserSelected(firstUser.id)
                        }
                    },
                    onLinkedUserClick = onUserSelected,
                    onScrollDirectionChange = onScrollDirectionChange,
                    imageViewModel =
                        imageViewModel,

                    onPortfolioUpdated = { updatedPortfolio ->

                        viewModel.updatePortfolio(
                            updatedPortfolio
                        )
                    },

                    visibleSections =
                        uiState.visibleSections,

                    workItems =
                        uiState.filteredWorkItems,
                    educationItems = uiState.visibleEducationItems,
                    onAddCertificateClick = onAddCertificateClick,
                    onEditCertificateClick = onEditCertificateClick,
                    isPortfolioLiked = uiState.isPortfolioLiked,

                    modifier =
                        modifier,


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

                    // =========================================
                    // Add Work
                    // =========================================

                    onAddWorkClick = { requestedPortfolioId ->
                        if (requestedPortfolioId.isBlank()) {
                            viewModel.ensurePortfolioCreated { createdPortfolio ->
                                createdPortfolio?.id
                                    ?.takeIf(String::isNotBlank)
                                    ?.let(onAddWorkClick)
                            }
                        } else {
                            onAddWorkClick(requestedPortfolioId)
                        }
                    },

                    onAddEducationClick = { requestedPortfolioId ->
                        if (requestedPortfolioId.isBlank()) {
                            viewModel.ensurePortfolioCreated { createdPortfolio ->
                                createdPortfolio?.id
                                    ?.takeIf(String::isNotBlank)
                                    ?.let(onAddEducationClick)
                            }
                        } else {
                            onAddEducationClick(requestedPortfolioId)
                        }
                    },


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

                    onPortfolioLikeClick = {
                        viewModel.togglePortfolioLike()
                    },

                    onLikeClick = { workItem ->
                        viewModel.toggleWorkLike(workItem.id)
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

                if (imageUiState.isSaving) {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Color.Black.copy(alpha = 0.35f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            CircularProgressIndicator(
                                color = DarkAquaSecondary
                            )

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            Text(
                                text = "Updating image...",
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

        }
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
    isPublicView: Boolean = false,
    linkedPeopleCount: Int,
    linkedPeopleAvatars: List<String> = emptyList(),
    recentLinkedUsers: List<PublicUserSummary> = emptyList(),
    linkStatus: ProfileLinkStatus = ProfileLinkStatus.NOT_LINKED,
    requestSent: Boolean,
    isSendingLinkRequest: Boolean,
    onSendLinkRequest: () -> Unit,
    onUnlinkProfile: () -> Unit,
    onLinkedPeopleClick: (() -> Unit)? = null,
    onLinkedUserClick: (String) -> Unit = {},
    onScrollDirectionChange: (Boolean) -> Unit,
    imageViewModel: PortfolioImageViewModel,

    visibleSections:
    List<PortfolioSectionType>,

    workItems:
    List<WorkItem>,
    educationItems: List<Education>,

    onEditCoverClick: () -> Unit,

    onEditProfileClick: () -> Unit,
    onPortfolioUpdated: (Portfolio) -> Unit,

    onAddWorkClick: (String) -> Unit,

    onAddEducationClick: (String) -> Unit,
    onAddCertificateClick: (String) -> Unit,
    onEditCertificateClick: (Certificate) -> Unit,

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

    onPortfolioLikeClick: () -> Unit = {},

    onLikeClick:
        (WorkItem) -> Unit,

    onRepositoryClick:
        (WorkItem) -> Unit,

    onExternalLinkClick:
        (WorkItem) -> Unit,

    isPortfolioLiked: Boolean = false,

    modifier: Modifier = Modifier
) {

    // =================================================
    // Context
    // =================================================

    val context = LocalContext.current

    // =================================================
    // Header UI State
    // =================================================

    val headerUiState = remember(portfolio, isPortfolioLiked, linkedPeopleCount, linkedPeopleAvatars, recentLinkedUsers) {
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

            isLiked =
                isPortfolioLiked,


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
                isOwner,

            linkedPeopleCount = linkedPeopleCount,

            linkedPeopleAvatars = linkedPeopleAvatars,

            recentLinkedUsers = recentLinkedUsers
        )
    }


    // =================================================
    // Portfolio UI
    // =================================================

    val listState = rememberLazyListState()
    LaunchedEffect(listState) {
        var previousPosition: Int? = null
        var previousDirection: Boolean? = null
        snapshotFlow {
            listState.isScrollInProgress to
                (listState.firstVisibleItemIndex * 100_000 + listState.firstVisibleItemScrollOffset)
        }.collect { (isUserScrolling, position) ->
            if (!isUserScrolling) {
                previousPosition = position
                return@collect
            }
            val previous = previousPosition
            if (previous != null && position != previous) {
                val isScrollingUp = position < previous
                if (previousDirection != isScrollingUp) {
                    onScrollDirectionChange(isScrollingUp)
                    previousDirection = isScrollingUp
                }
            }
            previousPosition = position
        }
    }

    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val screenBackgroundBrush = if (isDarkTheme) {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.background
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0xFFE0F4FA),
                Color(0xFFF0F9FB),
                Color(0xFFF7FCFE),
                Color(0xFFFFFFFF)
            )
        )
    }

    LazyColumn(
        state = listState,
        modifier =
            modifier
                .fillMaxSize()
                .background(screenBackgroundBrush),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            top = 0.dp,
            bottom = if (isPublicView || !isOwner) 24.dp else 128.dp
        ),
        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        // =================================================
        // Portfolio Header
        // =================================================

        item {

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

                            imageViewModel.removeCoverImage(
                                portfolio = portfolio,
                                onPortfolioUpdated = { updatedPortfolio ->

                                    onPortfolioUpdated(
                                        updatedPortfolio
                                    )
                                }
                            )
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

                            imageViewModel.removeProfileImage(
                                portfolio = portfolio,
                                onPortfolioUpdated = { updatedPortfolio ->

                                    onPortfolioUpdated(
                                        updatedPortfolio
                                    )
                                }
                            )
                        }
                    }
                },

                onLikeClick = onPortfolioLikeClick,

                onLinkedPeopleClick = { onLinkedPeopleClick?.invoke() },

                onLinkedUserClick = onLinkedUserClick,

                onShareClick = {
                    kotlin.runCatching {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "Check out ${user.fullName}'s portfolio on Dossierr!")
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, null)
                        context.startActivity(shareIntent)
                    }
                }
            )
        }

        // =================================================
        // Linked People Action (Visitor Only)
        // =================================================

        if (!isOwner) {
            item {
                PortfolioLinkCard(
                    isOwner = false,
                    linkedPeopleCount = linkedPeopleCount,
                    linkedPeopleAvatars = linkedPeopleAvatars,
                    recentLinkedUsers = recentLinkedUsers,
                    linkStatus = linkStatus,
                    requestSent = requestSent,
                    isSendingRequest = isSendingLinkRequest,
                    onSendRequest = onSendLinkRequest,
                    onUnlinkProfile = onUnlinkProfile,
                    onCardClick = onLinkedPeopleClick,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // =================================================
        // Education Section (Always Present)
        // =================================================

        if (isOwner || educationItems.isNotEmpty()) item(
            key = "education_section"
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                EducationSection(
                    educationItems = educationItems,
                    isOwner = isOwner,
                    onAddEducationClick = {
                        onAddEducationClick(portfolio.id)
                    },
                    onEducationClick = { },
                    onDocumentClick = onDocumentClick,
                    onUpdateEducationClick = onUpdateEducationClick,
                    onDeleteEducationClick = onDeleteEducationClick
                )
            }
        }

        // =================================================
        // Projects Section (Always Present)
        // =================================================

        if (isOwner || workItems.isNotEmpty()) item(
            key = "projects_section"
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                WorkSection(
                    title = "Projects",
                    workItems = workItems,
                    isOwner = isOwner,
                    profession = portfolio.profession,
                    onAddWorkClick = {
                        onAddWorkClick(portfolio.id)
                    },
                    onWorkItemClick = onWorkItemClick,
                    onLikeClick = onLikeClick,
                    onRepositoryClick = onRepositoryClick,
                    onExternalLinkClick = onExternalLinkClick,
                    onUpdateWorkClick = onUpdateWorkClick,
                    onDeleteWorkClick = onDeleteWorkClick
                )
            }
        }

        item(key = "certificates_section") {
            CertificatesSection(
                userId = portfolio.userId,
                isOwner = isOwner,
                onAddCertificateClick = onAddCertificateClick,
                onEditCertificateClick = onEditCertificateClick,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // =================================================
        // Other Configured Portfolio Sections
        // =================================================

        val otherSections = visibleSections.filter {
            it != PortfolioSectionType.WORK &&
            it != PortfolioSectionType.PROJECTS &&
            it != PortfolioSectionType.EDUCATION &&
            it != PortfolioSectionType.ABOUT
        }

        otherSections.forEach { sectionType ->
            when (sectionType) {
                PortfolioSectionType.SKILLS -> {
                    // Connected later
                }
                PortfolioSectionType.EXPERIENCE -> {
                    // Connected later
                }
                PortfolioSectionType.CERTIFICATIONS -> {
                    // Connected later
                }
                PortfolioSectionType.ACHIEVEMENTS -> {
                    // Connected later
                }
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
    modifier: Modifier = Modifier,
    message: String
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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
                text = "No portfolio yet",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )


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