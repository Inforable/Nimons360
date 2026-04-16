package com.k03z2s.nimons360.ui.families

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k03z2s.nimons360.data.remote.api.ApiService
import com.k03z2s.nimons360.data.remote.model.FamilyDetail
import kotlinx.coroutines.launch

sealed class DetailUiState {
    object Idle : DetailUiState()
    object Loading : DetailUiState()
    data class Success(val detail: FamilyDetail) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}

class FamilyDetailViewModel(
    private val apiService: ApiService
) : ViewModel() {

    private val _uiState = MutableLiveData<DetailUiState>(DetailUiState.Idle)
    val uiState: LiveData<DetailUiState> get() = _uiState

    fun loadFamilyDetail(familyId: Int) {
        _uiState.value = DetailUiState.Loading
        viewModelScope.launch {
            try {
                val response = apiService.getFamilyDetail(familyId)
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    _uiState.value = DetailUiState.Success(body.data)
                } else {
                    _uiState.value = DetailUiState.Error(response.errorBody()?.string() ?: "An error occurred")
                }
            } catch (e: Exception) {
                _uiState.value = DetailUiState.Error(e.message ?: "Unexpected error")
            }
        }
    }
}
