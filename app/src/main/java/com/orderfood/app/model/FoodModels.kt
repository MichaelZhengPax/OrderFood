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

data class OrderSummary(
    val id: Long,
    val customerName: String,
    val address: String,
    val phone: String,
    val itemSummary: String,
    val total: Double,
    val createdAt: Long
)
