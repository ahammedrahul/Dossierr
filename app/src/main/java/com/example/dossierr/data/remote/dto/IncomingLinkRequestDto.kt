package com.example.dossierr.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class IncomingLinkRequestDto(
    @SerialName("request_id") val requestId: String,
    @SerialName("sender_id") val senderId: String,
    @SerialName("sender_full_name") val senderFullName: String? = null,
    @SerialName("sender_username") val senderUsername: String? = null,
    @SerialName("created_at") val createdAt: String
)
