package com.example.schoolapplication.models

data class SignupRequest(
    val role: String,
    val name: String,
    val email: String,
    val password: String
)
