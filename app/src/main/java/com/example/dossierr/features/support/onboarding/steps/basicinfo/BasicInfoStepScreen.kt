package com.example.dossierr.features.support.onboarding.steps.basicinfo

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
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.Profession


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasicInfoStepScreen(

    // =================================================
    // Basic Information
    // =================================================

    headline: String,

    bio: String,

    location: String,


    // =================================================
    // Category & Profession
    // =================================================

    selectedCategory: Category?,

    profession: Profession?,

    availableProfessions: List<Profession>,


    // =================================================
    // Validation Errors
    // =================================================

    headlineError: String?,

    categoryError: String?,

    professionError: String?,


    // =================================================
    // Value Change Callbacks
    // =================================================

    onHeadlineChange: (String) -> Unit,

    onBioChange: (String) -> Unit,

    onLocationChange: (String) -> Unit,

    onCategoryChange: (Category) -> Unit,

    onProfessionChange: (Profession) -> Unit,


    // =================================================
    // Navigation
    // =================================================

    onNext: () -> Unit,

    onBack: () -> Unit,


    // =================================================
    // Modifier
    // =================================================

    modifier: Modifier = Modifier

) {

    // =================================================
    // Dropdown State
    // =================================================

    var categoryMenuExpanded by
    remember {
        mutableStateOf(false)
    }

    var professionMenuExpanded by
    remember {
        mutableStateOf(false)
    }


    // =================================================
    // Color Tokens
    // =================================================

    val pureWhite =
        Color(0xFFFFFFFF)

    val darkText =
        Color(0xFF101828)

    val mutedText =
        Color(0xFF667085)

    val lightBorder =
        Color(0xFFEAECF0)

    val primaryAqua =
        Color(0xFF006494)


    // =================================================
    // Gradient
    // =================================================

    val darkAquaGradient =
        Brush.horizontalGradient(

            colors =
                listOf(

                    Color(0xFF003554),

                    Color(0xFF006494),

                    Color(0xFF00A8E8)
                )
        )


    // =================================================
    // Main Screen
    // =================================================

    Column(

        modifier =
            modifier
                .fillMaxSize()
                .background(
                    pureWhite
                )
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(
                    horizontal = 20.dp,
                    vertical = 16.dp
                ),

        verticalArrangement =
            Arrangement.spacedBy(
                16.dp
            )

    ) {


        // =================================================
        // Header
        // =================================================

        Column(

            verticalArrangement =
                Arrangement.spacedBy(
                    4.dp
                )

        ) {

            Text(

                text =
                    "Tell us about yourself",

                style =
                    MaterialTheme
                        .typography
                        .headlineSmall
                        .copy(

                            fontWeight =
                                FontWeight.Bold,

                            fontSize =
                                22.sp
                        ),

                color =
                    darkText
            )


            Text(

                text =
                    "Add your professional details so others can understand what you do.",

                style =
                    MaterialTheme
                        .typography
                        .bodyMedium
                        .copy(
                            fontSize = 13.sp
                        ),

                color =
                    mutedText
            )
        }


        // =================================================
        // Professional Headline
        // =================================================

        CustomStyledTextField(

            value =
                headline,

            onValueChange =
                onHeadlineChange,

            label =
                "Professional Headline",

            placeholder =
                "e.g. Building modern Android applications",

            isError =
                headlineError != null
        )


        headlineError?.let {

            ErrorMessage(
                text = it
            )
        }


        // =================================================
        // Professional Field / Category
        // =================================================

        Column(

            verticalArrangement =
                Arrangement.spacedBy(
                    4.dp
                )

        ) {

            Text(

                text =
                    "Professional Field",

                style =
                    MaterialTheme
                        .typography
                        .titleSmall
                        .copy(

                            fontWeight =
                                FontWeight.Bold,

                            fontSize =
                                14.sp
                        ),

                color =
                    darkText
            )


            // =================================================
            // Category Dropdown
            // =================================================

            ExposedDropdownMenuBox(

                expanded =
                    categoryMenuExpanded,

                onExpandedChange = {

                    categoryMenuExpanded =
                        !categoryMenuExpanded
                },

                modifier =
                    Modifier.fillMaxWidth()

            ) {

                OutlinedTextField(

                    value =
                        selectedCategory
                            ?.displayName
                            .orEmpty(),

                    onValueChange = {},

                    modifier =
                        Modifier
                            .menuAnchor(
                                ExposedDropdownMenuAnchorType
                                    .PrimaryNotEditable
                            )
                            .fillMaxWidth(),

                    readOnly = true,

                    singleLine = true,

                    label = {

                        Text(
                            "Field Category"
                        )
                    },

                    placeholder = {

                        Text(

                            text =
                                "Select broad category",

                            color =
                                Color(
                                    0xFF98A2B3
                                )
                        )
                    },

                    trailingIcon = {

                        ExposedDropdownMenuDefaults
                            .TrailingIcon(

                                expanded =
                                    categoryMenuExpanded
                            )
                    },

                    isError =
                        categoryError != null,

                    shape =
                        RoundedCornerShape(
                            14.dp
                        ),

                    colors =
                        OutlinedTextFieldDefaults
                            .colors(

                                focusedContainerColor =
                                    pureWhite,

                                unfocusedContainerColor =
                                    pureWhite,

                                focusedBorderColor =
                                    primaryAqua,

                                unfocusedBorderColor =
                                    lightBorder,

                                focusedLabelColor =
                                    primaryAqua,

                                unfocusedLabelColor =
                                    Color(
                                        0xFF475467
                                    ),

                                focusedTextColor =
                                    darkText,

                                unfocusedTextColor =
                                    darkText,

                                focusedTrailingIconColor =
                                    primaryAqua
                            )
                )


                // =================================================
                // Category Menu
                // =================================================

                ExposedDropdownMenu(

                    expanded =
                        categoryMenuExpanded,

                    onDismissRequest = {

                        categoryMenuExpanded =
                            false
                    },

                    containerColor =
                        pureWhite

                ) {

                    Category.entries

                        .filter {

                            Profession
                                .getByCategory(
                                    it
                                )
                                .isNotEmpty()
                        }

                        .forEach { categoryOption ->

                            val isSelected =
                                selectedCategory ==
                                        categoryOption


                            DropdownMenuItem(

                                text = {

                                    Text(

                                        text =
                                            categoryOption
                                                .displayName,

                                        style =
                                            MaterialTheme
                                                .typography
                                                .bodyMedium
                                                .copy(

                                                    fontWeight =
                                                        if (
                                                            isSelected
                                                        ) {

                                                            FontWeight.Bold

                                                        } else {

                                                            FontWeight.Medium
                                                        }
                                                ),

                                        color =
                                            if (
                                                isSelected
                                            ) {

                                                primaryAqua

                                            } else {

                                                darkText
                                            }
                                    )
                                },


                                onClick = {

                                    onCategoryChange(
                                        categoryOption
                                    )

                                    categoryMenuExpanded =
                                        false

                                    professionMenuExpanded =
                                        false
                                },


                                modifier =
                                    Modifier.background(

                                        if (
                                            isSelected
                                        ) {

                                            Color(
                                                0xFFE0F7FA
                                            )
                                                .copy(
                                                    alpha = 0.5f
                                                )

                                        } else {

                                            Color.Transparent
                                        }
                                    )
                            )
                        }
                }
            }


            categoryError?.let {

                ErrorMessage(
                    text = it
                )
            }
        }


        // =================================================
        // Specific Profession
        // =================================================

        if (
            selectedCategory != null
        ) {

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(
                        4.dp
                    )

            ) {

                Text(

                    text =
                        "Specific Profession",

                    style =
                        MaterialTheme
                            .typography
                            .titleSmall
                            .copy(

                                fontWeight =
                                    FontWeight.Bold,

                                fontSize =
                                    14.sp
                            ),

                    color =
                        darkText
                )


                // =================================================
                // Profession Dropdown
                // =================================================

                ExposedDropdownMenuBox(

                    expanded =
                        professionMenuExpanded,

                    onExpandedChange = {

                        if (
                            availableProfessions
                                .isNotEmpty()
                        ) {

                            professionMenuExpanded =
                                !professionMenuExpanded
                        }
                    },

                    modifier =
                        Modifier.fillMaxWidth()

                ) {

                    OutlinedTextField(

                        value =
                            profession
                                ?.displayName
                                .orEmpty(),

                        onValueChange = {},

                        modifier =
                            Modifier
                                .menuAnchor(
                                    ExposedDropdownMenuAnchorType
                                        .PrimaryNotEditable
                                )
                                .fillMaxWidth(),

                        readOnly = true,

                        singleLine = true,

                        label = {

                            Text(
                                "Profession"
                            )
                        },

                        placeholder = {

                            Text(

                                text =
                                    "Select role in ${selectedCategory.displayName}",

                                color =
                                    Color(
                                        0xFF98A2B3
                                    )
                            )
                        },

                        trailingIcon = {

                            ExposedDropdownMenuDefaults
                                .TrailingIcon(

                                    expanded =
                                        professionMenuExpanded
                                )
                        },

                        isError =
                            professionError != null,

                        shape =
                            RoundedCornerShape(
                                14.dp
                            ),

                        colors =
                            OutlinedTextFieldDefaults
                                .colors(

                                    focusedContainerColor =
                                        pureWhite,

                                    unfocusedContainerColor =
                                        pureWhite,

                                    focusedBorderColor =
                                        primaryAqua,

                                    unfocusedBorderColor =
                                        lightBorder,

                                    focusedLabelColor =
                                        primaryAqua,

                                    unfocusedLabelColor =
                                        Color(
                                            0xFF475467
                                        ),

                                    focusedTextColor =
                                        darkText,

                                    unfocusedTextColor =
                                        darkText,

                                    focusedTrailingIconColor =
                                        primaryAqua
                                )
                    )


                    // =================================================
                    // Profession Menu
                    // =================================================

                    ExposedDropdownMenu(

                        expanded =
                            professionMenuExpanded,

                        onDismissRequest = {

                            professionMenuExpanded =
                                false
                        },

                        containerColor =
                            pureWhite

                    ) {

                        availableProfessions
                            .forEach { professionOption ->

                                val isSelected =
                                    profession ==
                                            professionOption


                                DropdownMenuItem(

                                    text = {

                                        Text(

                                            text =
                                                professionOption
                                                    .displayName,

                                            style =
                                                MaterialTheme
                                                    .typography
                                                    .bodyMedium
                                                    .copy(

                                                        fontWeight =
                                                            if (
                                                                isSelected
                                                            ) {

                                                                FontWeight.Bold

                                                            } else {

                                                                FontWeight.Medium
                                                            }
                                                    ),

                                            color =
                                                if (
                                                    isSelected
                                                ) {

                                                    primaryAqua

                                                } else {

                                                    darkText
                                                }
                                        )
                                    },


                                    onClick = {

                                        onProfessionChange(
                                            professionOption
                                        )

                                        professionMenuExpanded =
                                            false
                                    },


                                    modifier =
                                        Modifier.background(

                                            if (
                                                isSelected
                                            ) {

                                                Color(
                                                    0xFFE0F7FA
                                                )
                                                    .copy(
                                                        alpha = 0.5f
                                                    )

                                            } else {

                                                Color.Transparent
                                            }
                                        )
                                )
                            }
                    }
                }


                professionError?.let {

                    ErrorMessage(
                        text = it
                    )
                }
            }
        }


        // =================================================
        // Bio
        // =================================================

        CustomStyledTextField(

            value =
                bio,

            onValueChange =
                onBioChange,

            label =
                "Bio",

            placeholder =
                "Write a short introduction about yourself",

            minLines =
                3,

            maxLines =
                4
        )


        // =================================================
        // Location
        // =================================================

        CustomStyledTextField(

            value =
                location,

            onValueChange =
                onLocationChange,

            label =
                "Location",

            placeholder =
                "e.g. Punjab, India",

            singleLine =
                true
        )


        Spacer(
            modifier =
                Modifier.height(
                    8.dp
                )
        )


        // =================================================
        // Back & Continue
        // =================================================

        Row(

            modifier =
                Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(
                    12.dp
                )

        ) {

            // =================================================
            // Back Button
            // =================================================

            IconButton(

                onClick =
                    onBack,

                modifier =
                    Modifier
                        .size(50.dp)
                        .background(
                            Color(0xFFF8F9FA),
                            RoundedCornerShape(14.dp)
                        )
                        .border(
                            1.dp,
                            lightBorder,
                            RoundedCornerShape(14.dp)
                        )

            ) {

                Icon(

                    imageVector =
                        Icons
                            .AutoMirrored
                            .Outlined
                            .ArrowBack,

                    contentDescription =
                        "Back",

                    tint =
                        darkText,

                    modifier =
                        Modifier.size(
                            20.dp
                        )
                )
            }


            // =================================================
            // Continue Button
            // =================================================

            Box(

                modifier =
                    Modifier
                        .weight(1f)
                        .height(50.dp)
                        .background(
                            darkAquaGradient,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable(
                            onClick = onNext
                        ),

                contentAlignment =
                    Alignment.Center

            ) {

                Row(

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.Center

                ) {

                    Text(

                        text =
                            "Continue",

                        style =
                            MaterialTheme
                                .typography
                                .titleMedium
                                .copy(

                                    fontWeight =
                                        FontWeight.Bold,

                                    fontSize =
                                        15.sp
                                ),

                        color =
                            pureWhite
                    )


                    Spacer(
                        modifier =
                            Modifier.width(
                                8.dp
                            )
                    )


                    Icon(

                        imageVector =
                            Icons
                                .AutoMirrored
                                .Outlined
                                .ArrowForward,

                        contentDescription =
                            null,

                        tint =
                            pureWhite,

                        modifier =
                            Modifier.size(
                                18.dp
                            )
                    )
                }
            }
        }


        Spacer(
            modifier =
                Modifier.height(
                    16.dp
                )
        )
    }
}


