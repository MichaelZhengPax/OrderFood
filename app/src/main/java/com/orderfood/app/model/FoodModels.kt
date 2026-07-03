package com.orderfood.app.model

data class FoodItem(
    val id: Long,
    val name: String,
    val description: String,
    val price: Double,
    val category: String,
    val imageUrl: String = ""
)

data class CartLine(
    val food: FoodItem,
    val quantity: Int
) {
    val lineTotal: Double = food.price * quantity
}

enum class OrderStatus {
    PLACED,
    PREPARING,
    READY,
    COMPLETED,
    CANCELLED
}

data class OrderLine(
    val foodId: Long,
    val name: String,
    val quantity: Int,
    val unitPrice: Double,
    val lineTotal: Double
)

data class OrderSummary(
    val id: Long,
    val customerName: String,
    val address: String,
    val phone: String,
    val itemSummary: String,
    val lines: List<OrderLine>,
    val total: Double,
    val status: OrderStatus,
    val createdAt: Long
)
