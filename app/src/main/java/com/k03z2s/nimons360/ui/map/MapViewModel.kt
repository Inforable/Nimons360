package com.k03z2s.nimons360.ui.map

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.switchMap
import androidx.lifecycle.MediatorLiveData
import com.k03z2s.nimons360.data.local.entity.FavoriteLocationEntity
import com.k03z2s.nimons360.data.repository.FamilyRepository
import com.k03z2s.nimons360.data.repository.LocationRepository
import com.k03z2s.nimons360.data.remote.model.MyFamilyItem
import com.k03z2s.nimons360.domain.model.LocationState
import com.k03z2s.nimons360.domain.model.MemberPresence
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import okhttp3.Dispatcher
import java.lang.Exception


class MapViewModel(
    private val familyRepository: FamilyRepository,
    private val locationRepository: LocationRepository
) : ViewModel() {
    
    private val _myLocation = MutableLiveData<LocationState?>()
    val myLocation: LiveData<LocationState?> = _myLocation

    private val _myFamilies = MutableLiveData<List<MyFamilyItem>>()
    val myFamilies: LiveData<List<MyFamilyItem>> = _myFamilies

    private val _memberPresences = MediatorLiveData<Map<Int, MemberPresence>>()
    val memberPresences: LiveData<Map<Int, MemberPresence>> = _memberPresences
    
    val connectionStatus: LiveData<Boolean> = locationRepository.connectionStatus
    val errorEvents: LiveData<String> = locationRepository.errorEvents

    private val _currentUserId = MutableLiveData<Int>()
    val favoriteLocations: LiveData<List<FavoriteLocationEntity>> = _currentUserId.switchMap { userId ->
        locationRepository.getFavoriteLocations(userId)
    }
    
    private val _userFamilyMap = mutableMapOf<Int, MutableSet<Int>>()
    private val _memberPhotoUrls = mutableMapOf<Int, String?>()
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

    init {
        // Subscribe ke LocationRepository member presence updates via MediatorLiveData
        _memberPresences.addSource(locationRepository.memberPresenceUpdates) { payload ->
            Log.d("MapViewModel", "onMemberPresenceUpdated received: userId=${payload.userId}")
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
            memberLastSeen[payload.userId] = System.currentTimeMillis()
            _memberPresences.value = current
            Log.d("MapViewModel", "Member presence updated in map: ${payload.userId}, total members: ${current.size}")
        }
    }

    fun startOfflineCleanup() {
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
                Log.d("MapViewModel", "Member offline - removed")
            }
        }
        if (changed){
            _memberPresences.postValue(current)
        }
    }

    private fun buildUserFamilyMap(families: List<MyFamilyItem>){
        _userFamilyMap.clear()
        families.forEach{ family ->
            Log.d("MapViewModel", "Building family map for family: ${family.id}, member count: ${family.members.size}")
            family.members.forEach{ member ->
                member.id?.let {userId ->
                    _userFamilyMap.getOrPut(userId) { mutableSetOf () }.add(family.id)
                    // Remember each member's profile photo (presence payloads don't carry it)
                    if (!member.profileImageUrl.isNullOrBlank()) {
                        _memberPhotoUrls[userId] = member.profileImageUrl
                    }
                    Log.d("MapViewModel", "  Added userId=$userId to family=${family.id}")
                }
            }
        }
        Log.d("MapViewModel", "User family map built: total users=${_userFamilyMap.size}, map=$_userFamilyMap")
    }

    // Profile photo URL for a member, sourced from the families API (keyed by userId).
    fun getMemberPhotoUrl(userId: Int): String? = _memberPhotoUrls[userId]

    fun updateDeviceInfo(rotation: Float, batteryLevel: Int, isCharging: Boolean, internetStatus: String, userName: String){
        currentRotation = rotation
        currentBatteryLevel = batteryLevel
        currentIsCharging = isCharging
        currentInternetStatus = internetStatus
        currentUserName = userName
        
        // Update presence payload
        val loc = _myLocation.value
        if (loc != null) {
            locationRepository.getPresencePayload(
                name = currentUserName,
                latitude = loc.latitude,
                longitude = loc.longitude,
                rotation = currentRotation,
                batteryLevel = currentBatteryLevel,
                isCharging = currentIsCharging,
                internetStatus = currentInternetStatus
            )
        }
    }

    // WebSocket lifecycle

    fun connectWebSocket(token: String) {
        locationRepository.connectWebSocket(token)
        startOfflineCleanup()
    }

    fun disconnectWebSocket() {
        locationRepository.disconnectWebSocket()
        stopOfflineCleanup()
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

    // Ambil salah satu family yang dibagikan dengan member (untuk greeting saat
    // tab "All Families" aktif). Karena _userFamilyMap dibangun dari MY families,
    // family apa pun di sini pasti dimiliki bersama user dan member.
    fun getFamilyIdForMember(userId: Int): Int? {
        return _userFamilyMap[userId]?.firstOrNull()
    }

    fun isMemberInFamily(userId: Int, familyId: Int?): Boolean {
        if (familyId == null) {
            Log.d("MapViewModel", "isMemberInFamily check ALL families for userId=$userId")
            return true // All Families
        }
        val result = _userFamilyMap[userId]?.contains(familyId) == true
        Log.d("MapViewModel", "isMemberInFamily check familyId=$familyId for userId=$userId: $result (userFamilyMap=${_userFamilyMap[userId]})")
        return result
    }

    // Favorite Locations Operations

    fun setCurrentUserId(userId: Int) {
        _currentUserId.value = userId
    }

    suspend fun getPhotosByLocationId(locationId: Int): List<com.k03z2s.nimons360.data.local.entity.LocationPhotoEntity> {
        return locationRepository.getPhotosByLocationId(locationId)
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
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO){
            val photos = locationRepository.getPhotosByLocationId(id)
            for (photo in photos){
                try {
                    val file = java.io.File(photo.filePath)
                    if (file.exists()) file.delete()
                } catch (e: Exception) {
                    android.util.Log.e("MapViewModel", "Failed to delete file: ${e.message}")
                }
            }
            locationRepository.deleteFavoriteLocation(id, userId)
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopOfflineCleanup()
        disconnectWebSocket()
    }
}