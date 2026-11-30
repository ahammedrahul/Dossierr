package com.example.dossierr.data.remote.mapper

import com.example.dossierr.data.remote.dto.CreateWorkItemDto
import com.example.dossierr.data.remote.dto.WorkItemDto
import com.example.dossierr.domain.model.WorkItem
import com.example.dossierr.domain.model.WorkItemType
import kotlinx.serialization.json.JsonPrimitive

// =====================================================
// DTO → Domain
// =====================================================

/**
 * Converts the remote WorkItemDto into
 * the domain WorkItem model.
 */
fun WorkItemDto.toDomain(): WorkItem {

    return WorkItem(

        // =================================================
        // Identity
        // =================================================

        id = id,

        portfolioId = portfolioId,

        userId = userId,


        // =================================================
        // Basic Information
        // =================================================

        title = title,

        subtitle = subtitle,

        shortDescription = shortDescription,

        detailedDescription = detailedDescription,


        // =================================================
        // Work Type
        // =================================================

        workType =
            WorkItemType.fromValue(
                workType
            ),


        // =================================================
        // Media
        // =================================================

        workImage = workImage,


        // =================================================
        // Link
        // =================================================

        workLinkTitle = workLinkTitle,

        workLink = workLink,


        // =================================================
        // Technologies
        // =================================================

        technologies = technologies.orEmpty(),


        // =================================================
        // Additional Details
        // =================================================

        additionalDetails =
            additionalDetails
                ?.mapValues { (_, value) ->

                    when (value) {

                        is JsonPrimitive -> {

                            value.content
                        }

                        else -> {

                            value.toString()
                        }
                    }
                }
                ?: emptyMap(),


        // =================================================
        // Status
        // =================================================

        status = status,


        // =================================================
        // Ordering
        // =================================================

        displayOrder = displayOrder,


        // =================================================
        // Portfolio State
        // =================================================

        isPinned = isPinned,

        isPublic = isPublic,


        // =================================================
        // Engagement
        // =================================================

        // UI/session-specific.
        // This will later come from the likes system.
        isLiked = false,

        totalViews = totalViews,

        totalLikes = totalLikes,

        totalComments = totalComments,


        // =================================================
        // Timestamps
        // =================================================

        createdAt = createdAt,

        updatedAt = updatedAt
    )
}


// =====================================================
// Domain → DTO
// =====================================================

/**
 * Converts a domain WorkItem into WorkItemDto.
 *
 * Used when updating an existing work item.
 */
fun WorkItem.toDto(): WorkItemDto {

    return WorkItemDto(

        // =================================================
        // Identity
        // =================================================

        id = id,

        portfolioId = portfolioId,

        userId = userId,


        // =================================================
        // Basic Information
        // =================================================

        title = title,

        subtitle = subtitle,

        shortDescription = shortDescription,

        detailedDescription = detailedDescription,


        // =================================================
        // Work Type
        // =================================================

        workType = workType.name,


        // =================================================
        // Media
        // =================================================

        workImage = workImage,


        // =================================================
        // Link
        // =================================================

        workLinkTitle = workLinkTitle,

        workLink = workLink,


        // =================================================
        // Technologies
        // =================================================

        technologies = technologies,


        // =================================================
        // Additional Details
        // =================================================

        additionalDetails =
            additionalDetails
                .takeIf { it.isNotEmpty() }
                ?.let { details ->

                    kotlinx.serialization.json.buildJsonObject {

                        details.forEach { (key, value) ->

                            put(
                                key,
                                JsonPrimitive(value)
                            )
                        }
                    }
                },


        // =================================================
        // Status
        // =================================================

        status = status,


        // =================================================
        // Ordering
        // =================================================

        displayOrder = displayOrder,


        // =================================================
        // Portfolio State
        // =================================================

        isPinned = isPinned,

        isPublic = isPublic,


        // =================================================
        // Statistics
        // =================================================

        totalViews = totalViews,

        totalLikes = totalLikes,

        totalComments = totalComments,


        // =================================================
        // Timestamps
        // =================================================

        createdAt = createdAt,

        updatedAt = updatedAt
    )
}


// =====================================================
// Domain → Create DTO
// =====================================================

/**
 * Converts a domain WorkItem into CreateWorkItemDto.
 *
 * Database-generated fields are intentionally
 * not included:
 *
 * - id
 * - created_at
 * - updated_at
 * - total_views
 * - total_likes
 */
fun WorkItem.toCreateDto(): CreateWorkItemDto {

    return CreateWorkItemDto(

        // =================================================
        // Identity
        // =================================================

        portfolioId = portfolioId,

        userId = userId,


        // =================================================
        // Basic Information
        // =================================================

        title = title,

        subtitle = subtitle,

        shortDescription = shortDescription,

        detailedDescription = detailedDescription,


        // =================================================
        // Work Type
        // =================================================

        workType = workType.name,


        // =================================================
        // Media
        // =================================================

        workImage = workImage,


        // =================================================
        // Link
        // =================================================

        workLinkTitle = workLinkTitle,

        workLink = workLink,


        // =================================================
        // Technologies
        // =================================================

        technologies = technologies,


        // =================================================
        // Additional Details
        // =================================================

        additionalDetails =
            additionalDetails
                .takeIf { it.isNotEmpty() }
                ?.let { details ->

                    kotlinx.serialization.json.buildJsonObject {

                        details.forEach { (key, value) ->

                            put(
                                key,
                                JsonPrimitive(value)
                            )
                        }
                    }
                },


        // =================================================
        // Status
        // =================================================

        status = status,


        // =================================================
        // Ordering
        // =================================================

        displayOrder = displayOrder,


        // =================================================
        // Portfolio State
        // =================================================

        isPinned = isPinned,

        isPublic = isPublic
    )
}