// =====================================================
// Custom Styled Text Field
// =====================================================

@Composable
private fun CustomStyledTextField(

    value: String,

    onValueChange: (String) -> Unit,

    label: String,

    placeholder: String,

    modifier: Modifier = Modifier,

    singleLine: Boolean = false,

    minLines: Int = 1,

    maxLines: Int = 1,

    isError: Boolean = false

) {

    OutlinedTextField(

        value =
            value,

        onValueChange =
            onValueChange,

        modifier =
            modifier.fillMaxWidth(),

        label = {

            Text(
                label
            )
        },

        placeholder = {

            Text(

                text =
                    placeholder,

                color =
                    Color(
                        0xFF98A2B3
                    )
            )
        },

        singleLine =
            singleLine,

        minLines =
            minLines,

        maxLines =
            maxLines,

        isError =
            isError,

        shape =
            RoundedCornerShape(
                14.dp
            ),

        colors =
            OutlinedTextFieldDefaults
                .colors(

                    focusedContainerColor =
                        Color.White,

                    unfocusedContainerColor =
                        Color.White,

                    focusedBorderColor =
                        Color(
                            0xFF006494
                        ),

                    unfocusedBorderColor =
                        Color(
                            0xFFEAECF0
                        ),

                    focusedLabelColor =
                        Color(
                            0xFF006494
                        ),

                    unfocusedLabelColor =
                        Color(
                            0xFF475467
                        ),

                    focusedTextColor =
                        Color(
                            0xFF101828
                        ),

                    unfocusedTextColor =
                        Color(
                            0xFF101828
                        )
                )
    )
}


// =====================================================
// Error Message
// =====================================================

@Composable
private fun ErrorMessage(
    text: String
) {

    Text(

        text =
            text,

        style =
            MaterialTheme
                .typography
                .bodySmall
                .copy(
                    fontSize = 11.sp
                ),

        color =
            Color(
                0xFFD92D20
            ),

        modifier =
            Modifier.padding(
                start = 4.dp,
                top = 2.dp
            )
    )
}