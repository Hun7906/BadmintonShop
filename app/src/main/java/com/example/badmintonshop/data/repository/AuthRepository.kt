package com.example.badmintonshop.data.repository

import com.example.badmintonshop.data.api.ApiClient
import com.example.badmintonshop.data.api.LoginRequest
import com.example.badmintonshop.data.api.RegisterRequest
import com.example.badmintonshop.data.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AuthRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    fun login(email: String, pass: String, onResult: (Boolean, String) -> Unit) {
        scope.launch {
            try {
                val response = ApiClient.apiService.login(LoginRequest(email.trim(), pass))
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        ApiClient.authToken = body.token
                        _currentUser.value = body.user.copy(token = body.token)
                        withContext(Dispatchers.Main) {
                            onResult(true, "Đăng nhập thành công!")
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            onResult(false, "Phản hồi đăng nhập trống từ máy chủ")
                        }
                    }
                } else {
                    val err = ApiClient.extractErrorMessage(response, "Đăng nhập thất bại")
                    withContext(Dispatchers.Main) { onResult(false, err) }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Không kết nối được backend (${ApiClient.BASE_URL}): ${e.localizedMessage ?: "Lỗi mạng"}")
                }
            }
        }
    }

    fun register(name: String, email: String, pass: String, onResult: (Boolean, String) -> Unit) {
        scope.launch {
            try {
                val response = ApiClient.apiService.register(RegisterRequest(name.trim(), email.trim(), pass))
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        ApiClient.authToken = body.token
                        _currentUser.value = body.user.copy(token = body.token)
                        withContext(Dispatchers.Main) {
                            onResult(true, "Tạo tài khoản thành công!")
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            onResult(false, "Phản hồi đăng ký trống từ máy chủ")
                        }
                    }
                } else {
                    val err = ApiClient.extractErrorMessage(response, "Đăng ký thất bại")
                    withContext(Dispatchers.Main) { onResult(false, err) }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Không kết nối được backend (${ApiClient.BASE_URL}): ${e.localizedMessage ?: "Lỗi mạng"}")
                }
            }
        }
    }

    fun applyProfile(account: User) {
        val active = _currentUser.value ?: return
        if (active.id == account.id && active.role == account.role) {
            _currentUser.compareAndSet(active, account.copy(token = active.token))
        }
    }

    fun logout() {
        ApiClient.authToken = null
        _currentUser.value = null
    }
}
