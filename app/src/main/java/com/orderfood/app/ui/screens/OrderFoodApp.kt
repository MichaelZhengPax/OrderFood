package com.orderfood.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.orderfood.app.model.CartLine
import com.orderfood.app.model.FoodItem
import com.orderfood.app.model.OrderSummary
import com.orderfood.app.ui.viewmodel.CheckoutUiState
import com.orderfood.app.ui.viewmodel.OrderFoodViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private object Routes {
    const val LOGIN = "login"
    const val MENU = "menu"
    const val DETAIL = "detail"
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val ORDERS = "orders"
}

@Composable
fun OrderFoodApp(viewModel: OrderFoodViewModel = viewModel()) {
    val navController = rememberNavController()
    val cart by viewModel.cart.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route

    Scaffold(
        topBar = {
            AppTopBar(
                title = when {
                    currentRoute == Routes.LOGIN -> "Account"
                    currentRoute == Routes.CART -> "Cart"
                    currentRoute == Routes.CHECKOUT -> "Checkout"
                    currentRoute == Routes.ORDERS -> "Orders"
                    currentRoute?.startsWith(Routes.DETAIL) == true -> "Food Details"
                    else -> "OrderFood"
                },
                canGoBack = currentRoute?.startsWith(Routes.DETAIL) == true || currentRoute == Routes.CHECKOUT,
                onBack = { navController.popBackStack() }
            )
        },
        bottomBar = {
            if (currentRoute != Routes.CHECKOUT && currentRoute?.startsWith(Routes.DETAIL) != true) {
                AppBottomBar(navController, currentRoute, cart.sumOf { it.quantity })
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.MENU,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            composable(Routes.MENU) {
                MenuScreen(
                    foods = viewModel.foods,
                    onFoodClick = { navController.navigate("${Routes.DETAIL}/${it.id}") },
                    onAdd = viewModel::addToCart
                )
            }
            composable(
                route = "${Routes.DETAIL}/{foodId}",
                arguments = listOf(navArgument("foodId") { type = NavType.LongType })
            ) { entry ->
                val food = viewModel.findFood(entry.arguments?.getLong("foodId") ?: 0)
                FoodDetailScreen(
                    food = food,
                    onAdd = { selected ->
                        viewModel.addToCart(selected)
                        navController.navigate(Routes.CART)
                    }
                )
            }
            composable(Routes.CART) {
                CartScreen(
                    cart = cart,
                    onQuantityChange = viewModel::updateQuantity,
                    onCheckout = { navController.navigate(Routes.CHECKOUT) }
                )
            }
            composable(Routes.CHECKOUT) {
                CheckoutScreen(
                    cart = cart,
                    defaultName = viewModel.session.name,
                    checkoutUiState = viewModel.checkoutUiState,
                    onFieldChanged = viewModel::clearCheckoutError,
                    onSubmit = { name, address, phone ->
                        viewModel.submitOrder(name, address, phone) {
                            navController.navigate(Routes.ORDERS) {
                                popUpTo(Routes.MENU)
                            }
                        }
                    }
                )
            }
            composable(Routes.ORDERS) {
                OrdersScreen(orders = orders)
            }
            composable(Routes.LOGIN) {
                LoginScreen(
                    isLoggedIn = viewModel.session.isLoggedIn,
                    name = viewModel.session.name,
                    message = viewModel.authUiState.message,
                    isLoading = viewModel.authUiState.isLoading,
                    onSignIn = viewModel::signIn,
                    onRegister = viewModel::register,
                    onClearMessage = viewModel::clearAuthMessage,
                    onSignOut = viewModel::signOut
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppTopBar(title: String, canGoBack: Boolean, onBack: () -> Unit) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
            if (canGoBack) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
            }
        }
    )
}

@Composable
private fun AppBottomBar(navController: NavHostController, currentRoute: String?, cartCount: Int) {
    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == Routes.MENU,
            onClick = { navController.navigateTopLevel(Routes.MENU) },
            icon = { Icon(Icons.Default.Restaurant, contentDescription = "Menu") },
            label = { Text("Menu") }
        )
        NavigationBarItem(
            selected = currentRoute == Routes.CART,
            onClick = { navController.navigateTopLevel(Routes.CART) },
            icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Cart") },
            label = { Text("Cart $cartCount") }
        )
        NavigationBarItem(
            selected = currentRoute == Routes.ORDERS,
            onClick = { navController.navigateTopLevel(Routes.ORDERS) },
            icon = { Icon(Icons.Default.List, contentDescription = "Orders") },
            label = { Text("Orders") }
        )
        NavigationBarItem(
            selected = currentRoute == Routes.LOGIN,
            onClick = { navController.navigateTopLevel(Routes.LOGIN) },
            icon = { Icon(Icons.Default.Login, contentDescription = "Account") },
            label = { Text("Account") }
        )
    }
}

