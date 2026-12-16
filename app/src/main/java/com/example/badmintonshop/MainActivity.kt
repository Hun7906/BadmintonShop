package com.example.badmintonshop

import android.os.Bundle
import com.example.badmintonshop.ui.profile.AccountProfileScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.safeDrawingPadding
import com.example.badmintonshop.data.model.UserRole
import com.example.badmintonshop.ui.admin.components.AdminAIAnalyticsDialog
import com.example.badmintonshop.ui.admin.screens.AdminDashboardScreen
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.badmintonshop.data.api.ApiClient
import com.example.badmintonshop.data.model.AIGearResponse
import com.example.badmintonshop.data.model.OrderStatus
import com.example.badmintonshop.data.model.PaymentMethod
import com.example.badmintonshop.data.model.ProductCategory
import com.example.badmintonshop.data.repository.AuthRepository
import com.example.badmintonshop.data.repository.CartRepository
import com.example.badmintonshop.data.repository.FirebaseOrderRepository
import com.example.badmintonshop.data.repository.FirebaseProductRepository
import com.example.badmintonshop.data.repository.NotificationRepository
import com.example.badmintonshop.data.repository.WishlistRepository
import com.example.badmintonshop.ui.customer.screens.AIGearResultScreen
import com.example.badmintonshop.ui.customer.screens.CartScreen
import com.example.badmintonshop.ui.customer.screens.CatalogScreen
import com.example.badmintonshop.ui.customer.screens.CheckoutScreen
import com.example.badmintonshop.ui.customer.screens.CustomerAIGearScreen
import com.example.badmintonshop.ui.customer.screens.HomeScreen
import com.example.badmintonshop.ui.customer.screens.LoginScreen
import com.example.badmintonshop.ui.customer.screens.NotificationsScreen
import com.example.badmintonshop.ui.customer.screens.OrdersScreen
import com.example.badmintonshop.ui.customer.screens.ProductDetailScreen
import com.example.badmintonshop.ui.customer.screens.RegisterScreen
import com.example.badmintonshop.ui.customer.screens.WishlistScreen
import com.example.badmintonshop.ui.theme.BadmintonShopTheme
import com.example.badmintonshop.ui.theme.ElectricTeal
import com.example.badmintonshop.ui.theme.MidnightNavy
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val authRepository = AuthRepository()
    private val productRepository = FirebaseProductRepository()
    private val cartRepository = CartRepository()
    private val orderRepository = FirebaseOrderRepository()
    private val wishlistRepository = WishlistRepository()
    private val notificationRepository = NotificationRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val user by authRepository.currentUser.collectAsState()
            val isAdmin = user?.role == UserRole.ADMIN
            BadmintonShopTheme(isAdminMode = isAdmin) {
                if (isAdmin) {
                    AdminSession(onLogout = authRepository::logout)
                    return@BadmintonShopTheme
                }
                MainAppNavHost(
                    authRepository = authRepository,
                    productRepository = productRepository,
                    cartRepository = cartRepository,
                    orderRepository = orderRepository,
                    wishlistRepository = wishlistRepository,
                    notificationRepository = notificationRepository
                )
            }
        }
    }
}

