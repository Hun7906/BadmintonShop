package com.example.badmintonshop.data.repository

import com.example.badmintonshop.data.mock.MockData
import com.example.badmintonshop.data.model.CartItem
import com.example.badmintonshop.data.model.Order
import com.example.badmintonshop.data.model.OrderStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderRepository {

    private val _orders = MutableStateFlow<List<Order>>(MockData.sampleOrders)
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    fun createOrder(
        customerName: String,
        customerPhone: String,
        customerAddress: String,
        items: List<CartItem>,
        totalAmount: Double,
        note: String? = null
    ): Order {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val order = Order(
            id = "ORD-" + (1000..9999).random(),
            customerName = customerName,
            customerPhone = customerPhone,
            customerAddress = customerAddress,
            items = items,
            totalAmount = totalAmount,
            status = OrderStatus.PREPARING,
            createdAt = dateFormat.format(Date()),
            note = note
        )
        val currentList = _orders.value.toMutableList()
        currentList.add(0, order)
        _orders.value = currentList
        return order
    }

    fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        val currentList = _orders.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == orderId }
        if (index >= 0) {
            currentList[index] = currentList[index].copy(status = newStatus)
            _orders.value = currentList
        }
    }
}
