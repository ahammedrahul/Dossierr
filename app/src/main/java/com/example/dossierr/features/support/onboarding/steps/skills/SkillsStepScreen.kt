package com.example.dossierr.features.support.onboarding.steps.skills

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsStepScreen(
    skills: List<String>,
    skillsError: String?,
    onAddSkill: (String) -> Unit,
    onRemoveSkill: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var skillInput by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    // Premium Color Palette
    val pureWhite = MaterialTheme.colorScheme.background
    val darkText = MaterialTheme.colorScheme.onBackground
    val mutedText = MaterialTheme.colorScheme.onSurfaceVariant
    val lightBorder = MaterialTheme.colorScheme.outline
    val primaryAqua = MaterialTheme.colorScheme.primary

    val darkAquaGradient = Brush.horizontalGradient(
        colors = listOf(primaryAqua, primaryAqua)
    )

    val suggestedSkills = listOf(
        "Kotlin", "Jetpack Compose", "Android", "MERN Stack",
        "React", "Node.js", "UI/UX Design", "Git", "Firebase"
    )

    fun addCurrentSkill(skillToAdd: String = skillInput) {
        val trimmed = skillToAdd.trim()
        if (trimmed.isNotEmpty() && !skills.contains(trimmed)) {
            onAddSkill(trimmed)
            skillInput = ""
            focusManager.clearFocus()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(pureWhite)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // =================================================
        // Header
        // =================================================
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "What are your skills?",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ),
                color = darkText
            )

            Text(
                text = "Add skills that best represent your technical abilities and strengths.",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                color = mutedText
            )
        }

        // =================================================
        // Skill Input Field
        // =================================================
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = skillInput,
                onValueChange = { skillInput = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Add Skill") },
                placeholder = { Text("e.g. Kotlin or Jetpack Compose", color = Color(0xFF98A2B3)) },
                singleLine = true,
                isError = skillsError != null,
                shape = RoundedCornerShape(14.dp),
                trailingIcon = {
                    if (skillInput.isNotBlank()) {
                        TextButton(
                            onClick = { addCurrentSkill() },
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Text(
                                text = "Add",
                                color = primaryAqua,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { addCurrentSkill() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = pureWhite,
                    unfocusedContainerColor = pureWhite,
                    focusedBorderColor = primaryAqua,
                    unfocusedBorderColor = lightBorder,
                    focusedLabelColor = primaryAqua,
                    unfocusedLabelColor = Color(0xFF475467),
                    focusedTextColor = darkText,
                    unfocusedTextColor = darkText
                )
            )

            skillsError?.let { error ->
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = Color(0xFFD92D20),
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }

        // =================================================
        // Selected Skills Display
        // =================================================
        if (skills.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Selected Skills (${skills.size})",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = darkText
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    skills.forEach { skill ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFE0F7FA).copy(alpha = 0.5f))
                                .border(1.dp, primaryAqua.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = skill,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = primaryAqua
                            )

                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(primaryAqua.copy(alpha = 0.15f))
                                    .clickable { onRemoveSkill(skill) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Remove $skill",
                                    tint = primaryAqua,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // =================================================
        // Quick Add Suggestions
        // =================================================
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Quick Add Suggestions",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                ),
                color = darkText
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestedSkills.filter { !skills.contains(it) }.forEach { suggestion ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, lightBorder, RoundedCornerShape(20.dp))
                            .clickable { addCurrentSkill(suggestion) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Add $suggestion",
                            tint = mutedText,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = suggestion,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            ),
                            color = darkText
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // =================================================
        // Navigation Controls
        // =================================================
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(
                onClick = onBack,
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
                    .background(darkAquaGradient)
                    .clickable(onClick = onNext),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Continue",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = pureWhite
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = pureWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}