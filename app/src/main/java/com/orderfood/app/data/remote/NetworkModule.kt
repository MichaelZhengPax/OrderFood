package com.orderfood.app.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object NetworkModule {
    private val client = OkHttpClient.Builder()
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
        )
        .build()

    val menuApi: MenuApi = Retrofit.Builder()
        .baseUrl("https://example.com/api/")
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()
        .create(MenuApi::class.java)
}
