package com.example.dossierr.data.repository

import com.example.dossierr.data.remote.dto.CreateNotificationDto
import com.example.dossierr.data.remote.mapper.toDomain
import com.example.dossierr.data.remote.supabase.database.NotificationRemoteDataSource
import com.example.dossierr.domain.model.Notification
import com.example.dossierr.domain.model.NotificationType
import com.example.dossierr.domain.repository.AuthRepository
import com.example.dossierr.domain.repository.NotificationRepository
import com.example.dossierr.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val notificationRemoteDataSource: NotificationRemoteDataSource,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : NotificationRepository {

    private val localNotifications = MutableStateFlow<List<Notification>>(emptyList())

    override suspend fun sendNotification(
        recipientUserId: String,
        type: String,
        title: String,
        message: String,
        targetId: String?
    ): Result<Unit> = runCatching {
        val currentUser = userRepository.getCurrentUser().getOrNull()
            ?: authRepository.getCurrentUser()?.let { authUser ->
                userRepository.getUserById(authUser.id).getOrNull()
            }

        val senderUserId = currentUser?.id
        val senderName = currentUser?.fullName?.takeIf { it.isNotBlank() }
            ?: currentUser?.username?.takeIf { it.isNotBlank() }?.let { "@$it" }
            ?: "Someone"

        if (senderUserId == recipientUserId) return@runCatching

        val createDto = CreateNotificationDto(
            recipientUserId = recipientUserId,
            senderUserId = senderUserId,
            senderName = senderName,
            type = type,
            title = title,
            message = message,
            targetId = targetId
        )

        val remoteResult = notificationRemoteDataSource.sendNotification(createDto)

        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        val newNotif = Notification(
            id = remoteResult?.id?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString(),
            recipientUserId = recipientUserId,
            senderUserId = senderUserId,
            senderName = senderName,
            type = NotificationType.fromValue(type),
            title = title,
            message = message,
            targetId = targetId,
            isRead = false,
            createdAt = remoteResult?.createdAt?.takeIf { it.isNotBlank() } ?: timestamp
        )

        localNotifications.update { current ->
            (listOf(newNotif) + current).distinctBy { it.id }
        }
    }

    override suspend fun getNotifications(): Result<List<Notification>> = runCatching {
        val currentUserId = authRepository.getCurrentUser()?.id ?: return@runCatching emptyList()

        val remoteNotifs = runCatching {
            notificationRemoteDataSource.getNotificationsForUser(currentUserId)
        }.getOrDefault(emptyList()).map { it.toDomain() }

        val currentLocal = localNotifications.value.filter { it.recipientUserId == currentUserId }
        val combined = (remoteNotifs + currentLocal).distinctBy { it.id }.sortedByDescending { it.createdAt }

        localNotifications.update { current ->
            (combined + current).distinctBy { it.id }
        }

        combined
    }
}
