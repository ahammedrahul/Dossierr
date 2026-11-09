package com.example.dossierr.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WorkItemInteractionDto(
    @SerialName("work_item_id") val workItemId: String,
    @SerialName("is_liked") val isLiked: Boolean,
    @SerialName("is_saved") val isSaved: Boolean
)
