package com.orderfood.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.orderfood.app.data.repository.OrderFoodRepository
import com.orderfood.app.model.CartLine
import com.orderfood.app.model.FoodItem
import com.orderfood.app.model.OrderSummary
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UserSession(
    val isLoggedIn: Boolean = false,
    val name: String = ""
)

class OrderFoodViewModel(
    private val repository: OrderFoodRepository
) : ViewModel() {
    val foods: List<FoodItem> = repository.foods

    val cart: StateFlow<List<CartLine>> = repository.cart.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val orders: StateFlow<List<OrderSummary>> = repository.orders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    var session by mutableStateOf(UserSession())
        private set

    fun findFood(foodId: Long): FoodItem? = repository.findFood(foodId)

    fun signIn(name: String) {
        session = UserSession(isLoggedIn = true, name = name.ifBlank { "Guest" })
    }

    fun signOut() {
        session = UserSession()
    }

    fun addToCart(food: FoodItem) {
        val currentQuantity = cart.value.firstOrNull { it.food.id == food.id }?.quantity ?: 0
        viewModelScope.launch {
            repository.addToCart(food, currentQuantity)
        }
    }

    fun updateQuantity(line: CartLine, quantity: Int) {
        viewModelScope.launch {
            repository.updateQuantity(line, quantity)
        }
    }

    fun submitOrder(customerName: String, address: String, phone: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.submitOrder(customerName, address, phone, cart.value)
            onDone()
        }
    }

    class Factory(
        private val repository: OrderFoodRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OrderFoodViewModel(repository) as T
        }
    }
}
