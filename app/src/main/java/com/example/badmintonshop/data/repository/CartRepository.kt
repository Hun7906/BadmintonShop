package com.example.badmintonshop.data.repository

import com.example.badmintonshop.data.model.CartItem
import com.example.badmintonshop.data.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class CartRepository {

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    fun addToCart(
        product: Product,
        quantity: Int = 1,
        selectedStringProduct: Product? = null,
        stringTensionLbs: Int? = null,
        selectedSize: String? = null
    ) {
        val currentList = _cartItems.value.toMutableList()
        val existingIndex = currentList.indexOfFirst { 
            it.product.id == product.id && 
            it.selectedStringProduct?.id == selectedStringProduct?.id &&
            it.stringTensionLbs == stringTensionLbs &&
            it.selectedSize == selectedSize
        }

        if (existingIndex >= 0) {
            val item = currentList[existingIndex]
            currentList[existingIndex] = item.copy(quantity = item.quantity + quantity)
        } else {
            currentList.add(
                CartItem(
                    id = UUID.randomUUID().toString(),
                    product = product,
                    quantity = quantity,
                    selectedStringProduct = selectedStringProduct,
                    stringTensionLbs = stringTensionLbs,
                    selectedSize = selectedSize
                )
            )
        }
        _cartItems.value = currentList
    }

    fun updateQuantity(cartItemId: String, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeFromCart(cartItemId)
            return
        }
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == cartItemId }
        if (index >= 0) {
            currentList[index] = currentList[index].copy(quantity = newQuantity)
            _cartItems.value = currentList
        }
    }

    fun removeFromCart(cartItemId: String) {
        val currentList = _cartItems.value.toMutableList()
        currentList.removeAll { it.id == cartItemId }
        _cartItems.value = currentList
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    fun getTotalAmount(): Double {
        return _cartItems.value.sumOf { it.totalPrice }
    }
}
