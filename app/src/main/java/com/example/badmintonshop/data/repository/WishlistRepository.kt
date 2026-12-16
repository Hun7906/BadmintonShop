package com.example.badmintonshop.data.repository

import android.util.Log
import com.example.badmintonshop.data.api.ApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WishlistRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    fun clear() {
        _favoriteIds.value = emptySet()
    }

    fun refreshWishlist() {
        if (ApiClient.authToken.isNullOrBlank()) {
            _favoriteIds.value = emptySet()
            return
        }
        scope.launch {
            try {
                val response = ApiClient.apiService.getWishlist()
                if (response.isSuccessful) {
                    _favoriteIds.value = response.body()?.toSet() ?: emptySet()
                }
            } catch (e: Exception) {
                Log.w("WishlistRepository", "refreshWishlist failed", e)
            }
        }
    }

    fun toggleFavorite(productId: String) {
        val currentSet = _favoriteIds.value.toMutableSet()
        if (currentSet.contains(productId)) currentSet.remove(productId) else currentSet.add(productId)
        _favoriteIds.value = currentSet

        if (ApiClient.authToken.isNullOrBlank()) return
        scope.launch {
            try {
                val response = ApiClient.apiService.toggleWishlist(productId)
                if (response.isSuccessful) {
                    response.body()?.let { _favoriteIds.value = it.productIds.toSet() }
                }
            } catch (e: Exception) {
                Log.w("WishlistRepository", "toggleFavorite failed", e)
            }
        }
    }

    fun isFavorite(productId: String): Boolean = _favoriteIds.value.contains(productId)
}
