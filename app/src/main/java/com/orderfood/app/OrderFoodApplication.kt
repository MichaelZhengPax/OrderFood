package com.orderfood.app

import android.app.Application
import com.orderfood.app.data.local.OrderFoodDatabase
import com.orderfood.app.data.repository.OrderFoodRepository

class OrderFoodApplication : Application() {
    val repository: OrderFoodRepository by lazy {
        OrderFoodRepository(OrderFoodDatabase.getInstance(this).dao())
    }
}
