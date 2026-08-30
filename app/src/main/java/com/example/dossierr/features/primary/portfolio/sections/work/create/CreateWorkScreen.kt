package com.example.dossierr.features.primary.portfolio.sections.work.create

import android.net.Uri

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.ArrowDropUp
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudUpload

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.hilt.navigation.compose.hiltViewModel

import coil.compose.AsyncImage

import com.example.dossierr.domain.model.WorkItem
import com.example.dossierr.domain.model.WorkItemType


// =====================================================
// Create / Edit Work Screen
// =====================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateWorkScreen(
    portfolioId: String,

    /**
     * Existing WorkItem.
     *
     * Used when the screen is opened with an
     * already-loaded object.
     */
    workItem: WorkItem? = null,

    /**
     * Existing WorkItem ID.
     *
     * Used by EDIT_WORK navigation.
     *
     * When this is supplied, the ViewModel loads
     * the WorkItem from the repository.
     */
    workItemId: String? = null,

    onBackClick: () -> Unit,

    onWorkSaved: () -> Unit,

    viewModel: CreateWorkViewModel = hiltViewModel(),

    modifier: Modifier = Modifier
) {

    // =================================================
    // UI State
    // =================================================

    val uiState by
    viewModel.uiState.collectAsState()


    // =================================================
    // Initialize Form
    // =================================================

    /**
     * This runs only when the supplied WorkItem changes.
     *
     * New work:
     *      workItem == null
     *      -> empty form
     *
     * Existing work:
     *      workItem != null
     *      -> populate form
     */
    LaunchedEffect(
        workItem?.id,
        workItemId
    ) {

        when {

            // ---------------------------------------------
            // Existing WorkItem was directly supplied
            // ---------------------------------------------

            workItem != null -> {

                viewModel.initializeEditMode(
                    workItem = workItem
                )
            }


            // ---------------------------------------------
            // Existing WorkItem ID was supplied
            // ---------------------------------------------

            !workItemId.isNullOrBlank() -> {

                viewModel.loadWorkItemForEdit(
                    workItemId = workItemId
                )
            }


            // ---------------------------------------------
            // No existing work
            // = CREATE MODE
            // ---------------------------------------------

            else -> {

                viewModel.initializeCreateMode()
            }
        }
    }


    // =================================================
    // Save Result
    // =================================================

    /**
     * Both create and update return to the
     * previous screen after successful save.
     */
    LaunchedEffect(
        uiState.isCreated,
        uiState.isUpdated
    ) {

        if (
            uiState.isCreated ||
            uiState.isUpdated
        ) {

            onWorkSaved()
        }
    }


    // =================================================
    // Colors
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


    val pureWhite =
        Color(0xFFFFFFFF)


    val darkText =
        Color(0xFF101828)


    val mutedText =
        Color(0xFF667085)


    // =================================================
    // Image Picker
    // =================================================

    val imagePickerLauncher =
        rememberLauncherForActivityResult(

            contract =
                ActivityResultContracts
                    .GetContent()

        ) { uri: Uri? ->

            uri?.let {

                viewModel.onWorkImageChanged(
                    it.toString()
                )
            }
        }


    // =================================================
    // Main Content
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
                20.dp
            )

    ) {


        // =================================================
        // Header
        // =================================================

        Column(

            verticalArrangement =
                Arrangement.spacedBy(
                    12.dp
                )

        ) {

            Row(

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(
                        12.dp
                    )

            ) {

                // -----------------------------------------
                // Back
                // -----------------------------------------

                IconButton(

                    onClick =
                        onBackClick,

                    modifier =
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                Color(0xFFF8F9FA)
                            )
                            .border(
                                1.dp,
                                Color(0xFFEAECF0),
                                CircleShape
                            )

                ) {

                    Icon(

                        imageVector =
                            Icons
                                .AutoMirrored
                                .Outlined
                                .ArrowBack,

                        contentDescription =
                            "Go Back",

                        tint =
                            darkText,

                        modifier =
                            Modifier.size(
                                20.dp
                            )
                    )
                }


                // -----------------------------------------
                // Dynamic Title
                // -----------------------------------------

                Text(

                    text =
                        if (
                            uiState.isEditMode
                        ) {

                            "Edit Professional Work"

                        } else {

                            "Create Professional Work"
                        },

                    style =
                        MaterialTheme
                            .typography
                            .headlineMedium
                            .copy(

                                fontWeight =
                                    FontWeight.Bold,

                                fontSize =
                                    22.sp
                            ),

                    color =
                        darkText
                )
            }


            // ---------------------------------------------
            // Dynamic Description
            // ---------------------------------------------

            Text(

                text =
                    if (
                        uiState.isEditMode
                    ) {

                        "Update your project, research work, publication, or other professional work."

                    } else {

                        "Add a project, research work, publication, or other professional work to your portfolio."
                    },

                style =
                    MaterialTheme
                        .typography
                        .bodyMedium,

                color =
                    mutedText
            )
        }


        // =================================================
        // Work Type
        // =================================================

        SectionTitle(

            text =
                "Work Type",

            textColor =
                darkText
        )


        WorkTypeDropdownSelector(

            selectedType =
                uiState.workType,

            onTypeSelected =
                viewModel::onWorkTypeChanged
        )


        // =================================================
        // Basic Information
        // =================================================

        SectionTitle(

            text =
                "Basic Information",

            textColor =
                darkText
        )


        // -------------------------------------------------
        // Title
        // -------------------------------------------------

        CustomStyledTextField(

            value =
                uiState.title,

            onValueChange =
                viewModel::onTitleChanged,

            label =
                "Title",

            placeholder =
                "e.g. Smart Traffic Management System",

            isError =
                uiState.errorMessage != null,

            singleLine =
                true
        )


        // -------------------------------------------------
        // Subtitle
        // -------------------------------------------------

        CustomStyledTextField(

            value =
                uiState.subtitle.orEmpty(),

            onValueChange =
                viewModel::onSubtitleChanged,

            label =
                "Subtitle",

            placeholder =
                "A short professional subtitle",

            singleLine =
                true
        )


        // -------------------------------------------------
        // Short Description
        // -------------------------------------------------

        CustomStyledTextField(

            value =
                uiState.shortDescription.orEmpty(),

            onValueChange =
                viewModel::onShortDescriptionChanged,

            label =
                "Short Description",

            placeholder =
                "A short summary of your work",

            minLines =
                2,

            maxLines =
                3
        )


        // -------------------------------------------------
        // Detailed Description
        // -------------------------------------------------

        CustomStyledTextField(

            value =
                uiState.detailedDescription.orEmpty(),

            onValueChange =
                viewModel::onDetailedDescriptionChanged,

            label =
                "Detailed Description",

            placeholder =
                "Describe your work, contribution, process, and outcome",

            minLines =
                4,

            maxLines =
                8
        )


        // =================================================
        // Technologies
        // =================================================

        TechnologyInput(

            technologies =
                uiState.technologies,

            onAddTechnology =
                viewModel::addTechnology,

            onRemoveTechnology =
                viewModel::removeTechnology,

            darkAquaGradient =
                darkAquaGradient
        )


        // =================================================
        // Work Image
        // =================================================

        SectionTitle(

            text =
                "Work Image",

            textColor =
                darkText
        )


        GalleryImagePicker(

            selectedImageUri =
                uiState.workImage,

            onPickImageClick = {

                imagePickerLauncher.launch(
                    "image/*"
                )
            },

            onRemoveImageClick = {

                viewModel.onWorkImageChanged(
                    null
                )
            }
        )


        // =================================================
        // Links
        // =================================================

        SectionTitle(

            text =
                "Links",

            textColor =
                darkText
        )


        CustomStyledTextField(

            value =
                uiState.workLinkTitle.orEmpty(),

            onValueChange = {

                viewModel.onWorkLinkTitleChanged(
                    it.ifBlank {
                        null
                    }
                )
            },

            label =
                "Link Title",

            placeholder =
                "View Project",

            singleLine =
                true
        )


        CustomStyledTextField(

            value =
                uiState.workLink.orEmpty(),

            onValueChange = {

                viewModel.onWorkLinkChanged(
                    it.ifBlank {
                        null
                    }
                )
            },

            label =
                "Work Link",

            placeholder =
                "GitHub, live website, article, publication, etc.",

            singleLine =
                true,

            keyboardOptions =
                KeyboardOptions(
                    keyboardType =
                        KeyboardType.Uri
                )
        )


        // =================================================
        // Status
        // =================================================

        SectionTitle(

            text =
                "Status",

            textColor =
                darkText
        )


        CustomStyledTextField(

            value =
                uiState.status.orEmpty(),

            onValueChange = {

                viewModel.onStatusChanged(
                    it.ifBlank {
                        null
                    }
                )
            },

            label =
                "Status",

            placeholder =
                "Completed / Ongoing / Paused",

            singleLine =
                true
        )


        // =================================================
        // Settings
        // =================================================

        SettingRow(

            title =
                "Public on portfolio",

            description =
                "Show this work to visitors.",

            checked =
                uiState.isPublic,

            onCheckedChange =
                viewModel::onPublicChanged
        )


        SettingRow(

            title =
                "Pin this work",

            description =
                "Keep this work highlighted in your portfolio.",

            checked =
                uiState.isPinned,

            onCheckedChange =
                viewModel::onPinnedChanged
        )


        // =================================================
        // Error
        // =================================================

        uiState.errorMessage?.let { message ->

            Card(

                colors =
                    CardDefaults
                        .cardColors(

                            containerColor =
                                Color(0xFFFEE4E2)
                        ),

                shape =
                    RoundedCornerShape(
                        12.dp
                    )

            ) {

                Text(

                    text =
                        message,

                    modifier =
                        Modifier.padding(
                            16.dp
                        ),

                    color =
                        Color(0xFFD92D20),

                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium
                )
            }
        }


        // =================================================
        // Save Button
        // =================================================

        Spacer(
            modifier =
                Modifier.height(
                    8.dp
                )
        )


        Box(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(
                        RoundedCornerShape(
                            16.dp
                        )
                    )
                    .background(

                        if (
                            !uiState.isSaving
                        ) {

                            darkAquaGradient

                        } else {

                            Brush.linearGradient(

                                listOf(

                                    Color(
                                        0xFF98A2B3
                                    ),

                                    Color(
                                        0xFF98A2B3
                                    )
                                )
                            )
                        }
                    )
                    .clickable(

                        enabled =
                            !uiState.isSaving

                    ) {

                        viewModel.saveWork(
                            portfolioId =
                                portfolioId
                        )
                    },

            contentAlignment =
                Alignment.Center

        ) {

            Row(

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.Center

            ) {

                // =================================================
                // Saving
                // =================================================

                if (
                    uiState.isSaving
                ) {

                    CircularProgressIndicator(

                        modifier =
                            Modifier.size(
                                20.dp
                            ),

                        color =
                            pureWhite,

                        strokeWidth =
                            2.dp
                    )


                    Spacer(
                        modifier =
                            Modifier.width(
                                8.dp
                            )
                    )


                    Text(

                        text =
                            if (
                                uiState.isEditMode
                            ) {

                                "Saving Changes..."

                            } else {

                                "Saving..."
                            },

                        style =
                            MaterialTheme
                                .typography
                                .titleMedium
                                .copy(

                                    fontWeight =
                                        FontWeight.Bold
                                ),

                        color =
                            pureWhite
                    )


                } else {

                    // =================================================
                    // Not Saving
                    // =================================================

                    Icon(

                        imageVector =
                            if (
                                uiState.isEditMode
                            ) {

                                Icons
                                    .Outlined
                                    .Check

                            } else {

                                Icons
                                    .Outlined
                                    .Add
                            },

                        contentDescription =
                            null,

                        tint =
                            pureWhite,

                        modifier =
                            Modifier.size(
                                20.dp
                            )
                    )


                    Spacer(
                        modifier =
                            Modifier.width(
                                8.dp
                            )
                    )


                    Text(

                        text =
                            if (
                                uiState.isEditMode
                            ) {

                                "Save Changes"

                            } else {

                                "Add Work"
                            },

                        style =
                            MaterialTheme
                                .typography
                                .titleMedium
                                .copy(

                                    fontWeight =
                                        FontWeight.Bold,

                                    fontSize =
                                        16.sp
                                ),

                        color =
                            pureWhite
                    )
                }
            }
        }


        Spacer(
            modifier =
                Modifier.height(
                    24.dp
                )
        )
    }
}


