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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.badmintonshop.data.ai.GeminiAIService
import com.example.badmintonshop.data.model.AIGearRequest
import com.example.badmintonshop.data.model.AIGearResponse
import com.example.badmintonshop.data.model.PlayStyle
import com.example.badmintonshop.data.model.PlayerLevel
import com.example.badmintonshop.data.model.Product
import com.example.badmintonshop.data.model.WristPower
import com.example.badmintonshop.ui.theme.ElectricTeal
import com.example.badmintonshop.ui.theme.MidnightNavy
import com.example.badmintonshop.ui.theme.WarmAmber
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CustomerAIGearScreen(
    availableProducts: List<Product>,
    onBackClick: () -> Unit,
    onSearchResult: (AIGearResponse) -> Unit
) {
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    var selectedPlayStyle by remember { mutableStateOf(PlayStyle.POWER_ATTACK) }
    var selectedPlayerLevel by remember { mutableStateOf(PlayerLevel.INTERMEDIATE) }
    var selectedWristPower by remember { mutableStateOf(WristPower.MEDIUM) }

    var isAnalyzing by remember { mutableStateOf(false) }

    val aiService = remember { GeminiAIService() }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MidnightNavy)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = WarmAmber,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "TÌM LOẠI VỢT PHÙ HỢP",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(16.dp)
            ) {
                // Intro Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Tư Vấn & Khớp Loại Vợt Theo Tiêu Chí 🏸",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MidnightNavy
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Nhập lối chơi & trình độ để hệ thống tự động tìm kiếm trong kho sản phẩm dòng vợt đáp ứng chính xác tiêu chí của bạn.",
                            fontSize = 12.sp,
                            color = MidnightNavy.copy(alpha = 0.8f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Step 1: Play Style
                Text(text = "1. Lối Chơi Ưu Thích Của Bạn:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                PlayStyle.entries.forEach { style ->
                    SelectableOptionRow(
                        text = style.displayName,
                        isSelected = selectedPlayStyle == style,
                        onSelect = { selectedPlayStyle = style }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Step 2: Player Level
                Text(text = "2. Trình Độ & Kinh Nghiệm Chơi:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                PlayerLevel.entries.forEach { level ->
                    SelectableOptionRow(
                        text = level.displayName,
                        isSelected = selectedPlayerLevel == level,
                        onSelect = { selectedPlayerLevel = level }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Step 3: Wrist Power
                Text(text = "3. Lực Cổ Tay Của Bạn:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                WristPower.entries.forEach { power ->
                    SelectableOptionRow(
                        text = power.displayName,
                        isSelected = selectedWristPower == power,
                        onSelect = { selectedWristPower = power }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Search Button
                Button(
                    onClick = {
                        isAnalyzing = true
                        scope.launch {
                            delay(1200) // Simulated loading effect for database scanning
                            val request = AIGearRequest(
                                playStyle = selectedPlayStyle,
                                playerLevel = selectedPlayerLevel,
                                wristPower = selectedWristPower
                            )
                            val result = aiService.analyzeAndRecommendGear(request, availableProducts)
                            isAnalyzing = false
                            onSearchResult(result)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricTeal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tìm Loại Vợt Phù Hợp 🎯",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }

        // FULL SCREEN LOADING OVERLAY
        if (isAnalyzing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MidnightNavy.copy(alpha = 0.92f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    CircularProgressIndicator(
                        color = ElectricTeal,
                        strokeWidth = 4.dp,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Đang quét cơ sở dữ liệu...",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Đang phân tích thông số 3U/4U & đối chiếu các mẫu vợt trong kho",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SelectableOptionRow(
    text: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onSelect() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onSelect,
                colors = RadioButtonDefaults.colors(selectedColor = ElectricTeal)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) MidnightNavy else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
