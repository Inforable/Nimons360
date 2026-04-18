package com.k03z2s.nimons360.data.repository

import com.k03z2s.nimons360.data.remote.model.*
import org.junit.Test

class AuthRepositoryTest {

    @Test
    fun `LoginRequest structure with email and password`() {
        val request = LoginRequest(
            email = "user@example.com",
            password = "password123"
        )
        
        assert(request.email == "user@example.com")
        assert(request.password == "password123")
    }

    @Test
    fun `UserData structure with all fields`() {
        val user = UserData(
            id = 1,
            nim = "12345",
            fullName = "Test User",
            email = "user@example.com",
            createdAt = "2025-01-01",
            updatedAt = "2025-01-02"
        )
        
        assert(user.id == 1)
        assert(user.nim == "12345")
        assert(user.fullName == "Test User")
        assert(user.email == "user@example.com")
        assert(user.createdAt == "2025-01-01")
        assert(user.updatedAt == "2025-01-02")
    }

    @Test
    fun `UserData with optional fields null`() {
        val user = UserData(
            id = 1,
            nim = "12345",
            fullName = "Test User",
            email = "user@example.com"
        )
        
        assert(user.createdAt == null)
        assert(user.updatedAt == null)
    }

    @Test
    fun `LoginData structure with token and user`() {
        val user = UserData(
            id = 1,
            nim = "12345",
            fullName = "Test User",
            email = "user@example.com"
        )
        val loginData = LoginData(
            token = "jwt_token_123",
            expiresAt = "2025-02-01T12:00:00Z",
            user = user
        )
        
        assert(loginData.token == "jwt_token_123")
        assert(loginData.expiresAt == "2025-02-01T12:00:00Z")
        assert(loginData.user.id == 1)
    }

    @Test
    fun `LoginResponse wraps login data`() {
        val user = UserData(1, "12345", "Test", "test@example.com")
        val loginData = LoginData("token", "2025-02-01", user)
        val response = LoginResponse(data = loginData)
        
        assert(response.data.token == "token")
        assert(response.data.user.id == 1)
    }

    @Test
    fun `UserResponse wraps user data`() {
        val user = UserData(1, "12345", "test@example.com", "Test")
        val response = UserResponse(data = user)
        
        assert(response.data.id == 1)
        assert(response.data.fullName == "Test")
    }

    @Test
    fun `UpdateProfileRequest with new name`() {
        val request = UpdateProfileRequest(fullName = "New Name")
        
        assert(request.fullName == "New Name")
    }

    @Test
    fun `User email validation format`() {
        val validEmails = listOf(
            "user@example.com",
            "test.user@domain.co.id",
            "admin123@test.org"
        )
        
        validEmails.forEach { email ->
            assert(email.contains("@"))
            assert(email.contains("."))
        }
    }

    @Test
    fun `User NIM format validation`() {
        val nims = listOf("12345", "54321", "00001")
        
        nims.forEach { nim ->
            assert(nim.length > 0)
            assert(nim.all { it.isDigit() })
        }
    }

    @Test
    fun `LoginData token expiration parsing`() {
        val expiresAt = "2025-02-01T12:00:00Z"
        val parts = expiresAt.split("T")
        
        assert(parts.size == 2)
        assert(parts[0] == "2025-02-01")
        assert(parts[1] == "12:00:00Z")
    }

    @Test
    fun `Multiple users in response list`() {
        val users = listOf(
            UserData(1, "111", "user1@test.com", "User 1"),
            UserData(2, "222", "user2@test.com", "User 2"),
            UserData(3, "333", "user3@test.com", "User 3")
        )
        
        assert(users.size == 3)
        assert(users[0].id == 1)
        assert(users[2].nim == "333")
    }
}
