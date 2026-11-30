package com.example.dossierr.domain.repository

import com.example.dossierr.domain.model.Notification

interface NotificationRepository {
    suspend fun sendNotification(
        recipientUserId: String,
        type: String,
        title: String,
        message: String,
        targetId: String? = null
    ): Result<Unit>

    suspend fun getNotifications(): Result<List<Notification>>
}
