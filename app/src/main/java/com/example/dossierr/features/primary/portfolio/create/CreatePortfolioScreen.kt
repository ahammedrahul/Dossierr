package com.example.dossierr.features.primary.portfolio.create

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dossierr.domain.model.Portfolio

// Dark Aqua Theme Colors
private val DarkAquaPrimary = Color(0xFF0083B0)
private val DarkAquaSecondary = Color(0xFF00B4DB)

private val DarkAquaGradient = Brush.horizontalGradient(
    colors = listOf(
        DarkAquaPrimary,
        DarkAquaPrimary
    )
)

private val DisabledGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFFCFD8DC),
        Color(0xFFE0E0E0)
    )
)

@Composable
fun CreatePortfolioScreen(
    onBackClick: () -> Unit,
    onPortfolioCreated: (Portfolio) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CreatePortfolioViewModel = hiltViewModel()
) {
    // =================================================
    // UI State
    // =================================================

    val uiState by viewModel
        .uiState
        .collectAsStateWithLifecycle()

    // =================================================
    // Portfolio Created Listener
    // =================================================

    LaunchedEffect(
        uiState.isSuccess,
        uiState.createdPortfolio
    ) {
        if (!uiState.isSuccess) return@LaunchedEffect

        val createdPortfolio = uiState.createdPortfolio ?: return@LaunchedEffect

        viewModel.clearSuccess()
        onPortfolioCreated(createdPortfolio)
    }

    // =================================================
    // Main UI Layout
    // =================================================

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {

            Spacer(modifier = Modifier.height(12.dp))

            // =================================================
            // Top Illustration Graphics
            // =================================================

            HeaderIllustration()

            Spacer(modifier = Modifier.height(24.dp))

            // =================================================
            // Centered Header & Description
            // =================================================

            Text(
                text = "Create your portfolio",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Build your professional portfolio based on your needs and showcase your work, skills, experience, and achievements.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Subtle Sparkle Divider Line
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(1.dp)
                        .background(Color(0xFFE2E8F0))
                )
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = DarkAquaSecondary,
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .size(14.dp)
                )
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(1.dp)
                        .background(Color(0xFFE2E8F0))
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // =================================================
            // Option Cards Selection Group
            // =================================================

            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                CreationOptionCard(
                    title = "Recommended Setup",
                    description = "Smart sections tailored automatically to your profession.",
                    icon = Icons.Outlined.AutoAwesome,
                    isSelected = uiState.selectedOption == PortfolioCreationOption.RECOMMENDED,
                    onClick = {
                        viewModel.selectOption(PortfolioCreationOption.RECOMMENDED)
                    }
                )

                CreationOptionCard(
                    title = "Custom Setup",
                    description = "Handpick and structure your sections from scratch.",
                    icon = Icons.Outlined.Tune,
                    isSelected = uiState.selectedOption == PortfolioCreationOption.CUSTOM,
                    onClick = {
                        viewModel.selectOption(PortfolioCreationOption.CUSTOM)
                    }
                )
            }
        }

        // =================================================
        // Bottom Action Buttons
        // =================================================

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Error Message Banner
            uiState.errorMessage?.let { error ->
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }

            // Primary Dark Aqua Gradient Button
            val isButtonEnabled = uiState.selectedOption != null && !uiState.isCreating

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(if (isButtonEnabled) DarkAquaGradient else DisabledGradient)
                    .then(
                        if (isButtonEnabled) {
                            Modifier.clickable { viewModel.createPortfolio() }
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.isCreating) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Creating...",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(16.dp)
                                .background(Color.White.copy(alpha = 0.4f))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Create Portfolio",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            // Cancel / Back Button
            OutlinedButton(
                onClick = onBackClick,
                enabled = !uiState.isCreating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(50.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color(0xFF64748B)
                )
            }
        }
    }
}

// =====================================================
// Illustration Graphic Component
// =====================================================

@Composable
private fun HeaderIllustration() {
    Box(
        modifier = Modifier
            .size(160.dp),
        contentAlignment = Alignment.Center
    ) {
        // Light Cyan Outer Soft Circle Background
        Box(
            modifier = Modifier
                .size(140.dp)
                .background(Color(0xFFEBF8FA), CircleShape)
        )

        // Sparkle Accent Top Left
        Icon(
            imageVector = Icons.Outlined.Star,
            contentDescription = null,
            tint = DarkAquaSecondary,
            modifier = Modifier
                .size(16.dp)
                .align(Alignment.TopStart)
                .padding(start = 12.dp, top = 20.dp)
        )

        // Sparkle Accent Right
        Icon(
            imageVector = Icons.Outlined.AutoAwesome,
            contentDescription = null,
            tint = DarkAquaSecondary,
            modifier = Modifier
                .size(18.dp)
                .align(Alignment.CenterEnd)
        )

        // Center Stacked Document Graphic Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier
                .width(90.dp)
                .height(115.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(Color(0xFFE0F7FA), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        tint = DarkAquaPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(5.dp)
                        .background(Color(0xFFE2E8F0), RoundedCornerShape(4.dp))
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(5.dp)
                        .background(Color(0xFFE2E8F0), RoundedCornerShape(4.dp))
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .background(Color(0xFFE0F7FA), RoundedCornerShape(8.dp))
                )
            }
        }

        // Overlapping Gradient Floating Action Badge '+'
        Box(
            modifier = Modifier
                .size(38.dp)
                .align(Alignment.BottomEnd)
                .padding(end = 8.dp, bottom = 8.dp)
                .clip(CircleShape)
                .background(DarkAquaGradient)
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// =====================================================
// Creation Option Card Component
// =====================================================

@Composable
private fun CreationOptionCard(
    title: String,
    description: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) DarkAquaPrimary else Color(0xFFE2E8F0),
        label = "BorderColor"
    )

    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) 2.dp else 1.dp,
        label = "BorderWidth"
    )

    val containerColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        label = "ContainerColor"
    )

    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = containerColor
        ),
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (isSelected) Color(0xFFB2EBF2) else Color(0xFFF1F5F9),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) DarkAquaPrimary else Color(0xFF64748B),
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B),
                    lineHeight = 18.sp
                )
            }

            Icon(
                imageVector = if (isSelected) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = if (isSelected) "Selected" else "Unselected",
                tint = if (isSelected) DarkAquaPrimary else Color(0xFFCBD5E1),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}