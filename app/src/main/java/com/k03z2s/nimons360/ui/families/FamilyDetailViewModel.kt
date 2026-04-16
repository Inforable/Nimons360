package com.k03z2s.nimons360.ui.families

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k03z2s.nimons360.data.remote.api.ApiService
import com.k03z2s.nimons360.data.remote.model.FamilyDetail
import com.k03z2s.nimons360.data.remote.model.JoinFamilyRequest
import com.k03z2s.nimons360.data.remote.model.LeaveFamilyRequest
import kotlinx.coroutines.launch

sealed class DetailUiState {
    object Idle : DetailUiState()
    object Loading : DetailUiState()
    data class Success(val detail: FamilyDetail) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}

sealed class ActionState {
    object Idle : ActionState()
    object Loading : ActionState()
    data class JoinSuccess(val message: String) : ActionState()
    data class LeaveSuccess(val message: String) : ActionState()
    data class Error(val message: String) : ActionState()
}

class FamilyDetailViewModel(
    private val apiService: ApiService
) : ViewModel() {

    private val _uiState = MutableLiveData<DetailUiState>(DetailUiState.Idle)
    val uiState: LiveData<DetailUiState> get() = _uiState

    private val _actionState = MutableLiveData<ActionState>(ActionState.Idle)
    val actionState: LiveData<ActionState> get() = _actionState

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

    fun joinFamily(familyId: Int, code: String) {
        _actionState.value = ActionState.Loading
        viewModelScope.launch {
            try {
                val request = JoinFamilyRequest(familyId, code)
                val response = apiService.joinFamily(request)
                if (response.isSuccessful) {
                    _actionState.value = ActionState.JoinSuccess("Successfully joined family")
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Failed to join family"
                    _actionState.value = ActionState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _actionState.value = ActionState.Error(e.message ?: "An unexpected error occurred while joining")
            }
        }
    }

    fun leaveFamily(familyId: Int) {
        _actionState.value = ActionState.Loading
        viewModelScope.launch {
            try {
                val request = LeaveFamilyRequest(familyId)
                val response = apiService.leaveFamily(request)
                if (response.isSuccessful) {
                    _actionState.value = ActionState.LeaveSuccess("Successfully left the family")
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Failed to leave family"
                    _actionState.value = ActionState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _actionState.value = ActionState.Error(e.message ?: "An unexpected error occurred while leaving")
            }
        }
    }

    fun resetActionState() {
        _actionState.value = ActionState.Idle
    }
}
