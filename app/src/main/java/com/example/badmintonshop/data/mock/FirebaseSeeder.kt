package com.example.badmintonshop.data.mock

import com.google.firebase.firestore.FirebaseFirestore

object FirebaseSeeder {

    fun seedDataToFirestore(onComplete: (Boolean, String) -> Unit) {
        val db = try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            onComplete(false, "Lỗi kết nối Firebase: ${e.message}")
            return
        }

        val batch = db.batch()

        // Seed Products
        MockData.sampleProducts.forEach { product ->
            val docRef = db.collection("products").document(product.id)
            val productMap = mapOf(
                "name" to product.name,
                "brand" to product.brand,
                "price" to product.price,
                "originalPrice" to product.originalPrice,
                "imageUrl" to product.imageUrl,
                "category" to product.category.name,
                "stockQuantity" to product.stockQuantity,
                "rating" to product.rating,
                "reviewCount" to product.reviewCount,
                "description" to product.description,
                "isBestSeller" to product.isBestSeller,
                "isFeatured" to product.isFeatured
            )
            batch.set(docRef, productMap)
        }

        // Seed Orders
        MockData.sampleOrders.forEach { order ->
            val docRef = db.collection("orders").document(order.id)
            val orderMap = mapOf(
                "customerName" to order.customerName,
                "customerPhone" to order.customerPhone,
                "customerAddress" to order.customerAddress,
                "totalAmount" to order.totalAmount,
                "status" to order.status.name,
                "createdAt" to order.createdAt,
                "note" to (order.note ?: "")
            )
            batch.set(docRef, orderMap)
        }

        batch.commit()
            .addOnSuccessListener {
                onComplete(true, "Đã khởi tạo dữ liệu mẫu thành công lên Firebase Firestore!")
            }
            .addOnFailureListener { e ->
                onComplete(false, "Không thể tải dữ liệu lên Firebase: ${e.message}")
            }
    }
}
