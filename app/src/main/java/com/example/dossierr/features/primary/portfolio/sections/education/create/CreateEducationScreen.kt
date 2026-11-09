package com.example.dossierr.features.primary.portfolio.sections.education.create

import android.net.Uri

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.School

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton

import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.dossierr.domain.model.EducationDocumentType


// =============================================================================
// Dark Aqua Theme Palette
// =============================================================================

private val DarkAquaPrimary =
    Color(0xFF087CA4)

private val DarkAquaSecondary =
    Color(0xFF00B4DB)


private val CardBorderColor =
    Color(0xFFE2E8F0)

private val DarkAquaGradient =
    Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF0083B0),
            Color(0xFF0083B0)
        )
    )



// =============================================================================
// Create / Edit Education Screen
// =============================================================================

@Composable
fun CreateEducationScreen(
    portfolioId: String,

    // null = Create mode
    // non-null = Edit mode
    educationId: String? = null,

    onBackClick: () -> Unit,

    onEducationCreated: () -> Unit,

    modifier: Modifier = Modifier,

    viewModel: CreateEducationViewModel =
        hiltViewModel()
) {

    // =========================================================================
    // UI State
    // =========================================================================

    val uiState by
    viewModel.uiState.collectAsStateWithLifecycle()


    // =========================================================================
    // Mode
    // =========================================================================

    val isEditMode =
        !educationId.isNullOrBlank()


    val snackbarHostState =
        remember {
            SnackbarHostState()
        }


    // =========================================================================
    // Document Dialog State
    // =========================================================================

    var showDocumentTypeDialog
            by remember {
                mutableStateOf(false)
            }


    var selectedDocumentType
            by remember {
                mutableStateOf<EducationDocumentType?>(null)
            }


    // =========================================================================
    // Document Picker
    // =========================================================================

    val documentPicker =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->

            if (uri != null) {

                val documentType =
                    selectedDocumentType
                        ?: EducationDocumentType.OTHER

                viewModel.addDocument(
                    uri = uri,
                    type = documentType,
                    title = documentType.displayName
                )

                selectedDocumentType = null
            }
        }


    // =========================================================================
    // Initialize Screen
    // =========================================================================

    LaunchedEffect(
        portfolioId,
        educationId
    ) {

        if (isEditMode) {

            viewModel.initializeEdit(
                portfolioId = portfolioId,
                educationId = educationId!!
            )

        } else {

            viewModel.initialize(
                portfolioId = portfolioId
            )
        }
    }


    // =========================================================================
    // Creation / Update Completed
    // =========================================================================

    LaunchedEffect(
        uiState.isCreated
    ) {

        if (uiState.isCreated) {

            onEducationCreated()
        }
    }


    // =========================================================================
    // Error
    // =========================================================================

    LaunchedEffect(
        uiState.errorMessage
    ) {

        uiState.errorMessage?.let { message ->

            snackbarHostState.showSnackbar(
                message = message
            )

            viewModel.clearError()
        }
    }


    // =========================================================================
    // Document Selection Dialog
    // =========================================================================

    if (showDocumentTypeDialog) {

        AlertDialog(

            onDismissRequest = {
                showDocumentTypeDialog = false
            },

            containerColor =
                Color.White,

            shape =
                RoundedCornerShape(24.dp),

            title = {

                Text(
                    text = "Select Document Type",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },

            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    EducationDocumentType
                        .entries
                        .forEach { type ->

                            Box(

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(
                                        RoundedCornerShape(
                                            12.dp
                                        )
                                    )
                                    .background(
                                        MaterialTheme.colorScheme.primaryContainer
                                    )
                                    .clickable {

                                        selectedDocumentType =
                                            type

                                        showDocumentTypeDialog =
                                            false

                                        documentPicker.launch(
                                            arrayOf(
                                                "application/pdf",
                                                "image/*"
                                            )
                                        )
                                    }
                                    .padding(
                                        vertical = 12.dp,
                                        horizontal = 16.dp
                                    )
                            ) {

                                Text(
                                    text =
                                        type.displayName,

                                    color =
                                        DarkAquaPrimary,

                                    fontWeight =
                                        FontWeight.SemiBold
                                )
                            }
                        }
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        showDocumentTypeDialog =
                            false
                    }
                ) {

                    Text(
                        text = "Cancel",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }


    // =========================================================================
    // Screen
    // =========================================================================

    Scaffold(

        modifier =
            modifier.fillMaxSize(),

        containerColor =
            MaterialTheme.colorScheme.background,

        contentWindowInsets =
            WindowInsets(0, 0, 0, 0),

        snackbarHost = {

            SnackbarHost(
                hostState =
                    snackbarHostState
            )
        }

    ) { innerPadding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(
                    horizontal = 14.dp,
                    vertical = 6.dp
                ),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {


            // =================================================================
            // Main Form
            // =================================================================

            Surface(

                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 6.dp,
                        shape =
                            RoundedCornerShape(20.dp),
                        spotColor =
                            DarkAquaPrimary
                                .copy(alpha = 0.08f),
                        ambientColor =
                            Color.Black
                                .copy(alpha = 0.03f)
                    ),
                color =
                    MaterialTheme.colorScheme.surface,

                shape =
                    RoundedCornerShape(20.dp)

            ) {

                Column(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {


                    // =========================================================
                    // Header
                    // =========================================================

                    Row(

                        modifier =
                            Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically,

                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        IconButton(

                            onClick =
                                onBackClick,

                            modifier =
                                Modifier.size(36.dp)

                        ) {

                            Icon(

                                imageVector =
                                    Icons.AutoMirrored.Filled
                                        .ArrowBack,

                                contentDescription =
                                    "Back",

                                tint =
                                    MaterialTheme.colorScheme.onSurface,

                                modifier =
                                    Modifier.size(20.dp)
                            )
                        }


                        Box(

                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer
                                ),

                            contentAlignment =
                                Alignment.Center

                        ) {

                            Icon(

                                imageVector =
                                    Icons.Outlined.School,

                                contentDescription =
                                    null,

                                tint =
                                    DarkAquaPrimary,

                                modifier =
                                    Modifier.size(18.dp)
                            )
                        }


                        Text(

                            text =
                                if (isEditMode) {
                                    "Edit Education Details"
                                } else {
                                    "Add Education Details"
                                },

                            fontSize =
                                17.sp,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )
                    }


                    // =========================================================
                    // Degree
                    // =========================================================

                    CustomOutlinedTextField(

                        value =
                            uiState.degree,

                        onValueChange =
                            viewModel::updateDegree,

                        label =
                            "Degree / Level",

                        placeholder =
                            "e.g. B.Tech, Class 10, Class 12"
                    )


                    // =========================================================
                    // Institution
                    // =========================================================

                    CustomOutlinedTextField(

                        value =
                            uiState.institution,

                        onValueChange =
                            viewModel::updateInstitution,

                        label =
                            "Institution",

                        placeholder =
                            "School / College / University"
                    )


                    // =========================================================
                    // Field
                    // =========================================================

                    CustomOutlinedTextField(

                        value =
                            uiState.fieldOfStudy,

                        onValueChange =
                            viewModel::updateFieldOfStudy,

                        label =
                            "Field of Study",

                        placeholder =
                            "e.g. Computer Science Engineering"
                    )


                    // =========================================================
                    // Location
                    // =========================================================

                    CustomOutlinedTextField(

                        value =
                            uiState.location,

                        onValueChange =
                            viewModel::updateLocation,

                        label =
                            "Location",

                        placeholder =
                            "e.g. Punjab, India"
                    )


                    // =========================================================
                    // Start / End Year
                    // =========================================================

                    Row(

                        modifier =
                            Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Box(
                            modifier =
                                Modifier.weight(1f)
                        ) {

                            CustomOutlinedTextField(

                                value =
                                    uiState.startDate,

                                onValueChange =
                                    viewModel::updateStartDate,

                                label =
                                    "Start Year",

                                placeholder =
                                    "2023",

                                keyboardType =
                                    KeyboardType.Number
                            )
                        }


                        if (!uiState.isOngoing) {

                            Box(
                                modifier =
                                    Modifier.weight(1f)
                            ) {

                                CustomOutlinedTextField(

                                    value =
                                        uiState.endDate,

                                    onValueChange =
                                        viewModel::updateEndDate,

                                    label =
                                        "End Year",

                                    placeholder =
                                        "2027",

                                    keyboardType =
                                        KeyboardType.Number
                                )
                            }
                        }
                    }


                    // =========================================================
                    // Currently Studying
                    // =========================================================

                    EducationSwitchRow(

                        title =
                            "Currently studying here",

                        checked =
                            uiState.isOngoing,

                        onCheckedChange =
                            viewModel::updateIsOngoing
                    )


                    // =========================================================
                    // Grade
                    // =========================================================

                    Row(

                        modifier =
                            Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Box(
                            modifier =
                                Modifier.weight(1f)
                        ) {

                            CustomOutlinedTextField(

                                value =
                                    uiState.gradeType,

                                onValueChange =
                                    viewModel::updateGradeType,

                                label =
                                    "Grade Type",

                                placeholder =
                                    "CGPA / %"
                            )
                        }


                        Box(
                            modifier =
                                Modifier.weight(1f)
                        ) {

                            CustomOutlinedTextField(

                                value =
                                    uiState.grade,

                                onValueChange =
                                    viewModel::updateGrade,

                                label =
                                    "Grade / Result",

                                placeholder =
                                    "e.g. 8.5"
                            )
                        }
                    }


                    // =========================================================
                    // Visibility
                    // =========================================================

                    EducationSwitchRow(

                        title =
                            "Show on public portfolio",

                        checked =
                            uiState.isVisible,

                        onCheckedChange =
                            viewModel::updateIsVisible
                    )
                }
            }


            // =================================================================
            // Documents
            // =================================================================

            Surface(

                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 4.dp,
                        shape =
                            RoundedCornerShape(20.dp),
                        spotColor =
                            DarkAquaPrimary
                                .copy(alpha = 0.08f)
                    ),

                color =
                    MaterialTheme.colorScheme.surface,

                shape =
                    RoundedCornerShape(20.dp)

            ) {

                Column(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(2.dp)
                    ) {

                        Text(
                            text =
                                "Documents",

                            fontSize =
                                15.sp,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text =
                                "Attach relevant marksheets, degrees or certificates.",

                            fontSize =
                                12.sp,

                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }


                    // =========================================================
                    // Add Document
                    // =========================================================

                    Box(

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(
                                RoundedCornerShape(12.dp)
                            )
                            .background(
                                MaterialTheme.colorScheme.primaryContainer
                            )
                            .border(
                                1.dp,
                                DarkAquaSecondary
                                    .copy(alpha = 0.3f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                showDocumentTypeDialog =
                                    true
                            },

                        contentAlignment =
                            Alignment.Center

                    ) {

                        Row(

                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Icon(

                                imageVector =
                                    Icons.Outlined.Add,

                                contentDescription =
                                    null,

                                tint =
                                    DarkAquaPrimary
                            )

                            Text(

                                text =
                                    "Add Document",

                                color =
                                    DarkAquaPrimary,

                                fontWeight =
                                    FontWeight.Bold,

                                fontSize =
                                    14.sp
                            )
                        }
                    }


                    // =========================================================
                    // Selected Documents
                    // =========================================================

                    if (
                        uiState.selectedDocuments
                            .isNotEmpty()
                    ) {

                        Column(

                            modifier =
                                Modifier.fillMaxWidth(),

                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            uiState
                                .selectedDocuments
                                .forEachIndexed { index, document ->

                                    SelectedDocumentRow(

                                        document =
                                            document,

                                        onRemoveClick = {

                                            viewModel
                                                .removeDocument(
                                                    index = index
                                                )
                                        }
                                    )
                                }
                        }
                    }
                }
            }


            // =================================================================
            // Save / Update Button
            // =================================================================

            Box(

                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape =
                            RoundedCornerShape(50.dp),
                        spotColor =
                            DarkAquaSecondary
                                .copy(alpha = 0.4f),
                        ambientColor =
                            DarkAquaPrimary
                                .copy(alpha = 0.2f)
                    )
                    .clip(
                        RoundedCornerShape(50.dp)
                    )
                    .background(
                        DarkAquaGradient
                    )
                    .clickable(
                        enabled =
                            !uiState.isSaving
                    ) {

                        // =====================================================
                        // CREATE
                        // =====================================================

                        if (!isEditMode) {

                            viewModel.createEducation()

                        }

                        // =====================================================
                        // UPDATE
                        // =====================================================

                        else {

                            viewModel.updateEducation()
                        }
                    },

                contentAlignment =
                    Alignment.Center
            ) {

                if (uiState.isSaving) {

                    CircularProgressIndicator(

                        modifier =
                            Modifier.size(24.dp),

                        color =
                            Color.White,

                        strokeWidth =
                            2.dp
                    )

                } else {

                    Text(

                        text =
                            if (isEditMode) {
                                "Update Education"
                            } else {
                                "Save Education"
                            },

                        color =
                            Color.White,

                        fontSize =
                            15.sp,

                        fontWeight =
                            FontWeight.Bold
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )
        }
    }
}


// =============================================================================
// Custom Outlined Text Field
// =============================================================================

@Composable
private fun CustomOutlinedTextField(

    value: String,

    onValueChange: (String) -> Unit,

    label: String,

    placeholder: String,

    keyboardType: KeyboardType =
        KeyboardType.Text

) {

    OutlinedTextField(

        value =
            value,

        onValueChange =
            onValueChange,

        modifier =
            Modifier.fillMaxWidth(),

        label = {

            Text(
                text = label,
                fontSize = 13.sp
            )
        },

        placeholder = {

            Text(
                text = placeholder,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )
        },

        singleLine = true,

        keyboardOptions =
            KeyboardOptions(
                keyboardType =
                    keyboardType
            ),

        shape =
            RoundedCornerShape(12.dp),

        colors =
            OutlinedTextFieldDefaults.colors(

                focusedContainerColor =
                    MaterialTheme.colorScheme.surface,

                unfocusedContainerColor =
                    MaterialTheme.colorScheme.surface,

                focusedBorderColor =
                    MaterialTheme.colorScheme.primary,

                unfocusedBorderColor =
                    MaterialTheme.colorScheme.outlineVariant,

                focusedLabelColor =
                    MaterialTheme.colorScheme.primary,

                unfocusedLabelColor =
                    MaterialTheme.colorScheme.onSurfaceVariant,

                focusedTextColor =
                    MaterialTheme.colorScheme.onSurface,

                unfocusedTextColor =
                    MaterialTheme.colorScheme.onSurface,

                cursorColor =
                    MaterialTheme.colorScheme.primary
            )
    )
}


// =============================================================================
// Selected Document Row
// =============================================================================

@Composable
private fun SelectedDocumentRow(

    document: SelectedEducationDocument,

    onRemoveClick: () -> Unit

) {

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(12.dp)
            )
            .background(
                MaterialTheme.colorScheme.surface
            )
            .border(
                1.dp,
                CardBorderColor,
                RoundedCornerShape(12.dp)
            )
            .padding(
                horizontal = 12.dp,
                vertical = 8.dp
            ),

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.SpaceBetween
    ) {

        Row(

            modifier =
                Modifier.weight(1f),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            Box(

                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer
                    ),

                contentAlignment =
                    Alignment.Center

            ) {

                Icon(

                    imageVector =
                        Icons.Outlined.AttachFile,

                    contentDescription =
                        null,

                    tint =
                        DarkAquaPrimary,

                    modifier =
                        Modifier.size(16.dp)
                )
            }


            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(

                    text =
                        document.title,

                    fontSize =
                        13.sp,

                    fontWeight =
                        FontWeight.SemiBold,

                    color =
                        MaterialTheme.colorScheme.onSurface
                )

                Text(

                    text =
                        document.type.displayName,

                    fontSize =
                        11.sp,

                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }


        IconButton(
            onClick =
                onRemoveClick
        ) {

            Icon(

                imageVector =
                    Icons.Outlined.Close,

                contentDescription =
                    "Remove document",

                tint =
                    MaterialTheme.colorScheme.onSurfaceVariant,

                modifier =
                    Modifier.size(18.dp)
            )
        }
    }
}


// =============================================================================
// Education Switch Row
// =============================================================================

@Composable
private fun EducationSwitchRow(

    title: String,

    checked: Boolean,

    onCheckedChange: (Boolean) -> Unit

) {

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(12.dp)
            )
            .background(
                MaterialTheme.colorScheme.surface
            )
            .border(
                1.dp,
                CardBorderColor,
                RoundedCornerShape(12.dp)
            )
            .padding(
                horizontal = 12.dp,
                vertical = 2.dp
            ),

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.SpaceBetween
    ) {

        Text(

            text =
                title,

            fontSize =
                13.sp,

            fontWeight =
                FontWeight.Medium,

            color =
                MaterialTheme.colorScheme.onSurface
        )


        Switch(

            checked =
                checked,

            onCheckedChange =
                onCheckedChange,

            colors =
                SwitchDefaults.colors(

                    checkedThumbColor =
                        Color.White,

                    checkedTrackColor =
                        DarkAquaPrimary,

                    uncheckedThumbColor =
                        MaterialTheme.colorScheme.onSurfaceVariant,

                    uncheckedTrackColor =
                        CardBorderColor,

                    uncheckedBorderColor =
                        Color.Transparent
                )
        )
    }
}