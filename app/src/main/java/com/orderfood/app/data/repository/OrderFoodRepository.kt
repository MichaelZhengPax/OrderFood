package com.orderfood.app.data.repository

import com.orderfood.app.data.local.CartItemEntity
import com.orderfood.app.data.local.OrderEntity
import com.orderfood.app.data.local.OrderFoodDao
import com.orderfood.app.data.local.OrderLineEntity
import com.orderfood.app.data.local.UserEntity
import com.orderfood.app.model.AuthResult
import com.orderfood.app.model.CartLine
import com.orderfood.app.model.FoodItem
import com.orderfood.app.model.OrderLine
import com.orderfood.app.model.OrderStatus
import com.orderfood.app.model.OrderSummary
import com.orderfood.app.model.User
import java.security.MessageDigest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OrderFoodRepository(
    private val dao: OrderFoodDao
) {
    val foods: List<FoodItem> = SampleMenu.foods

    val cart: Flow<List<CartLine>> = dao.observeCart().map { items ->
        items.map { entity ->
            CartLine(
                food = FoodItem(
                    id = entity.foodId,
                    name = entity.name,
                    description = entity.description,
                    price = entity.price,
                    category = entity.category
                ),
                quantity = entity.quantity
            )
        }
    }

    val orders: Flow<List<OrderSummary>> = dao.observeOrders().map { items ->
        items.map { orderWithLines ->
            val entity = orderWithLines.order
            OrderSummary(
                id = entity.id,
                customerName = entity.customerName,
                address = entity.address,
                phone = entity.phone,
                itemSummary = entity.itemSummary,
                lines = orderWithLines.lines.map { line ->
                    OrderLine(
                        foodId = line.foodId,
                        name = line.name,
                        quantity = line.quantity,
                        unitPrice = line.unitPrice,
                        lineTotal = line.lineTotal
                    )
                },
                total = entity.total,
                status = runCatching { OrderStatus.valueOf(entity.status) }.getOrDefault(OrderStatus.PLACED),
                createdAt = entity.createdAt
            )
        }
    }

    fun findFood(foodId: Long): FoodItem? = foods.firstOrNull { it.id == foodId }

    suspend fun register(displayName: String, password: String): AuthResult {
        val username = displayName.toUsername()
        if (dao.findUserByUsername(username) != null) return AuthResult.DuplicateUser

        val userId = dao.insertUser(
            UserEntity(
                username = username,
                displayName = displayName.trim(),
                passwordHash = password.sha256(),
                createdAt = System.currentTimeMillis()
            )
        )

        return AuthResult.Success(User(id = userId, username = username, displayName = displayName.trim()))
    }

    suspend fun signIn(displayName: String, password: String): AuthResult {
        val user = dao.findUserByUsername(displayName.toUsername()) ?: return AuthResult.UserNotFound
        if (user.passwordHash != password.sha256()) return AuthResult.InvalidPassword
        return AuthResult.Success(user.toModel())
    }

    suspend fun addToCart(food: FoodItem, currentQuantity: Int) {
        dao.upsertCartItem(
            CartItemEntity(
                foodId = food.id,
                name = food.name,
                description = food.description,
                price = food.price,
                category = food.category,
                quantity = currentQuantity + 1
            )
        )
    }

    suspend fun updateQuantity(line: CartLine, quantity: Int) {
        if (quantity <= 0) {
            dao.removeCartItem(line.food.id)
            return
        }

        dao.upsertCartItem(
            CartItemEntity(
                foodId = line.food.id,
                name = line.food.name,
                description = line.food.description,
                price = line.food.price,
                category = line.food.category,
                quantity = quantity
            )
        )
    }

    suspend fun submitOrder(
        customerName: String,
        address: String,
        phone: String,
        cartLines: List<CartLine>
    ) {
        if (cartLines.isEmpty()) return

        val total = cartLines.sumOf { it.lineTotal }
        val summary = cartLines.joinToString { "${it.food.name} x${it.quantity}" }
        val orderId = dao.insertOrder(
            OrderEntity(
                customerName = customerName,
                address = address,
                phone = phone,
                itemSummary = summary,
                total = total,
                status = OrderStatus.PLACED.name,
                createdAt = System.currentTimeMillis()
            )
        )
        dao.insertOrderLines(
            cartLines.map { line ->
                OrderLineEntity(
                    orderId = orderId,
                    foodId = line.food.id,
                    name = line.food.name,
                    quantity = line.quantity,
                    unitPrice = line.food.price,
                    lineTotal = line.lineTotal
                )
            }
        )
        dao.clearCart()
    }
}

private fun UserEntity.toModel(): User = User(
    id = id,
    username = username,
    displayName = displayName
)

private fun String.toUsername(): String = trim().lowercase()

private fun String.sha256(): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }
}

private object SampleMenu {
    val foods = listOf(
        FoodItem(1, "Beef Noodle Bowl", "Slow cooked beef, hand-pulled noodles, greens.", 13.99, "Noodles"),
        FoodItem(2, "Chicken Rice Set", "Crispy chicken, jasmine rice, pickles, house sauce.", 11.49, "Rice"),
        FoodItem(3, "Veggie Dumplings", "Pan seared dumplings with mushroom and cabbage.", 8.99, "Snacks"),
        FoodItem(4, "Spicy Tofu Bowl", "Mapo-style tofu, steamed rice, scallion.", 10.99, "Rice"),
        FoodItem(5, "Pork Bao Trio", "Three soft bao with braised pork and cucumber.", 9.49, "Snacks"),
        FoodItem(6, "Mango Tea", "Iced mango tea with light sweetness.", 4.25, "Drinks")
    )
}
