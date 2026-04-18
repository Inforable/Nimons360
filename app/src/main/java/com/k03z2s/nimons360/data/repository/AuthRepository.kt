package com.k03z2s.nimons360.data.repository

import android.util.Log
import com.k03z2s.nimons360.data.remote.api.ApiService
import com.k03z2s.nimons360.data.remote.model.LoginRequest
import com.k03z2s.nimons360.data.remote.model.UpdateProfileRequest
import com.k03z2s.nimons360.domain.ApiException
import com.k03z2s.nimons360.utils.TokenManager

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    companion object {
        private const val TAG = "AuthRepository"
    }

    /**
     * Login
     */
    suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            val response = apiService.login(LoginRequest(email, password))

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    // Save token dan info user
                    tokenManager.saveToken(body.data.token)
                    tokenManager.saveUserInfo(
                        userId = body.data.user.id,
                        fullName = body.data.user.fullName,
                        email = body.data.user.email
                    )

                    Log.d(TAG, "Login successful")
                    Result.success(Unit)
                } else {
                    val exception = ApiException.ParseException("Login response body is null")
                    Result.failure(exception)
                }
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Login failed: ${response.code()}"
                Log.e(TAG, errorMsg)
                val exception = when (response.code()) {
                    401, 409 -> ApiException.AuthException(response.code(), errorMsg)
                    in 500..599 -> ApiException.ServerException(response.code(), errorMsg)
                    else -> ApiException.NetworkException(response.code(), errorMsg)
                }
                Result.failure(exception)
            }
        } catch (e: Exception) {
            Log.e(TAG, "login error", e)
            Result.failure(ApiException.UnknownException(e.message ?: "Login error"))
        }
    }

    /**
     * Ambil profile user yang sedang login
     */
    suspend fun getMyProfile() = try {
        val response = apiService.getMyProfile()

        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                Log.d(TAG, "Profile fetched successfully")
                Result.success(body.data)
            } else {
                Result.failure(ApiException.ParseException("Profile response body is null"))
            }
        } else {
            val errorMsg = "Failed to fetch profile: ${response.code()}"
            Log.e(TAG, errorMsg)
            val exception = when (response.code()) {
                401, 409 -> ApiException.AuthException(response.code(), errorMsg)
                in 500..599 -> ApiException.ServerException(response.code(), errorMsg)
                else -> ApiException.NetworkException(response.code(), errorMsg)
            }
            Result.failure(exception)
        }
    } catch (e: Exception) {
        Log.e(TAG, "getMyProfile error", e)
        Result.failure(ApiException.UnknownException(e.message ?: "Failed to fetch profile"))
    }

    /**
     * Update nama user
     */
    suspend fun updateProfile(fullName: String) = try {
        val response = apiService.updateProfile(UpdateProfileRequest(fullName))

        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                val updatedUser = body.data
                // Sync nama updated ke local storage
                tokenManager.saveUserInfo(
                    userId = updatedUser.id,
                    fullName = updatedUser.fullName,
                    email = updatedUser.email
                )

                Log.d(TAG, "Profile updated successfully")
                Result.success(Unit)
            } else {
                Result.failure(ApiException.ParseException("Update profile response body is null"))
            }
        } else {
            val errorMsg = "Failed to update profile: ${response.code()}"
            Log.e(TAG, errorMsg)
            val exception = when (response.code()) {
                401, 409 -> ApiException.AuthException(response.code(), errorMsg)
                in 500..599 -> ApiException.ServerException(response.code(), errorMsg)
                else -> ApiException.NetworkException(response.code(), errorMsg)
            }
            Result.failure(exception)
        }
    } catch (e: Exception) {
        Log.e(TAG, "updateProfile error", e)
        Result.failure(ApiException.UnknownException(e.message ?: "Failed to update profile"))
    }

    /**
     * Logout
     */
    fun logout() {
        Log.d(TAG, "User logged out")
        tokenManager.clearAll()
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()
}