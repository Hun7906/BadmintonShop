package com.example.badmintonshop.ui.admin.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.badmintonshop.data.model.BadmintonSpec
import com.example.badmintonshop.data.model.Product
import com.example.badmintonshop.data.model.ProductCategory
import com.example.badmintonshop.data.model.RacketBalance
import com.example.badmintonshop.data.model.RacketFlex
import com.example.badmintonshop.data.model.RacketWeight
import com.example.badmintonshop.ui.theme.AdminCardBg
import com.example.badmintonshop.ui.theme.AdminPrimary

@Composable
fun AdminProductEditDialog(
    initialProduct: Product? = null,
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit
) {
    val isEditing = initialProduct != null

    var name by remember { mutableStateOf(initialProduct?.name ?: "") }
    var brand by remember { mutableStateOf(initialProduct?.brand ?: "Yonex") }
    var priceStr by remember { mutableStateOf(initialProduct?.price?.toLong()?.toString() ?: "4000000") }
    var stockStr by remember { mutableStateOf(initialProduct?.stockQuantity?.toString() ?: "10") }
    var imageUrl by remember { mutableStateOf(initialProduct?.imageUrl ?: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?w=600&auto=format&fit=crop&q=80") }
    var description by remember { mutableStateOf(initialProduct?.description ?: "Sản phẩm cầu lông chính hãng chất lượng cao.") }
    var selectedCategory by remember { mutableStateOf(initialProduct?.category ?: ProductCategory.RACKET) }
    var isFeatured by remember { mutableStateOf(initialProduct?.isFeatured ?: true) }
    var isBestSeller by remember { mutableStateOf(initialProduct?.isBestSeller ?: false) }

    val scrollState = rememberScrollState()
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AdminPrimary,
        unfocusedBorderColor = Color.Gray,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = AdminPrimary,
        unfocusedLabelColor = Color.LightGray,
        cursorColor = AdminPrimary
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AdminCardBg,
        title = {
            Text(
                text = if (isEditing) "Chỉnh Sửa Sản Phẩm" else "Thêm Sản Phẩm Mới",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tên sản phẩm (VD: Yonex Astrox 100ZZ)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                Text("Danh mục:", color = Color.LightGray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProductCategory.entries.forEach { cat ->
                        val selected = selectedCategory == cat
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) AdminPrimary else Color.White.copy(alpha = 0.1f))
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = cat.displayName,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text("Thương hiệu") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = stockStr,
                        onValueChange = { stockStr = it },
                        label = { Text("Tồn kho") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Giá bán (VND)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Link hình ảnh (URL)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Mô tả chi tiết") },
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isFeatured,
                        onCheckedChange = { isFeatured = it },
                        colors = CheckboxDefaults.colors(checkedColor = AdminPrimary)
                    )
                    Text("Nổi bật (Trang chủ)", color = Color.White, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Checkbox(
                        checked = isBestSeller,
                        onCheckedChange = { isBestSeller = it },
                        colors = CheckboxDefaults.colors(checkedColor = AdminPrimary)
                    )
                    Text("Bán chạy", color = Color.White, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceStr.trim().toDoubleOrNull() ?: 0.0
                    val stock = stockStr.trim().toIntOrNull() ?: 0
                    val defaultSpec = when (selectedCategory) {
                        ProductCategory.RACKET -> initialProduct?.spec ?: BadmintonSpec(
                            weight = RacketWeight.U4,
                            balance = RacketBalance.HEAD_HEAVY,
                            flex = RacketFlex.STIFF,
                            maxTensionLbs = 28
                        )
                        ProductCategory.SHOES -> initialProduct?.spec ?: BadmintonSpec(
                            shoeSizes = listOf(39, 40, 41, 42, 43)
                        )
                        ProductCategory.STRING -> initialProduct?.spec ?: BadmintonSpec(
                            stringGauge = "0.66mm"
                        )
                        else -> initialProduct?.spec
                    }
                    val product = Product(
                        id = initialProduct?.id ?: ("p_" + System.currentTimeMillis()),
                        name = name.trim().ifBlank { "Sản Phẩm Cầu Lông Mới" },
                        brand = brand.trim().ifBlank { "Yonex" },
                        price = price,
                        originalPrice = initialProduct?.originalPrice ?: (price * 1.1),
                        imageUrl = imageUrl.trim(),
                        category = selectedCategory,
                        spec = defaultSpec,
                        stockQuantity = stock,
                        rating = initialProduct?.rating ?: 5.0,
                        reviewCount = initialProduct?.reviewCount ?: 0,
                        description = description.trim(),
                        isBestSeller = isBestSeller,
                        isFeatured = isFeatured
                    )
                    onSave(product)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary)
            ) {
                Text(text = "Lưu Sản Phẩm", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Hủy", color = Color.Gray)
            }
        }
    )
}
