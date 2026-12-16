package com.example.badmintonshop.data.ai

import com.example.badmintonshop.data.model.AIGearRequest
import com.example.badmintonshop.data.model.AIGearResponse
import com.example.badmintonshop.data.model.Order
import com.example.badmintonshop.data.model.PlayStyle
import com.example.badmintonshop.data.model.PlayerLevel
import com.example.badmintonshop.data.model.Product
import com.example.badmintonshop.data.model.ProductMatch
import com.example.badmintonshop.data.model.RacketBalance
import com.example.badmintonshop.data.model.RacketFlex
import com.example.badmintonshop.data.model.RacketWeight
import com.example.badmintonshop.data.model.WristPower

import com.example.badmintonshop.data.model.deliveredOrders
import com.example.badmintonshop.data.model.revenue
import com.example.badmintonshop.utils.formatVnd

class GeminiAIService {

    fun analyzeAndRecommendGear(
        request: AIGearRequest,
        availableProducts: List<Product>
    ): AIGearResponse {
        val (recommendedWeight, recommendedBalance, recommendedFlex, recommendedString, tensionLbs, reasoning) = when {
            request.playStyle == PlayStyle.POWER_ATTACK && request.wristPower == WristPower.STRONG -> {
                Tuple6(
                    "3U / 4U (84g - 88g)",
                    "Nặng đầu (Head Heavy ~300mm)",
                    "Thân Cứng (Stiff Shaft)",
                    "Yonex BG80 Power / BG65 Ti",
                    26,
                    "Lực tay khỏe kết hợp lối chơi tấn công uy lực đòi hỏi vợt nặng đầu, thân cứng để dồn tối đa lực vào cú đập Smash. Mức căng 26 Lbs giúp cầu cắm sạt vạch."
                )
            }
            request.playStyle == PlayStyle.POWER_ATTACK -> {
                Tuple6(
                    "4U (80 - 84g)",
                    "Hơi nặng đầu (Head Heavy ~295mm)",
                    "Trung bình / Hơi dẻo",
                    "Yonex Exbolt 65",
                    24,
                    "Lối chơi tấn công nhưng lực tay trung bình nên chọn vợt 4U hơi nặng đầu kết hợp cước trợ lực Exbolt 65 đan 24 Lbs để vừa có cú đập nổ đanh vừa không bị mỏi cổ tay."
                )
            }
            request.playStyle == PlayStyle.SPEED_DEFENSE -> {
                Tuple6(
                    "4U / 5U (78g - 83g)",
                    "Nhẹ đầu / Cân bằng (Head Light)",
                    "Thân Cứng vừa phải",
                    "Yonex Nanoflare / Exbolt 63",
                    23,
                    "Lối chơi tốc độ phản tạt cần vợt nhẹ đầu swing speed nhanh. Mức căng 23-24 Lbs giúp phòng thủ xoay chuyển vợt linh hoạt trước các cú đập của đối thủ."
                )
            }
            else -> {
                Tuple6(
                    "4U (80 - 84g)",
                    "Cân bằng (Even Balance ~290mm)",
                    "Thân Dẻo vừa (Medium Flex)",
                    "Yonex BG65 Titanium",
                    23,
                    "Lối chơi điều cầu toàn diện ưu tiên sự linh hoạt và kiểm soát nhịp độ. Vợt cân bằng 4U đan cước BG65 23 Lbs cho độ bền cao và cảm giác cầu êm ái."
                )
            }
        }

        // Match with top available products
        val matchedProducts = availableProducts.map { product ->
            var score = 70
            if (product.brand.equals("Yonex", ignoreCase = true)) score += 10
            if (request.playStyle == PlayStyle.POWER_ATTACK && product.spec?.balance == RacketBalance.HEAD_HEAVY) score += 15
            if (request.playStyle == PlayStyle.SPEED_DEFENSE && product.spec?.balance == RacketBalance.HEAD_LIGHT) score += 15
            if (request.playStyle == PlayStyle.ALL_ROUND && product.spec?.balance == RacketBalance.EVEN_BALANCE) score += 15
            if (product.isBestSeller) score += 5

            ProductMatch(
                product = product,
                matchPercentage = score.coerceAtMost(98),
                matchReason = "Phù hợp với thông số $recommendedWeight & $recommendedBalance"
            )
        }.sortedByDescending { it.matchPercentage }.take(2)

        return AIGearResponse(
            recommendedWeight = recommendedWeight,
            recommendedBalance = recommendedBalance,
            recommendedFlex = recommendedFlex,
            recommendedString = recommendedString,
            recommendedTensionLbs = tensionLbs,
            reasoning = reasoning,
            topMatchedProducts = matchedProducts
        )
    }

    fun generateAdminBusinessInsights(
        products: List<Product>,
        orders: List<Order>
    ): String {
        val delivered = orders.deliveredOrders()
        val totalRevenue = delivered.revenue
        val lowStockProducts = products.filter { it.stockQuantity <= 6 }

        return """
            📊 BÁO CÁO DỰ BÁO KINH DOANH TỪ GEMINI AI:
            
            1. Doanh Thu:
               - Tổng doanh thu giao thành công: ${totalRevenue.formatVnd()}.
               - Số đơn giao thành công: ${delivered.size}/${orders.size}.
               - Trung bình mỗi đơn: ${if (delivered.isEmpty()) "—" else (totalRevenue / delivered.size).formatVnd()}.

            2. Cảnh Báo Tồn Kho & Nhập Hàng:
               - Có ${lowStockProducts.size} mặt hàng sắp hết kho (Tồn kho <= 6): ${lowStockProducts.joinToString { it.name }}.
               - Đề xuất nhập thêm: Cước Yonex BG65 Ti (50 cuộn) & Giày Yonex Power Cushion 65Z3 size 41-42.
            
            3. Khuyên Dùng Cho Chủ Shop:
               - Đẩy mạnh chương trình combo "Mua Vợt Tấn Công Tặng Gói Đan Cước Exbolt" để gia tăng giá trị đơn hàng trung bình.
        """.trimIndent()
    }
}

private data class Tuple6<A, B, C, D, E, F>(
    val a: A, val b: B, val c: C, val d: D, val e: E, val f: F
)