// =====================================================
// Work Type Dropdown
// =====================================================

@Composable
private fun WorkTypeDropdownSelector(

    selectedType: WorkItemType,

    onTypeSelected:
        (WorkItemType) -> Unit

) {

    var isExpanded by
    remember {
        mutableStateOf(false)
    }


    Box(
        modifier =
            Modifier.fillMaxWidth()
    ) {

        OutlinedTextField(

            value =
                selectedType.displayName,

            onValueChange = {},

            readOnly =
                true,

            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable {

                        isExpanded =
                            !isExpanded
                    },

            enabled =
                false,

            label = {

                Text(
                    "Selected Work Category"
                )
            },

            trailingIcon = {

                Icon(

                    imageVector =
                        if (
                            isExpanded
                        ) {

                            Icons
                                .Outlined
                                .ArrowDropUp

                        } else {

                            Icons
                                .Outlined
                                .ArrowDropDown
                        },

                    contentDescription =
                        "Expand Work Types",

                    tint =
                        Color(0xFF006494),

                    modifier =
                        Modifier.size(
                            28.dp
                        )
                )
            },

            shape =
                RoundedCornerShape(
                    14.dp
                ),

            colors =
                OutlinedTextFieldDefaults
                    .colors(

                        disabledBorderColor =
                            if (
                                isExpanded
                            ) {

                                Color(
                                    0xFF006494
                                )

                            } else {

                                Color(
                                    0xFFEAECF0
                                )
                            },

                        disabledLabelColor =
                            Color(
                                0xFF006494
                            ),

                        disabledTextColor =
                            Color(
                                0xFF101828
                            ),

                        disabledContainerColor =
                            Color.White
                    )
        )


        DropdownMenu(

            expanded =
                isExpanded,

            onDismissRequest = {

                isExpanded =
                    false
            },

            modifier =
                Modifier
                    .fillMaxWidth(0.9f)
                    .heightIn(
                        max = 280.dp
                    )
                    .background(
                        Color.White,
                        shape =
                            RoundedCornerShape(
                                16.dp
                            )
                    )

        ) {

            WorkItemType.entries
                .forEach { type ->

                    val isSelected =
                        selectedType ==
                                type


                    DropdownMenuItem(

                        text = {

                            Text(

                                text =
                                    type.displayName,

                                style =
                                    MaterialTheme
                                        .typography
                                        .bodyLarge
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

                                        Color(
                                            0xFF076794
                                        )

                                    } else {

                                        Color(
                                            0xFF101828
                                        )
                                    }
                            )
                        },


                        trailingIcon = {

                            if (
                                isSelected
                            ) {

                                Icon(

                                    imageVector =
                                        Icons
                                            .Outlined
                                            .Check,

                                    contentDescription =
                                        "Selected",

                                    tint =
                                        Color(
                                            0xFF006494
                                        ),

                                    modifier =
                                        Modifier.size(
                                            20.dp
                                        )
                                )
                            }
                        },


                        onClick = {

                            onTypeSelected(
                                type
                            )

                            isExpanded =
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
                                            alpha =
                                                0.5f
                                        )

                                } else {

                                    Color.Transparent
                                }
                            )
                    )
                }
        }
    }
}


