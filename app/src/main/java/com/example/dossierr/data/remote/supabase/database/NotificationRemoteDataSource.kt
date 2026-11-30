package com.example.dossierr.data.remote.supabase.database

import com.example.dossierr.data.remote.dto.CreateNotificationDto
import com.example.dossierr.data.remote.dto.NotificationDto
import com.example.dossierr.data.remote.services.NotificationRemoteService
import javax.inject.Inject

class NotificationRemoteDataSource @Inject constructor(
    private val notificationRemoteService: NotificationRemoteService
) {
    suspend fun sendNotification(createDto: CreateNotificationDto): NotificationDto? =
        notificationRemoteService.createNotification(createDto)

    suspend fun getNotificationsForUser(userId: String): List<NotificationDto> =
        notificationRemoteService.getNotificationsForUser(userId)
}
