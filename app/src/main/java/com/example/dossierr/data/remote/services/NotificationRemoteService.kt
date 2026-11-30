package com.example.dossierr.data.remote.services

import com.example.dossierr.data.remote.dto.CreateNotificationDto
import com.example.dossierr.data.remote.dto.NotificationDto
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

class NotificationRemoteService @Inject constructor(
    private val postgrest: Postgrest
) {
    private companion object {
        const val NOTIFICATIONS_TABLE = "notifications"
    }

    suspend fun createNotification(createDto: CreateNotificationDto): NotificationDto? {
        return runCatching {
            postgrest
                .from(NOTIFICATIONS_TABLE)
                .insert(createDto) { select() }
                .decodeSingle<NotificationDto>()
        }.getOrElse {
            runCatching {
                postgrest.rpc(
                    function = "send_notification",
                    parameters = buildJsonObject {
                        put("recipient_id", createDto.recipientUserId)
                        put("notification_type", createDto.type)
                        put("notification_title", createDto.title)
                        put("notification_message", createDto.message)
                        createDto.targetId?.let { put("target_id", it) }
                    }
                ).decodeSingleOrNull<NotificationDto>()
            }.getOrNull()
        }
    }

    suspend fun getNotificationsForUser(userId: String): List<NotificationDto> {
        return runCatching {
            postgrest
                .from(NOTIFICATIONS_TABLE)
                .select {
                    filter { eq("recipient_user_id", userId) }
                    order(column = "created_at", order = Order.DESCENDING)
                }
                .decodeList<NotificationDto>()
        }.getOrElse {
            runCatching {
                postgrest.rpc(
                    function = "get_user_notifications",
                    parameters = buildJsonObject { put("target_user_id", userId) }
                ).decodeList<NotificationDto>()
            }.getOrElse { emptyList() }
        }
    }
}
