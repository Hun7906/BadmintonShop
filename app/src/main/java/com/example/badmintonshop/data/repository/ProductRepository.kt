package com.example.badmintonshop.data.repository

import com.example.badmintonshop.data.mock.MockData
import com.example.badmintonshop.data.model.Product
import com.example.badmintonshop.data.model.ProductCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProductRepository {

    private val _products = MutableStateFlow<List<Product>>(MockData.sampleProducts)
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    fun getProducts(
        category: ProductCategory? = null,
        brand: String? = null,
        searchQuery: String? = null
    ): List<Product> {
        return _products.value.filter { product ->
            val matchCategory = category == null || product.category == category
            val matchBrand = brand == null || brand.isBlank() || product.brand.equals(brand, ignoreCase = true)
            val matchSearch = searchQuery.isNullOrBlank() || 
                product.name.contains(searchQuery, ignoreCase = true) || 
                product.brand.contains(searchQuery, ignoreCase = true) ||
                product.description.contains(searchQuery, ignoreCase = true)
            
            matchCategory && matchBrand && matchSearch
        }
    }

    fun getProductById(id: String): Product? {
        return _products.value.find { it.id == id }
    }

    fun getBestSellers(): List<Product> {
        return _products.value.filter { it.isBestSeller }
    }

    fun getFeaturedProducts(): List<Product> {
        return _products.value.filter { it.isFeatured }
    }

    fun getStrings(): List<Product> {
        return _products.value.filter { it.category == ProductCategory.STRING }
    }

    fun saveProduct(product: Product) {
        val currentList = _products.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == product.id }
        if (index >= 0) {
            currentList[index] = product
        } else {
            currentList.add(0, product)
        }
        _products.value = currentList
    }

    fun deleteProduct(productId: String) {
        val currentList = _products.value.toMutableList()
        currentList.removeAll { it.id == productId }
        _products.value = currentList
    }
}
