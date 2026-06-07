package com.k03z2s.nimons360.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class TokenManager(context: Context) {

    // EncryptedSharedPreferences, dibuat lewat recovery wrapper agar tidak crash kalau
    // file terenkripsi tidak bisa dibuka (lihat createEncryptedPrefs).
    private val prefs: SharedPreferences = createEncryptedPrefs(context)

    /**
     * Membuka EncryptedSharedPreferences dengan pemulihan otomatis.
     *
     * Bisa gagal dengan AEADBadTagException saat master key di Android Keystore tidak lagi
     * cocok dengan keyset Tink yang tersimpan — misalnya key ter-invalidate, atau file prefs
     * dipulihkan dari backup tanpa membawa key yang terikat hardware (key Keystore tidak ikut
     * di-backup). Datanya tidak bisa didekripsi lagi, jadi kita hapus file + master key lalu
     * buat ulang. Konsekuensinya user ter-logout — jauh lebih baik daripada app force-close
     * di setiap launch.
     */
    private fun createEncryptedPrefs(context: Context): SharedPreferences {
        return try {
            buildEncryptedPrefs(context)
        } catch (e: Exception) {
            Log.w(TAG, "Encrypted prefs unreadable, wiping and recreating", e)
            context.deleteSharedPreferences(PREFS_NAME)
            deleteMasterKey()
            buildEncryptedPrefs(context)
        }
    }

    private fun buildEncryptedPrefs(context: Context): SharedPreferences {
        // Kunci enkripsi utama (di-save di Android Keystore)
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        return EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV, // enkripsi key
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM // enkripsi value
        )
    }

    private fun deleteMasterKey() {
        try {
            val keyStore = java.security.KeyStore.getInstance("AndroidKeyStore")
            keyStore.load(null)
            keyStore.deleteEntry(MasterKey.DEFAULT_MASTER_KEY_ALIAS)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to delete master key", e)
        }
    }

    companion object {
        private const val TAG = "TokenManager"
        private const val PREFS_NAME  = "nimons_secure_prefs"
        private const val KEY_TOKEN    = "jwt_token"
        private const val KEY_USER_ID  = "user_id"
        private const val KEY_NAME     = "user_name"
        private const val KEY_EMAIL    = "user_email"
        private const val KEY_IMAGE    = "profile_image_url"
    }

    // Profile image — cached so the header avatar can render the photo without re-fetching.
    fun saveProfileImageUrl(url: String?) {
        prefs.edit().apply {
            if (url.isNullOrBlank()) remove(KEY_IMAGE) else putString(KEY_IMAGE, url)
        }.apply()
    }

    fun getProfileImageUrl(): String? = prefs.getString(KEY_IMAGE, null)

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