// =====================================================
// Gallery Image Picker
// =====================================================

@Composable
private fun GalleryImagePicker(

    selectedImageUri: String?,

    onPickImageClick: () -> Unit,

    onRemoveImageClick: () -> Unit

) {

    if (
        !selectedImageUri
            .isNullOrBlank()
    ) {

        Box(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(
                        RoundedCornerShape(
                            16.dp
                        )
                    )
                    .border(
                        1.dp,
                        Color(0xFFEAECF0),
                        RoundedCornerShape(
                            16.dp
                        )
                    )

        ) {

            AsyncImage(

                model =
                    selectedImageUri,

                contentDescription =
                    "Selected Work Image",

                modifier =
                    Modifier.fillMaxSize(),

                contentScale =
                    ContentScale.Crop
            )


            IconButton(

                onClick =
                    onRemoveImageClick,

                modifier =
                    Modifier
                        .align(
                            Alignment.TopEnd
                        )
                        .padding(
                            8.dp
                        )
                        .size(
                            32.dp
                        )
                        .background(
                            Color.Black.copy(
                                alpha = 0.6f
                            ),
                            CircleShape
                        )

            ) {

                Icon(

                    imageVector =
                        Icons
                            .Outlined
                            .Close,

                    contentDescription =
                        "Remove Image",

                    tint =
                        Color.White,

                    modifier =
                        Modifier.size(
                            18.dp
                        )
                )
            }
        }


    } else {

        Box(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(
                        RoundedCornerShape(
                            16.dp
                        )
                    )
                    .background(
                        Color(0xFFF8F9FA)
                    )
                    .border(
                        1.dp,
                        Color(0xFFEAECF0),
                        RoundedCornerShape(
                            16.dp
                        )
                    )
                    .clickable(
                        onClick =
                            onPickImageClick
                    ),

            contentAlignment =
                Alignment.Center

        ) {

            Column(

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(
                        8.dp
                    )

            ) {

                Box(

                    modifier =
                        Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Color(
                                    0xFFE0F7FA
                                )
                            ),

                    contentAlignment =
                        Alignment.Center

                ) {

                    Icon(

                        imageVector =
                            Icons
                                .Outlined
                                .CloudUpload,

                        contentDescription =
                            "Upload Image",

                        tint =
                            Color(
                                0xFF0671A4
                            ),

                        modifier =
                            Modifier.size(
                                24.dp
                            )
                    )
                }


                Text(

                    text =
                        "Tap to upload image from gallery",

                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium
                            .copy(
                                fontWeight =
                                    FontWeight.SemiBold
                            ),

                    color =
                        Color(
                            0xFF101828
                        )
                )


                Text(

                    text =
                        "SVG, PNG, JPG or GIF (max. 800x400px)",

                    style =
                        MaterialTheme
                            .typography
                            .bodySmall,

                    color =
                        Color(
                            0xFF667085
                        )
                )
            }
        }
    }
}


