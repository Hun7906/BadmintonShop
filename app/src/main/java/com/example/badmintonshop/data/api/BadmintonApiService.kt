package com.example.badmintonshop.data.api

import com.example.badmintonshop.data.model.AIGearRequest
import com.example.badmintonshop.data.model.AIGearResponse
import com.example.badmintonshop.data.model.AppNotification
import com.example.badmintonshop.data.model.Order
import com.example.badmintonshop.data.model.Product
import com.example.badmintonshop.data.model.Review
import com.example.badmintonshop.data.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// ---------- Auth DTOs ----------
data class AdminProfileUpdate(val name: String, val phone: String, val address: String)
data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val name: String, val email: String, val password: String)
data class AuthResponse(val token: String, val user: User)

// ---------- Order DTOs ----------
data class CreateOrderItemRequest(
    val productId: String,
    val quantity: Int,
    val stringProductId: String? = null,
    val stringTensionLbs: Int? = null,
    val selectedSize: String? = null
)

data class CreateOrderRequest(
    val customerName: String,
    val customerPhone: String,
    val customerAddress: String,
    val paymentMethod: String,
    val note: String? = null,
    val items: List<CreateOrderItemRequest>
)

data class CancelOrderRequest(val reason: String? = null)

// ---------- Review DTO ----------
data class CreateReviewRequest(
    val rating: Double,
    val comment: String,
    val stringUsed: String? = null
)

// ---------- Wishlist & Sync DTOs ----------
data class WishlistToggleResponse(val favorite: Boolean, val productIds: List<String>)

data class SyncStateResponse(
    val products: String? = null,
    val orders: String? = null,
    val notifications: String? = null,
    val wishlist: String? = null
)

interface BadmintonApiService {

    // ---- Auth ----
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @GET("api/v1/auth/me")
    suspend fun getMe(): Response<User>

    @PUT("api/v1/auth/me")
    suspend fun updateAdminProfile(@Body data: AdminProfileUpdate): Response<User>

    // ---- Products ----
    @GET("api/v1/products")
    suspend fun getProducts(
        @Query("category") category: String? = null,
        @Query("brand") brand: String? = null,
        @Query("search") search: String? = null
    ): Response<List<Product>>

    @GET("api/v1/products/{id}")
    suspend fun getProductById(@Path("id") id: String): Response<Product>

    @POST("api/v1/products")
    suspend fun createProduct(@Body product: Product): Response<Product>

    @PUT("api/v1/products/{id}")
    suspend fun updateProduct(@Path("id") id: String, @Body product: Product): Response<Product>

    @DELETE("api/v1/products/{id}")
    suspend fun deleteProduct(@Path("id") id: String): Response<Unit>

    // ---- Reviews ----
    @GET("api/v1/products/{productId}/reviews")
    suspend fun getReviews(@Path("productId") productId: String): Response<List<Review>>

    @POST("api/v1/products/{productId}/reviews")
    suspend fun createReview(
        @Path("productId") productId: String,
        @Body request: CreateReviewRequest
    ): Response<Review>

    @DELETE("api/v1/products/{productId}/reviews/{reviewId}")
    suspend fun deleteReview(
        @Path("productId") productId: String,
        @Path("reviewId") reviewId: String
    ): Response<Unit>

    // ---- Orders ----
    @GET("api/v1/orders")
    suspend fun getOrders(): Response<List<Order>>

    @POST("api/v1/orders")
    suspend fun createOrder(@Body request: CreateOrderRequest): Response<Order>

    @POST("api/v1/orders/{id}/cancel")
    suspend fun cancelOrder(
        @Path("id") id: String,
        @Body request: CancelOrderRequest
    ): Response<Order>

    @PUT("api/v1/orders/{id}/status")
    suspend fun updateOrderStatus(
        @Path("id") id: String,
        @Query("status") status: String
    ): Response<Order>

    // ---- Wishlist ----
    @GET("api/v1/wishlist")
    suspend fun getWishlist(): Response<List<String>>

    @POST("api/v1/wishlist/{productId}/toggle")
    suspend fun toggleWishlist(@Path("productId") productId: String): Response<WishlistToggleResponse>

    // ---- Notifications ----
    @GET("api/v1/notifications")
    suspend fun getNotifications(): Response<List<AppNotification>>

    @PUT("api/v1/notifications/read-all")
    suspend fun markAllNotificationsRead(): Response<List<AppNotification>>

    @PUT("api/v1/notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: String): Response<List<AppNotification>>

    @DELETE("api/v1/notifications/read")
    suspend fun deleteReadNotifications(): Response<List<AppNotification>>

    @DELETE("api/v1/notifications/{id}")
    suspend fun deleteNotification(@Path("id") id: String): Response<List<AppNotification>>

    // ---- Sync ----
    @GET("api/v1/sync/state")
    suspend fun getSyncState(): Response<SyncStateResponse>

    // ---- AI (optional server endpoint) ----
    @POST("api/v1/ai/recommend-gear")
    suspend fun recommendGear(@Body request: AIGearRequest): Response<AIGearResponse>
}
