package com.orderfood.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.orderfood.app.ui.screens.OrderFoodApp
import com.orderfood.app.ui.theme.OrderFoodTheme
import com.orderfood.app.ui.viewmodel.OrderFoodViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: OrderFoodViewModel by viewModels {
        OrderFoodViewModel.Factory((application as OrderFoodApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OrderFoodTheme {
                OrderFoodApp(viewModel = viewModel)
            }
        }
    }
}
