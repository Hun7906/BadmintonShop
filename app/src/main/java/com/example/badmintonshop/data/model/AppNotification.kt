package com.example.badmintonshop.data.model

enum class NotificationType {
    ORDER_STATUS,
    PROMOTION,
    SYSTEM
}

data class AppNotification(
    val id: String = "notif_${System.currentTimeMillis()}",
    val title: String,
    val message: String,
    val timestamp: String = "Vừa xong",
    val isRead: Boolean = false,
    val type: NotificationType = NotificationType.ORDER_STATUS,
    val relatedOrderId: String? = null
)
