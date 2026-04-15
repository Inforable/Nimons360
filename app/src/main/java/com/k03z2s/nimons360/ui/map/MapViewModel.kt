package com.k03z2s.nimons360.ui.map

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k03z2s.nimons360.data.remote.WebSocketManager
import com.k03z2s.nimons360.data.remote.api.ApiService
import com.k03z2s.nimons360.data.remote.model.MemberPresencePayload
import com.k03z2s.nimons360.data.remote.model.MyFamilyItem
import com.k03z2s.nimons360.data.remote.model.PresencePayload
import com.k03z2s.nimons360.domain.model.LocationState
import com.k03z2s.nimons360.domain.model.MemberPresence
import kotlinx.coroutines.launch


class MapViewModel : ViewModel(), WebSocketManager.WebSocketEventListener {
    private val _myLocation = MutableLiveData<LocationState?>()
    val myLocation: LiveData<LocationState?> = _myLocation

    private val _myFamilies = MutableLiveData<List<MyFamilyItem>>()
    val myFamilies: LiveData<List<MyFamilyItem>> = _myFamilies

    private var webSocketManager: WebSocketManager? = null

    private val _memberPresences = MutableLiveData<Map<Int, MemberPresence>>()
    val memberPresences: LiveData<Map<Int, MemberPresence>> = _memberPresences

    private var currentRotation: Float = 0f
    private var currentBatteryLevel: Int = 0
    private var currentIsCharging: Boolean = false
    private var currentInternetStatus: String = "wifi"
    private var currentUserName: String = ""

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
        webSocketManager?.connect(token)
    }

    fun disconnectWebSocket() {
        webSocketManager?.disconnect()
    }

    // WebSocket Event Listener

    override fun onConnected(){
        Log.d("MapViewModel", "WS Connected")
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
    }

    override fun onDisconnected(reason: String) {
        Log.d("MapViewModel", "WS Disconnected: $reason")
    }

    override fun onError(error: String) {
        Log.e("MapViewModel", "WS Error: $error")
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

    override fun onCleared() {
        super.onCleared()
        disconnectWebSocket()
    }


    fun updateMyLocation(lat: Double, lon: Double, bearing: Float = 0f) {
        _myLocation.value = LocationState(lat, lon, bearing)
    }

    fun loadMyFamilies(apiService: ApiService) {
        viewModelScope.launch {
            try {
                val response = apiService.getMyFamilies()
                if (response.isSuccessful) {
                    _myFamilies.value = response.body()?.data ?: emptyList()
                }
            } catch (e: Exception) {
                Log.e("MapViewModel", "Failed to load families", e)
            }
        }
    }
}