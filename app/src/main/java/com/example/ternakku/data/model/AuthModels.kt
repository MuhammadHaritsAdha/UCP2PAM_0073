package com.example.ternakku.data.model

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class Account(
    val id: String,
    val username: String,
    val email: String
)

data class RegisterResponse(
    val message: String,
    val data: Account? = null
)

data class LoginResponse(
    val message: String,
    val token: String? = null,
    val user: Account? = null
)

data class ErrorResponse(
    val success: Boolean? = null,
    val message: String? = null
)