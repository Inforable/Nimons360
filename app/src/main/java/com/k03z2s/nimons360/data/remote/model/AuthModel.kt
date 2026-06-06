package com.k03z2s.nimons360.data.remote.model

// Auth
data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val data: LoginData
)

data class LoginData(
    val token: String,
    val expiresAt: String,
    val user: UserData
)

// User
data class UserData(
    val id: Int,
    val nim: String,
    val email: String,
    val fullName: String,
    val profileImageUrl: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class UserResponse(
    val data: UserData
)

data class UpdateProfileRequest(
    val fullName: String
)