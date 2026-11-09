package com.example.dossierr.domain.model

data class IncomingLinkRequest(
    val id: String,
    val senderId: String,
    val senderName: String,
    val senderUsername: String?,
    val createdAt: String
)
