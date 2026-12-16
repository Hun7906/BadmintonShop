package com.example.badmintonshop.data.repository

import android.util.Log
import com.example.badmintonshop.data.api.ApiClient
import com.example.badmintonshop.data.model.Product
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Backend REST API (`/api/v1/products`) is the SINGLE SOURCE OF TRUTH for products.
 * Both Admin and Customer screens read from and write to this repository so changes
 * persist in the SQLite/Prisma database and sync across screens.
 */
class FirebaseProductRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    init {
        refreshProducts()
    }

    private fun normalize(product: Product): Product =
        product.copy(imageUrl = ApiClient.resolveImageUrl(product.imageUrl))

    fun refreshProducts(onComplete: ((Boolean, String?) -> Unit)? = null) {
        scope.launch {
            _isLoading.value = true
            try {
                val response = ApiClient.apiService.getProducts()
                if (response.isSuccessful) {
                    _products.value = (response.body() ?: emptyList()).map(::normalize)
                    _lastError.value = null
                    withContext(Dispatchers.Main) { onComplete?.invoke(true, null) }
                } else {
                    val err = ApiClient.extractErrorMessage(response, "Không thể tải danh sách sản phẩm")
                    _lastError.value = err
                    withContext(Dispatchers.Main) { onComplete?.invoke(false, err) }
                }
            } catch (e: Exception) {
                Log.e(TAG, "refreshProducts failed", e)
                val err = "Không kết nối được backend (${ApiClient.BASE_URL})"
                _lastError.value = err
                withContext(Dispatchers.Main) { onComplete?.invoke(false, err) }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveProduct(
        product: Product,
        isNew: Boolean = _products.value.none { it.id == product.id },
        onResult: (success: Boolean, message: String?) -> Unit = { _, _ -> }
    ) {
        scope.launch {
            try {
                val response = if (isNew) {
                    ApiClient.apiService.createProduct(product)
                } else {
                    ApiClient.apiService.updateProduct(product.id, product)
                }

                if (response.isSuccessful) {
                    val saved = response.body()?.let(::normalize)
                    if (saved != null) {
                        val updated = _products.value.toMutableList()
                        val idx = updated.indexOfFirst { it.id == saved.id }
                        if (idx >= 0) updated[idx] = saved else updated.add(0, saved)
                        _products.value = updated
                    }
                    _lastError.value = null
                    // Re-fetch from server so list order & server fields are 100% in sync
                    refreshProducts()
                    withContext(Dispatchers.Main) {
                        onResult(true, if (isNew) "Đã thêm sản phẩm mới!" else "Đã cập nhật sản phẩm!")
                    }
                } else {
                    val err = ApiClient.extractErrorMessage(response, "Không thể lưu sản phẩm")
                    _lastError.value = err
                    withContext(Dispatchers.Main) { onResult(false, err) }
                }
            } catch (e: Exception) {
                Log.e(TAG, "saveProduct failed", e)
                val err = "Lỗi mạng khi lưu sản phẩm: ${e.localizedMessage ?: "Không kết nối được server"}"
                _lastError.value = err
                withContext(Dispatchers.Main) { onResult(false, err) }
            }
        }
    }

    fun deleteProduct(
        productId: String,
        onResult: (success: Boolean, message: String?) -> Unit = { _, _ -> }
    ) {
        scope.launch {
            try {
                val response = ApiClient.apiService.deleteProduct(productId)
                if (response.isSuccessful) {
                    _products.value = _products.value.filterNot { it.id == productId }
                    _lastError.value = null
                    withContext(Dispatchers.Main) { onResult(true, "Đã xóa sản phẩm!") }
                } else {
                    val err = ApiClient.extractErrorMessage(response, "Không thể xóa sản phẩm")
                    _lastError.value = err
                    withContext(Dispatchers.Main) { onResult(false, err) }
                }
            } catch (e: Exception) {
                Log.e(TAG, "deleteProduct failed", e)
                val err = "Lỗi mạng khi xóa sản phẩm: ${e.localizedMessage ?: "Không kết nối được server"}"
                _lastError.value = err
                withContext(Dispatchers.Main) { onResult(false, err) }
            }
        }
    }

    companion object {
        private const val TAG = "ProductRepository"
    }
}
