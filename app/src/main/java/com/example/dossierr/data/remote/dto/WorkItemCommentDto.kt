package com.example.dossierr.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WorkItemCommentDto(
    @SerialName("id") val id: String,
    @SerialName("work_item_id") val workItemId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("body") val body: String,
    @SerialName("created_at") val createdAt: String
)

@Serializable
data class CreateWorkItemCommentDto(
    @SerialName("work_item_id") val workItemId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("body") val body: String
)