@Composable
fun MainAppNavHost(
    authRepository: AuthRepository,
    productRepository: FirebaseProductRepository,
    cartRepository: CartRepository,
    orderRepository: FirebaseOrderRepository,
    wishlistRepository: WishlistRepository,
    notificationRepository: NotificationRepository
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val currentUser by authRepository.currentUser.collectAsState()
    val products by productRepository.products.collectAsState()
    val cartItems by cartRepository.cartItems.collectAsState()
    val orders by orderRepository.orders.collectAsState()
    val favoriteIds by wishlistRepository.favoriteIds.collectAsState()
    val notifications by notificationRepository.notifications.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "home"

    var selectedCategoryForCatalog by remember { mutableStateOf<ProductCategory?>(null) }
    var selectedBrandForCatalog by remember { mutableStateOf<String?>(null) }
    var searchQueryForCatalog by remember { mutableStateOf("") }

    var selectedProductIdForDetail by remember { mutableStateOf<String?>(null) }
    var currentAIResult by remember { mutableStateOf<AIGearResponse?>(null) }

    val isBottomBarVisible = currentRoute in listOf("home", "catalog", "ai_gear", "orders")

    fun showNotification(message: String) {
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    // Refresh user-scoped data whenever login state changes
    LaunchedEffect(currentUser?.id) {
        productRepository.refreshProducts()
        if (currentUser != null) {
            orderRepository.refreshOrders()
            wishlistRepository.refreshWishlist()
            notificationRepository.refreshNotifications()
        } else {
            orderRepository.clearOrders()
            wishlistRepository.clear()
            notificationRepository.clear()
        }
    }

    // Refresh products when navigating to Home / Catalog
    LaunchedEffect(currentRoute) {
        if (currentRoute == "home" || currentRoute == "catalog") {
            productRepository.refreshProducts()
        }
        if (currentRoute == "orders" && currentUser != null) {
            orderRepository.refreshOrders()
        }
    }

    // Lightweight background sync via /api/v1/sync/state so changes from Admin appear automatically
    LaunchedEffect(currentUser?.id) {
        var lastProductsVer: String? = null
        var lastOrdersVer: String? = null
        var lastNotifVer: String? = null
        var lastWishVer: String? = null
        while (true) {
            delay(5_000)
            try {
                val res = ApiClient.apiService.getSyncState()
                if (res.isSuccessful) {
                    val s = res.body()
                    if (s != null) {
                        if (lastProductsVer != null && s.products != lastProductsVer) {
                            productRepository.refreshProducts()
                        }
                        if (lastOrdersVer != null && s.orders != null && s.orders != lastOrdersVer) {
                            orderRepository.refreshOrders()
                        }
                        if (lastNotifVer != null && s.notifications != null && s.notifications != lastNotifVer) {
                            notificationRepository.refreshNotifications()
                        }
                        if (lastWishVer != null && s.wishlist != null && s.wishlist != lastWishVer) {
                            wishlistRepository.refreshWishlist()
                        }
                        lastProductsVer = s.products
                        lastOrdersVer = s.orders
                        lastNotifVer = s.notifications
                        lastWishVer = s.wishlist
                    }
                }
            } catch (_: Exception) {
                // Retry on next poll
            }
        }
    }

    // Surface backend sync errors to user
    val productSyncError by productRepository.lastError.collectAsState()
    LaunchedEffect(productSyncError) {
        productSyncError?.let { snackbarHostState.showSnackbar("⚠️ $it") }
    }

    // Real-time Order Status Toast when order status changes on server
    val previousStatuses = remember { mutableMapOf<String, OrderStatus>() }
    LaunchedEffect(orders) {
        orders.forEach { order ->
            val prevStatus = previousStatuses[order.id]
            if (prevStatus != null && prevStatus != order.status) {
                showNotification("📦 Đơn hàng #${order.id} đã chuyển sang: ${order.status.displayName}!")
                notificationRepository.refreshNotifications()
            }
            previousStatuses[order.id] = order.status
        }
    }

    fun requireAuthRedirect(action: () -> Unit) {
        if (currentUser == null) {
            showNotification("🔒 Bạn cần đăng nhập để thực hiện tính năng này!")
            navController.navigate("login")
        } else {
            action()
        }
    }

    fun requireAuthNotifyOnly(action: () -> Unit) {
        if (currentUser == null) {
            showNotification("🔒 Bạn cần đăng nhập để thực hiện tính năng này!")
        } else {
            action()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                snackbar = { data ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MidnightNavy),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = data.visuals.message,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (isBottomBarVisible) {
                NavigationBar(
                    containerColor = MidnightNavy,
                    contentColor = Color.White
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "home",
                        onClick = { navController.navigate("home") },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Trang chủ") },
                        label = { Text("Trang chủ", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ElectricTeal,
                            selectedTextColor = ElectricTeal,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == "catalog",
                        onClick = { navController.navigate("catalog") },
                        icon = { Icon(Icons.Default.Search, contentDescription = "Danh mục") },
                        label = { Text("Sản phẩm", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ElectricTeal,
                            selectedTextColor = ElectricTeal,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == "ai_gear",
                        onClick = { navController.navigate("ai_gear") },
                        icon = { Icon(Icons.Default.Tune, contentDescription = "Tư Vấn Thông Số") },
                        label = { Text("Tư Vấn", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ElectricTeal,
                            selectedTextColor = ElectricTeal,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == "orders",
                        onClick = {
                            requireAuthRedirect {
                                navController.navigate("orders")
                            }
                        },
                        icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Đơn hàng") },
                        label = { Text("Đơn hàng", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ElectricTeal,
                            selectedTextColor = ElectricTeal,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
                composable("login") {
                    LoginScreen(
                        onLoginClick = { email, pass, callback ->
                            authRepository.login(email, pass) { success, msg ->
                                callback(success, msg)
                                if (success && authRepository.currentUser.value?.role == UserRole.CUSTOMER) {
                                    showNotification("🎉 $msg")
                                    navController.navigate("home") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            }
                        },
                        onNavigateToRegister = { navController.navigate("register") }
                    )
                }

                composable("register") {
                    RegisterScreen(
                        onRegisterClick = { name, email, pass, callback ->
                            authRepository.register(name, email, pass) { success, msg ->
                                callback(success, msg)
                                if (success) {
                                    showNotification("🎉 $msg")
                                    navController.navigate("home") {
                                        popUpTo("register") { inclusive = true }
                                    }
                                }
                            }
                        },
                        onNavigateToLogin = { navController.navigate("login") }
                    )
                }

                composable("home") {
                    HomeScreen(
                        bestSellers = products.filter { it.isBestSeller },
                        featuredProducts = products.filter { it.isFeatured },
                        cartItemCount = cartItems.sumOf { it.quantity },
                        unreadNotificationCount = notifications.count { !it.isRead },
                        userName = currentUser?.name,
                        onOpenProfile = {
                            if (authRepository.currentUser.value?.role == UserRole.CUSTOMER) {
                                navController.navigate("customer_profile") { launchSingleTop = true }
                            }
                        },
                        favoriteIds = favoriteIds,
                        onProductClick = { product ->
                            selectedProductIdForDetail = product.id
                            navController.navigate("product_detail")
                        },
                        onAddToCartClick = { product ->
                            requireAuthNotifyOnly {
                                cartRepository.addToCart(product = product)
                                showNotification("🛒 Đã thêm ${product.name} vào giỏ hàng!")
                            }
                        },
                        onToggleFavoriteClick = { product ->
                            requireAuthNotifyOnly {
                                val wasFavorite = wishlistRepository.isFavorite(product.id)
                                wishlistRepository.toggleFavorite(product.id)
                                if (wasFavorite) {
                                    showNotification("💔 Đã xóa ${product.name} khỏi danh sách yêu thích")
                                } else {
                                    showNotification("❤️ Đã thêm ${product.name} vào danh sách yêu thích!")
                                }
                            }
                        },
                        onCategoryClick = { category ->
                            selectedCategoryForCatalog = category
                            navController.navigate("catalog")
                        },
                        onOpenAIGearMatch = { navController.navigate("ai_gear") },
                        onOpenCart = {
                            requireAuthRedirect {
                                navController.navigate("cart")
                            }
                        },
                        onOpenWishlist = {
                            requireAuthRedirect {
                                navController.navigate("wishlist")
                            }
                        },
                        onOpenNotifications = {
                            requireAuthRedirect {
                                navController.navigate("notifications")
                            }
                        },
                        onNavigateToLogin = { navController.navigate("login") },
                        onNavigateToRegister = { navController.navigate("register") },
                        onLogoutClick = {
                            authRepository.logout()
                            showNotification("👋 Đã đăng xuất!")
                            navController.navigate("home")
                        }
                    )
                }

                composable("notifications") {
                    NotificationsScreen(
                        notifications = notifications,
                        onBackClick = { navController.popBackStack() },
                        onNotificationClick = { notif ->
                            notificationRepository.markAsRead(notif.id)
                            if (!notif.relatedOrderId.isNullOrBlank()) {
                                navController.navigate("orders")
                            }
                        },
                        onMarkAllAsReadClick = {
                            notificationRepository.markAllAsRead()
                            showNotification("✅ Đã đánh dấu tất cả thông báo là đã đọc")
                        },
                        onDeleteReadClick = {
                            notificationRepository.deleteReadNotifications()
                            showNotification("🗑️ Đã xóa các thông báo đã đọc")
                        },
                        onDeleteSingleClick = { id ->
                            notificationRepository.deleteNotification(id)
                        }
                    )
                }

                composable("wishlist") {
                    val favoriteProducts = products.filter { favoriteIds.contains(it.id) }
                    WishlistScreen(
                        favoriteProducts = favoriteProducts,
                        favoriteIds = favoriteIds,
                        onBackClick = { navController.popBackStack() },
                        onProductClick = { product ->
                            selectedProductIdForDetail = product.id
                            navController.navigate("product_detail")
                        },
                        onAddToCartClick = { product ->
                            requireAuthNotifyOnly {
                                cartRepository.addToCart(product = product)
                                showNotification("🛒 Đã thêm ${product.name} vào giỏ hàng!")
                            }
                        },
                        onToggleFavoriteClick = { product ->
                            requireAuthNotifyOnly {
                                val wasFavorite = wishlistRepository.isFavorite(product.id)
                                wishlistRepository.toggleFavorite(product.id)
                                if (wasFavorite) {
                                    showNotification(" Đã xóa ${product.name} khỏi danh sách yêu thích")
                                } else {
                                    showNotification("Đã thêm ${product.name} vào danh sách yêu thích!")
                                }
                            }
                        }
                    )
                }

                composable("catalog") {
                    val filteredProducts = products.filter { product ->
                        val matchCategory = selectedCategoryForCatalog == null || product.category == selectedCategoryForCatalog
                        val matchBrand = selectedBrandForCatalog == null || product.brand.equals(selectedBrandForCatalog, ignoreCase = true)
                        val matchSearch = searchQueryForCatalog.isBlank() || product.name.contains(searchQueryForCatalog, ignoreCase = true)
                        matchCategory && matchBrand && matchSearch
                    }

                    CatalogScreen(
                        products = filteredProducts,
                        selectedCategory = selectedCategoryForCatalog,
                        selectedBrand = selectedBrandForCatalog,
                        searchQuery = searchQueryForCatalog,
                        favoriteIds = favoriteIds,
                        onCategorySelect = { selectedCategoryForCatalog = it },
                        onBrandSelect = { selectedBrandForCatalog = it },
                        onSearchChange = { searchQueryForCatalog = it },
                        onProductClick = { product ->
                            selectedProductIdForDetail = product.id
                            navController.navigate("product_detail")
                        },
                        onAddToCartClick = { product ->
                            requireAuthNotifyOnly {
                                cartRepository.addToCart(product = product)
                                showNotification("🛒 Đã thêm ${product.name} vào giỏ hàng!")
                            }
                        },
                        onToggleFavoriteClick = { product ->
                            requireAuthNotifyOnly {
                                val wasFavorite = wishlistRepository.isFavorite(product.id)
                                wishlistRepository.toggleFavorite(product.id)
                                if (wasFavorite) {
                                    showNotification("💔 Đã xóa ${product.name} khỏi danh sách yêu thích")
                                } else {
                                    showNotification("❤️ Đã thêm ${product.name} vào danh sách yêu thích!")
                                }
                            }
                        }
                    )
                }

                composable("product_detail") {
                    val product = products.find { it.id == selectedProductIdForDetail } ?: products.firstOrNull()
                    if (product == null) {
                        LaunchedEffect(Unit) { navController.popBackStack() }
                        return@composable
                    }
                    ProductDetailScreen(
                        product = product,
                        availableStrings = products.filter { it.category == ProductCategory.STRING },
                        currentUserId = currentUser?.id,
                        onBackClick = { navController.popBackStack() },
                        onRequireLogin = { navController.navigate("login") },
                        onReviewChanged = { productRepository.refreshProducts() },
                        onShowMessage = { showNotification(it) },
                        onAddToCart = { prod, qty, selString, tension, size ->
                            requireAuthNotifyOnly {
                                cartRepository.addToCart(
                                    product = prod,
                                    quantity = qty,
                                    selectedStringProduct = selString,
                                    stringTensionLbs = tension,
                                    selectedSize = size
                                )
                                showNotification("🛒 Đã thêm ${prod.name} vào giỏ hàng!")
                                navController.navigate("cart")
                            }
                        }
                    )
                }

                composable("cart") {
                    CartScreen(
                        cartItems = cartItems,
                        onBackClick = { navController.popBackStack() },
                        onQuantityChange = { cartItemId, newQty ->
                            cartRepository.updateQuantity(cartItemId, newQty)
                        },
                        onRemoveItem = { cartItemId ->
                            cartRepository.removeFromCart(cartItemId)
                            showNotification("🗑️ Đã xóa sản phẩm khỏi giỏ hàng")
                        },
                        onCheckoutClick = {
                            requireAuthRedirect {
                                navController.navigate("checkout")
                            }
                        }
                    )
                }

                composable("checkout") {
                    CheckoutScreen(
                        cartItems = cartItems,
                        onBackClick = { navController.popBackStack() },
                        onPlaceOrder = { name, phone, address, payMethod, note ->
                            requireAuthRedirect {
                                orderRepository.createOrder(
                                    customerName = name,
                                    customerPhone = phone,
                                    customerAddress = address,
                                    items = cartItems,
                                    paymentMethod = payMethod,
                                    note = note
                                ) { success, _, errMsg ->
                                    if (success) {
                                        cartRepository.clearCart()
                                        productRepository.refreshProducts()
                                        notificationRepository.refreshNotifications()

                                        val msg = if (payMethod == PaymentMethod.VIETQR) {
                                            "📲 XÁC NHẬN THANH TOÁN VIETQR & ĐẶT HÀNG THÀNH CÔNG!"
                                        } else {
                                            "🛍️ ĐẶT HÀNG THANH TOÁN COD THÀNH CÔNG!"
                                        }
                                        showNotification(msg)
                                        navController.navigate("orders") {
                                            popUpTo("home")
                                        }
                                    } else {
                                        showNotification("❌ ${errMsg ?: "Đặt hàng thất bại"}")
                                    }
                                }
                            }
                        }
                    )
                }

                composable("customer_profile") {
                    val customer = currentUser
                    if (customer == null || customer.role != UserRole.CUSTOMER) {
                        LaunchedEffect(Unit) { navController.popBackStack() }
                    } else {
                        AccountProfileScreen(
                            expectedRole = UserRole.CUSTOMER,
                            expectedId = customer.id,
                            onSaved = authRepository::applyProfile,
                            onClose = { navController.popBackStack() },
                            onOrders = { navController.navigate("orders") { launchSingleTop = true } }
                        )
                    }
                }

                composable("orders") {
                    OrdersScreen(
                        orders = orders,
                        onBackClick = { navController.popBackStack() },
                        onCancelOrder = { orderId, reason ->
                            orderRepository.cancelOrder(orderId, reason) { success, errMsg ->
                                if (success) {
                                    productRepository.refreshProducts()
                                    notificationRepository.refreshNotifications()
                                    showNotification("🔄 Đã hủy đơn #$orderId & hoàn kho thành công!")
                                } else {
                                    showNotification("❌ ${errMsg ?: "Không thể hủy đơn hàng"}")
                                }
                            }
                        }
                    )
                }

                composable("ai_gear") {
                    CustomerAIGearScreen(
                        availableProducts = products,
                        onBackClick = { navController.popBackStack() },
                        onSearchResult = { result ->
                            currentAIResult = result
                            navController.navigate("ai_gear_result")
                        }
                    )
                }

                composable("ai_gear_result") {
                    currentAIResult?.let { result ->
                        AIGearResultScreen(
                            aiResponse = result,
                            onBackClick = { navController.popBackStack() },
                            onProductClick = { product ->
                                selectedProductIdForDetail = product.id
                                navController.navigate("product_detail")
                            }
                        )
                    }
                }
            }
        }
    }

// Keep privileged data out of the customer navigation graph and repositories.
@Composable
private fun AdminSession(onLogout: () -> Unit) {
    val productRepo = remember { FirebaseProductRepository() }
    val orderRepo = remember { FirebaseOrderRepository() }
    val products by productRepo.products.collectAsState()
    val orders by orderRepo.orders.collectAsState()
    var analytics by remember { mutableStateOf(false) }
    val messages = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val report: (Boolean, String?) -> Unit = { ok, message ->
        val text = message ?: if (ok) "Đã cập nhật" else "Không thể cập nhật"
        scope.launch { messages.showSnackbar(text) }
    }
    val onLoad: (Boolean, String?) -> Unit = { ok, message ->
        if (!ok) report(false, message)
    }
    LaunchedEffect(Unit) {
        orderRepo.refreshOrders(onLoad)
    }
    Box(Modifier.safeDrawingPadding()) {
        AdminDashboardScreen(
            products = products,
            orders = orders,
            onSaveProduct = { product -> productRepo.saveProduct(product, onResult = report) },
            onDeleteProduct = { id -> productRepo.deleteProduct(id, report) },
            onUpdateOrderStatus = { id, status -> orderRepo.updateOrderStatus(id, status, report) },
            onOpenAdminAIAnalytics = { analytics = true },
            onRefresh = {
                productRepo.refreshProducts(onLoad)
                orderRepo.refreshOrders(onLoad)
            },
            onExitAdmin = onLogout
        )
        SnackbarHost(hostState = messages, modifier = Modifier.align(Alignment.BottomCenter))
        if (analytics) {
            AdminAIAnalyticsDialog(products, orders, onDismiss = { analytics = false })
        }
    }
}
