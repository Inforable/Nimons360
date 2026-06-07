package com.k03z2s.nimons360.data.repository

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import com.k03z2s.nimons360.data.remote.api.ApiService
import com.k03z2s.nimons360.data.remote.model.LoginRequest
import com.k03z2s.nimons360.data.remote.model.UpdateProfileRequest
import com.k03z2s.nimons360.domain.ApiException
import com.k03z2s.nimons360.utils.TokenManager
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import kotlin.coroutines.resume

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager,
    private val notificationRepository: NotificationRepository,
    private val pinnedFamilyDao: com.k03z2s.nimons360.data.local.dao.PinnedFamilyDao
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
                    tokenManager.saveProfileImageUrl(body.data.user.profileImageUrl)

                    // Daftarkan FCM token ke server (gagal subscribe tidak menggagalkan login)
                    subscribeFcmToken()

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
                tokenManager.saveProfileImageUrl(body.data.profileImageUrl)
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
     * Upload foto profil
     */
    suspend fun uploadProfilePhoto(imageBytes: ByteArray, filename: String = "profile.jpg"): Result<Unit> = try {
        val requestBody = imageBytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
        val body = okhttp3.MultipartBody.Part.createFormData("photo", filename, requestBody)
        
        val response = apiService.uploadProfilePhoto(body)

        if (response.isSuccessful) {
            val resBody = response.body()
            if (resBody != null) {
                Log.d(TAG, "Profile photo uploaded successfully")
                tokenManager.saveProfileImageUrl(resBody.data.profileImageUrl)
                Result.success(Unit)
            } else {
                Result.failure(ApiException.ParseException("Upload photo response body is null"))
            }
        } else {
            val errorMsg = "Failed to upload photo: ${response.code()}"
            Log.e(TAG, errorMsg)
            val exception = when (response.code()) {
                401, 409 -> ApiException.AuthException(response.code(), errorMsg)
                in 500..599 -> ApiException.ServerException(response.code(), errorMsg)
                else -> ApiException.NetworkException(response.code(), errorMsg)
            }
            Result.failure(exception)
        }
    } catch (e: Exception) {
        Log.e(TAG, "uploadProfilePhoto error", e)
        Result.failure(ApiException.UnknownException(e.message ?: "Failed to upload photo"))
    }


    /**
     * Logout — unsubscribe FCM token SEBELUM clear token (butuh auth token).
     */
    suspend fun logout() {
        // Capture the user id before clearing the token so we can wipe their local data.
        val userId = tokenManager.getUserId()

        // Unsubscribe dulu selagi token masih ada, agar device tidak lagi
        // menerima notifikasi akun ini setelah logout.
        notificationRepository.unsubscribeToken().onFailure {
            Log.w(TAG, "FCM unsubscribe failed on logout: ${it.message}")
        }
        // Invalidate the FCM token so the backend can no longer deliver pushes to
        // this device. The next login regenerates and re-subscribes a fresh token.
        deleteFcmToken()

        // Wipe this user's locally cached pinned families so the next account that
        // logs in on this device does not see them.
        if (userId != -1) {
            try {
                pinnedFamilyDao.clearAllPinsForUser(userId)
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear pinned families on logout", e)
            }
        }

        tokenManager.clearAll()
        Log.d(TAG, "User logged out")
    }

    private suspend fun deleteFcmToken() {
        try {
            suspendCancellableCoroutine<Unit> { cont ->
                FirebaseMessaging.getInstance().deleteToken()
                    .addOnSuccessListener {
                        Log.d(TAG, "FCM token deleted on logout")
                        if (cont.isActive) cont.resume(Unit)
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "deleteFcmToken failed", e)
                        if (cont.isActive) cont.resume(Unit)
                    }
            }
        } catch (e: Exception) {
            Log.w(TAG, "deleteFcmToken error", e)
        }
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    /**
     * Ambil FCM token lalu daftarkan ke server.
     */
    suspend fun subscribeFcmToken() {
        val fcmToken = getFcmToken()
        if (fcmToken == null) {
            Log.w(TAG, "FCM token unavailable, skip subscribe")
            return
        }
        notificationRepository.subscribeToken(fcmToken).onFailure {
            Log.w(TAG, "FCM subscribe failed: ${it.message}")
        }
    }

    suspend fun unsubscribeFcmToken() {
        notificationRepository.unsubscribeToken().onFailure {
            Log.w(TAG, "FCM unsubscribe failed: ${it.message}")
        }
    }

    private suspend fun getFcmToken(): String? = try {
        suspendCancellableCoroutine { cont ->
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token -> if (cont.isActive) cont.resume(token) }
                .addOnFailureListener { e ->
                    Log.w(TAG, "getFcmToken failed", e)
                    if (cont.isActive) cont.resume(null)
                }
        }
    } catch (e: Exception) {
        Log.w(TAG, "getFcmToken error", e)
        null
    }
}