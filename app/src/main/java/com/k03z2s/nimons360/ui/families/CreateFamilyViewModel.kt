package com.k03z2s.nimons360.ui.families

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k03z2s.nimons360.data.remote.api.ApiService
import com.k03z2s.nimons360.data.remote.model.CreateFamilyRequest
import kotlinx.coroutines.launch

sealed class CreateFamilyUiState {
    object Idle : CreateFamilyUiState()
    object Loading : CreateFamilyUiState()
    data class Success(val familyId: Int) : CreateFamilyUiState()
    data class Error(val message: String) : CreateFamilyUiState()
}

class CreateFamilyViewModel(private val apiService: ApiService) : ViewModel() {

    private val _uiState = MutableLiveData<CreateFamilyUiState>(CreateFamilyUiState.Idle)
    val uiState: LiveData<CreateFamilyUiState> get() = _uiState

    fun createFamily(name: String, iconUrl: String) {
        _uiState.value = CreateFamilyUiState.Loading
        viewModelScope.launch {
            try {
                val request = CreateFamilyRequest(name, iconUrl)
                val response = apiService.createFamily(request)
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    // Berhasil, return familyId untuk navigasi ke detail
                    _uiState.value = CreateFamilyUiState.Success(body.data.id)
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Failed to create family"
                    _uiState.value = CreateFamilyUiState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _uiState.value = CreateFamilyUiState.Error(e.message ?: "Unexpected error occurred")
            }
        }
    }

    fun resetState() {
        _uiState.value = CreateFamilyUiState.Idle
    }
}
