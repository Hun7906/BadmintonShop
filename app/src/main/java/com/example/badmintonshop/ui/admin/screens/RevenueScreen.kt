package com.example.badmintonshop.ui.admin.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.badmintonshop.data.model.*
import com.example.badmintonshop.ui.theme.*
import com.example.badmintonshop.utils.formatVnd
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
internal fun RevenueScreen(orders: List<Order>, onRefresh: () -> Unit, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    var period by remember { mutableStateOf(RevenuePeriod.ALL) }
    var key by remember { mutableStateOf("") }
    var picker by remember { mutableStateOf(false) }
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
    }.format(Date())
    val keys = remember(orders, period, today) {
        (orders.map { it.createdAt.take(period.length) } + today.take(period.length))
            .distinct().sortedDescending()
    }
    val filtered = remember(orders, period, key) { orders.forPeriod(period, key) }
    val sales = remember(filtered) { filtered.deliveredOrders().sortedByDescending { it.createdAt } }
    val total = sales.revenue
    val shape = RoundedCornerShape(14.dp)
    if (picker) {
        AlertDialog(
            onDismissRequest = { picker = false },
            title = { Text("Chọn " + period.title.lowercase()) },
            text = {
                LazyColumn(Modifier.heightIn(max = 320.dp)) {
                    items(keys) { option ->
                        Text(period.label(option), color = if (option == key) AdminSecondary else AdminTextPrimary,
                            modifier = Modifier.fillMaxWidth().clickable { key = option; picker = false }.padding(14.dp))
                    }
                }
            },
            confirmButton = { TextButton(onClick = { picker = false }) { Text("Đóng") } }
        )
    }
    Column(Modifier.fillMaxSize().background(AdminDarkBg)) {
        Row(Modifier.fillMaxWidth().background(AdminCardBg).padding(8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Quay lại", tint = Color.White) }
            Text("Doanh Thu", Modifier.weight(1f), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onRefresh) { Icon(Icons.Default.Refresh, "Làm mới", tint = AdminSecondary) }
        }
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                RevenuePeriod.values().forEach { option ->
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                        .background(if (period == option) AdminPrimary else AdminCardBg)
                        .clickable {
                            period = option
                            key = today.take(option.length)
                            picker = option != RevenuePeriod.ALL
                        }.heightIn(min = 44.dp), contentAlignment = Alignment.Center) {
                        Text(option.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (period != RevenuePeriod.ALL) {
                TextButton(onClick = { picker = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(period.title + " " + period.label(key) + "  ▾", color = AdminTextPrimary)
                }
            }
        }
        androidx.compose.runtime.key(period, key) {
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Column(Modifier.fillMaxWidth().background(AdminCardBg, shape).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Tổng doanh thu", color = AdminTextSecondary, fontSize = 14.sp)
                        Text(total.formatVnd(), color = AdminSecondary, fontWeight = FontWeight.Bold, fontSize = 27.sp)
                        Text("${sales.size} đơn giao thành công", color = AdminTextPrimary, fontWeight = FontWeight.Bold)
                        if (sales.isNotEmpty()) Text("Trung bình mỗi đơn  " + (total / sales.size).formatVnd(), color = AdminTextPrimary)
                        Text("Tính theo ngày tạo đơn. Loại trừ đơn đang xử lý và đơn hủy.", color = AdminTextSecondary, fontSize = 12.sp)
                    }
                }
                if (sales.isEmpty()) {
                    item { Text("Chưa có đơn giao thành công trong khoảng thời gian này.", color = AdminTextSecondary) }
                } else {
                    item {
                        Column(Modifier.fillMaxWidth().background(AdminCardBg, shape).padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Phương thức thanh toán", color = Color.White, fontWeight = FontWeight.Bold)
                            PaymentMethod.values().forEach { method ->
                                val amount = sales.filter { it.paymentMethod == method }.revenue
                                val share = if (total > 0) (amount / total).toFloat().coerceIn(0f, 1f) else 0f
                                Row(Modifier.fillMaxWidth()) {
                                    Text(if (method == PaymentMethod.CASH) "COD" else "VietQR", Modifier.weight(1f), color = AdminTextSecondary)
                                    Text(amount.formatVnd(), color = AdminTextPrimary)
                                }
                                Box(Modifier.fillMaxWidth().height(7.dp).clip(shape).background(AdminDarkBg)) {
                                    Box(Modifier.fillMaxWidth(share).fillMaxHeight().background(
                                        if (method == PaymentMethod.CASH) AdminPrimary else AdminSecondary))
                                }
                            }
                        }
                    }
                    item { Text("Đơn hàng đã giao", fontWeight = FontWeight.Bold, color = Color.White) }
                    items(sales, key = { it.id }) { order ->
                        Column(Modifier.fillMaxWidth().background(AdminCardBg, shape).padding(14.dp)) {
                            Text("#" + order.id, color = AdminTextSecondary, fontSize = 12.sp)
                            Text(order.customerName, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(order.createdAt + "  ·  " + order.paymentMethod.displayName, color = AdminTextSecondary, fontSize = 12.sp)
                            Text(order.totalAmount.formatVnd(), color = AdminSecondary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
