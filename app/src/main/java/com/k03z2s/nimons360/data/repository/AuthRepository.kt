package com.k03z2s.nimons360.data.repository

import com.k03z2s.nimons360.data.remote.api.ApiService
import com.k03z2s.nimons360.data.remote.model.LoginRequest
import com.k03z2s.nimons360.data.remote.model.UpdateProfileRequest
import com.k03z2s.nimons360.utils.TokenManager

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    /**
     * Login
     */
    suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            val response = apiService.login(LoginRequest(email, password))

            if (response.isSuccessful) {
                val body = response.body()!!

                // Save token ke EncryptedSharedPreferences
                tokenManager.saveToken(body.data.token)

                // Save info user
                tokenManager.saveUserInfo(
                    userId = body.data.user.id,
                    fullName = body.data.user.fullName,
                    email = body.data.user.email
                )

                Result.success(Unit)
            } else {
                Result.failure(Exception("login gagal: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Ambil profile user yang sedang login
     */
    suspend fun getMyProfile() = try {
        val response = apiService.getMyProfile()

        if (response.isSuccessful) {
            Result.success(response.body()!!.data)
        } else {
            Result.failure(Exception("Gagal ambil profil: ${response.code()}"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Update nama user
     */
    suspend fun updateProfile(fullName: String) = try {
        val response = apiService.updateProfile(UpdateProfileRequest(fullName))

        if (response.isSuccessful) {
            val updatedUser = response.body()!!.data

            // Sync nama updated ke local storage
            tokenManager.saveUserInfo(
                userId = updatedUser.id,
                fullName = updatedUser.fullName,
                email = updatedUser.email
            )

            Result.success(Unit)
        } else {
            Result.failure(Exception("Gagal update profil: ${response.code()}"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Logout
     */
    fun logout() {
        tokenManager.clearAll()
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()
}