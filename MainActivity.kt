package com.example.badmintonshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.badmintonshop.data.model.ProductCategory
import com.example.badmintonshop.data.repository.CartRepository
import com.example.badmintonshop.data.repository.OrderRepository
import com.example.badmintonshop.data.repository.ProductRepository
import com.example.badmintonshop.ui.admin.components.AdminAIAnalyticsDialog
import com.example.badmintonshop.ui.admin.screens.AdminDashboardScreen
import com.example.badmintonshop.ui.customer.screens.CartScreen
import com.example.badmintonshop.ui.customer.screens.CatalogScreen
import com.example.badmintonshop.ui.customer.screens.CheckoutScreen
import com.example.badmintonshop.ui.customer.screens.CustomerAIGearScreen
import com.example.badmintonshop.ui.customer.screens.HomeScreen
import com.example.badmintonshop.ui.customer.screens.OrdersScreen
import com.example.badmintonshop.ui.customer.screens.ProductDetailScreen
import com.example.badmintonshop.ui.theme.BadmintonShopTheme
import com.example.badmintonshop.ui.theme.ElectricTeal
import com.example.badmintonshop.ui.theme.MidnightNavy

class MainActivity : ComponentActivity() {

    private val productRepository = ProductRepository()
    private val cartRepository = CartRepository()
    private val orderRepository = OrderRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var isAdminMode by remember { mutableStateOf(false) }

            BadmintonShopTheme(isAdminMode = isAdminMode) {
                MainAppNavHost(
                    productRepository = productRepository,
                    cartRepository = cartRepository,
                    orderRepository = orderRepository,
                    isAdminMode = isAdminMode,
                    onToggleAdminMode = { isAdminMode = !isAdminMode }
                )
            }
        }
    }
}

@Composable
fun MainAppNavHost(
    productRepository: ProductRepository,
    cartRepository: CartRepository,
    orderRepository: OrderRepository,
    isAdminMode: Boolean,
    onToggleAdminMode: () -> Unit
) {
    val navController = rememberNavController()

    val products by productRepository.products.collectAsState()
    val cartItems by cartRepository.cartItems.collectAsState()
    val orders by orderRepository.orders.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "home"

    var selectedCategoryForCatalog by remember { mutableStateOf<ProductCategory?>(null) }
    var selectedBrandForCatalog by remember { mutableStateOf<String?>(null) }
    var searchQueryForCatalog by remember { mutableStateOf("") }

    var selectedProductIdForDetail by remember { mutableStateOf<String?>(null) }
    var showAdminAIDialog by remember { mutableStateOf(false) }

    val isBottomBarVisible = !isAdminMode && currentRoute in listOf("home", "catalog", "ai_gear", "orders")

    Scaffold(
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
                        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI Gear") },
                        label = { Text("AI Tư Vấn", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ElectricTeal,
                            selectedTextColor = ElectricTeal,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == "orders",
                        onClick = { navController.navigate("orders") },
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
        if (isAdminMode) {
            // ADMIN DASHBOARD MODE (Completely separated UI & Theme)
            AdminDashboardScreen(
                products = products,
                orders = orders,
                onSaveProduct = { product -> productRepository.saveProduct(product) },
                onDeleteProduct = { productId -> productRepository.deleteProduct(productId) },
                onUpdateOrderStatus = { orderId, newStatus -> orderRepository.updateOrderStatus(orderId, newStatus) },
                onOpenAdminAIAnalytics = { showAdminAIDialog = true },
                onExitAdmin = onToggleAdminMode
            )

            if (showAdminAIDialog) {
                AdminAIAnalyticsDialog(
                    products = products,
                    orders = orders,
                    onDismiss = { showAdminAIDialog = false }
                )
            }
        } else {
            // CUSTOMER APP MODE
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("home") {
                    HomeScreen(
                        bestSellers = productRepository.getBestSellers(),
                        featuredProducts = productRepository.getFeaturedProducts(),
                        cartItemCount = cartItems.sumOf { it.quantity },
                        onProductClick = { product ->
                            selectedProductIdForDetail = product.id
                            navController.navigate("product_detail")
                        },
                        onAddToCartClick = { product ->
                            cartRepository.addToCart(product = product)
                        },
                        onCategoryClick = { category ->
                            selectedCategoryForCatalog = category
                            navController.navigate("catalog")
                        },
                        onOpenAIGearMatch = { navController.navigate("ai_gear") },
                        onOpenCart = { navController.navigate("cart") },
                        onSwitchToAdmin = onToggleAdminMode
                    )
                }

                composable("catalog") {
                    val filteredProducts = productRepository.getProducts(
                        category = selectedCategoryForCatalog,
                        brand = selectedBrandForCatalog,
                        searchQuery = searchQueryForCatalog
                    )

                    CatalogScreen(
                        products = filteredProducts,
                        selectedCategory = selectedCategoryForCatalog,
                        selectedBrand = selectedBrandForCatalog,
                        searchQuery = searchQueryForCatalog,
                        onCategorySelect = { selectedCategoryForCatalog = it },
                        onBrandSelect = { selectedBrandForCatalog = it },
                        onSearchChange = { searchQueryForCatalog = it },
                        onProductClick = { product ->
                            selectedProductIdForDetail = product.id
                            navController.navigate("product_detail")
                        },
                        onAddToCartClick = { product ->
                            cartRepository.addToCart(product = product)
                        }
                    )
                }

                composable("product_detail") {
                    val product = products.find { it.id == selectedProductIdForDetail } ?: products.first()
                    ProductDetailScreen(
                        product = product,
                        availableStrings = productRepository.getStrings(),
                        onBackClick = { navController.popBackStack() },
                        onAddToCart = { prod, qty, selString, tension, size ->
                            cartRepository.addToCart(
                                product = prod,
                                quantity = qty,
                                selectedStringProduct = selString,
                                stringTensionLbs = tension,
                                selectedSize = size
                            )
                            navController.navigate("cart")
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
                        },
                        onCheckoutClick = { navController.navigate("checkout") }
                    )
                }

                composable("checkout") {
                    CheckoutScreen(
                        cartItems = cartItems,
                        onBackClick = { navController.popBackStack() },
                        onPlaceOrder = { name, phone, address, note ->
                            orderRepository.createOrder(
                                customerName = name,
                                customerPhone = phone,
                                customerAddress = address,
                                items = cartItems,
                                totalAmount = cartRepository.getTotalAmount(),
                                note = note
                            )
                            cartRepository.clearCart()
                            navController.navigate("orders") {
                                popUpTo("home")
                            }
                        }
                    )
                }

                composable("orders") {
                    OrdersScreen(
                        orders = orders,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                composable("ai_gear") {
                    CustomerAIGearScreen(
                        availableProducts = products,
                        onBackClick = { navController.popBackStack() },
                        onProductClick = { product ->
                            selectedProductIdForDetail = product.id
                            navController.navigate("product_detail")
                        },
                        onAddToCartClick = { product ->
                            cartRepository.addToCart(product = product)
                        }
                    )
                }
            }
        }
    }
}
