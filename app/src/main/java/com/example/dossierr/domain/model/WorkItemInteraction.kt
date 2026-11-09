package com.example.dossierr.domain.model

data class WorkItemInteraction(
    val workItemId: String,
    val isLiked: Boolean,
    val isSaved: Boolean
)
