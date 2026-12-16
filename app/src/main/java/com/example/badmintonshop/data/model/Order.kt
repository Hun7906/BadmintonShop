package com.example.badmintonshop.data.model

enum class PaymentMethod(val displayName: String) {
    CASH("Tiền mặt khi nhận hàng (COD)"),
    VIETQR("Chuyển khoản Qua Mã QR Code")
}

enum class OrderStatus(val displayName: String, val colorHex: Long) {
    PREPARING("Đang chuẩn bị hàng", 0xFFF59E0B),
    SHIPPING("Đang giao hàng", 0xFF3B82F6),
    COMPLETED("Giao hàng thành công", 0xFF10B981),
    CANCELLED("Đã hủy", 0xFFEF4444)
}

data class Order(
    val id: String,
    val customerName: String,
    val customerPhone: String,
    val customerAddress: String,
    val items: List<CartItem>,
    val totalAmount: Double,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val status: OrderStatus = OrderStatus.PREPARING,
    val createdAt: String,
    val note: String? = null
)