private fun NavHostController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.startDestinationId) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun MenuScreen(
    foods: List<FoodItem>,
    onFoodClick: (FoodItem) -> Unit,
    onAdd: (FoodItem) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = remember(foods) { listOf("All") + foods.map { it.category }.distinct().sorted() }
    val filteredFoods = remember(foods, searchQuery, selectedCategory) {
        foods.filter { food ->
            val matchesCategory = selectedCategory == "All" || food.category == selectedCategory
            val matchesSearch = searchQuery.isBlank() ||
                food.name.contains(searchQuery, ignoreCase = true) ||
                food.description.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Fresh menu", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Find dishes by name, category, or flavor.")
        }
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search menu") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
        item {
            CategoryFilters(
                categories = categories,
                selectedCategory = selectedCategory,
                onCategorySelected = { selectedCategory = it }
            )
        }
        if (filteredFoods.isEmpty()) {
            item {
                Text(
                    "No dishes match your filters.",
                    modifier = Modifier.padding(vertical = 24.dp),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
        items(filteredFoods, key = { it.id }) { food ->
            FoodCard(food = food, onClick = { onFoodClick(food) }, onAdd = { onAdd(food) })
        }
    }
}

@Composable
private fun CategoryFilters(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onCategorySelected(category) },
                label = { Text(category) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FoodCard(food: FoodItem, onClick: () -> Unit, onAdd: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(food.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(food.description, style = MaterialTheme.typography.bodyMedium)
                }
                Text("$${"%.2f".format(food.price)}", fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                AssistChip(onClick = {}, label = { Text(food.category) })
                Spacer(Modifier.weight(1f))
                FilledTonalButton(onClick = onAdd) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add")
                }
            }
        }
    }
}

@Composable
private fun FoodDetailScreen(food: FoodItem?, onAdd: (FoodItem) -> Unit) {
    if (food == null) {
        EmptyState("Food not found")
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AssistChip(onClick = {}, label = { Text(food.category) })
        Text(food.name, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text(food.description, style = MaterialTheme.typography.bodyLarge)
        Text("$${"%.2f".format(food.price)}", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.weight(1f))
        Button(onClick = { onAdd(food) }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.ShoppingCart, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Add to cart")
        }
    }
}

@Composable
private fun CartScreen(
    cart: List<CartLine>,
    onQuantityChange: (CartLine, Int) -> Unit,
    onCheckout: () -> Unit
) {
    if (cart.isEmpty()) {
        EmptyState("Your cart is empty")
        return
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(cart, key = { it.food.id }) { line ->
                CartLineCard(line, onQuantityChange)
            }
        }
        TotalBar(
            total = cart.sumOf { it.lineTotal },
            action = "Checkout",
            onAction = onCheckout
        )
    }
}

@Composable
private fun CartLineCard(line: CartLine, onQuantityChange: (CartLine, Int) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(line.food.name, fontWeight = FontWeight.SemiBold)
                Text("$${"%.2f".format(line.lineTotal)}")
            }
            IconButton(onClick = { onQuantityChange(line, line.quantity - 1) }) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease")
            }
            Text(line.quantity.toString(), fontWeight = FontWeight.Bold)
            IconButton(onClick = { onQuantityChange(line, line.quantity + 1) }) {
                Icon(Icons.Default.Add, contentDescription = "Increase")
            }
        }
    }
}

