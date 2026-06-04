package com.k03z2s.nimons360.ui.families

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k03z2s.nimons360.data.remote.model.FamilyDetail
import com.k03z2s.nimons360.data.remote.model.JoinFamilyRequest
import com.k03z2s.nimons360.data.remote.model.LeaveFamilyRequest
import com.k03z2s.nimons360.data.repository.FamilyRepository
import com.k03z2s.nimons360.data.repository.NotificationRepository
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
    data class SendSuccess(val message: String) : ActionState()
    data class Error(val message: String) : ActionState()
}

class FamilyDetailViewModel(
    private val familyRepository: FamilyRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableLiveData<DetailUiState>(DetailUiState.Idle)
    val uiState: LiveData<DetailUiState> get() = _uiState

    private val _actionState = MutableLiveData<ActionState>(ActionState.Idle)
    val actionState: LiveData<ActionState> get() = _actionState

    // Family yang sudah berhasil dimuat — cegah fetch ulang saat rotate
    private var loadedFamilyId: Int? = null

    fun loadFamilyDetail(familyId: Int, forceRefresh: Boolean = false) {
        // Saat rotate, ViewModel + LiveData sudah memegang state; skip fetch
        // jika family yang sama sudah dimuat sukses, kecuali diminta refresh.
        if (!forceRefresh && loadedFamilyId == familyId && _uiState.value is DetailUiState.Success) {
            return
        }
        _uiState.value = DetailUiState.Loading
        viewModelScope.launch {
            familyRepository.getFamilyDetail(familyId).fold(
                onSuccess = { detail ->
                    loadedFamilyId = familyId
                    _uiState.value = DetailUiState.Success(detail)
                },
                onFailure = { exception ->
                    loadedFamilyId = null
                    _uiState.value = DetailUiState.Error(
                        exception.message ?: "Gagal memuat detail family"
                    )
                }
            )
        }
    }

    fun joinFamily(familyId: Int, code: String) {
        _actionState.value = ActionState.Loading
        viewModelScope.launch {
            familyRepository.joinFamily(familyId, code).fold(
                onSuccess = {
                    _actionState.value = ActionState.JoinSuccess("Berhasil bergabung ke family")
                },
                onFailure = { exception ->
                    _actionState.value = ActionState.Error(
                        exception.message ?: "Gagal bergabung ke family"
                    )
                }
            )
        }
    }

    fun leaveFamily(familyId: Int) {
        _actionState.value = ActionState.Loading
        viewModelScope.launch {
            familyRepository.leaveFamily(familyId).fold(
                onSuccess = {
                    _actionState.value = ActionState.LeaveSuccess("Berhasil keluar dari family")
                },
                onFailure = { exception ->
                    _actionState.value = ActionState.Error(
                        exception.message ?: "Gagal keluar dari family"
                    )
                }
            )
        }
    }

    fun sendMessage(familyId: Int, message: String) {
        _actionState.value = ActionState.Loading
        viewModelScope.launch {
            notificationRepository.sendFamilyNotification(familyId, message).fold(
                onSuccess = {
                    _actionState.value = ActionState.SendSuccess("Message sent to your family")
                },
                onFailure = { exception ->
                    _actionState.value = ActionState.Error(
                        exception.message ?: "Gagal mengirim pesan"
                    )
                }
            )
        }
    }

    fun resetActionState() {
        _actionState.value = ActionState.Idle
    }
}
