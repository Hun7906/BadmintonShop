package com.example.badmintonshop.data.model

enum class UserRole {
    CUSTOMER,
    ADMIN
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole = UserRole.CUSTOMER,
    val token: String? = null,
    val phone: String? = null,
    val address: String? = null
)
