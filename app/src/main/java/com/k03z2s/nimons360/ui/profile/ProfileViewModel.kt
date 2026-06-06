package com.k03z2s.nimons360.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k03z2s.nimons360.data.remote.model.UserData
import com.k03z2s.nimons360.data.repository.AuthRepository
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: AuthRepository) : ViewModel() {

    // State profil
    private val _profileState = MutableLiveData<ProfileState>()
    val profileState: LiveData<ProfileState> = _profileState

    // State Update Nama
    private val _updateNameState = MutableLiveData<UpdateNameState>()
    val updateNameState: LiveData<UpdateNameState> = _updateNameState

    // State Logout — true ketika unsubscribe + clear token selesai
    private val _logoutState = MutableLiveData<Boolean>()
    val logoutState: LiveData<Boolean> = _logoutState
    
    // Cache flag to prevent fetching on every onResume
    private var isProfileLoaded = false

    // Fetch Profile (with caching)
    fun getProfile() {
        if (isProfileLoaded) {
            return
        }
        
        isProfileLoaded = true
        _profileState.value = ProfileState.Loading

        viewModelScope.launch {
            repository.getMyProfile().fold(
                onSuccess = { user ->
                    _profileState.value = ProfileState.Success(user)
                },
                onFailure = { exception ->
                    isProfileLoaded = false 
                    _profileState.value = ProfileState.Error(
                        message = exception.message ?: "Gagal memuat profil",
                        exception = exception
                    )
                }
            )
        }
    }
    
    fun refreshProfile() {
        isProfileLoaded = false
        getProfile()
    }

    // Update Nama
    fun updateName(fullName: String) {
        if (fullName.isBlank()) {
            _updateNameState.value = UpdateNameState.Error("Nama tidak boleh kosong")
            return
        }

        _updateNameState.value = UpdateNameState.Loading

        viewModelScope.launch {
            repository.updateProfile(fullName).fold(
                onSuccess = { user ->
                    _updateNameState.value = UpdateNameState.Success
                    
                    refreshProfile()
                },
                onFailure = { exception ->
                    _updateNameState.value = UpdateNameState.Error(
                        message = exception.message ?: "Gagal update nama",
                        exception = exception
                    )
                }
            )
        }
    }

    // Upload Foto
    private val _uploadPhotoState = MutableLiveData<UpdateNameState>()
    val uploadPhotoState: LiveData<UpdateNameState> = _uploadPhotoState

    fun uploadPhoto(imageBytes: ByteArray) {
        _uploadPhotoState.value = UpdateNameState.Loading
        viewModelScope.launch {
            repository.uploadProfilePhoto(imageBytes).fold(
                onSuccess = {
                    _uploadPhotoState.value = UpdateNameState.Success
                    refreshProfile()
                },
                onFailure = { exception ->
                    _uploadPhotoState.value = UpdateNameState.Error(
                        message = exception.message ?: "Gagal upload foto",
                        exception = exception
                    )
                }
            )
        }
    }
    
    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            if (enabled) {
                repository.subscribeFcmToken()
            } else {
                repository.unsubscribeFcmToken()
            }
        }
    }

    // Logout — unsubscribe FCM lalu clear token, baru emit state untuk redirect
    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _logoutState.value = true
        }
    }

    // Reset State
    fun resetUpdateNameState() {
        _updateNameState.value = null
    }
    
    fun resetUploadPhotoState() {
        _uploadPhotoState.value = null
    }

    fun resetLogoutState() {
        _logoutState.value = null
    }
}

sealed class ProfileState {
    object Loading : ProfileState()
    data class Success(val user: UserData) : ProfileState()
    data class Error(val message: String, val exception: Throwable? = null) : ProfileState()
}

sealed class UpdateNameState {
    object Loading : UpdateNameState()
    object Success : UpdateNameState()
    data class Error(val message: String, val exception: Throwable? = null) : UpdateNameState()
}