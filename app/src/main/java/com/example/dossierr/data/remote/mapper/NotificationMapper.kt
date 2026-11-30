package com.example.dossierr.data.remote.mapper

import com.example.dossierr.data.remote.dto.NotificationDto
import com.example.dossierr.domain.model.Notification
import com.example.dossierr.domain.model.NotificationType

fun NotificationDto.toDomain(): Notification {
    return Notification(
        id = id,
        recipientUserId = recipientUserId,
        senderUserId = senderUserId,
        senderName = senderName,
        type = NotificationType.fromValue(type),
        title = title,
        message = message,
        targetId = targetId,
        isRead = isRead,
        createdAt = createdAt
    )
}
