package com.example.badmintonshop.data.model

internal enum class RevenuePeriod(val title: String, val length: Int) {
    ALL("Tất cả", 0), DAY("Ngày", 10), MONTH("Tháng", 7), YEAR("Năm", 4);

    fun label(key: String) = key.split("-").reversed().joinToString("/")
}

internal fun List<Order>.deliveredOrders() = filter { it.status == OrderStatus.COMPLETED }

internal fun List<Order>.forPeriod(period: RevenuePeriod, key: String) =
    if (period == RevenuePeriod.ALL) this else filter { it.createdAt.take(period.length) == key }

internal val List<Order>.revenue: Double get() = sumOf { it.totalAmount }
