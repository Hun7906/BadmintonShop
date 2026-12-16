package com.example.badmintonshop.data.repository

import android.util.Log
import com.example.badmintonshop.data.api.ApiClient
import com.example.badmintonshop.data.api.CancelOrderRequest
import com.example.badmintonshop.data.api.CreateOrderItemRequest
import com.example.badmintonshop.data.api.CreateOrderRequest
import com.example.badmintonshop.data.model.CartItem
import com.example.badmintonshop.data.model.Order
import com.example.badmintonshop.data.model.OrderStatus
import com.example.badmintonshop.data.model.PaymentMethod
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Backend REST API (`/api/v1/orders`) is the single source of truth for orders.
 * - Customer sees their own orders.
 * - Admin sees all orders and can update their status.
 */
class FirebaseOrderRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    fun clearOrders() {
        _orders.value = emptyList()
    }

    private fun normalizeOrder(order: Order): Order = order.copy(
        items = order.items.map { item ->
            item.copy(
                product = item.product.copy(imageUrl = ApiClient.resolveImageUrl(item.product.imageUrl)),
                selectedStringProduct = item.selectedStringProduct?.copy(
                    imageUrl = ApiClient.resolveImageUrl(item.selectedStringProduct.imageUrl)
                )
            )
        }
    )

    fun refreshOrders(onComplete: ((Boolean, String?) -> Unit)? = null) {
        if (ApiClient.authToken.isNullOrBlank()) {
            _orders.value = emptyList()
            onComplete?.invoke(true, null)
            return
        }
        scope.launch {
            try {
                val response = ApiClient.apiService.getOrders()
                if (response.isSuccessful) {
                    _orders.value = (response.body() ?: emptyList()).map(::normalizeOrder)
                    withContext(Dispatchers.Main) { onComplete?.invoke(true, null) }
                } else {
                    val err = ApiClient.extractErrorMessage(response, "Không thể tải đơn hàng")
                    withContext(Dispatchers.Main) { onComplete?.invoke(false, err) }
                }
            } catch (e: Exception) {
                Log.e(TAG, "refreshOrders failed", e)
                withContext(Dispatchers.Main) {
                    onComplete?.invoke(false, "Lỗi mạng khi tải đơn hàng")
                }
            }
        }
    }

    fun createOrder(
        customerName: String,
        customerPhone: String,
        customerAddress: String,
        items: List<CartItem>,
        paymentMethod: PaymentMethod = PaymentMethod.CASH,
        note: String? = null,
        onResult: (Boolean, Order?, String?) -> Unit
    ) {
        scope.launch {
            try {
                val req = CreateOrderRequest(
                    customerName = customerName,
                    customerPhone = customerPhone,
                    customerAddress = customerAddress,
                    paymentMethod = paymentMethod.name,
                    note = note?.takeIf { it.isNotBlank() },
                    items = items.map { item ->
                        CreateOrderItemRequest(
                            productId = item.product.id,
                            quantity = item.quantity,
                            stringProductId = item.selectedStringProduct?.id,
                            stringTensionLbs = item.stringTensionLbs,
                            selectedSize = item.selectedSize
                        )
                    }
                )
                val response = ApiClient.apiService.createOrder(req)
                if (response.isSuccessful) {
                    val created = response.body()?.let(::normalizeOrder)
                    if (created != null) {
                        _orders.value = listOf(created) + _orders.value.filterNot { it.id == created.id }
                    }
                    withContext(Dispatchers.Main) { onResult(true, created, null) }
                } else {
                    val err = ApiClient.extractErrorMessage(response, "Đặt hàng thất bại")
                    withContext(Dispatchers.Main) { onResult(false, null, err) }
                }
            } catch (e: Exception) {
                Log.e(TAG, "createOrder failed", e)
                withContext(Dispatchers.Main) {
                    onResult(false, null, "Lỗi mạng khi đặt hàng: ${e.localizedMessage ?: "Không kết nối được server"}")
                }
            }
        }
    }

    fun cancelOrder(
        orderId: String,
        reason: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        scope.launch {
            try {
                val response = ApiClient.apiService.cancelOrder(orderId, CancelOrderRequest(reason))
                if (response.isSuccessful) {
                    val updated = response.body()
                    if (updated != null) {
                        _orders.value = _orders.value.map { if (it.id == updated.id) updated else it }
                    }
                    withContext(Dispatchers.Main) { onResult(true, null) }
                } else {
                    val err = ApiClient.extractErrorMessage(response, "Không thể hủy đơn hàng")
                    withContext(Dispatchers.Main) { onResult(false, err) }
                }
            } catch (e: Exception) {
                Log.e(TAG, "cancelOrder failed", e)
                withContext(Dispatchers.Main) { onResult(false, "Lỗi mạng khi hủy đơn") }
            }
        }
    }

    fun updateOrderStatus(
        orderId: String,
        newStatus: OrderStatus,
        onResult: (Boolean, String?) -> Unit = { _, _ -> }
    ) {
        scope.launch {
            try {
                val response = ApiClient.apiService.updateOrderStatus(orderId, newStatus.name)
                if (response.isSuccessful) {
                    val updated = response.body()
                    if (updated != null) {
                        _orders.value = _orders.value.map { if (it.id == updated.id) updated else it }
                    }
                    withContext(Dispatchers.Main) {
                        onResult(true, "Đã cập nhật đơn #$orderId -> ${newStatus.displayName}")
                    }
                } else {
                    val err = ApiClient.extractErrorMessage(response, "Không thể cập nhật trạng thái")
                    withContext(Dispatchers.Main) { onResult(false, err) }
                }
            } catch (e: Exception) {
                Log.e(TAG, "updateOrderStatus failed", e)
                withContext(Dispatchers.Main) { onResult(false, "Lỗi mạng khi cập nhật đơn hàng") }
            }
        }
    }

    companion object {
        private const val TAG = "OrderRepository"
    }
}
