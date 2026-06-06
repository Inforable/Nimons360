package com.k03z2s.nimons360.utils

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class TokenManager(context: Context) {

    // Kunci enkripsi utama (di-save di Android Keystore)
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    // Inisialisasi EncryptedSharedPreferences
    private val prefs = EncryptedSharedPreferences.create(
        context,
        "nimons_secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV, // enkripsi key
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM // enkripsi value
    )

    companion object {
        private const val KEY_TOKEN    = "jwt_token"
        private const val KEY_USER_ID  = "user_id"
        private const val KEY_NAME     = "user_name"
        private const val KEY_EMAIL    = "user_email"
    }

    // Token
    fun saveToken(token: String) = prefs.edit().putString(KEY_TOKEN, token).apply()

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun isLoggedIn(): Boolean = getToken() != null

    // User Info
    fun saveUserInfo(userId: Int, fullName: String, email: String) {
        prefs.edit()
            .putInt(KEY_USER_ID, userId)
            .putString(KEY_NAME, fullName)
            .putString(KEY_EMAIL, email)
            .apply()
    }

    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    fun getUserName(): String? = prefs.getString(KEY_NAME, null)
    
    fun getUserEmail(): String? = prefs.getString(KEY_EMAIL, null)

    // Token Validity
    fun isTokenValid(): Boolean {
        return getToken() != null && isLoggedIn()
    }
    
    // Preferences
    fun setLocationSharingEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("pref_location_sharing", enabled).apply()
    }
    
    fun isLocationSharingEnabled(): Boolean {
        return prefs.getBoolean("pref_location_sharing", true) // Default true
    }
    
    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("pref_notifications", enabled).apply()
    }
    
    fun isNotificationsEnabled(): Boolean {
        return prefs.getBoolean("pref_notifications", true) // Default true
    }

    // Logout
    fun clearAll() {
        val locEnabled = isLocationSharingEnabled()
        val notifEnabled = isNotificationsEnabled()
        
        prefs.edit().clear()
            .putBoolean("pref_location_sharing", locEnabled)
            .putBoolean("pref_notifications", notifEnabled)
            .apply()
    }
}