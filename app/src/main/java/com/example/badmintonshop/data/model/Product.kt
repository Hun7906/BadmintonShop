package com.example.badmintonshop.data.model

enum class ProductCategory(val displayName: String) {
    RACKET("Vợt Cầu Lông"),
    SHOES("Giày Cầu Lông"),
    STRING("Cước Đan Vợt"),
    APPAREL("Quần Áo Thể Thao"),
    ACCESSORY("Phụ Kiện (Túi, Quấn cán, Cầu)")
}

data class Product(
    val id: String,
    val name: String,
    val brand: String, // Yonex, Victor, Li-Ning, Mizuno, Fleet
    val price: Double,
    val originalPrice: Double? = null,
    val imageUrl: String,
    val category: ProductCategory,
    val spec: BadmintonSpec? = null,
    val stockQuantity: Int,
    val rating: Double = 5.0,
    val reviewCount: Int = 0,
    val description: String,
    val isBestSeller: Boolean = false,
    val isFeatured: Boolean = false
)
