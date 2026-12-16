package com.example.badmintonshop.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class RevenueTest {
    private fun order(day: String, amount: Double, state: OrderStatus = OrderStatus.COMPLETED) =
        Order(day, "Test", "", "", emptyList(), amount, status = state, createdAt = "$day 12:00")
    private val orders = listOf(
        order("2025-12-31", 10.0), order("2026-01-01", 20.0),
        order("2026-01-31", 30.0), order("2026-02-01", 40.0),
        order("2026-01-01", 50.0, OrderStatus.SHIPPING),
        order("2026-01-01", 60.0, OrderStatus.CANCELLED),
        order("2026-01-01", 70.0, OrderStatus.PREPARING)
    )
    @Test fun deliveredOnly() {
        assertEquals(100.0, orders.forPeriod(RevenuePeriod.ALL, "").deliveredOrders().revenue, 0.0)
    }
    @Test fun dateBoundaries() {
        assertEquals(20.0, orders.forPeriod(RevenuePeriod.DAY, "2026-01-01").deliveredOrders().revenue, 0.0)
        assertEquals(50.0, orders.forPeriod(RevenuePeriod.MONTH, "2026-01").deliveredOrders().revenue, 0.0)
        assertEquals(90.0, orders.forPeriod(RevenuePeriod.YEAR, "2026").deliveredOrders().revenue, 0.0)
        assertEquals(0.0, orders.forPeriod(RevenuePeriod.YEAR, "2024").deliveredOrders().revenue, 0.0)
    }
}
