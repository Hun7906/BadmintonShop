package com.example.badmintonshop.data.model

data class CartItem(
    val id: String,
    val product: Product,
    val quantity: Int = 1,
    val selectedStringProduct: Product? = null, // Loại cước kèm theo đan nếu sản phẩm là Vợt
    val stringTensionLbs: Int? = null, // e.g., 24 Lbs (~11kg)
    val selectedSize: String? = null // Size giày/áo nếu có
) {
    val totalPrice: Double
        get() {
            val stringPrice = selectedStringProduct?.price ?: 0.0
            return (product.price + stringPrice) * quantity
        }
}
