package com.example.schoolapplication.network

import com.example.schoolapplication.utils.LocalDateTimeAdapter
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.LocalDateTime

object RetrofitClient {

    private const val BASE_URL = "https://schoolapplication-backend.onrender.com/"
    private const val BLOCKCHAIN_BASE_URL =
        "https://blockchain-microservice-esrq.onrender.com/"
    private const val AI_BASE_URL =
        "https://ai-microservice-kn4j.onrender.com/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    // Teach Gson how to handle LocalDateTime
    private val gson = GsonBuilder()
        .registerTypeAdapter(LocalDateTime::class.java, LocalDateTimeAdapter())
        .create()

    // main backend
    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(gson)) // Use the custom Gson instance
            .client(client)
            .build()
            .create(ApiService::class.java)
    }

    //Blockchain microservice
    val blockchainApi: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BLOCKCHAIN_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .client(client)
            .build()
            .create(ApiService::class.java)
    }

    val aiApi: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(AI_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .client(client)
            .build()
            .create(ApiService::class.java)
    }

}
