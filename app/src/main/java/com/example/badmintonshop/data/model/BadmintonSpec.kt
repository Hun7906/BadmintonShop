package com.example.badmintonshop.data.model

enum class RacketWeight {
    U3, // 85-89g
    U4, // 80-84g
    U5  // 75-79g
}

enum class RacketBalance {
    HEAD_HEAVY, // Thiên công
    EVEN_BALANCE, // Toàn diện
    HEAD_LIGHT // Tốc độ / Phòng thủ
}

enum class RacketFlex {
    STIFF, // Cứng
    MEDIUM, // Trung bình
    FLEXIBLE // Dẻo (Trợ lực)
}

data class BadmintonSpec(
    val weight: RacketWeight? = null,
    val balance: RacketBalance? = null,
    val flex: RacketFlex? = null,
    val maxTensionLbs: Int? = null, // e.g. 28 - 30 lbs
    val stringGauge: String? = null, // e.g. "0.65mm"
    val shoeSizes: List<Int>? = null // e.g. [39, 40, 41, 42, 43]
)
