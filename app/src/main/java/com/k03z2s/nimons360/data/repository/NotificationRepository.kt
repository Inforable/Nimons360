package com.k03z2s.nimons360.data.repository

import android.util.Log
import com.k03z2s.nimons360.data.remote.api.ApiService
import com.k03z2s.nimons360.data.remote.model.FcmSubscribeRequest
import com.k03z2s.nimons360.data.remote.model.GreetingResponse
import com.k03z2s.nimons360.data.remote.model.SendGreetingRequest
import com.k03z2s.nimons360.data.remote.model.SendNotificationRequest
import com.k03z2s.nimons360.domain.ApiException

class NotificationRepository(private val apiService: ApiService) {

    companion object {
        private const val TAG = "NotificationRepository"
    }

    suspend fun subscribeToken(fcmToken: String): Result<Unit> {
        return try {
            val response = apiService.subscribeToken(FcmSubscribeRequest(fcmToken))
            if (response.isSuccessful) {
                Log.d(TAG, "FCM token subscribed")
                Result.success(Unit)
            } else {
                val msg = "Failed to subscribe FCM token: ${response.code()}"
                Log.e(TAG, msg)
                Result.failure(mapError(response.code(), msg))
            }
        } catch (e: Exception) {
            Log.e(TAG, "subscribeToken error", e)
            Result.failure(ApiException.UnknownException("Unable to subscribe notifications"))
        }
    }

    suspend fun unsubscribeToken(): Result<Unit> {
        return try {
            val response = apiService.unsubscribeToken()
            if (response.isSuccessful) {
                Log.d(TAG, "FCM token unsubscribed")
                Result.success(Unit)
            } else {
                val msg = "Failed to unsubscribe FCM token: ${response.code()}"
                Log.e(TAG, msg)
                Result.failure(mapError(response.code(), msg))
            }
        } catch (e: Exception) {
            Log.e(TAG, "unsubscribeToken error", e)
            Result.failure(ApiException.UnknownException("Unable to unsubscribe notifications"))
        }
    }

    suspend fun sendFamilyNotification(familyId: Int, message: String): Result<Unit> {
        return try {
            val response = apiService.sendFamilyNotification(
                SendNotificationRequest(familyId, message)
            )
            if (response.isSuccessful) {
                Log.d(TAG, "Family notification sent to familyId=$familyId")
                Result.success(Unit)
            } else {
                val msg = when (response.code()) {
                    403 -> "You are not a member of this family"
                    404 -> "Family not found"
                    else -> "Failed to send message"
                }
                Log.e(TAG, "sendFamilyNotification error: ${response.code()}")
                Result.failure(mapError(response.code(), msg))
            }
        } catch (e: Exception) {
            Log.e(TAG, "sendFamilyNotification error", e)
            Result.failure(ApiException.UnknownException("Unable to send message"))
        }
    }

    // Kembalikan GreetingResponse sehingga caller bisa handle delivered=false secara graceful
    suspend fun sendGreeting(
        familyId: Int,
        targetUserId: Int,
        message: String
    ): Result<GreetingResponse> {
        return try {
            val response = apiService.sendGreeting(
                SendGreetingRequest(familyId, targetUserId, message)
            )
            if (response.isSuccessful) {
                val body = response.body()?.data
                if (body != null) {
                    Log.d(TAG, "Greeting sent: delivered=${body.delivered}, reason=${body.reason}")
                    Result.success(body)
                } else {
                    Result.failure(ApiException.ParseException("Empty greeting response"))
                }
            } else {
                val msg = when (response.code()) {
                    403 -> "You or the recipient are not a member of this family"
                    404 -> "Family or recipient not found"
                    else -> "Failed to send greeting"
                }
                Log.e(TAG, "sendGreeting error: ${response.code()}")
                Result.failure(mapError(response.code(), msg))
            }
        } catch (e: Exception) {
            Log.e(TAG, "sendGreeting error", e)
            Result.failure(ApiException.UnknownException("Unable to send greeting"))
        }
    }

    private fun mapError(code: Int, message: String): ApiException = when (code) {
        401, 409 -> ApiException.AuthException(code, message)
        403, 404 -> ApiException.AuthException(code, message)
        in 500..599 -> ApiException.ServerException(code, message)
        else -> ApiException.NetworkException(code, message)
    }
}
