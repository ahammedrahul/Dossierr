package com.example.dossierr.features.support.onboarding.steps.experience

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ExperienceStepScreen(
    experienceLevel: String,
    experienceLevelError: String?,
    isLoading: Boolean,
    onExperienceLevelChange: (String) -> Unit,
    onComplete: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val experienceLevels = listOf(
        ExperienceLevel(
            title = "Student",
            description = "Currently learning and building your core skill set."
        ),
        ExperienceLevel(
            title = "Beginner",
            description = "Starting your journey and seeking early opportunities."
        ),
        ExperienceLevel(
            title = "Intermediate",
            description = "Have practical experience and completed real projects."
        ),
        ExperienceLevel(
            title = "Experienced",
            description = "Possess strong professional background and domain expertise."
        ),
        ExperienceLevel(
            title = "Expert",
            description = "Highly seasoned professional with deep industry mastery."
        )
    )

    // Premium Color System
    val pureWhite = MaterialTheme.colorScheme.background
    val darkText = MaterialTheme.colorScheme.onBackground
    val mutedText = MaterialTheme.colorScheme.onSurfaceVariant
    val lightBorder = MaterialTheme.colorScheme.outline
    val primaryAqua = MaterialTheme.colorScheme.primary

    val darkAquaGradient = Brush.horizontalGradient(
        colors = listOf(primaryAqua, primaryAqua)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(pureWhite)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // =================================================
        // Header
        // =================================================
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "What's your experience level?",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ),
                color = darkText
            )

            Text(
                text = "Choose the option that best represents your professional standing.",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                color = mutedText
            )
        }

        // =================================================
        // Experience Options
        // =================================================
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            experienceLevels.forEach { level ->
                val isSelected = experienceLevel.equals(level.title, ignoreCase = true)

                ExperienceLevelItem(
                    title = level.title,
                    description = level.description,
                    selected = isSelected,
                    primaryAqua = primaryAqua,
                    lightBorder = lightBorder,
                    darkText = darkText,
                    mutedText = mutedText,
                    onClick = { onExperienceLevelChange(level.title) }
                )
            }
        }

        // Error Message
        experienceLevelError?.let { error ->
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = Color(0xFFD92D20),
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // =================================================
        // Bottom Navigation Controls
        // =================================================
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(
                onClick = onBack,
                enabled = !isLoading,
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, lightBorder, RoundedCornerShape(14.dp))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = darkText,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (!isLoading) darkAquaGradient
                        else Brush.linearGradient(listOf(Color(0xFF98A2B3), Color(0xFF98A2B3)))
                    )
                    .clickable(enabled = !isLoading, onClick = onComplete),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = pureWhite,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Completing...",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = pureWhite
                        )
                    } else {
                        Text(
                            text = "Complete Profile",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = pureWhite
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = null,
                            tint = pureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ExperienceLevelItem(
    title: String,
    description: String,
    selected: Boolean,
    primaryAqua: Color,
    lightBorder: Color,
    darkText: Color,
    mutedText: Color,
    onClick: () -> Unit
) {
    val containerBg = if (selected) primaryAqua.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface
    val borderColor = if (selected) primaryAqua else lightBorder

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(containerBg)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = primaryAqua,
                    unselectedColor = Color(0xFF98A2B3)
                )
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = if (selected) primaryAqua else darkText
                )

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    ),
                    color = mutedText
                )
            }
        }
    }
}

private data class ExperienceLevel(
    val title: String,
    val description: String
)