@Composable
private fun CheckoutScreen(
    cart: List<CartLine>,
    defaultName: String,
    checkoutUiState: CheckoutUiState,
    onFieldChanged: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(defaultName.ifBlank { "Guest" }) }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    val canSubmit = cart.isNotEmpty() &&
        name.isNotBlank() &&
        address.isNotBlank() &&
        phone.isNotBlank() &&
        !checkoutUiState.isSubmitting

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Confirm delivery", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("${cart.sumOf { it.quantity }} items ready for delivery")
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                onFieldChanged()
            },
            label = { Text("Name") },
            isError = checkoutUiState.errorMessage?.contains("name", ignoreCase = true) == true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = phone,
            onValueChange = {
                phone = it
                onFieldChanged()
            },
            label = { Text("Phone") },
            isError = checkoutUiState.errorMessage?.contains("phone", ignoreCase = true) == true,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = address,
            onValueChange = {
                address = it
                onFieldChanged()
            },
            label = { Text("Address") },
            isError = checkoutUiState.errorMessage?.contains("address", ignoreCase = true) == true,
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        checkoutUiState.errorMessage?.let { message ->
            Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.weight(1f))
        TotalBar(
            total = cart.sumOf { it.lineTotal },
            action = if (checkoutUiState.isSubmitting) "Placing..." else "Place order",
            enabled = canSubmit,
            onAction = { onSubmit(name, address, phone) }
        )
    }
}

@Composable
private fun OrdersScreen(orders: List<OrderSummary>) {
    if (orders.isEmpty()) {
        EmptyState("No orders yet")
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(orders, key = { it.id }) { order ->
            OrderCard(order)
        }
    }
}

@Composable
private fun OrderCard(order: OrderSummary) {
    val formattedDate = remember(order.createdAt) {
        SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(order.createdAt))
    }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Order #${order.id}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                AssistChip(onClick = {}, label = { Text(formatOrderStatus(order.status.name)) })
            }
            if (order.lines.isEmpty()) {
                Text(order.itemSummary)
            } else {
                order.lines.forEach { line ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${line.quantity}x ${line.name}", modifier = Modifier.weight(1f))
                        Text("$${"%.2f".format(line.lineTotal)}")
                    }
                }
            }
            Text("${order.customerName} - ${order.phone}")
            Text(order.address)
            Row {
                Text(formattedDate, modifier = Modifier.weight(1f))
                Text("$${"%.2f".format(order.total)}", fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun formatOrderStatus(status: String): String {
    return status.lowercase()
        .replace('_', ' ')
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
}

@Composable
private fun LoginScreen(
    isLoggedIn: Boolean,
    name: String,
    message: String?,
    isLoading: Boolean,
    onSignIn: (String, String) -> Unit,
    onRegister: (String, String) -> Unit,
    onClearMessage: () -> Unit,
    onSignOut: () -> Unit
) {
    var inputName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegisterMode by remember { mutableStateOf(false) }
    val trimmedName = inputName.trim()
    val nameError = trimmedName.isBlank()
    val passwordError = password.length in 1..5
    val canSubmit = trimmedName.isNotBlank() && password.length >= 6 && !isLoading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(if (isLoggedIn) "Welcome, $name" else "Sign in", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        if (isLoggedIn) {
            Text("Local account session only. Backend auth can be connected later.")
            message?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
            }
            OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                Text("Sign out")
            }
        } else {
            OutlinedTextField(
                value = inputName,
                onValueChange = {
                    inputName = it
                    onClearMessage()
                },
                label = { Text("Name") },
                isError = inputName.isNotEmpty() && nameError,
                supportingText = {
                    if (inputName.isNotEmpty() && nameError) Text("Name is required")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    onClearMessage()
                },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                isError = passwordError,
                supportingText = {
                    if (passwordError) Text("Use at least 6 characters")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            message?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = {
                    if (isRegisterMode) {
                        onRegister(trimmedName, password)
                    } else {
                        onSignIn(trimmedName, password)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = canSubmit
            ) {
                Text(
                    when {
                        isLoading -> "Please wait..."
                        isRegisterMode -> "Create account"
                        else -> "Sign in"
                    }
                )
            }
            FilledTonalButton(
                onClick = {
                    isRegisterMode = !isRegisterMode
                    onClearMessage()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isRegisterMode) "Use existing account" else "Create new account")
            }
        }
    }
}

@Composable
private fun TotalBar(
    total: Double,
    action: String,
    enabled: Boolean = true,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Total")
            Text("$${"%.2f".format(total)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Button(onClick = onAction, enabled = enabled) {
            Text(action)
        }
    }
}

@Composable
private fun EmptyState(message: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(message, style = MaterialTheme.typography.titleMedium)
    }
}
