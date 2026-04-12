package com.k03z2s.nimons360.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.k03z2s.nimons360.data.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    // Login state
    private val _loginState = MutableLiveData<LoginState>()
    val loginState: LiveData<LoginState> = _loginState

    fun login(email: String, password: String) {

        // Validasi input
        if (email.isBlank()) {
            _loginState.value = LoginState.Error("Email tidak boleh kosong")
            return
        }
        if (password.isBlank()) {
            _loginState.value = LoginState.Error("Password tidak boleh kosong")
            return
        }

        // Loading
        _loginState.value = LoginState.Loading

        // Coroutine
        viewModelScope.launch {
            val result = repository.login(email, password)

            result.fold(
                onSuccess = {
                    // Login berhasil, token disimpan di Repository
                    _loginState.value = LoginState.Success
                },
                onFailure = { exception ->
                    // Login gagal, kirim pesan error ke Fragment
                    _loginState.value = LoginState.Error(
                        exception.message ?: "Terjadi kesalahan, coba lagi"
                    )
                }
            )
        }
    }

    fun resetState() {
        _loginState.value = null
    }
}

sealed class LoginState {
    object Loading : LoginState()   // sedang request ke server
    object Success : LoginState()   // login berhasil
    data class Error(val message: String) : LoginState()  // login gagal
}