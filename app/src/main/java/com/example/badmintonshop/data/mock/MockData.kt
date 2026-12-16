package com.example.badmintonshop.data.mock

import com.example.badmintonshop.data.model.BadmintonSpec
import com.example.badmintonshop.data.model.Order
import com.example.badmintonshop.data.model.OrderStatus
import com.example.badmintonshop.data.model.Product
import com.example.badmintonshop.data.model.ProductCategory
import com.example.badmintonshop.data.model.RacketBalance
import com.example.badmintonshop.data.model.RacketFlex
import com.example.badmintonshop.data.model.RacketWeight
import com.example.badmintonshop.data.model.User
import com.example.badmintonshop.data.model.UserRole

object MockData {

    val sampleUsers = listOf(
        User(id = "u1", name = "Nguyễn Văn An", email = "an.nguyen@gmail.com", role = UserRole.CUSTOMER),
        User(id = "u2", name = "Chủ Shop (Admin)", email = "admin@badmintonshop.com", role = UserRole.ADMIN)
    )

    val sampleProducts = mutableListOf(
        Product(
            id = "p1",
            name = "Yonex Astrox 100ZZ Kurenai",
            brand = "Yonex",
            price = 4550000.0,
            originalPrice = 4900000.0,
            imageUrl = "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?w=600&auto=format&fit=crop&q=80",
            category = ProductCategory.RACKET,
            spec = BadmintonSpec(
                weight = RacketWeight.U4,
                balance = RacketBalance.HEAD_HEAVY,
                flex = RacketFlex.STIFF,
                maxTensionLbs = 28
            ),
            stockQuantity = 12,
            rating = 4.9,
            reviewCount = 128,
            description = "Dòng vợt cao cấp nhất của Yonex, chuyên dành cho lối chơi tấn công vũ bão với thân vợt siêu cứng và đầu nặng.",
            isBestSeller = true,
            isFeatured = true
        ),
        Product(
            id = "p2",
            name = "Yonex Astrox 88D Pro Gen 3",
            brand = "Yonex",
            price = 4390000.0,
            originalPrice = 4700000.0,
            imageUrl = "https://images.unsplash.com/photo-1617083934555-ac7d4fed8814?w=600&auto=format&fit=crop&q=80",
            category = ProductCategory.RACKET,
            spec = BadmintonSpec(
                weight = RacketWeight.U4,
                balance = RacketBalance.HEAD_HEAVY,
                flex = RacketFlex.STIFF,
                maxTensionLbs = 29
            ),
            stockQuantity = 8,
            rating = 4.8,
            reviewCount = 95,
            description = "Vợt tấn công cầu sau hoàn hảo cho đánh đôi, trợ lực đập cắm và uy lực cực đại.",
            isBestSeller = true,
            isFeatured = true
        ),
        Product(
            id = "p3",
            name = "Li-Ning Halbertec 9000",
            brand = "Li-Ning",
            price = 4600000.0,
            originalPrice = 5100000.0,
            imageUrl = "https://images.unsplash.com/photo-1521537634581-0dced2efa2a3?w=600&auto=format&fit=crop&q=80",
            category = ProductCategory.RACKET,
            spec = BadmintonSpec(
                weight = RacketWeight.U4,
                balance = RacketBalance.EVEN_BALANCE,
                flex = RacketFlex.MEDIUM,
                maxTensionLbs = 30
            ),
            stockQuantity = 15,
            rating = 4.9,
            reviewCount = 74,
            description = "Dòng vợt kiểm soát điều cầu đỉnh cao của Li-Ning, thân dẻo vừa phải giúp điều tiết nhịp độ trận đấu linh hoạt.",
            isBestSeller = false,
            isFeatured = true
        ),
        Product(
            id = "p4",
            name = "Victor Thruster Ryuga II Pro",
            brand = "Victor",
            price = 4200000.0,
            originalPrice = 4500000.0,
            imageUrl = "https://images.unsplash.com/photo-1554068865-24cecd4e34b8?w=600&auto=format&fit=crop&q=80",
            category = ProductCategory.RACKET,
            spec = BadmintonSpec(
                weight = RacketWeight.U3,
                balance = RacketBalance.HEAD_HEAVY,
                flex = RacketFlex.STIFF,
                maxTensionLbs = 31
            ),
            stockQuantity = 5,
            rating = 4.7,
            reviewCount = 62,
            description = "Vợt rồng Ryuga II với thiết kế ma mị, uy lực đập smash bộc phát thích hợp cho vận động viên lực tay khỏe.",
            isBestSeller = true,
            isFeatured = false
        ),
        Product(
            id = "p5",
            name = "Yonex Nanoflare 800 Pro",
            brand = "Yonex",
            price = 4350000.0,
            originalPrice = 4650000.0,
            imageUrl = "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?w=600&auto=format&fit=crop&q=80",
            category = ProductCategory.RACKET,
            spec = BadmintonSpec(
                weight = RacketWeight.U4,
                balance = RacketBalance.HEAD_LIGHT,
                flex = RacketFlex.STIFF,
                maxTensionLbs = 28
            ),
            stockQuantity = 20,
            rating = 4.8,
            reviewCount = 88,
            description = "Ông vua của tốc độ và phản tạt, giúp bạn phản ứng nhanh nhạy trong các pha vung vợt chớp nhoáng.",
            isBestSeller = false,
            isFeatured = true
        ),
        Product(
            id = "p6",
            name = "Cước Yonex BG65 Titanium",
            brand = "Yonex",
            price = 140000.0,
            originalPrice = 160000.0,
            imageUrl = "https://images.unsplash.com/photo-1544717305-2782549b5136?w=600&auto=format&fit=crop&q=80",
            category = ProductCategory.STRING,
            spec = BadmintonSpec(stringGauge = "0.70mm"),
            stockQuantity = 150,
            rating = 5.0,
            reviewCount = 310,
            description = "Loại cước quốc dân độ bền cao nhất của Yonex, tiếng nổ vang và phủ Titanium gia tăng lực nảy.",
            isBestSeller = true,
            isFeatured = false
        ),
        Product(
            id = "p7",
            name = "Cước Yonex Exbolt 65",
            brand = "Yonex",
            price = 190000.0,
            originalPrice = 210000.0,
            imageUrl = "https://images.unsplash.com/photo-1544717305-2782549b5136?w=600&auto=format&fit=crop&q=80",
            category = ProductCategory.STRING,
            spec = BadmintonSpec(stringGauge = "0.65mm"),
            stockQuantity = 80,
            rating = 4.9,
            reviewCount = 205,
            description = "Cước trợ lực siêu việt, tạo ra âm thanh smash nổ đanh giòn tan vang khắp nhà thi đấu.",
            isBestSeller = true,
            isFeatured = true
        ),
        Product(
            id = "p8",
            name = "Giày Yonex Power Cushion 65Z3 Trắng",
            brand = "Yonex",
            price = 2950000.0,
            originalPrice = 3200000.0,
            imageUrl = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&auto=format&fit=crop&q=80",
            category = ProductCategory.SHOES,
            spec = BadmintonSpec(shoeSizes = listOf(39, 40, 41, 42, 43)),
            stockQuantity = 18,
            rating = 4.9,
            reviewCount = 112,
            description = "Đôi giày huyền thoại được các VĐV thế giới tin dùng, công nghệ Power Cushion+ giảm chấn cực hiệu quả.",
            isBestSeller = true,
            isFeatured = true
        ),
        Product(
            id = "p9",
            name = "Bao Vợt Yonex Pro 6 Ngăn 2026",
            brand = "Yonex",
            price = 1250000.0,
            originalPrice = 1400000.0,
            imageUrl = "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=600&auto=format&fit=crop&q=80",
            category = ProductCategory.ACCESSORY,
            stockQuantity = 25,
            rating = 4.8,
            reviewCount = 45,
            description = "Túi đựng vợt cao cấp chống nhiệt tốt, ngăn chứa giày riêng biệt rộng rãi.",
            isBestSeller = false,
            isFeatured = false
        )
    )

    val sampleOrders = mutableListOf<Order>(
        Order(
            id = "ORD-8821",
            customerName = "Trần Minh Khoa",
            customerPhone = "0908123456",
            customerAddress = "123 Nguyễn Thị Minh Khai, Q1, TP.HCM",
            items = listOf(),
            totalAmount = 4690000.0,
            status = OrderStatus.PREPARING,
            createdAt = "2026-03-01 10:30",
            note = "Đan cước Yonex Exbolt 65 mức 11kg (24 lbs), lấy gấp trong ngày"
        ),
        Order(
            id = "ORD-8820",
            customerName = "Lê Thị Hồng",
            customerPhone = "0912987654",
            customerAddress = "456 Lê Duẩn, Thanh Khê, Đà Nẵng",
            items = listOf(),
            totalAmount = 2950000.0,
            status = OrderStatus.COMPLETED,
            createdAt = "2026-02-28 14:15",
            note = "Giày size 41"
        )
    )
}
