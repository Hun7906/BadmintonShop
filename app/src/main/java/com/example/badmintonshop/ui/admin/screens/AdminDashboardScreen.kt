package com.example.badmintonshop.ui.admin.screens

import android.widget.Toast
import com.example.badmintonshop.data.model.deliveredOrders
import com.example.badmintonshop.data.model.revenue
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.badmintonshop.data.model.Order
import com.example.badmintonshop.data.model.OrderStatus
import com.example.badmintonshop.data.model.Product
import com.example.badmintonshop.ui.admin.components.AdminProductEditDialog
import com.example.badmintonshop.ui.theme.AdminCardBg
import com.example.badmintonshop.ui.theme.AdminDarkBg
import com.example.badmintonshop.ui.theme.AdminPrimary
import com.example.badmintonshop.ui.theme.AdminSecondary
import com.example.badmintonshop.ui.theme.AdminWarning
import com.example.badmintonshop.utils.formatVnd

@Composable
fun AdminDashboardScreen(
    products: List<Product>,
    orders: List<Order>,
    onSaveProduct: (Product) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpdateOrderStatus: (orderId: String, newStatus: OrderStatus) -> Unit,
    onOpenAdminAIAnalytics: () -> Unit,
    onRefresh: () -> Unit = {},
    onExitAdmin: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(1) } // 0: Orders, 1: Products
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    var profileOpen by remember { mutableStateOf(false) }
    if (profileOpen) {
        AdminProfileScreen(
            onClose = { profileOpen = false },
            onOrders = {
                selectedTab = 0
                profileOpen = false
                onRefresh()
            }
        )
        return
    }

    var showRevenue by remember { mutableStateOf(false) }
    if (showRevenue) {
        RevenueScreen(orders, onRefresh) { showRevenue = false }
        return
    }
    val totalRevenue = orders.deliveredOrders().revenue
    val pendingStringingCount = orders.count { it.status == OrderStatus.PREPARING }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminDarkBg)
    ) {
        // Top Admin Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(AdminCardBg)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "ADMIN DASHBOARD",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(AdminWarning)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Quản trị",
                                color = AdminDarkBg,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = "Hệ Thống Quản Lý Cửa Hàng Cầu Lông",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable { onExitAdmin() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(text = "🚪 Về App Khách", color = Color.White, fontSize = 12.sp)
                }
            }
        }

        // Stats Overview Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                title = "Doanh Thu ›",
                value = totalRevenue.formatVnd(),
                color = AdminSecondary,
                modifier = Modifier.weight(1f).clickable {
                    showRevenue = true
                    onRefresh()
                }
            )
            StatCard(
                title = "Đang Đan Cước",
                value = "$pendingStringingCount Đơn",
                color = AdminWarning,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Tổng Kho",
                value = "${products.size} Mẫu",
                color = AdminPrimary,
                modifier = Modifier.weight(1f)
            )
        }

        // AI Analytics Button & Firebase Seed Callout
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenAdminAIAnalytics() },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = AdminCardBg)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Assessment,
                        contentDescription = null,
                        tint = AdminWarning,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Phân Tích Doanh Thu & Kho Hàng 📊",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Dự báo mặt hàng sắp hết kho & đề xuất nhập cước/vợt mới",
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = { profileOpen = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, AdminPrimary)
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = AdminPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Thông Tin Admin", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            // Button Làm Mới Dữ Liệu Từ Backend Server
            OutlinedButton(
                onClick = onRefresh,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, AdminSecondary)
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = AdminSecondary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "🔄 Làm Mới Dữ Liệu Từ Server",
                    color = AdminSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = AdminCardBg,
            contentColor = AdminPrimary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = AdminPrimary
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Quản Lý Đơn Hàng (${orders.size})", color = if (selectedTab == 0) AdminPrimary else Color.Gray) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Kho Sản Phẩm (${products.size})", color = if (selectedTab == 1) AdminPrimary else Color.Gray) }
            )
        }

        // Tab Content
        Box(modifier = Modifier.fillMaxSize()) {
            if (selectedTab == 0) {
                // Orders Management List
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(orders) { order ->
                        AdminOrderCard(
                            order = order,
                            onUpdateStatus = { newStatus -> onUpdateOrderStatus(order.id, newStatus) }
                        )
                    }
                }
            } else {
                // Product Management List
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Thêm Vợt / Sản Phẩm Mới", fontWeight = FontWeight.Bold)
                        }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(products) { product ->
                            AdminProductCard(
                                product = product,
                                onEdit = { editingProduct = product },
                                onDelete = { onDeleteProduct(product.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Product Dialog
    if (showAddDialog || editingProduct != null) {
        AdminProductEditDialog(
            initialProduct = editingProduct,
            onDismiss = {
                showAddDialog = false
                editingProduct = null
            },
            onSave = { product ->
                onSaveProduct(product)
                showAddDialog = false
                editingProduct = null
            }
        )
    }
}

@Composable
fun StatCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AdminCardBg),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, fontSize = 11.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun AdminOrderCard(
    order: Order,
    onUpdateStatus: (OrderStatus) -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = AdminCardBg),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = order.id, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(order.status.colorHex))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = order.status.displayName, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(text = "Khách hàng: ${order.customerName} (${order.customerPhone})", color = Color.LightGray, fontSize = 12.sp)
            Text(text = "Địa chỉ: ${order.customerAddress}", color = Color.Gray, fontSize = 11.sp)

            if (!order.note.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "📝 Note đan cước: ${order.note}", color = AdminWarning, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(10.dp))

            Text(text = "Cập nhật tiến độ đơn hàng:", color = Color.Gray, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OrderStatus.entries.forEach { status ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (order.status == status) Color(status.colorHex) else Color.White.copy(alpha = 0.1f))
                            .clickable { onUpdateStatus(status) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = status.displayName,
                            fontSize = 10.sp,
                            color = if (order.status == status) Color.White else Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminProductCard(
    product: Product,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AdminCardBg),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = product.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = "${product.brand} • Tồn kho: ${product.stockQuantity} món", color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = product.price.formatVnd(), color = AdminSecondary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = AdminPrimary)
                }
                IconButton(onClick = onDelete) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.8f))
                }
            }
        }
    }
}
