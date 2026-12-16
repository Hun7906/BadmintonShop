package com.example.badmintonshop.ui.customer.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.badmintonshop.data.model.Product
import com.example.badmintonshop.data.model.ProductCategory
import com.example.badmintonshop.ui.customer.components.ProductItemCard
import com.example.badmintonshop.ui.theme.ElectricTeal
import com.example.badmintonshop.ui.theme.MidnightNavy

@Composable
fun CatalogScreen(
    products: List<Product>,
    selectedCategory: ProductCategory?,
    selectedBrand: String?,
    searchQuery: String,
    favoriteIds: Set<String> = emptySet(),
    onCategorySelect: (ProductCategory?) -> Unit,
    onBrandSelect: (String?) -> Unit,
    onSearchChange: (String) -> Unit,
    onProductClick: (Product) -> Unit,
    onAddToCartClick: (Product) -> Unit,
    onToggleFavoriteClick: (Product) -> Unit = {}
) {
    val brands = listOf("Yonex", "Victor", "Li-Ning", "Mizuno")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Search & Header Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MidnightNavy)
                .padding(16.dp)
        ) {
            Text(
                text = "DANH MỤC SẢN PHẨM",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Tìm kiếm vợt, cước, giày...", color = Color.Gray) },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = Color.Gray)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = ElectricTeal,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Category & Brand Filter Rows
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            // Category Filter Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onCategorySelect(null) },
                        label = { Text("Tất cả") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricTeal, selectedLabelColor = Color.White)
                    )
                }
                items(ProductCategory.entries.toTypedArray()) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { onCategorySelect(category) },
                        label = { Text(category.displayName) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricTeal, selectedLabelColor = Color.White)
                    )
                }
            }

            // Brand Filter Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedBrand == null,
                        onClick = { onBrandSelect(null) },
                        label = { Text("Tất cả hãng") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MidnightNavy, selectedLabelColor = Color.White)
                    )
                }
                items(brands) { brand ->
                    FilterChip(
                        selected = selectedBrand == brand,
                        onClick = { onBrandSelect(if (selectedBrand == brand) null else brand) },
                        label = { Text(brand) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MidnightNavy, selectedLabelColor = Color.White)
                    )
                }
            }
        }

        // Product Grid
        if (products.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Không tìm thấy sản phẩm phù hợp",
                    color = Color.Gray,
                    fontSize = 15.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(products) { product ->
                    ProductItemCard(
                        product = product,
                        onProductClick = onProductClick,
                        onAddToCartClick = onAddToCartClick,
                        initialIsFavorite = favoriteIds.contains(product.id),
                        onToggleFavoriteClick = onToggleFavoriteClick
                    )
                }
            }
        }
    }
}
