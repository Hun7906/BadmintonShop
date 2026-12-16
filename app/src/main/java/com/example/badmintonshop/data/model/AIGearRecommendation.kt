package com.example.badmintonshop.data.model

enum class PlayStyle(val displayName: String) {
    POWER_ATTACK("Tấn công uy lực (Smash)"),
    SPEED_DEFENSE("Tốc độ & Phòng thủ phản tạt"),
    ALL_ROUND("Toàn diện & Điều cầu")
}

enum class PlayerLevel(val displayName: String) {
    BEGINNER("Mới chơi (< 6 tháng)"),
    INTERMEDIATE("Trung bình (1 - 2 năm)"),
    ADVANCED("Khá - Chuyên nghiệp")
}

enum class WristPower(val displayName: String) {
    LIGHT("Cổ tay yếu / Cần trợ lực"),
    MEDIUM("Cổ tay trung bình"),
    STRONG("Cổ tay khỏe")
}

data class AIGearRequest(
    val playStyle: PlayStyle,
    val playerLevel: PlayerLevel,
    val wristPower: WristPower,
    val note: String? = null
)

data class ProductMatch(
    val product: Product,
    val matchPercentage: Int, // e.g. 95%
    val matchReason: String
)

data class AIGearResponse(
    val recommendedWeight: String, // e.g., "4U (80-84g)"
    val recommendedBalance: String, // e.g., "Head Heavy (~300mm)"
    val recommendedFlex: String, // e.g., "Medium Flex"
    val recommendedString: String, // e.g., "Yonex BG65 Ti"
    val recommendedTensionLbs: Int, // e.g., 24
    val reasoning: String,
    val topMatchedProducts: List<ProductMatch>
)
