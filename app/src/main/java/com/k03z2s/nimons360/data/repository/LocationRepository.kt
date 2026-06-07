package com.k03z2s.nimons360.data.repository

import android.util.Log
import com.k03z2s.nimons360.data.local.dao.FavoriteLocationDao
import com.k03z2s.nimons360.data.local.entity.FavoriteLocationEntity
import com.k03z2s.nimons360.data.remote.WebSocketManager
import com.k03z2s.nimons360.data.remote.model.MemberPresencePayload
import com.k03z2s.nimons360.data.remote.model.PresencePayload
import com.k03z2s.nimons360.domain.ApiException
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.k03z2s.nimons360.domain.model.MemberPresence
import com.k03z2s.nimons360.data.local.entity.LocationPhotoEntity
import com.k03z2s.nimons360.data.local.dao.LocationHistoryDao
import com.k03z2s.nimons360.data.local.entity.LocationHistoryEntity

class LocationRepository(
    private val favoriteLocationDao: FavoriteLocationDao,
    private val locationHistoryDao: LocationHistoryDao
) : WebSocketManager.WebSocketEventListener {
    companion object {
        private const val TAG = "LocationRepository"
    }

    private val webSocketManager by lazy { WebSocketManager(this) }
    
    // Track current presence payload for WebSocket updates
    private var currentPresencePayload: PresencePayload? = null
    
    // Broadcast member presence updates ke UI layer
    private val _memberPresenceUpdates = MutableLiveData<MemberPresencePayload>()
    val memberPresenceUpdates: LiveData<MemberPresencePayload> = _memberPresenceUpdates
    
    // Connection status
    private val _connectionStatus = MutableLiveData<Boolean>(false)
    val connectionStatus: LiveData<Boolean> = _connectionStatus
    
    private val _errorEvents = MutableLiveData<String>()
    val errorEvents: LiveData<String> = _errorEvents

    /**
     * Ambil semua favorite location untuk user
     */
    fun getFavoriteLocations(userId: Int): LiveData<List<FavoriteLocationEntity>> {
        return favoriteLocationDao.getAllFavorites(userId)
    }

    /**
     * Ambil foto untuk favorite location tertentu
     */
    suspend fun getPhotosByLocationId(locationId: Int): List<LocationPhotoEntity> {
        return favoriteLocationDao.getPhotosByLocationId(locationId)
    }

    /**
     * Tambah favorite location baru
     */
    suspend fun addFavoriteLocation(
        userId: Int,
        name: String,
        latitude: Double,
        longitude: Double
    ): Result<Unit> {
        return try {
            val entity = FavoriteLocationEntity(
                userId = userId,
                name = name,
                latitude = latitude,
                longitude = longitude
            )
            favoriteLocationDao.addFavorite(entity)
            Log.d(TAG, "Favorite location added")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "addFavoriteLocation error", e)
            Result.failure(ApiException.DatabaseException(e.message ?: "Failed to add favorite location"))
        }
    }

    /**
     * Hapus favorite location
     */
    suspend fun deleteFavoriteLocation(id: Int, userId: Int): Result<Unit> {
        return try {
            favoriteLocationDao.deleteFavorite(id, userId)
            Log.d(TAG, "Favorite location deleted")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "deleteFavoriteLocation error", e)
            Result.failure(ApiException.DatabaseException(e.message ?: "Failed to delete favorite location"))
        }
    }

    /**
     * Hapus semua favorite location milik user
     */
    suspend fun clearAllFavoriteLocations(userId: Int): Result<Unit> {
        return try {
            favoriteLocationDao.clearAllFavoritesForUser(userId)
            Log.d(TAG, "All favorite locations cleared")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "clearAllFavoriteLocations error", e)
            Result.failure(ApiException.DatabaseException(e.message ?: "Failed to clear favorite locations"))
        }
    }

    /**
     * Insert location history
     */
    suspend fun insertLocationHistory(latitude: Double, longitude: Double) {
        try {
            val entity = LocationHistoryEntity(
                latitude = latitude,
                longitude = longitude,
                timestamp = System.currentTimeMillis()
            )
            locationHistoryDao.insertLocationHistory(entity)
            Log.d(TAG, "Location history inserted: $latitude, $longitude")
        } catch (e: Exception) {
            Log.e(TAG, "insertLocationHistory error", e)
        }
    }
    
    /**
     * Fetch location history
     */
    suspend fun getAllLocationHistory(): List<LocationHistoryEntity> {
        return locationHistoryDao.getAllLocationHistory()
    }

    /**
     * Connect ke WebSocket server
     */
    fun connectWebSocket(token: String, listener: WebSocketManager.WebSocketEventListener? = null): Result<Unit> {
        return try {
            webSocketManager.connect(token)
            Log.d(TAG, "WebSocket connection initiated")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "connectWebSocket error", e)
            Result.failure(ApiException.WebSocketException(e.message ?: "Failed to connect WebSocket"))
        }
    }

    /**
     * Disconnect dari WebSocket server
     */
    fun disconnectWebSocket(): Result<Unit> {
        return try {
            webSocketManager.disconnect()
            currentPresencePayload = null
            Log.d(TAG, "WebSocket disconnected")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "disconnectWebSocket error", e)
            Result.failure(ApiException.WebSocketException(e.message ?: "Failed to disconnect WebSocket"))
        }
    }

    /**
     * Kirim presence update ke server
     * Dipanggil setiap detik oleh WebSocketManager
     */
    fun getPresencePayload(
        name: String,
        latitude: Double,
        longitude: Double,
        rotation: Float,
        batteryLevel: Int,
        isCharging: Boolean,
        internetStatus: String,
        metadata: Map<String, Any> = emptyMap()
    ): PresencePayload {
        val payload = PresencePayload(
            name = name,
            latitude = latitude,
            longitude = longitude,
            rotation = rotation,
            batteryLevel = batteryLevel,
            isCharging = isCharging,
            internetStatus = internetStatus,
            metadata = metadata
        )
        this.currentPresencePayload = payload
        return payload
    }

    /**
     * Kirim ping message ke server
     */
    fun sendPing() {
        try {
            webSocketManager.sendPing()
            Log.v(TAG, "Ping sent")
        } catch (e: Exception) {
            Log.e(TAG, "sendPing error", e)
        }
    }

    /**
     * Check apakah WebSocket sudah connected
     */
    fun isWebSocketConnected(): Boolean {
        return webSocketManager.getConnectionStatus()
    }

    /**
     * WebSocketEventListener implementation 
     * */ 
    override fun onConnected() {
        Log.d(TAG, "WebSocket connected via LocationRepository")
        _connectionStatus.postValue(true)
    }

    override fun onMemberPresenceUpdated(payload: MemberPresencePayload) {
        Log.d(TAG, "Member presence updated: userId=${payload.userId}, name=${payload.fullName}, lat=${payload.latitude}, lng=${payload.longitude}")
        _memberPresenceUpdates.postValue(payload)
    }

    override fun onDisconnected(reason: String) {
        Log.d(TAG, "WebSocket disconnected: $reason")
        _connectionStatus.postValue(false)
    }

    override fun onError(error: String) {
        Log.e(TAG, "WebSocket error: $error")
        _errorEvents.postValue(error)
    }

    override fun getCurrentPresencePayload(): PresencePayload? {
        return currentPresencePayload
    }
}