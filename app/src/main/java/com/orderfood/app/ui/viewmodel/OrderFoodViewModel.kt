package com.orderfood.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.orderfood.app.data.repository.OrderFoodRepository
import com.orderfood.app.model.AuthResult
import com.orderfood.app.model.CartLine
import com.orderfood.app.model.FoodItem
import com.orderfood.app.model.OrderSummary
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UserSession(
    val isLoggedIn: Boolean = false,
    val userId: Long? = null,
    val name: String = ""
)

data class AuthUiState(
    val isLoading: Boolean = false,
    val message: String? = null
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

    var authUiState by mutableStateOf(AuthUiState())
        private set

    fun findFood(foodId: Long): FoodItem? = repository.findFood(foodId)

    fun register(name: String, password: String) {
        authenticate {
            repository.register(name, password)
        }
    }

    fun signIn(name: String, password: String) {
        authenticate {
            repository.signIn(name, password)
        }
    }

    fun signOut() {
        session = UserSession()
        authUiState = AuthUiState(message = "Signed out")
    }

    fun clearAuthMessage() {
        authUiState = authUiState.copy(message = null)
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

    private fun authenticate(action: suspend () -> AuthResult) {
        viewModelScope.launch {
            authUiState = AuthUiState(isLoading = true)
            when (val result = action()) {
                is AuthResult.Success -> {
                    session = UserSession(
                        isLoggedIn = true,
                        userId = result.user.id,
                        name = result.user.displayName
                    )
                    authUiState = AuthUiState(message = "Signed in as ${result.user.displayName}")
                }
                AuthResult.DuplicateUser -> {
                    authUiState = AuthUiState(message = "That account already exists. Try signing in.")
                }
                AuthResult.InvalidPassword -> {
                    authUiState = AuthUiState(message = "Password does not match this account.")
                }
                AuthResult.UserNotFound -> {
                    authUiState = AuthUiState(message = "No account found. Create one first.")
                }
            }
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
