package com.k03z2s.nimons360.ui.map

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.switchMap
import com.k03z2s.nimons360.data.local.entity.FavoriteLocationEntity
import com.k03z2s.nimons360.data.remote.WebSocketManager
import com.k03z2s.nimons360.data.repository.FamilyRepository
import com.k03z2s.nimons360.data.repository.LocationRepository
import com.k03z2s.nimons360.data.remote.model.MemberPresencePayload
import com.k03z2s.nimons360.data.remote.model.MyFamilyItem
import com.k03z2s.nimons360.data.remote.model.PresencePayload
import com.k03z2s.nimons360.domain.model.LocationState
import com.k03z2s.nimons360.domain.model.MemberPresence
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive


class MapViewModel(
    private val familyRepository: FamilyRepository,
    private val locationRepository: LocationRepository
) : ViewModel(), WebSocketManager.WebSocketEventListener {
    
    private val _myLocation = MutableLiveData<LocationState?>()
    val myLocation: LiveData<LocationState?> = _myLocation

    private val _myFamilies = MutableLiveData<List<MyFamilyItem>>()
    val myFamilies: LiveData<List<MyFamilyItem>> = _myFamilies

    private var webSocketManager: WebSocketManager? = null

    private val _memberPresences = MutableLiveData<Map<Int, MemberPresence>>()
    val memberPresences: LiveData<Map<Int, MemberPresence>> = _memberPresences

    private val _currentUserId = MutableLiveData<Int>()
    val favoriteLocations: LiveData<List<FavoriteLocationEntity>> = _currentUserId.switchMap { userId ->
        locationRepository.getFavoriteLocations(userId)
    }
    
    private val _userFamilyMap = mutableMapOf<Int, MutableSet<Int>>()
    private val memberLastSeen = mutableMapOf<Int, Long>()
    private var currentRotation: Float = 0f
    private var currentBatteryLevel: Int = 0
    private var currentIsCharging: Boolean = false
    private var currentInternetStatus: String = "wifi"
    private var currentUserName: String = ""

    private var cleanupJob: Job? = null

    private companion object {
        const val OFFLINE_TIMEOUT_MS = 5_000L
        const val CLEANUP_INTERVAL_MS = 2_000L
    }

    fun startOfflineCleanup(){
        cleanupJob?.cancel()
        cleanupJob = viewModelScope.launch{
            while (isActive){
                delay(CLEANUP_INTERVAL_MS)
                removeOfflineMembers()
            }
        }
    }

    fun stopOfflineCleanup(){
        cleanupJob?.cancel()
        cleanupJob = null
    }

    private fun removeOfflineMembers() {
        val now = System.currentTimeMillis()
        val current = _memberPresences.value?.toMutableMap() ?: return
        var changed = false

        val iterator = current.iterator()
        while (iterator.hasNext()){
            val entry = iterator.next()
            val lastSeen = memberLastSeen[entry.key] ?: 0L

            if (now - lastSeen > OFFLINE_TIMEOUT_MS){
                iterator.remove()
                memberLastSeen.remove(entry.key)
                changed = true
                Log.d("MapViewModel", "Member ${entry.key} (${entry.value.fullName}) offline - removed")
            }
        }
        if (changed){
            _memberPresences.postValue(current)
        }
    }

    private fun buildUserFamilyMap(families: List<MyFamilyItem>){
        _userFamilyMap.clear()
        families.forEach{ family ->
            family.members.forEach{ member ->
                member.id?.let {userId ->
                    _userFamilyMap.getOrPut(userId) { mutableSetOf () }.add(family.id)
                }
            }
        }
        Log.d("MapViewModel", "Built userFamilyMap: ${_userFamilyMap.size} users mapped")
    }

    fun updateDeviceInfo(rotation: Float, batteryLevel: Int, isCharging: Boolean, internetStatus: String, userName: String){
        currentRotation = rotation
        currentBatteryLevel = batteryLevel
        currentIsCharging = isCharging
        currentInternetStatus = internetStatus
        currentUserName = userName
    }

    // WebSocket lifecycle

    fun connectWebSocket(token: String) {
        if (webSocketManager == null) {
            webSocketManager = WebSocketManager(this)
        }
        
        // Clear stale data saat reconnect
        memberLastSeen.clear()
        _memberPresences.postValue(emptyMap())
        
        webSocketManager?.connect(token)
    }

    fun disconnectWebSocket() {
        webSocketManager?.disconnect()
    }

    // WebSocket Event Listener

    override fun onConnected(){
        Log.d("MapViewModel", "WebSocket connected")
        startOfflineCleanup()
    }

    override fun onMemberPresenceUpdated(payload: MemberPresencePayload) {
        // dipanggil dari background thread dan pake postValue
        val current = _memberPresences.value?.toMutableMap() ?: mutableMapOf()
        current[payload.userId] = MemberPresence(
            userId = payload.userId,
            fullName = payload.fullName,
            email = payload.email,
            latitude = payload.latitude,
            longitude = payload.longitude,
            rotation = payload.rotation,
            batteryLevel = payload.batteryLevel,
            isCharging = payload.isCharging,
            internetStatus = payload.internetStatus
        )
        _memberPresences.postValue(current)

        memberLastSeen[payload.userId] = System.currentTimeMillis()
    }

    override fun onDisconnected(reason: String) {
        Log.d("MapViewModel", "WebSocket disconnected: $reason")
        stopOfflineCleanup()
    }

    override fun onError(error: String) {
        Log.e("MapViewModel", "WebSocket error: $error")
        stopOfflineCleanup()
    }

    override fun getCurrentPresencePayload(): PresencePayload? {
        val loc = _myLocation.value ?: return null
        return PresencePayload(
            name = currentUserName,
            latitude = loc.latitude,
            longitude = loc.longitude,
            rotation = currentRotation,
            batteryLevel = currentBatteryLevel,
            isCharging = currentIsCharging,
            internetStatus = currentInternetStatus,
            metadata = emptyMap()
        )
    }

    // Locations Operations

    fun updateMyLocation(lat: Double, lon: Double, bearing: Float = 0f) {
        _myLocation.value = LocationState(lat, lon, bearing)
    }

    fun loadMyFamilies() {
        viewModelScope.launch {
            familyRepository.getMyFamilies().fold(
                onSuccess = { families ->
                    _myFamilies.value = families
                    buildUserFamilyMap(families)
                },
                onFailure = { exception ->
                    Log.e("MapViewModel", "Failed to load families: ${exception.message}")
                }
            )
        }
    }

    fun isMemberInFamily(userId: Int, familyId: Int?): Boolean {
        if (familyId == null) return true // All Families
        return _userFamilyMap[userId]?.contains(familyId) == true
    }

    // Favorite Locations Operations

    fun setCurrentUserId(userId: Int) {
        _currentUserId.value = userId
    }

    fun addFavoriteLocation(userId: Int, name: String, latitude: Double, longitude: Double) {
        viewModelScope.launch {
            locationRepository.addFavoriteLocation(userId, name, latitude, longitude).fold(
                onSuccess = {
                    Log.d("MapViewModel", "Favorite location added: $name")
                },
                onFailure = { exception ->
                    Log.e("MapViewModel", "Failed to add favorite location: ${exception.message}")
                }
            )
        }
    }

    fun deleteFavoriteLocation(id: Int, userId: Int) {
        viewModelScope.launch {
            locationRepository.deleteFavoriteLocation(id, userId).fold(
                onSuccess = {
                    Log.d("MapViewModel", "Favorite location deleted")
                },
                onFailure = { exception ->
                    Log.e("MapViewModel", "Failed to delete favorite location: ${exception.message}")
                }
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopOfflineCleanup()
        disconnectWebSocket()
    }
}