// =====================================================
// Section Title
// =====================================================

@Composable
private fun SectionTitle(

    text: String,

    textColor: Color

) {

    Text(

        text =
            text,

        style =
            MaterialTheme
                .typography
                .titleMedium
                .copy(
                    fontWeight =
                        FontWeight.Bold
                ),

        color =
            textColor
    )
}


// =====================================================
// Custom Styled Text Field
// =====================================================

@Composable
private fun CustomStyledTextField(

    value: String,

    onValueChange:
        (String) -> Unit,

    label: String,

    placeholder: String,

    modifier: Modifier =
        Modifier,

    singleLine: Boolean =
        false,

    minLines: Int =
        1,

    maxLines: Int =
        1,

    isError: Boolean =
        false,

    keyboardOptions:
    KeyboardOptions =
        KeyboardOptions.Default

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

        keyboardOptions =
            keyboardOptions,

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
// Technology Input
// =====================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TechnologyInput(

    technologies:
    List<String>,

    onAddTechnology:
        (String) -> Unit,

    onRemoveTechnology:
        (String) -> Unit,

    darkAquaGradient:
    Brush

) {

    var technologyText by
    remember {
        mutableStateOf("")
    }


    Column(

        verticalArrangement =
            Arrangement.spacedBy(
                10.dp
            )

    ) {

        SectionTitle(

            text =
                "Technologies",

            textColor =
                Color(
                    0xFF101828
                )
        )


        Row(

            modifier =
                Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically

        ) {

            CustomStyledTextField(

                value =
                    technologyText,

                onValueChange = {

                    technologyText =
                        it
                },

                label =
                    "Add technology",

                placeholder =
                    "Kotlin, React, Node.js",

                modifier =
                    Modifier.weight(
                        1f
                    ),

                singleLine =
                    true
            )


            Spacer(
                modifier =
                    Modifier.width(
                        8.dp
                    )
            )


            Box(

                modifier =
                    Modifier
                        .size(52.dp)
                        .clip(
                            RoundedCornerShape(
                                14.dp
                            )
                        )
                        .background(
                            darkAquaGradient
                        )
                        .clickable {

                            val tech =
                                technologyText
                                    .trim()


                            if (
                                tech.isNotBlank()
                            ) {

                                onAddTechnology(
                                    tech
                                )

                                technologyText =
                                    ""
                            }
                        },

                contentAlignment =
                    Alignment.Center

            ) {

                Icon(

                    imageVector =
                        Icons
                            .Outlined
                            .Add,

                    contentDescription =
                        "Add technology",

                    tint =
                        Color.White
                )
            }
        }


        if (
            technologies.isNotEmpty()
        ) {

            FlowRow(

                horizontalArrangement =
                    Arrangement.spacedBy(
                        8.dp
                    ),

                verticalArrangement =
                    Arrangement.spacedBy(
                        8.dp
                    )

            ) {

                technologies
                    .forEach { tech ->

                        Box(

                            modifier =
                                Modifier
                                    .clip(
                                        RoundedCornerShape(
                                            12.dp
                                        )
                                    )
                                    .background(
                                        Color(
                                            0xFFE0F7FA
                                        )
                                    )
                                    .padding(
                                        horizontal =
                                            12.dp,

                                        vertical =
                                            6.dp
                                    )

                        ) {

                            Row(

                                verticalAlignment =
                                    Alignment.CenterVertically,

                                horizontalArrangement =
                                    Arrangement.spacedBy(
                                        6.dp
                                    )

                            ) {

                                Text(

                                    text =
                                        tech,

                                    style =
                                        MaterialTheme
                                            .typography
                                            .labelMedium
                                            .copy(

                                                fontWeight =
                                                    FontWeight.SemiBold
                                            ),

                                    color =
                                        Color(
                                            0xFF047888
                                        )
                                )


                                Icon(

                                    imageVector =
                                        Icons
                                            .Outlined
                                            .Close,

                                    contentDescription =
                                        "Remove $tech",

                                    tint =
                                        Color(
                                            0xFF027C8D
                                        ),

                                    modifier =
                                        Modifier
                                            .size(
                                                16.dp
                                            )
                                            .clip(
                                                CircleShape
                                            )
                                            .clickable {

                                                onRemoveTechnology(
                                                    tech
                                                )
                                            }
                                )
                            }
                        }
                    }
            }
        }
    }
}


