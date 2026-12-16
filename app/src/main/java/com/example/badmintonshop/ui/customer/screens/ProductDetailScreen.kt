package com.example.badmintonshop.ui.customer.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.badmintonshop.data.api.ApiClient
import com.example.badmintonshop.data.api.CreateReviewRequest
import com.example.badmintonshop.data.model.Product
import com.example.badmintonshop.data.model.ProductCategory
import com.example.badmintonshop.data.model.Review
import com.example.badmintonshop.ui.theme.ElectricTeal
import com.example.badmintonshop.ui.theme.MidnightNavy
import com.example.badmintonshop.ui.theme.WarmAmber
import com.example.badmintonshop.utils.formatVnd
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ProductDetailScreen(
    product: Product,
    availableStrings: List<Product>,
    currentUserId: String? = null,
    onBackClick: () -> Unit,
    onRequireLogin: () -> Unit = {},
    onReviewChanged: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onAddToCart: (product: Product, quantity: Int, selectedString: Product?, stringTensionLbs: Int?, selectedSize: String?) -> Unit
) {
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    var quantity by remember { mutableIntStateOf(1) }
    var selectedString by remember { mutableStateOf<Product?>(null) }
    var stringTensionLbs by remember { mutableIntStateOf(24) } // Default 24 Lbs (~11kg)
    var selectedSize by remember { mutableStateOf<String?>(product.spec?.shoeSizes?.firstOrNull()?.toString()) }

    // Realtime reviews state synced with backend DB
    var reviews by remember(product.id) { mutableStateOf<List<Review>>(emptyList()) }
    var isLoadingReviews by remember(product.id) { mutableStateOf(true) }
    var reviewRating by remember(product.id) { mutableIntStateOf(5) }
    var reviewComment by remember(product.id) { mutableStateOf("") }
    var reviewStringUsed by remember(product.id) { mutableStateOf("") }
    var isSubmittingReview by remember(product.id) { mutableStateOf(false) }

    suspend fun fetchReviews() {
        try {
            val res = ApiClient.apiService.getReviews(product.id)
            if (res.isSuccessful) {
                reviews = res.body() ?: emptyList()
            }
        } catch (_: Exception) {
            // Keep existing list on transient network error
        } finally {
            isLoadingReviews = false
        }
    }

    // Load immediately and poll every 4s for realtime sync across users
    LaunchedEffect(product.id) {
        isLoadingReviews = true
        while (true) {
            fetchReviews()
            delay(4_000)
        }
    }

    val isRacket = product.category == ProductCategory.RACKET

    val totalPrice = (product.price + (selectedString?.price ?: 0.0)) * quantity

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
                .padding(bottom = 90.dp)
        ) {
            // Header Image & Back Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(Color(0xFFF1F5F9))
            ) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .padding(16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MidnightNavy.copy(alpha = 0.7f))
                        .align(Alignment.TopStart)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = Color.White
                    )
                }
            }

            // Main Details Info
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MidnightNavy)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = product.brand,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = WarmAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${product.rating} (${product.reviewCount} đánh giá)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = product.price.formatVnd(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = ElectricTeal
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(16.dp))

                // Badminton Specs Section (If Racket)
                if (isRacket && product.spec != null) {
                    Text(
                        text = "Thông Số Kỹ Thuật Vợt 🏸",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            SpecRow("Trọng lượng / Chu vi cán", product.spec.weight?.name ?: "4U")
                            SpecRow("Điểm cân bằng", when(product.spec.balance) {
                                com.example.badmintonshop.data.model.RacketBalance.HEAD_HEAVY -> "Nặng đầu (Thiên công)"
                                com.example.badmintonshop.data.model.RacketBalance.EVEN_BALANCE -> "Cân bằng (Toàn diện)"
                                com.example.badmintonshop.data.model.RacketBalance.HEAD_LIGHT -> "Nhẹ đầu (Tốc độ)"
                                else -> "Cân bằng"
                            })
                            SpecRow("Độ dẻo thân vợt", when(product.spec.flex) {
                                com.example.badmintonshop.data.model.RacketFlex.STIFF -> "Thân Cứng"
                                com.example.badmintonshop.data.model.RacketFlex.MEDIUM -> "Trung Bình"
                                com.example.badmintonshop.data.model.RacketFlex.FLEXIBLE -> "Thân Dẻo (Trợ lực)"
                                else -> "Trung Bình"
                            })
                            SpecRow("Sức căng tối đa", "${product.spec.maxTensionLbs ?: 28} Lbs (~12.5 kg)")
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }

                // STRINGING SELECTOR SECTION (Dành riêng cho mua Vợt)
                if (isRacket) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Build,
                                    contentDescription = null,
                                    tint = ElectricTeal
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Dịch Vụ Đan Cước Tùy Chọn 🎯",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MidnightNavy
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Chọn loại cước & số kg/lbs bạn muốn shop đan sẵn trước khi giao hàng.",
                                fontSize = 12.sp,
                                color = MidnightNavy.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Radio Option 1: Không đan (Khung trần)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedString = null }
                            ) {
                                RadioButton(
                                    selected = selectedString == null,
                                    onClick = { selectedString = null },
                                    colors = RadioButtonDefaults.colors(selectedColor = ElectricTeal)
                                )
                                Text("Không đan cước (Chỉ lấy khung trần)", fontSize = 13.sp)
                            }

                            // String options from availableStrings
                            availableStrings.forEach { stringProd ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedString = stringProd }
                                ) {
                                    RadioButton(
                                        selected = selectedString?.id == stringProd.id,
                                        onClick = { selectedString = stringProd },
                                        colors = RadioButtonDefaults.colors(selectedColor = ElectricTeal)
                                    )
                                    Text(
                                        text = "${stringProd.name} (+${stringProd.price.formatVnd()})",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            // Tension Slider if string is selected
                            if (selectedString != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = ElectricTeal.copy(alpha = 0.3f))
                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "Mức Căng Cước: $stringTensionLbs Lbs (~${(stringTensionLbs * 0.453).toInt()} kg)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MidnightNavy
                                )
                                Slider(
                                    value = stringTensionLbs.toFloat(),
                                    onValueChange = { stringTensionLbs = it.toInt() },
                                    valueRange = 20f..30f,
                                    steps = 9,
                                    colors = SliderDefaults.colors(
                                        thumbColor = ElectricTeal,
                                        activeTrackColor = ElectricTeal
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }

                // Description
                Text(
                    text = "Mô Tả Sản Phẩm",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = product.description,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Customer Reviews Section (Synced Realtime with Backend DB)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Đánh Giá Từ Lông Thủ 💬 (${reviews.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                // Comment Composer Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (currentUserId == null) {
                            Text(
                                text = "Đăng nhập để chia sẻ cảm nhận về sản phẩm này.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = onRequireLogin,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("🔒 Đăng nhập để viết đánh giá", fontWeight = FontWeight.Bold, color = ElectricTeal)
                            }
                        } else {
                            Text(
                                text = "Viết đánh giá của bạn",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            // Interactive 1..5 Star Picker
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Chấm điểm:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.width(6.dp))
                                (1..5).forEach { star ->
                                    Icon(
                                        imageVector = if (star <= reviewRating) Icons.Default.Star else Icons.Outlined.StarBorder,
                                        contentDescription = "$star sao",
                                        tint = WarmAmber,
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clickable { reviewRating = star }
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("$reviewRating.0", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            if (isRacket || product.category == ProductCategory.SHOES) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = reviewStringUsed,
                                    onValueChange = { reviewStringUsed = it },
                                    label = {
                                        Text(
                                            if (isRacket) "Cước & mức căng đã dùng (tùy chọn)" else "Size đã mua (tùy chọn)",
                                            fontSize = 12.sp
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = reviewComment,
                                onValueChange = { reviewComment = it },
                                label = { Text("Cảm nhận của bạn về sản phẩm...", fontSize = 12.sp) },
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    val text = reviewComment.trim()
                                    if (text.isEmpty()) {
                                        onShowMessage("⚠️ Vui lòng nhập nội dung đánh giá")
                                        return@Button
                                    }
                                    isSubmittingReview = true
                                    scope.launch {
                                        try {
                                            val res = ApiClient.apiService.createReview(
                                                productId = product.id,
                                                request = CreateReviewRequest(
                                                    rating = reviewRating.toDouble(),
                                                    comment = text,
                                                    stringUsed = reviewStringUsed.trim().takeIf { it.isNotEmpty() }
                                                )
                                            )
                                            if (res.isSuccessful) {
                                                val created = res.body()
                                                if (created != null) {
                                                    reviews = listOf(created) + reviews.filterNot { it.id == created.id }
                                                }
                                                reviewComment = ""
                                                reviewStringUsed = ""
                                                reviewRating = 5
                                                onReviewChanged()
                                                onShowMessage("✅ Đã gửi đánh giá thành công!")
                                            } else {
                                                onShowMessage("❌ ${ApiClient.extractErrorMessage(res, "Gửi đánh giá thất bại")}")
                                            }
                                        } catch (e: Exception) {
                                            onShowMessage("❌ Lỗi kết nối khi gửi đánh giá")
                                        } finally {
                                            isSubmittingReview = false
                                        }
                                    }
                                },
                                enabled = !isSubmittingReview,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricTeal),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (isSubmittingReview) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Đang gửi...", fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(imageVector = Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Gửi Đánh Giá", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Reviews List
                if (isLoadingReviews && reviews.isEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ElectricTeal)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Đang tải đánh giá...", fontSize = 12.sp, color = Color.Gray)
                    }
                } else if (reviews.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Chưa có đánh giá nào cho sản phẩm này. Hãy là lông thủ đầu tiên chia sẻ cảm nhận!",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        reviews.forEach { review ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column {
                                            Text(text = review.authorName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(text = review.date, fontSize = 10.sp, color = Color.Gray)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = WarmAmber,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text(text = String.format("%.1f", review.rating), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            if (currentUserId != null && review.userId == currentUserId) {
                                                IconButton(
                                                    onClick = {
                                                        scope.launch {
                                                            try {
                                                                val res = ApiClient.apiService.deleteReview(product.id, review.id)
                                                                if (res.isSuccessful) {
                                                                    reviews = reviews.filterNot { it.id == review.id }
                                                                    onReviewChanged()
                                                                    onShowMessage("🗑️ Đã xóa đánh giá của bạn")
                                                                } else {
                                                                    onShowMessage("❌ ${ApiClient.extractErrorMessage(res, "Không thể xóa đánh giá")}")
                                                                }
                                                            } catch (_: Exception) {
                                                                onShowMessage("❌ Lỗi mạng khi xóa đánh giá")
                                                            }
                                                        }
                                                    },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Xóa đánh giá",
                                                        tint = Color.Red.copy(alpha = 0.75f),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (!review.stringUsed.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(ElectricTeal.copy(alpha = 0.14f))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = "🏸 ${review.stringUsed}",
                                                fontSize = 11.sp,
                                                color = ElectricTeal,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = review.comment,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 19.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Quantity Selector
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Số lượng mua:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        IconButton(
                            onClick = { if (quantity > 1) quantity-- },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease")
                        }
                        Text(
                            text = "$quantity",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        IconButton(
                            onClick = { quantity++ },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Increase")
                        }
                    }
                }
            }
        }

        // Bottom Add to Cart Bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Tổng tiền:", fontSize = 12.sp, color = Color.Gray)
                    Text(
                        text = totalPrice.formatVnd(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ElectricTeal
                    )
                }

                Button(
                    onClick = {
                        onAddToCart(product, quantity, selectedString, if (selectedString != null) stringTensionLbs else null, selectedSize)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MidnightNavy),
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(imageVector = Icons.Default.AddShoppingCart, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Thêm Vào Giỏ", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
