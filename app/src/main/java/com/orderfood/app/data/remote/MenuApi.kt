package com.orderfood.app.data.remote

import com.orderfood.app.model.FoodItem
import retrofit2.http.GET

interface MenuApi {
    @GET("foods")
    suspend fun getFoods(): List<FoodItem>
}
