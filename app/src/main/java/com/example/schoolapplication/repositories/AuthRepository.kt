package com.example.schoolapplication.repositories

import com.example.schoolapplication.models.LoginRequest
import com.example.schoolapplication.models.LoginResponse
import com.example.schoolapplication.models.SignupRequest
import com.example.schoolapplication.network.RetrofitClient

object AuthRepository {
    private val api = RetrofitClient.api

    suspend fun login(
        role: String,
        email: String,
        password: String
    ): LoginResponse {
        return api.login(LoginRequest(role, email, password))
    }

    suspend fun signup(
        role: String,
        name: String,
        email: String,
        password: String
    ) {
        api.signup(SignupRequest(role, name, email, password))
    }
}

