package com.orderfood.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CartItemEntity::class, OrderEntity::class],
    version = 1,
    exportSchema = false
)
abstract class OrderFoodDatabase : RoomDatabase() {
    abstract fun dao(): OrderFoodDao

    companion object {
        @Volatile private var instance: OrderFoodDatabase? = null

        fun getInstance(context: Context): OrderFoodDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    OrderFoodDatabase::class.java,
                    "order_food.db"
                ).build().also { instance = it }
            }
        }
    }
}
