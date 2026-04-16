package com.k03z2s.nimons360.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k03z2s.nimons360.data.remote.api.ApiService
import com.k03z2s.nimons360.data.remote.model.MyFamilyListResponse
import com.k03z2s.nimons360.data.remote.model.DiscoverFamiliesResponse
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

sealed class HomeUiState {
    object Idle : HomeUiState()
    object Loading : HomeUiState()
    data class Success(
        val myFamilies: MyFamilyListResponse,
        val discoverFamilies: DiscoverFamiliesResponse
    ) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

class HomeViewModel(private val apiService: ApiService) : ViewModel() {

    private val _uiState = MutableLiveData<HomeUiState>(HomeUiState.Idle)
    val uiState: LiveData<HomeUiState> get() = _uiState

    fun fetchData() {
        _uiState.value = HomeUiState.Loading
        viewModelScope.launch {
            try {
                // Fetch data concurrently (parallel) as required by Android performance best practices
                val myFamiliesDeferred = async { apiService.getMyFamilies() }
                val discoverDeferred = async { apiService.discoverFamilies() }

                val myFamiliesResponse = myFamiliesDeferred.await()
                val discoverResponse = discoverDeferred.await()

                if (myFamiliesResponse.isSuccessful && discoverResponse.isSuccessful) {
                    val myFamiliesBody = myFamiliesResponse.body()
                    val discoverBody = discoverResponse.body()

                    if (myFamiliesBody != null && discoverBody != null) {
                        _uiState.value = HomeUiState.Success(myFamiliesBody, discoverBody)
                    } else {
                        _uiState.value = HomeUiState.Error("Response body is null")
                    }
                } else {
                    val errorMsg = myFamiliesResponse.errorBody()?.string() ?: discoverResponse.errorBody()?.string() ?: "Unknown error occurred"
                    _uiState.value = HomeUiState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(e.message ?: "An unexpected error occurred")
            }
        }
    }
}