// =====================================================
// Setting Row
// =====================================================

@Composable
private fun SettingRow(

    title: String,

    description: String,

    checked: Boolean,

    onCheckedChange:
        (Boolean) -> Unit

) {

    Card(

        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(
                16.dp
            ),

        colors =
            CardDefaults
                .cardColors(
                    containerColor =
                        Color.White
                ),

        border =
            androidx.compose
                .foundation
                .BorderStroke(
                    1.dp,
                    Color(
                        0xFFEAECF0
                    )
                )

    ) {

        Row(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        16.dp
                    ),

            verticalAlignment =
                Alignment.CenterVertically

        ) {

            Column(

                modifier =
                    Modifier.weight(
                        1f
                    )

            ) {

                Text(

                    text =
                        title,

                    style =
                        MaterialTheme
                            .typography
                            .titleSmall
                            .copy(

                                fontWeight =
                                    FontWeight.Bold
                            ),

                    color =
                        Color(
                            0xFF101828
                        )
                )


                Spacer(
                    modifier =
                        Modifier.height(
                            2.dp
                        )
                )


                Text(

                    text =
                        description,

                    style =
                        MaterialTheme
                            .typography
                            .bodySmall,

                    color =
                        Color(
                            0xFF667085
                        )
                )
            }


            Spacer(
                modifier =
                    Modifier.width(
                        12.dp
                    )
            )


            Switch(

                checked =
                    checked,

                onCheckedChange =
                    onCheckedChange,

                colors =
                    SwitchDefaults
                        .colors(

                            checkedThumbColor =
                                Color.White,

                            checkedTrackColor =
                                Color(
                                    0xFF057BB4
                                ),

                            uncheckedThumbColor =
                                Color.White,

                            uncheckedTrackColor =
                                Color(
                                    0xFFEAECF0
                                )
                        )
            )
        }
    }
}