package com.example.dossierr.features.primary.portfolio.sections.education.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.StackedBarChart
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dossierr.domain.model.Education


// ============================================================
// COLORS
// ============================================================

private val DarkText = Color(0xFF111827)
private val SecondaryText = Color(0xFF64748B)
private val Aqua = Color(0xFF007C8A)
private val AquaLight = Color(0xFFE8F7F9)
private val DividerColor = Color(0xFFD4DDE2)


// ============================================================
// EDUCATION DETAILS
// ============================================================

@Composable
fun EducationDetails(
    education: Education,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier.fillMaxWidth(),

        verticalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {

        // ========================================================
        // DEGREE
        // ========================================================

        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(
                        RoundedCornerShape(11.dp)
                    )
                    .background(
                        AquaLight
                    ),

                contentAlignment =
                    Alignment.Center
            ) {

                Icon(
                    imageVector =
                        Icons.Outlined.School,

                    contentDescription = null,

                    modifier =
                        Modifier.size(27.dp),

                    tint = Aqua
                )
            }

            Text(
                text = education.degree,

                modifier = Modifier
                    .weight(1f)
                    .then(
                        Modifier
                    ),

                color = DarkText,

                fontSize = 24.sp,

                fontWeight =
                    FontWeight.Bold,

                maxLines = 1,

                overflow =
                    TextOverflow.Ellipsis
            )
        }


        // ========================================================
        // INSTITUTION
        // ========================================================

        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.Top
        ) {

            Icon(
                imageVector =
                    Icons.Outlined.School,

                contentDescription = null,

                modifier = Modifier
                    .size(21.dp),

                tint = Aqua
            )

            Text(
                text = education.institution,

                modifier = Modifier
                    .weight(1f),

                color = DarkText,

                fontSize = 16.sp,

                fontWeight =
                    FontWeight.SemiBold,

                maxLines = 2,

                overflow =
                    TextOverflow.Ellipsis
            )
        }


        // ========================================================
        // DIVIDER
        // ========================================================

        EducationDivider()


        // ========================================================
        // FIELD OF STUDY
        // ========================================================

        if (!education.fieldOfStudy.isNullOrBlank()) {

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.Top
            ) {

                Icon(
                    imageVector =
                        Icons.AutoMirrored.Outlined.MenuBook,

                    contentDescription = null,

                    modifier =
                        Modifier.size(21.dp),

                    tint = Aqua
                )

                Text(
                    text =
                        education.fieldOfStudy,

                    modifier =
                        Modifier.weight(1f),

                    color =
                        DarkText,

                    fontSize =
                        14.sp,

                    fontWeight =
                        FontWeight.Medium,

                    maxLines =
                        2,

                    overflow =
                        TextOverflow.Ellipsis
                )
            }


            EducationDivider()
        }


        // ========================================================
        // DURATION + CGPA
        // ========================================================

        val displayPeriod =
            education.getDisplayPeriod()

        val hasPeriod =
            displayPeriod.isNotBlank()

        val hasGrade =
            !education.grade.isNullOrBlank()


        if (hasPeriod || hasGrade) {

            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.Top
            ) {

                // =================================================
                // DURATION
                // =================================================

                if (hasPeriod) {

                    Row(
                        modifier =
                            Modifier.weight(1f),

                        verticalAlignment =
                            Alignment.Top
                    ) {

                        Icon(
                            imageVector =
                                Icons.Outlined.CalendarMonth,

                            contentDescription =
                                null,

                            modifier =
                                Modifier.size(21.dp),

                            tint =
                                SecondaryText
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                        ) {

                            Text(
                                text = "Duration",

                                color =
                                    SecondaryText,

                                fontSize =
                                    11.sp
                            )

                            Text(
                                text =
                                    displayPeriod,

                                color =
                                    DarkText,

                                fontSize =
                                    14.sp,

                                fontWeight =
                                    FontWeight.SemiBold,

                                maxLines = 2
                            )
                        }
                    }
                }


                // =================================================
                // CGPA
                // =================================================

                if (hasGrade) {

                    Row(
                        modifier =
                            Modifier.weight(1f),

                        verticalAlignment =
                            Alignment.Top
                    ) {

                        Icon(
                            imageVector =
                                Icons.Outlined.StackedBarChart,

                            contentDescription =
                                null,

                            modifier =
                                Modifier.size(21.dp),

                            tint =
                                Aqua
                        )

                        Column(
                            modifier =
                                Modifier.weight(1f)
                        ) {

                            Text(
                                text = "CGPA",

                                color =
                                    SecondaryText,

                                fontSize =
                                    11.sp
                            )

                            Text(
                                text =
                                    education.grade,

                                color =
                                    Aqua,

                                fontSize =
                                    14.sp,

                                fontWeight =
                                    FontWeight.Bold
                            )
                        }
                    }
                }
            }


            // =================================================
            // DIVIDER
            // =================================================

            if (!education.location.isNullOrBlank()) {

                EducationDivider()
            }
        }


        // ========================================================
        // LOCATION
        // ========================================================

        if (!education.location.isNullOrBlank()) {

            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.Top
            ) {

                Icon(
                    imageVector =
                        Icons.Outlined.LocationOn,

                    contentDescription =
                        null,

                    modifier =
                        Modifier.size(21.dp),

                    tint =
                        SecondaryText
                )

                Column(
                    modifier =
                        Modifier.weight(1f)
                ) {

                    Text(
                        text = "Location",

                        color =
                            SecondaryText,

                        fontSize =
                            11.sp
                    )

                    Text(
                        text =
                            education.location,

                        color =
                            DarkText,

                        fontSize =
                            14.sp,

                        fontWeight =
                            FontWeight.SemiBold,

                        maxLines = 2,

                        overflow =
                            TextOverflow.Ellipsis
                    )
                }
            }
        }


        // ========================================================
        // DESCRIPTION
        // ========================================================

        if (!education.description.isNullOrBlank()) {

            EducationDivider()

            Text(
                text =
                    education.description,

                color =
                    SecondaryText,

                fontSize =
                    13.sp,

                lineHeight =
                    18.sp,

                maxLines =
                    3,

                overflow =
                    TextOverflow.Ellipsis
            )
        }
    }
}


// ============================================================
// DOTTED DIVIDER
// ============================================================

@Composable
private fun EducationDivider() {

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
    ) {

        drawLine(
            color = DividerColor,

            start = Offset(
                0f,
                0f
            ),

            end = Offset(
                size.width,
                0f
            ),

            pathEffect =
                PathEffect.dashPathEffect(
                    floatArrayOf(
                        7f,
                        7f
                    ),
                    0f
                ),

            strokeWidth = 1.2f
        )
    }
}