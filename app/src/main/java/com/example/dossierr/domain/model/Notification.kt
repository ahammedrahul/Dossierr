package com.example.dossierr.domain.model

data class Notification(
    val id: String,
    val recipientUserId: String,
    val senderUserId: String?,
    val senderName: String?,
    val type: NotificationType,
    val title: String,
    val message: String,
    val targetId: String?,
    val isRead: Boolean,
    val createdAt: String
)

enum class NotificationType {
    LIKE_PROJECT,
    LIKE_PROFILE,
    LINK_REQUEST,
    UNKNOWN;

    companion object {
        fun fromValue(value: String): NotificationType = when (value.uppercase()) {
            "LIKE_PROJECT", "LIKE_POST" -> LIKE_PROJECT
            "LIKE_PROFILE", "LIKE_PORTFOLIO" -> LIKE_PROFILE
            "LINK_REQUEST" -> LINK_REQUEST
            else -> UNKNOWN
        }
    }
}
