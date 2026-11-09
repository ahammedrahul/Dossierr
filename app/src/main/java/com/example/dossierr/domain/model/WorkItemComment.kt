package com.example.dossierr.domain.model

data class WorkItemComment(
    val id: String,
    val workItemId: String,
    val userId: String,
    val body: String,
    val createdAt: String
)
