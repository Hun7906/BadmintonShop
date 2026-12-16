package com.example.badmintonshop.data.repository

import android.util.Log
import com.example.badmintonshop.data.api.ApiClient
import com.example.badmintonshop.data.model.AppNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NotificationRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    fun clear() {
        _notifications.value = emptyList()
    }

    fun refreshNotifications() {
        if (ApiClient.authToken.isNullOrBlank()) {
            _notifications.value = emptyList()
            return
        }
        scope.launch {
            try {
                val response = ApiClient.apiService.getNotifications()
                if (response.isSuccessful) {
                    _notifications.value = response.body() ?: emptyList()
                }
            } catch (e: Exception) {
                Log.w("NotificationRepository", "refreshNotifications failed", e)
            }
        }
    }

    fun markAsRead(notificationId: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == notificationId) it.copy(isRead = true) else it
        }
        if (ApiClient.authToken.isNullOrBlank()) return
        scope.launch {
            try {
                val res = ApiClient.apiService.markNotificationRead(notificationId)
                if (res.isSuccessful) res.body()?.let { _notifications.value = it }
            } catch (_: Exception) {}
        }
    }

    fun markAllAsRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
        if (ApiClient.authToken.isNullOrBlank()) return
        scope.launch {
            try {
                val res = ApiClient.apiService.markAllNotificationsRead()
                if (res.isSuccessful) res.body()?.let { _notifications.value = it }
            } catch (_: Exception) {}
        }
    }

    fun deleteNotification(notificationId: String) {
        _notifications.value = _notifications.value.filterNot { it.id == notificationId }
        if (ApiClient.authToken.isNullOrBlank()) return
        scope.launch {
            try {
                val res = ApiClient.apiService.deleteNotification(notificationId)
                if (res.isSuccessful) res.body()?.let { _notifications.value = it }
            } catch (_: Exception) {}
        }
    }

    fun deleteReadNotifications() {
        _notifications.value = _notifications.value.filterNot { it.isRead }
        if (ApiClient.authToken.isNullOrBlank()) return
        scope.launch {
            try {
                val res = ApiClient.apiService.deleteReadNotifications()
                if (res.isSuccessful) res.body()?.let { _notifications.value = it }
            } catch (_: Exception) {}
        }
    }
}
