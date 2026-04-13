package com.k03z2s.nimons360.ui.map

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k03z2s.nimons360.data.remote.api.ApiService
import com.k03z2s.nimons360.data.remote.model.MyFamilyItem
import com.k03z2s.nimons360.domain.model.LocationState
import kotlinx.coroutines.launch


class MapViewModel : ViewModel() {
    private val _myLocation = MutableLiveData<LocationState?>()
    val myLocation: LiveData<LocationState?> = _myLocation

    private val _myFamilies = MutableLiveData<List<MyFamilyItem>>()
    val myFamilies: LiveData<List<MyFamilyItem>> = _myFamilies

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