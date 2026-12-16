package com.example.badmintonshop.data.model

data class Review(
    val id: String,
    val authorName: String,
    val rating: Double,
    val comment: String,
    val date: String,
    val stringUsed: String? = null, // e.g. "Đan cước Yonex Exbolt 65 11kg"
    val userId: String? = null
)
