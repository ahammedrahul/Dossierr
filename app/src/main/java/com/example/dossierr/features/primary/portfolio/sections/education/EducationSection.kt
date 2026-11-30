package com.example.dossierr.features.primary.portfolio.sections.education

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dossierr.domain.model.Education
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

private val PureWhite = Color(0xFFFFFFFF)
private val LightBorder = Color(0xFFE2E8F0)

private val DarkAquaSecondary = Color(0xFF006494)

private val DarkAquaGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFF0083B0),
        Color(0xFF0083B0),
        Color(0xFF0083B0)
    )
)

private const val INFINITE_PAGE_COUNT_MULTIPLIER = 1000
private const val AUTO_SLIDE_DURATION_MS = 3500L

@Composable
fun EducationSection(
    educationItems: List<Education>,
    onAddEducationClick: () -> Unit,
    onEducationClick: (Education) -> Unit,
    onDocumentClick: (String) -> Unit,
    onUpdateEducationClick: (Education) -> Unit,
    onDeleteEducationClick: (Education) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Education",
    isOwner: Boolean = true
) {
    val visibleEducationItems = remember(educationItems) {
        educationItems.filter { it.isVisible }.sortedBy { it.displayOrder }
    }

    val itemCount = visibleEducationItems.size

    val initialPage = remember(itemCount) {
        if (itemCount > 0) (itemCount * INFINITE_PAGE_COUNT_MULTIPLIER) / 2 else 0
    }

    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { if (itemCount > 0) itemCount * INFINITE_PAGE_COUNT_MULTIPLIER else 0 }
    )

    val isPressed by pagerState.interactionSource.collectIsPressedAsState()
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()

    var slideProgress by remember { mutableFloatStateOf(0f) }

    // =========================================================================
    // Bulletproof Auto-Slide Engine using Continuous Snapshot Flow
    // =========================================================================
    LaunchedEffect(pagerState, itemCount) {
        if (itemCount <= 1) return@LaunchedEffect

        // Resets progress smoothly whenever user lands on a new settled page
        snapshotFlow { pagerState.settledPage }.collectLatest {
            slideProgress = 0f
            val stepDelay = 50L
            val totalSteps = (AUTO_SLIDE_DURATION_MS / stepDelay).toInt()

            var currentStep = 0
            while (currentStep < totalSteps) {
                delay(stepDelay)

                val isUserInteracting = isPressed || isDragged || pagerState.isScrollInProgress
                if (!isUserInteracting) {
                    currentStep++
                    slideProgress = currentStep.toFloat() / totalSteps
                }
            }

            // Slide forward only if user is not actively touching/dragging
            if (!isPressed && !isDragged && !pagerState.isScrollInProgress) {
                pagerState.animateScrollToPage(
                    page = pagerState.currentPage + 1,
                    animationSpec = tween(durationMillis = 700)
                )
            }
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = slideProgress,
        animationSpec = tween(durationMillis = 50, easing = LinearEasing),
        label = "slideProgress"
    )

    if (!isOwner && visibleEducationItems.isEmpty()) {
        return
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Outlined.School,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title.ifBlank { "Education" },
                modifier = Modifier.weight(1f).padding(start = 8.dp),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            if (isOwner && visibleEducationItems.isNotEmpty()) {
                TextButton(
                    onClick = onAddEducationClick,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = "Add Education +",
                        color = Color(0xFF00B4D8),
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        if (visibleEducationItems.isEmpty()) {
            if (isOwner) {
                EducationEmptyState(
                    onAddEducationClick = onAddEducationClick
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(0.dp),
                    pageSpacing = 0.dp,
                    beyondViewportPageCount = 1,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val actualIndex = page % itemCount
                    val education = visibleEducationItems[actualIndex]

                    Box(modifier = Modifier.fillMaxWidth()) {
                        EducationCard(
                            education = education,
                            onClick = { onEducationClick(education) },
                            onDocumentClick = onDocumentClick,
                            onUpdateClick = { onUpdateEducationClick(education) },
                            onDeleteClick = { onDeleteEducationClick(education) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (itemCount > 1) {
                    Spacer(modifier = Modifier.height(14.dp))

                    val selectedIndex = pagerState.settledPage % itemCount

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        visibleEducationItems.indices.forEach { index ->
                            val isSelected = selectedIndex == index
                            val width by animateDpAsState(
                                targetValue = if (isSelected) 28.dp else 6.dp,
                                animationSpec = tween(durationMillis = 300),
                                label = "indicatorWidth"
                            )

                            Box(
                                modifier = Modifier
                                    .size(width = width, height = 5.dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(Color(0xFFCBD5E1))
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(animatedProgress)
                                            .clip(RoundedCornerShape(50.dp))
                                            .background(DarkAquaSecondary)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EducationEmptyState(
    onAddEducationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onAddEducationClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkTheme) MaterialTheme.colorScheme.surface.copy(alpha = 0.85f) else Color.White
        ),
        border = BorderStroke(
            1.dp,
            if (isDarkTheme) Color.White.copy(alpha = 0.14f) else Color(0xFFE2E8F0)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0F4FA)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.School,
                    contentDescription = null,
                    tint = Color(0xFF0083B0),
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "No education details added yet",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Add your degrees, certifications, and academic accomplishments to highlight your qualifications.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF0083B0), Color(0xFF00B4DB))
                        )
                    )
                    .clickable(onClick = onAddEducationClick)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Education",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Add Education",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}